package com.edulearn.course.repository;

import com.edulearn.course.entity.Course;
import com.edulearn.course.entity.Course.Level;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Integer> {

    List<Course> findByTitle(String title);

    List<Course> findByCategory(String category);

    List<Course> findByInstructorId(int instructorId);

    List<Course> findByLevel(Level courseLevel);

    List<Course> findByIsPublished(boolean isPublished);

    List<Course> findByLanguage(String language);

    List<Course> findByPriceLessThanEqual(double price);

    @Query("SELECT c FROM Course c WHERE c.title LIKE %:keyword% " +
           "OR c.description LIKE %:keyword% " +
           "OR c.category LIKE %:keyword%")
    List<Course> searchByKeyword(@Param("keyword") String keyword);

    List<Course> findTop6ByIsPublishedTrueOrderByCreatedAtDesc();
}