package com.edulearn.discussion.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "reply_upvotes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "reply_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReplyUpvote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reply_id", nullable = false)
    private Reply reply;
}
