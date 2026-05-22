package com.edulearn.discussion.repository;

import com.edulearn.discussion.entity.DiscussionThread;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ThreadRepository
        extends JpaRepository<DiscussionThread, Integer> {

    List<DiscussionThread> findByCourseId(Integer courseId);

    List<DiscussionThread> findByLessonId(Integer lessonId);

    List<DiscussionThread> findByAuthorId(Integer authorId);

    List<DiscussionThread> findByIsPinnedTrue();

    @Query("SELECT t FROM DiscussionThread t WHERE " +
           "t.title LIKE %:keyword% OR t.body LIKE %:keyword%")
    List<DiscussionThread> searchByKeyword(
            @Param("keyword") String keyword);
}