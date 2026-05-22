package com.edulearn.assessment.repository;

import com.edulearn.assessment.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Integer> {

    List<Quiz> findByCourseId(Integer courseId);

    List<Quiz> findByCourseIdAndIsPublishedTrue(Integer courseId);

    int countByCourseId(Integer courseId);
}