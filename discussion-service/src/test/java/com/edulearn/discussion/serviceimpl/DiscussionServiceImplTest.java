package com.edulearn.discussion.serviceimpl;

import com.edulearn.discussion.client.NotificationClient;
import com.edulearn.discussion.dto.CreateThreadRequest;
import com.edulearn.discussion.dto.PostReplyRequest;
import com.edulearn.discussion.dto.ReplyResponse;
import com.edulearn.discussion.dto.ThreadResponse;
import com.edulearn.discussion.entity.DiscussionThread;
import com.edulearn.discussion.entity.Reply;
import com.edulearn.discussion.entity.ReplyUpvote;
import com.edulearn.discussion.mapper.ReplyMapper;
import com.edulearn.discussion.mapper.ThreadMapper;
import com.edulearn.discussion.repository.ReplyRepository;
import com.edulearn.discussion.repository.ReplyUpvoteRepository;
import com.edulearn.discussion.repository.ThreadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DiscussionServiceImplTest {

    @Mock
    private ThreadRepository threadRepository;

    @Mock
    private ReplyRepository replyRepository;

    @Mock
    private ReplyUpvoteRepository replyUpvoteRepository;

    @Mock
    private NotificationClient notificationClient;

    private DiscussionServiceImpl discussionService;

    @BeforeEach
    void setUp() {
        discussionService = new DiscussionServiceImpl(
                threadRepository,
                replyRepository,
                replyUpvoteRepository,
                new ThreadMapper(),
                new ReplyMapper(),
                notificationClient
        );
    }

    @Test
    void createThread_shouldPersistMappedThreadAndReturnResponse() {
        CreateThreadRequest request = new CreateThreadRequest();
        request.setCourseId(101);
        request.setLessonId(11);
        request.setAuthorId(2001);
        request.setTitle("Need help with Spring");
        request.setBody("Can someone explain dependency injection?");

        DiscussionThread savedThread = thread(1, 101, 11, 2001, false, false, List.of());
        savedThread.setTitle("Need help with Spring");
        savedThread.setBody("Can someone explain dependency injection?");

        when(threadRepository.save(any(DiscussionThread.class))).thenReturn(savedThread);

        ThreadResponse response = discussionService.createThread(request);

        ArgumentCaptor<DiscussionThread> threadCaptor = ArgumentCaptor.forClass(DiscussionThread.class);
        verify(threadRepository).save(threadCaptor.capture());

        DiscussionThread mappedThread = threadCaptor.getValue();
        assertEquals(101, mappedThread.getCourseId());
        assertEquals(11, mappedThread.getLessonId());
        assertEquals(2001, mappedThread.getAuthorId());
        assertFalse(mappedThread.getIsPinned());
        assertFalse(mappedThread.getIsClosed());
        assertEquals(1, response.getThreadId());
        assertEquals("Need help with Spring", response.getTitle());
    }

    @Test
    void createThread_shouldHandleInstructorRole() {
        CreateThreadRequest request = new CreateThreadRequest();
        request.setCourseId(101);
        request.setAuthorId(5001);
        request.setAuthorRole("INSTRUCTOR");
        request.setTitle("Announcement");
        request.setBody("Welcome to the course!");

        DiscussionThread savedThread = thread(2, 101, null, 5001, false, false, List.of());
        savedThread.setAuthorRole("INSTRUCTOR");

        when(threadRepository.save(any(DiscussionThread.class))).thenReturn(savedThread);

        ThreadResponse response = discussionService.createThread(request);

        ArgumentCaptor<DiscussionThread> threadCaptor = ArgumentCaptor.forClass(DiscussionThread.class);
        verify(threadRepository).save(threadCaptor.capture());
        assertEquals("INSTRUCTOR", threadCaptor.getValue().getAuthorRole());
        assertEquals("INSTRUCTOR", response.getAuthorRole());
    }

    @Test
    void getThreadsByCourse_shouldMapRepositoryResults() {
        DiscussionThread first = thread(1, 101, null, 2001, false, false, List.of());
        DiscussionThread second = thread(2, 101, 12, 2002, true, false, List.of(reply(20, null, 3001, false, 1)));

        when(threadRepository.findByCourseId(101)).thenReturn(List.of(first, second));

        List<ThreadResponse> response = discussionService.getThreadsByCourse(101);

        assertEquals(2, response.size());
        assertEquals(1, response.get(0).getThreadId());
        assertEquals(1, response.get(1).getRepliesCount());
        assertTrue(response.get(1).getIsPinned());
    }

    @Test
    void getThreadsByLesson_shouldMapRepositoryResults() {
        DiscussionThread thread = thread(3, 101, 15, 2003, false, false, List.of());
        when(threadRepository.findByLessonId(15)).thenReturn(List.of(thread));

        List<ThreadResponse> response = discussionService.getThreadsByLesson(15);

        assertEquals(1, response.size());
        assertEquals(15, response.get(0).getLessonId());
    }

    @Test
    void pinThread_shouldTogglePinStatus() {
        DiscussionThread thread = thread(1, 101, 11, 2001, false, false, List.of());
        when(threadRepository.findById(1)).thenReturn(Optional.of(thread));

        discussionService.pinThread(1);

        assertTrue(thread.getIsPinned());
        verify(threadRepository).save(thread);
    }

    @Test
    void closeThread_shouldMarkThreadClosed() {
        DiscussionThread thread = thread(1, 101, 11, 2001, false, false, List.of());
        when(threadRepository.findById(1)).thenReturn(Optional.of(thread));

        discussionService.closeThread(1);

        assertTrue(thread.getIsClosed());
        verify(threadRepository).save(thread);
    }

    @Test
    void deleteThread_shouldDeleteWhenThreadExists() {
        when(threadRepository.findById(1)).thenReturn(Optional.of(thread(1, 101, null, 2001, false, false, List.of())));

        discussionService.deleteThread(1);

        verify(threadRepository).deleteById(1);
    }

    @Test
    void deleteThread_shouldThrowWhenThreadDoesNotExist() {
        when(threadRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> discussionService.deleteThread(99));
        verify(threadRepository, never()).deleteById(99);
    }

    @Test
    void postReply_shouldThrowWhenThreadIsClosed() {
        DiscussionThread thread = thread(1, 101, null, 2001, false, true, List.of());
        PostReplyRequest request = replyRequest(1, 3001, "I have an answer");
        when(threadRepository.findById(1)).thenReturn(Optional.of(thread));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> discussionService.postReply(request)
        );

        assertEquals("Cannot reply to a closed thread", exception.getMessage());
        verify(replyRepository, never()).save(any(Reply.class));
    }

    @Test
    void postReply_shouldSaveReplyAndNotifyDifferentThreadAuthor() {
        DiscussionThread thread = thread(1, 101, null, 2001, false, false, List.of());
        PostReplyRequest request = replyRequest(1, 3001, "Try constructor injection");

        when(threadRepository.findById(1)).thenReturn(Optional.of(thread));
        when(replyRepository.save(any(Reply.class))).thenAnswer(invocation -> {
            Reply saved = invocation.getArgument(0);
            saved.setReplyId(55);
            return saved;
        });
        when(notificationClient.sendNotification(any())).thenReturn(Map.of("message", "sent"));

        ReplyResponse response = discussionService.postReply(request);

        assertEquals(55, response.getReplyId());
        assertEquals(1, response.getThreadId());
        assertEquals(3001, response.getAuthorId());
        verify(notificationClient).sendNotification(any());
    }

    @Test
    void postReply_shouldHandleInstructorRole() {
        DiscussionThread thread = thread(1, 101, null, 2001, false, false, List.of());
        PostReplyRequest request = replyRequest(1, 5001, "Great question!");
        request.setAuthorRole("INSTRUCTOR");

        when(threadRepository.findById(1)).thenReturn(Optional.of(thread));
        when(replyRepository.save(any(Reply.class))).thenAnswer(invocation -> {
            Reply saved = invocation.getArgument(0);
            saved.setReplyId(99);
            return saved;
        });

        ReplyResponse response = discussionService.postReply(request);

        assertEquals("INSTRUCTOR", response.getAuthorRole());
        verify(replyRepository).save(any(Reply.class));
    }

    @Test
    void postReply_shouldSkipNotificationWhenAuthorRepliesToOwnThread() {
        DiscussionThread thread = thread(1, 101, null, 2001, false, false, List.of());
        PostReplyRequest request = replyRequest(1, 2001, "Answering my own question");

        when(threadRepository.findById(1)).thenReturn(Optional.of(thread));
        when(replyRepository.save(any(Reply.class))).thenAnswer(invocation -> {
            Reply saved = invocation.getArgument(0);
            saved.setReplyId(56);
            return saved;
        });

        ReplyResponse response = discussionService.postReply(request);

        assertEquals(56, response.getReplyId());
        verify(notificationClient, never()).sendNotification(any());
    }

    @Test
    void postReply_shouldStillReturnResponseWhenNotificationFails() {
        DiscussionThread thread = thread(1, 101, null, 2001, false, false, List.of());
        PostReplyRequest request = replyRequest(1, 3002, "Use @Service for business logic");

        when(threadRepository.findById(1)).thenReturn(Optional.of(thread));
        when(replyRepository.save(any(Reply.class))).thenAnswer(invocation -> {
            Reply saved = invocation.getArgument(0);
            saved.setReplyId(57);
            return saved;
        });
        doThrow(new RuntimeException("Notification service unavailable"))
                .when(notificationClient).sendNotification(any());

        ReplyResponse response = discussionService.postReply(request);

        assertEquals(57, response.getReplyId());
        assertEquals("Use @Service for business logic", response.getBody());
    }

    @Test
    void getRepliesByThread_shouldMapReplyList() {
        DiscussionThread thread = thread(1, 101, null, 2001, false, false, List.of());
        Reply first = reply(10, thread, 3001, false, 2);
        first.setBody("First reply");
        Reply second = reply(11, thread, 3002, true, 5);
        second.setBody("Accepted reply");

        when(replyRepository.findByThread_ThreadId(1)).thenReturn(List.of(first, second));

        List<ReplyResponse> response = discussionService.getRepliesByThread(1);

        assertEquals(2, response.size());
        assertEquals("First reply", response.get(0).getBody());
        assertTrue(response.get(1).getIsAccepted());
        assertEquals(5, response.get(1).getUpvotes());
    }

    @Test
    void upvoteReply_shouldReturnWhenUserAlreadyUpvoted() {
        when(replyUpvoteRepository.existsByUserIdAndReplyReplyId(3001, 10)).thenReturn(true);

        discussionService.upvoteReply(10, 3001);

        verify(replyRepository, never()).save(any(Reply.class));
        verify(replyUpvoteRepository, never()).save(any(ReplyUpvote.class));
    }

    @Test
    void upvoteReply_shouldIncrementUpvotesAndRecordVote() {
        DiscussionThread thread = thread(1, 101, null, 2001, false, false, List.of());
        Reply reply = reply(10, thread, 3002, false, 2);

        when(replyUpvoteRepository.existsByUserIdAndReplyReplyId(3001, 10)).thenReturn(false);
        when(replyRepository.findById(10)).thenReturn(Optional.of(reply));

        discussionService.upvoteReply(10, 3001);

        assertEquals(3, reply.getUpvotes());
        verify(replyRepository).save(reply);

        ArgumentCaptor<ReplyUpvote> upvoteCaptor = ArgumentCaptor.forClass(ReplyUpvote.class);
        verify(replyUpvoteRepository).save(upvoteCaptor.capture());
        assertEquals(3001, upvoteCaptor.getValue().getUserId());
        assertEquals(10, upvoteCaptor.getValue().getReply().getReplyId());
    }

    @Test
    void acceptReply_shouldUnsetPreviousAcceptedReplyAndAcceptTargetReply() {
        DiscussionThread thread = thread(1, 101, null, 2001, false, false, List.of());
        Reply currentAccepted = reply(10, thread, 3001, true, 3);
        Reply targetReply = reply(11, thread, 3002, false, 1);

        when(replyRepository.findById(11)).thenReturn(Optional.of(targetReply));
        when(replyRepository.findByThread_ThreadId(1)).thenReturn(List.of(currentAccepted, targetReply));

        discussionService.acceptReply(11);

        assertFalse(currentAccepted.getIsAccepted());
        assertTrue(targetReply.getIsAccepted());
        verify(replyRepository).save(currentAccepted);
        verify(replyRepository).save(targetReply);
    }

    @Test
    void deleteReply_shouldDeleteWhenReplyExists() {
        DiscussionThread thread = thread(1, 101, null, 2001, false, false, List.of());
        when(replyRepository.findById(10)).thenReturn(Optional.of(reply(10, thread, 3001, false, 0)));

        discussionService.deleteReply(10);

        verify(replyRepository).deleteById(10);
    }

    @Test
    void deleteReply_shouldThrowWhenReplyDoesNotExist() {
        when(replyRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> discussionService.deleteReply(99));
        verify(replyRepository, never()).deleteById(99);
    }

    @Test
    void pinThread_shouldThrowWhenThreadDoesNotExist() {
        when(threadRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> discussionService.pinThread(99)
        );

        assertEquals("Thread not found: 99", exception.getMessage());
    }

    @Test
    void closeThread_shouldThrowWhenThreadDoesNotExist() {
        when(threadRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> discussionService.closeThread(99));
    }

    @Test
    void acceptReply_shouldThrowWhenReplyDoesNotExist() {
        when(replyRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> discussionService.acceptReply(99));
    }

    @Test
    void upvoteReply_shouldThrowWhenReplyDoesNotExist() {
        when(replyUpvoteRepository.existsByUserIdAndReplyReplyId(3001, 99)).thenReturn(false);
        when(replyRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> discussionService.upvoteReply(99, 3001)
        );

        assertEquals("Reply not found: 99", exception.getMessage());
    }

    @Test
    void pinThread_shouldUnpinAlreadyPinnedThread() {
        DiscussionThread thread = thread(1, 101, 11, 2001, true, false, List.of());
        when(threadRepository.findById(1)).thenReturn(Optional.of(thread));

        discussionService.pinThread(1);

        assertFalse(thread.getIsPinned());
        verify(threadRepository).save(thread);
    }

    @Test
    void acceptReply_shouldWorkWhenNoPreviousAcceptedReplyExists() {
        DiscussionThread thread = thread(1, 101, null, 2001, false, false, List.of());
        Reply targetReply = reply(11, thread, 3002, false, 1);

        when(replyRepository.findById(11)).thenReturn(Optional.of(targetReply));
        when(replyRepository.findByThread_ThreadId(1)).thenReturn(List.of(targetReply));

        discussionService.acceptReply(11);

        assertTrue(targetReply.getIsAccepted());
        verify(replyRepository).save(targetReply);
    }

    @Test
    void getThreadsByCourse_shouldReturnEmptyListWhenNoThreadsExist() {
        when(threadRepository.findByCourseId(999)).thenReturn(List.of());
        List<ThreadResponse> response = discussionService.getThreadsByCourse(999);
        assertTrue(response.isEmpty());
    }

    private DiscussionThread thread(
            Integer threadId,
            Integer courseId,
            Integer lessonId,
            Integer authorId,
            boolean isPinned,
            boolean isClosed,
            List<Reply> replies
    ) {
        DiscussionThread thread = DiscussionThread.builder()
                .threadId(threadId)
                .courseId(courseId)
                .lessonId(lessonId)
                .authorId(authorId)
                .title("Sample Thread")
                .body("Sample Body")
                .isPinned(isPinned)
                .isClosed(isClosed)
                .replies(replies)
                .createdAt(LocalDateTime.of(2026, 5, 11, 14, 0))
                .updatedAt(LocalDateTime.of(2026, 5, 11, 14, 5))
                .build();

        replies.forEach(reply -> reply.setThread(thread));
        return thread;
    }

    private Reply reply(
            Integer replyId,
            DiscussionThread thread,
            Integer authorId,
            boolean isAccepted,
            Integer upvotes
    ) {
        return Reply.builder()
                .replyId(replyId)
                .thread(thread)
                .authorId(authorId)
                .body("Sample Reply")
                .isAccepted(isAccepted)
                .upvotes(upvotes)
                .createdAt(LocalDateTime.of(2026, 5, 11, 14, 10))
                .build();
    }

    private PostReplyRequest replyRequest(Integer threadId, Integer authorId, String body) {
        PostReplyRequest request = new PostReplyRequest();
        request.setThreadId(threadId);
        request.setAuthorId(authorId);
        request.setBody(body);
        return request;
    }
}
