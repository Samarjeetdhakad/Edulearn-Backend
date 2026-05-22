package com.edulearn.discussion.controller;

import com.edulearn.discussion.dto.CreateThreadRequest;
import com.edulearn.discussion.dto.PostReplyRequest;
import com.edulearn.discussion.dto.ReplyResponse;
import com.edulearn.discussion.dto.ThreadResponse;
import com.edulearn.discussion.service.DiscussionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DiscussionControllerTest {

    @Mock
    private DiscussionService discussionService;

    private DiscussionController discussionController;

    @BeforeEach
    void setUp() {
        discussionController = new DiscussionController(discussionService);
    }

    @Test
    void createThread_shouldReturnCreatedThread() {
        CreateThreadRequest request = new CreateThreadRequest();
        ThreadResponse response = ThreadResponse.builder().threadId(1).build();
        when(discussionService.createThread(request)).thenReturn(response);

        ResponseEntity<ThreadResponse> entity = discussionController.createThread(request);

        assertEquals(HttpStatus.CREATED, entity.getStatusCode());
        assertEquals(response, entity.getBody());
    }

    @Test
    void getByCourse_shouldReturnThreadList() {
        List<ThreadResponse> response = List.of(ThreadResponse.builder().threadId(1).build());
        when(discussionService.getThreadsByCourse(101)).thenReturn(response);

        ResponseEntity<List<ThreadResponse>> entity = discussionController.getByCourse(101);

        assertEquals(response, entity.getBody());
    }

    @Test
    void getByLesson_shouldReturnThreadList() {
        List<ThreadResponse> response = List.of(ThreadResponse.builder().threadId(2).build());
        when(discussionService.getThreadsByLesson(11)).thenReturn(response);

        ResponseEntity<List<ThreadResponse>> entity = discussionController.getByLesson(11);

        assertEquals(response, entity.getBody());
    }

    @Test
    void pinThread_shouldReturnSuccessMessage() {
        ResponseEntity<Map<String, String>> entity = discussionController.pinThread(1);

        verify(discussionService).pinThread(1);
        assertEquals("Thread pin status toggled", entity.getBody().get("message"));
    }

    @Test
    void closeThread_shouldReturnSuccessMessage() {
        ResponseEntity<Map<String, String>> entity = discussionController.closeThread(1);

        verify(discussionService).closeThread(1);
        assertEquals("Thread closed successfully", entity.getBody().get("message"));
    }

    @Test
    void deleteThread_shouldReturnSuccessMessage() {
        ResponseEntity<Map<String, String>> entity = discussionController.deleteThread(1);

        verify(discussionService).deleteThread(1);
        assertEquals("Thread deleted successfully", entity.getBody().get("message"));
    }

    @Test
    void postReply_shouldReturnCreatedReply() {
        PostReplyRequest request = new PostReplyRequest();
        ReplyResponse response = ReplyResponse.builder().replyId(10).build();
        when(discussionService.postReply(request)).thenReturn(response);

        ResponseEntity<ReplyResponse> entity = discussionController.postReply(request);

        assertEquals(HttpStatus.CREATED, entity.getStatusCode());
        assertEquals(response, entity.getBody());
    }

    @Test
    void getReplies_shouldReturnReplyList() {
        List<ReplyResponse> response = List.of(ReplyResponse.builder().replyId(10).build());
        when(discussionService.getRepliesByThread(1)).thenReturn(response);

        ResponseEntity<List<ReplyResponse>> entity = discussionController.getReplies(1);

        assertEquals(response, entity.getBody());
    }

    @Test
    void upvote_shouldReturnSuccessMessage() {
        ResponseEntity<Map<String, String>> entity = discussionController.upvote(10, 2001);

        verify(discussionService).upvoteReply(10, 2001);
        assertEquals("Reply upvoted successfully", entity.getBody().get("message"));
    }

    @Test
    void accept_shouldReturnSuccessMessage() {
        ResponseEntity<Map<String, String>> entity = discussionController.accept(10);

        verify(discussionService).acceptReply(10);
        assertEquals("Reply accepted as best answer", entity.getBody().get("message"));
    }

    @Test
    void deleteReply_shouldReturnSuccessMessage() {
        ResponseEntity<Map<String, String>> entity = discussionController.deleteReply(10);

        verify(discussionService).deleteReply(10);
        assertEquals("Reply deleted successfully", entity.getBody().get("message"));
    }
}
