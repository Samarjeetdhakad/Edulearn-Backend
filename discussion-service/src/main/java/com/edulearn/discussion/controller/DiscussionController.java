package com.edulearn.discussion.controller;

import com.edulearn.discussion.dto.CreateThreadRequest;
import com.edulearn.discussion.dto.PostReplyRequest;
import com.edulearn.discussion.dto.ReplyResponse;
import com.edulearn.discussion.dto.ThreadResponse;
import com.edulearn.discussion.service.DiscussionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class DiscussionController {

    private final DiscussionService discussionService;

    // ── THREAD ENDPOINTS ──────────────────────────────────────

    // POST /v1/threads
    @PostMapping("/threads")
    public ResponseEntity<ThreadResponse> createThread(
            @Valid @RequestBody CreateThreadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(discussionService.createThread(request));
    }

    // GET /v1/threads/course/{courseId}
    @GetMapping("/threads/course/{courseId}")
    public ResponseEntity<List<ThreadResponse>> getByCourse(
            @PathVariable Integer courseId) {
        return ResponseEntity.ok(
                discussionService.getThreadsByCourse(courseId));
    }

    // GET /v1/threads/lesson/{lessonId}
    @GetMapping("/threads/lesson/{lessonId}")
    public ResponseEntity<List<ThreadResponse>> getByLesson(
            @PathVariable Integer lessonId) {
        return ResponseEntity.ok(
                discussionService.getThreadsByLesson(lessonId));
    }

    // PUT /v1/threads/{threadId}/pin
    @PutMapping("/threads/{threadId}/pin")
    public ResponseEntity<Map<String, String>> pinThread(
            @PathVariable Integer threadId) {
        discussionService.pinThread(threadId);
        return ResponseEntity.ok(
                Map.of("message", "Thread pin status toggled"));
    }

    // PUT /v1/threads/{threadId}/close
    @PutMapping("/threads/{threadId}/close")
    public ResponseEntity<Map<String, String>> closeThread(
            @PathVariable Integer threadId) {
        discussionService.closeThread(threadId);
        return ResponseEntity.ok(
                Map.of("message", "Thread closed successfully"));
    }

    // DELETE /v1/threads/{threadId}
    @DeleteMapping("/threads/{threadId}")
    public ResponseEntity<Map<String, String>> deleteThread(
            @PathVariable Integer threadId) {
        discussionService.deleteThread(threadId);
        return ResponseEntity.ok(
                Map.of("message", "Thread deleted successfully"));
    }

    // ── REPLY ENDPOINTS ───────────────────────────────────────

    // POST /v1/replies
    @PostMapping("/replies")
    public ResponseEntity<ReplyResponse> postReply(
            @Valid @RequestBody PostReplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(discussionService.postReply(request));
    }

    // GET /v1/replies/thread/{threadId}
    @GetMapping("/replies/thread/{threadId}")
    public ResponseEntity<List<ReplyResponse>> getReplies(
            @PathVariable Integer threadId) {
        return ResponseEntity.ok(
                discussionService.getRepliesByThread(threadId));
    }

    // PUT /v1/replies/{replyId}/upvote?userId=...
    @PutMapping("/replies/{replyId}/upvote")
    public ResponseEntity<Map<String, String>> upvote(
            @PathVariable Integer replyId,
            @RequestParam Integer userId) {
        discussionService.upvoteReply(replyId, userId);
        return ResponseEntity.ok(
                Map.of("message", "Reply upvoted successfully"));
    }

    // PUT /v1/replies/{replyId}/accept
    @PutMapping("/replies/{replyId}/accept")
    public ResponseEntity<Map<String, String>> accept(
            @PathVariable Integer replyId) {
        discussionService.acceptReply(replyId);
        return ResponseEntity.ok(
                Map.of("message", "Reply accepted as best answer"));
    }

    // DELETE /v1/replies/{replyId}
    @DeleteMapping("/replies/{replyId}")
    public ResponseEntity<Map<String, String>> deleteReply(
            @PathVariable Integer replyId) {
        discussionService.deleteReply(replyId);
        return ResponseEntity.ok(
                Map.of("message", "Reply deleted successfully"));
    }
}