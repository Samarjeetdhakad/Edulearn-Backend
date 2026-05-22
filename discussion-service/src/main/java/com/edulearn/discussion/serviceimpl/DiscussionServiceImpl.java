package com.edulearn.discussion.serviceimpl;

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
import com.edulearn.discussion.service.DiscussionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiscussionServiceImpl implements DiscussionService {

    private final ThreadRepository threadRepository;
    private final ReplyRepository  replyRepository;
    private final ReplyUpvoteRepository replyUpvoteRepository;
    private final ThreadMapper     threadMapper;
    private final ReplyMapper      replyMapper;
    private final com.edulearn.discussion.client.NotificationClient notificationClient;

    // ─── CREATE THREAD ───────────────────────────────────────
    @Override
    public ThreadResponse createThread(CreateThreadRequest request) {
        DiscussionThread thread = threadMapper.toEntity(request);
        DiscussionThread saved  = threadRepository.save(thread);
        log.info("Thread created: {} for courseId: {}",
                saved.getThreadId(), saved.getCourseId());
        return threadMapper.toResponse(saved);
    }

    // ─── GET THREADS BY COURSE ───────────────────────────────
    @Override
    public List<ThreadResponse> getThreadsByCourse(Integer courseId) {
        return threadRepository.findByCourseId(courseId)
                .stream()
                .map(threadMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── GET THREADS BY LESSON ───────────────────────────────
    @Override
    public List<ThreadResponse> getThreadsByLesson(Integer lessonId) {
        return threadRepository.findByLessonId(lessonId)
                .stream()
                .map(threadMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── PIN THREAD ──────────────────────────────────────────
    @Override
    @Transactional
    public void pinThread(Integer threadId) {
        DiscussionThread thread = findThreadOrThrow(threadId);
        // Toggle pin
        thread.setIsPinned(!thread.getIsPinned());
        threadRepository.save(thread);
        log.info("Thread {} pin status: {}", threadId, thread.getIsPinned());
    }

    // ─── CLOSE THREAD ────────────────────────────────────────
    @Override
    @Transactional
    public void closeThread(Integer threadId) {
        DiscussionThread thread = findThreadOrThrow(threadId);
        thread.setIsClosed(true);
        threadRepository.save(thread);
        log.info("Thread {} closed", threadId);
    }

    // ─── DELETE THREAD ───────────────────────────────────────
    @Override
    public void deleteThread(Integer threadId) {
        findThreadOrThrow(threadId);
        threadRepository.deleteById(threadId);
        log.info("Thread {} deleted", threadId);
    }

    // ─── POST REPLY ──────────────────────────────────────────
    @Override
    public ReplyResponse postReply(PostReplyRequest request) {
        DiscussionThread thread = findThreadOrThrow(
                request.getThreadId());

        if (thread.getIsClosed()) {
            throw new RuntimeException(
                    "Cannot reply to a closed thread");
        }

        Reply reply = replyMapper.toEntity(request, thread);
        Reply saved = replyRepository.save(reply);
        log.info("Reply posted on thread {}", request.getThreadId());

        // Notify thread author (if not the same person)
        if (!thread.getAuthorId().equals(request.getAuthorId())) {
            try {
                com.edulearn.discussion.dto.SendNotificationRequest notifRequest = 
                    com.edulearn.discussion.dto.SendNotificationRequest.builder()
                        .userId(thread.getAuthorId())
                        .type("DISCUSSION")
                        .title("New Reply on your Thread")
                        .message("Someone replied to: " + thread.getTitle())
                        .relatedEntityId(thread.getThreadId())
                        .relatedEntityType("THREAD")
                        .build();
                notificationClient.sendNotification(notifRequest);
                log.info("Notification sent to author {}", thread.getAuthorId());
            } catch (Exception e) {
                log.error("Failed to send notification: {}", e.getMessage());
            }
        }

        return replyMapper.toResponse(saved);
    }

    // ─── GET REPLIES BY THREAD ───────────────────────────────
    @Override
    public List<ReplyResponse> getRepliesByThread(Integer threadId) {
        return replyRepository.findByThread_ThreadId(threadId)
                .stream()
                .map(replyMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ─── UPVOTE REPLY ────────────────────────────────────────
    @Override
    @Transactional
    public void upvoteReply(Integer replyId, Integer userId) {
        // Check if user already upvoted
        if (replyUpvoteRepository.existsByUserIdAndReplyReplyId(userId, replyId)) {
            log.info("User {} already upvoted reply {}. Skipping.", userId, replyId);
            return;
        }

        Reply reply = findReplyOrThrow(replyId);
        reply.setUpvotes(reply.getUpvotes() + 1);
        replyRepository.save(reply);

        // Record the upvote
        ReplyUpvote upvote = ReplyUpvote.builder()
                .userId(userId)
                .reply(reply)
                .build();
        replyUpvoteRepository.save(upvote);

        log.info("Reply {} upvoted by user {}. Total: {}", replyId, userId, reply.getUpvotes());
    }

    // ─── ACCEPT REPLY (best answer) ───────────────────────────
    @Override
    @Transactional
    public void acceptReply(Integer replyId) {
        Reply reply = findReplyOrThrow(replyId);

        // Un-accept any previously accepted reply in same thread
        replyRepository
                .findByThread_ThreadId(
                        reply.getThread().getThreadId())
                .stream()
                .filter(Reply::getIsAccepted)
                .forEach(r -> {
                    r.setIsAccepted(false);
                    replyRepository.save(r);
                });

        reply.setIsAccepted(true);
        replyRepository.save(reply);
        log.info("Reply {} accepted as best answer", replyId);
    }

    // ─── DELETE REPLY ────────────────────────────────────────
    @Override
    public void deleteReply(Integer replyId) {
        findReplyOrThrow(replyId);
        replyRepository.deleteById(replyId);
        log.info("Reply {} deleted", replyId);
    }

    // ─── PRIVATE HELPERS ─────────────────────────────────────
    private DiscussionThread findThreadOrThrow(Integer threadId) {
        return threadRepository.findById(threadId)
                .orElseThrow(() -> new RuntimeException(
                        "Thread not found: " + threadId));
    }

    private Reply findReplyOrThrow(Integer replyId) {
        return replyRepository.findById(replyId)
                .orElseThrow(() -> new RuntimeException(
                        "Reply not found: " + replyId));
    }
}