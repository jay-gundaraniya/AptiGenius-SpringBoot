package com.aptigenius.backend.controllers;

import com.aptigenius.backend.entities.Question;
import com.aptigenius.backend.repositories.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionRepository questionRepository;

    @GetMapping("/random")
    public ResponseEntity<List<Question>> getRandomQuestions(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String difficulty,
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        String cat = (category != null && !category.trim().isEmpty()) ? category : null;
        String diff = (difficulty != null && !difficulty.trim().isEmpty()) ? difficulty : null;

        List<Question> questions = questionRepository.findRandomQuestions(cat, diff, limit);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Question>> getAllQuestions() {
        return ResponseEntity.ok(questionRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<Question> createQuestion(@RequestBody Question question) {
        Question saved = questionRepository.save(question);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateQuestion(@PathVariable Long id, @RequestBody Question questionDetails) {
        Question question = questionRepository.findById(id).orElse(null);
        if (question == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Question not found"));
        }

        if (questionDetails.getQuestionText() != null) question.setQuestionText(questionDetails.getQuestionText());
        if (questionDetails.getOptions() != null) question.setOptions(questionDetails.getOptions());
        if (questionDetails.getCorrectAnswer() != null) question.setCorrectAnswer(questionDetails.getCorrectAnswer());
        if (questionDetails.getCategory() != null) question.setCategory(questionDetails.getCategory());
        if (questionDetails.getDifficulty() != null) question.setDifficulty(questionDetails.getDifficulty());

        Question updated = questionRepository.save(question);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteQuestion(@PathVariable Long id) {
        Question question = questionRepository.findById(id).orElse(null);
        if (question == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Question not found"));
        }
        questionRepository.delete(question);
        return ResponseEntity.ok(Map.of("message", "Question deleted"));
    }
}
