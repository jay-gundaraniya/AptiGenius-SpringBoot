package com.aptigenius.backend.repositories;

import com.aptigenius.backend.entities.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    
    @Query(value = "SELECT q.* FROM questions q WHERE " +
                   "(:category IS NULL OR q.category = :category) AND " +
                   "(:difficulty IS NULL OR q.difficulty = :difficulty) " +
                   "ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<Question> findRandomQuestions(@Param("category") String category, 
                                       @Param("difficulty") String difficulty, 
                                       @Param("limit") int limit);
}
