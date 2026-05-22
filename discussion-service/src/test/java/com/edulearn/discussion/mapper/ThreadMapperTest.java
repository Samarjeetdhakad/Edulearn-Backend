package com.edulearn.discussion.mapper;

import com.edulearn.discussion.dto.CreateThreadRequest;
import com.edulearn.discussion.dto.ThreadResponse;
import com.edulearn.discussion.entity.DiscussionThread;
import com.edulearn.discussion.entity.Reply;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ThreadMapperTest {

    private ThreadMapper threadMapper;

    @BeforeEach
    void setUp() {
        threadMapper = new ThreadMapper();
    }

    @Test
    void toEntity_shouldMapRequestAndApplyDefaults() {
        CreateThreadRequest request = new CreateThreadRequest();
        request.setCourseId(101);
        request.setLessonId(11);
        request.setAuthorId(2001);
        request.setTitle("Need help");
        request.setBody("Please explain Spring");

        DiscussionThread thread = threadMapper.toEntity(request);

        assertEquals(101, thread.getCourseId());
        assertEquals(11, thread.getLessonId());
        assertEquals(2001, thread.getAuthorId());
        assertEquals("Need help", thread.getTitle());
        assertEquals("Please explain Spring", thread.getBody());
        assertFalse(thread.getIsPinned());
        assertFalse(thread.getIsClosed());
    }

    @Test
    void toResponse_shouldMapThreadAndReplyCount() {
        DiscussionThread thread = DiscussionThread.builder()
                .threadId(1)
                .courseId(101)
                .lessonId(11)
                .authorId(2001)
                .title("Thread")
                .body("Body")
                .isPinned(true)
                .isClosed(false)
                .replies(List.of(
                        Reply.builder().replyId(10).build(),
                        Reply.builder().replyId(11).build()
                ))
                .createdAt(LocalDateTime.of(2026, 5, 11, 16, 0))
                .updatedAt(LocalDateTime.of(2026, 5, 11, 16, 10))
                .build();

        ThreadResponse response = threadMapper.toResponse(thread);

        assertEquals(1, response.getThreadId());
        assertEquals(2, response.getRepliesCount());
        assertEquals(true, response.getIsPinned());
        assertEquals(thread.getCreatedAt(), response.getCreatedAt());
    }
}
