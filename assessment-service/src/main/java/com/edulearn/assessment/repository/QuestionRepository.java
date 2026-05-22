package com.edulearn.assessment.repository;

import com.edulearn.assessment.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Integer> {

    List<Question> findByQuiz_QuizIdOrderByOrderIndex(Integer quizId);

    int countByQuiz_QuizId(Integer quizId);

    void deleteByQuiz_QuizId(Integer quizId);
}