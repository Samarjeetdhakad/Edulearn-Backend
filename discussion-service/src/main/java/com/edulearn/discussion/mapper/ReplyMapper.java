package com.edulearn.discussion.mapper;

import com.edulearn.discussion.dto.PostReplyRequest;
import com.edulearn.discussion.dto.ReplyResponse;
import com.edulearn.discussion.entity.DiscussionThread;
import com.edulearn.discussion.entity.Reply;
import org.springframework.stereotype.Component;

@Component
public class ReplyMapper {

    // ── PostReplyRequest → Reply Entity ───────────────────────
    public Reply toEntity(PostReplyRequest request,
                          DiscussionThread thread) {
        return Reply.builder()
                .thread(thread)
                .authorId(request.getAuthorId())
                .authorRole(request.getAuthorRole() != null ? request.getAuthorRole() : "STUDENT")
                .body(request.getBody())
                .isAccepted(false)
                .upvotes(0)
                .build();
    }

    // ── Reply Entity → ReplyResponse ──────────────────────────
    public ReplyResponse toResponse(Reply reply) {
        return ReplyResponse.builder()
                .replyId(reply.getReplyId())
                .threadId(reply.getThread().getThreadId())
                .authorId(reply.getAuthorId())
                .authorRole(reply.getAuthorRole())
                .body(reply.getBody())
                .isAccepted(reply.getIsAccepted())
                .upvotes(reply.getUpvotes())
                .createdAt(reply.getCreatedAt())
                .build();
    }
}