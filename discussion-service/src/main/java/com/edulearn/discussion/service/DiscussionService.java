package com.edulearn.discussion.service;

import com.edulearn.discussion.dto.CreateThreadRequest;
import com.edulearn.discussion.dto.PostReplyRequest;
import com.edulearn.discussion.dto.ReplyResponse;
import com.edulearn.discussion.dto.ThreadResponse;

import java.util.List;

public interface DiscussionService {

    // ── Thread operations ─────────────────────────────────────
    ThreadResponse createThread(CreateThreadRequest request);

    List<ThreadResponse> getThreadsByCourse(Integer courseId);

    List<ThreadResponse> getThreadsByLesson(Integer lessonId);

    void pinThread(Integer threadId);

    void closeThread(Integer threadId);

    void deleteThread(Integer threadId);

    // ── Reply operations ──────────────────────────────────────
    ReplyResponse postReply(PostReplyRequest request);

    List<ReplyResponse> getRepliesByThread(Integer threadId);

    void upvoteReply(Integer replyId, Integer userId);

    void acceptReply(Integer replyId);

    void deleteReply(Integer replyId);
}