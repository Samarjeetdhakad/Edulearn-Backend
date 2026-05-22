package com.edulearn.discussion.repository;

import com.edulearn.discussion.entity.ReplyUpvote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReplyUpvoteRepository extends JpaRepository<ReplyUpvote, Long> {
    boolean existsByUserIdAndReplyReplyId(Integer userId, Integer replyId);
}
