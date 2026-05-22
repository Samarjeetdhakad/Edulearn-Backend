package com.edulearn.progress.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.edulearn.progress.dto.TrackProgressRequest;
import com.edulearn.progress.entity.Progress;

class ProgressMapperTest {

    private final ProgressMapper mapper = new ProgressMapper();

    @Test
    void toEntityDefaultsWatchedSecondsAndIncompleteFlag() {
        TrackProgressRequest request = new TrackProgressRequest();
        request.setStudentId(4);
        request.setCourseId(7);
        request.setLessonId(11);

        Progress progress = mapper.toEntity(request);

        assertThat(progress.getStudentId()).isEqualTo(4);
        assertThat(progress.getWatchedSeconds()).isZero();
        assertThat(progress.getIsCompleted()).isFalse();
    }

    @Test
    void toResponseCopiesPersistedFields() {
        Progress progress = Progress.builder()
            .progressId(1)
            .studentId(4)
            .courseId(7)
            .lessonId(11)
            .watchedSeconds(320)
            .isCompleted(true)
            .lastAccessedAt(LocalDateTime.now().minusDays(1))
            .completedAt(LocalDateTime.now())
            .build();

        var response = mapper.toResponse(progress);

        assertThat(response.getProgressId()).isEqualTo(1);
        assertThat(response.getWatchedSeconds()).isEqualTo(320);
        assertThat(response.getIsCompleted()).isTrue();
    }
}
