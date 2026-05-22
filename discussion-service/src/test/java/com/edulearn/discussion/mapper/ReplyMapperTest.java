package com.edulearn.discussion.mapper;

import com.edulearn.discussion.dto.PostReplyRequest;
import com.edulearn.discussion.dto.ReplyResponse;
import com.edulearn.discussion.entity.DiscussionThread;
import com.edulearn.discussion.entity.Reply;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ReplyMapperTest {

    private ReplyMapper replyMapper;

    @BeforeEach
    void setUp() {
        replyMapper = new ReplyMapper();
    }

    @Test
    void toEntity_shouldMapRequestAndApplyDefaults() {
        DiscussionThread thread = DiscussionThread.builder().threadId(1).build();
        PostReplyRequest request = new PostReplyRequest();
        request.setThreadId(1);
        request.setAuthorId(2001);
        request.setBody("Use constructor injection");

        Reply reply = replyMapper.toEntity(request, thread);

        assertEquals(thread, reply.getThread());
        assertEquals(2001, reply.getAuthorId());
        assertEquals("Use constructor injection", reply.getBody());
        assertFalse(reply.getIsAccepted());
        assertEquals(0, reply.getUpvotes());
    }

    @Test
    void toResponse_shouldMapReplyFields() {
        DiscussionThread thread = DiscussionThread.builder().threadId(1).build();
        Reply reply = Reply.builder()
                .replyId(10)
                .thread(thread)
                .authorId(2002)
                .body("Accepted answer")
                .isAccepted(true)
                .upvotes(4)
                .createdAt(LocalDateTime.of(2026, 5, 11, 16, 5))
                .build();

        ReplyResponse response = replyMapper.toResponse(reply);

        assertEquals(10, response.getReplyId());
        assertEquals(1, response.getThreadId());
        assertEquals(2002, response.getAuthorId());
        assertEquals(true, response.getIsAccepted());
        assertEquals(4, response.getUpvotes());
    }
}
