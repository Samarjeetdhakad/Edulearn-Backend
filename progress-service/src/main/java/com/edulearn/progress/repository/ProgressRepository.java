package com.edulearn.progress.repository;

import com.edulearn.progress.entity.Progress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressRepository extends JpaRepository<Progress, Integer> {

    // Get all progress records for a student in a course
    List<Progress> findByStudentIdAndCourseId(
            Integer studentId, Integer courseId);

    // Get progress for a specific lesson
    Optional<Progress> findByStudentIdAndLessonId(
            Integer studentId, Integer lessonId);

    // Count how many lessons are completed in a course
    @Query("SELECT COUNT(p) FROM Progress p " +
           "WHERE p.studentId = :studentId " +
           "AND p.courseId = :courseId " +
           "AND p.isCompleted = true")
    int countCompletedByStudentIdAndCourseId(
            @Param("studentId") Integer studentId,
            @Param("courseId")  Integer courseId);

    // Get all progress records for a student
    List<Progress> findByStudentId(Integer studentId);
}