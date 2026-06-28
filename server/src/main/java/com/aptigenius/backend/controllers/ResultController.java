package com.aptigenius.backend.controllers;

import com.aptigenius.backend.dto.AIReadinessDTO;
import com.aptigenius.backend.dto.AdminOverviewDTO;
import com.aptigenius.backend.entities.Result;
import com.aptigenius.backend.entities.User;
import com.aptigenius.backend.repositories.QuestionRepository;
import com.aptigenius.backend.repositories.ResultRepository;
import com.aptigenius.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/results")
@RequiredArgsConstructor
public class ResultController {

    private final ResultRepository resultRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    @PostMapping("/submit")
    public ResponseEntity<?> submitResult(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Result submission
    ) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please authenticate."));
        }
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        int total = submission.getTotalQuestions();
        int correct = submission.getCorrectAnswers();
        int wrong = total - correct;
        double accuracy = ((double) correct / total) * 100;
        accuracy = Math.round(accuracy * 100.0) / 100.0;

        Result result = Result.builder()
                .user(user)
                .score(submission.getScore())
                .totalQuestions(total)
                .correctAnswers(correct)
                .wrongAnswers(wrong)
                .accuracy(accuracy)
                .category(submission.getCategory())
                .difficulty(submission.getDifficulty())
                .timeTaken(submission.getTimeTaken() != null ? submission.getTimeTaken() : 0)
                .build();

        Result saved = resultRepository.save(result);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/my-results")
    public ResponseEntity<?> getUserResults(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please authenticate."));
        }
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }
        List<Result> results = resultRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        return ResponseEntity.ok(results);
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please authenticate."));
        }
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        List<Result> results = resultRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        int totalTests = results.size();

        if (totalTests == 0) {
            return ResponseEntity.ok(Map.of(
                    "totalTests", 0,
                    "avgScore", 0,
                    "latestScore", 0,
                    "weakestTopic", "Not Available",
                    "weakestTopicScore", 0,
                    "recentResults", Collections.emptyList(),
                    "topicPerformance", Collections.emptyList(),
                    "scoreTrend", Collections.emptyList()
            ));
        }

        double totalAccuracy = results.stream().mapToDouble(Result::getAccuracy).sum();
        double avgScore = totalAccuracy / totalTests;
        double latestScore = results.get(0).getAccuracy();

        Map<String, List<Result>> byCategory = results.stream()
                .filter(r -> r.getCategory() != null)
                .collect(Collectors.groupingBy(Result::getCategory));

        List<Map<String, Object>> topicPerformance = new ArrayList<>();
        String weakestTopicStr = "None";
        double weakestAccuracy = 101.0;

        for (Map.Entry<String, List<Result>> entry : byCategory.entrySet()) {
            double catAvg = entry.getValue().stream().mapToDouble(Result::getAccuracy).average().orElse(0.0);
            long roundedCatAvg = Math.round(catAvg);
            
            Map<String, Object> perf = new HashMap<>();
            perf.put("category", entry.getKey());
            perf.put("accuracy", roundedCatAvg);
            topicPerformance.add(perf);

            if (catAvg < weakestAccuracy) {
                weakestAccuracy = catAvg;
                weakestTopicStr = entry.getKey();
            }
        }

        List<Result> trendSlice = results.stream().limit(6).collect(Collectors.toList());
        Collections.reverse(trendSlice);
        DateTimeFormatter trendFormatter = DateTimeFormatter.ofPattern("MM/dd");
        
        List<Map<String, Object>> scoreTrend = trendSlice.stream().map(r -> {
            Map<String, Object> trendItem = new HashMap<>();
            trendItem.put("date", r.getCreatedAt().format(trendFormatter));
            trendItem.put("score", r.getAccuracy());
            return trendItem;
        }).collect(Collectors.toList());

        List<Result> recentSlice = results.stream().limit(5).collect(Collectors.toList());
        DateTimeFormatter dateHelper = DateTimeFormatter.ofPattern("MM/dd/yyyy");

        List<Map<String, Object>> recentResults = recentSlice.stream().map(r -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", r.getId());
            item.put("_id", String.valueOf(r.getId()));
            item.put("category", r.getCategory());
            item.put("score", r.getScore());
            item.put("total", r.getTotalQuestions());
            item.put("accuracy", r.getAccuracy());
            
            Integer sec = r.getTimeTaken();
            String formattedTime = sec != null && sec > 0 ? String.format("%dm %ds", sec / 60, sec % 60) : "5m 10s";
            item.put("time", formattedTime);
            item.put("date", r.getCreatedAt().format(dateHelper));
            return item;
        }).collect(Collectors.toList());

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalTests", totalTests);
        stats.put("avgScore", Math.round(avgScore));
        stats.put("latestScore", Math.round(latestScore));
        stats.put("weakestTopic", weakestTopicStr);
        stats.put("weakestTopicScore", weakestAccuracy <= 100.0 ? Math.round(weakestAccuracy) : 0);
        stats.put("topicPerformance", topicPerformance);
        stats.put("scoreTrend", scoreTrend);
        stats.put("recentResults", recentResults);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllResults() {
        return ResponseEntity.ok(resultRepository.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/overview")
    public ResponseEntity<?> getAdminOverview() {
        long totalQuestions = questionRepository.count();
        long totalResults = resultRepository.count();
        List<User> students = userRepository.findByRole("student");
        List<Result> results = resultRepository.findAll();

        List<Integer> weeklyActivity = Arrays.asList(0, 0, 0, 0, 0, 0, 0);
        for (Result r : results) {
            if (r.getCreatedAt() != null) {
                int dayIndex = r.getCreatedAt().getDayOfWeek().getValue() - 1;
                weeklyActivity.set(dayIndex, weeklyActivity.get(dayIndex) + 1);
            }
        }

        int high = 0;
        int medium = 0;
        int low = 0;

        for (User student : students) {
            List<Result> studentResults = results.stream()
                    .filter(r -> r.getUser() != null && r.getUser().getId().equals(student.getId()))
                    .collect(Collectors.toList());
            int testCount = studentResults.size();

            if (testCount == 0) {
                low++;
                continue;
            }

            double avgScore = studentResults.stream()
                    .mapToDouble(r -> r.getAccuracy() != null ? r.getAccuracy() : 0.0)
                    .average().orElse(0.0);

            double readinessScore = Math.min(avgScore * 0.4, 40) + Math.min(testCount * 2, 20) + 10;
            if (readinessScore >= 60) {
                high++;
            } else if (readinessScore >= 35) {
                medium++;
            } else {
                low++;
            }
        }

        Map<String, Integer> distribution = Map.of(
                "High", high,
                "Medium", medium,
                "Low", low
        );

        Map<String, List<Result>> byCategory = results.stream()
                .filter(r -> r.getCategory() != null)
                .collect(Collectors.groupingBy(Result::getCategory));

        String weakestCategory = "N/A";
        double minAccuracy = 101.0;

        for (Map.Entry<String, List<Result>> entry : byCategory.entrySet()) {
            double avg = entry.getValue().stream().mapToDouble(Result::getAccuracy).average().orElse(0.0);
            if (avg < minAccuracy) {
                minAccuracy = avg;
                weakestCategory = entry.getKey();
            }
        }

        Map<String, Object> weakestTopic = Map.of(
                "name", weakestCategory,
                "accuracy", minAccuracy <= 100 ? Math.round(minAccuracy) : 0
        );

        AdminOverviewDTO overview = AdminOverviewDTO.builder()
                .totalStudents(students.size())
                .totalQuestions(totalQuestions)
                .totalResults(totalResults)
                .weakestTopic(weakestTopic)
                .weeklyActivity(weeklyActivity)
                .distribution(distribution)
                .build();

        return ResponseEntity.ok(overview);
    }

    @GetMapping("/ai-readiness")
    public ResponseEntity<?> getAIReadiness(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please authenticate."));
        }
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        List<Result> results = resultRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        if (results.isEmpty()) {
            return ResponseEntity.ok(AIReadinessDTO.builder()
                    .readinessLevel("Low")
                    .readinessScore(0)
                    .confidence(0)
                    .avgScore(0)
                    .avgAccuracy(0)
                    .testCount(0)
                    .improvementTrend("neutral")
                    .strengths(Collections.emptyList())
                    .weaknesses(Collections.emptyList())
                    .topicPerformance(Collections.emptyList())
                    .recommendations(List.of("Take your first test to get AI analysis"))
                    .build());
        }

        int testCount = results.size();
        double avgAccuracy = results.stream().mapToDouble(Result::getAccuracy).average().orElse(0.0);
        double avgScore = results.stream().mapToDouble(Result::getScore).average().orElse(0.0);

        String improvementTrend = "neutral";
        if (testCount >= 3) {
            double recent = results.stream().limit(3).mapToDouble(Result::getAccuracy).average().orElse(0.0);
            List<Result> olderResults = results.stream().skip(Math.max(0, testCount - 3)).collect(Collectors.toList());
            double older = olderResults.stream().mapToDouble(Result::getAccuracy).average().orElse(0.0);
            
            if (recent > older + 5) {
                improvementTrend = "improving";
            } else if (recent < older - 5) {
                improvementTrend = "declining";
            }
        }

        Map<String, List<Result>> byCategory = results.stream()
                .filter(r -> r.getCategory() != null)
                .collect(Collectors.groupingBy(Result::getCategory));

        List<Map<String, Object>> topicPerformance = new ArrayList<>();
        List<String> strengths = new ArrayList<>();
        List<String> weaknesses = new ArrayList<>();

        for (Map.Entry<String, List<Result>> entry : byCategory.entrySet()) {
            double catAvg = entry.getValue().stream().mapToDouble(Result::getAccuracy).average().orElse(0.0);
            long rounded = Math.round(catAvg);
            
            topicPerformance.add(Map.of(
                    "category", entry.getKey(),
                    "accuracy", rounded
            ));

            if (catAvg >= 70.0) {
                strengths.add(entry.getKey());
            } else if (catAvg < 50.0) {
                weaknesses.add(entry.getKey());
            }
        }

        double readinessScore = 0.0;
        readinessScore += Math.min(avgAccuracy * 0.4, 40.0);
        readinessScore += Math.min(testCount * 2.0, 20.0);
        readinessScore += improvementTrend.equals("improving") ? 20.0 : (improvementTrend.equals("neutral") ? 10.0 : 5.0);
        readinessScore += Math.min(strengths.size() * 10.0, 20.0);

        String readinessLevel = "Low";
        if (readinessScore >= 70.0) {
            readinessLevel = "High";
        } else if (readinessScore >= 40.0) {
            readinessLevel = "Medium";
        }

        List<String> recommendations = new ArrayList<>();
        if (!weaknesses.isEmpty()) {
            recommendations.add("Focus on improving " + String.join(", ", weaknesses));
        }
        if (testCount < 5) {
            recommendations.add("Take more practice tests to improve accuracy");
        }
        if (improvementTrend.equals("declining")) {
            recommendations.add("Review your recent mistakes and practice more");
        }
        if (avgAccuracy < 60.0) {
            recommendations.add("Work on fundamentals before attempting harder questions");
        }
        if (recommendations.isEmpty()) {
            recommendations.add("Keep up the great work!");
        }

        int confidence = Math.min(testCount * 10 + 50, 95);

        return ResponseEntity.ok(AIReadinessDTO.builder()
                .readinessLevel(readinessLevel)
                .readinessScore((int) Math.round(readinessScore))
                .confidence(confidence)
                .avgScore((int) Math.round(avgScore))
                .avgAccuracy((int) Math.round(avgAccuracy))
                .testCount(testCount)
                .improvementTrend(improvementTrend)
                .strengths(strengths)
                .weaknesses(weaknesses)
                .topicPerformance(topicPerformance)
                .recommendations(recommendations)
                .build());
    }

    @GetMapping("/students-stats")
    public ResponseEntity<?> getAllStudentsStats() {
        List<User> students = userRepository.findByRole("student");
        List<Result> results = resultRepository.findAll();

        List<Map<String, Object>> statsList = students.stream().map(student -> {
            List<Result> studentResults = results.stream()
                    .filter(r -> r.getUser() != null && r.getUser().getId().equals(student.getId()))
                    .collect(Collectors.toList());
            int testCount = studentResults.size();

            Map<String, Object> stat = new HashMap<>();
            stat.put("id", student.getId());
            stat.put("_id", String.valueOf(student.getId()));
            stat.put("firstName", student.getFirstName());
            stat.put("lastName", student.getLastName());
            stat.put("email", student.getEmail());
            stat.put("role", student.getRole());
            stat.put("createdAt", student.getCreatedAt());
            stat.put("updatedAt", student.getUpdatedAt());

            if (testCount == 0) {
                stat.put("testCount", 0);
                stat.put("avgScore", 0);
                stat.put("readinessLevel", "Low");
                stat.put("status", "Active");
                return stat;
            }

            double avgAccuracy = studentResults.stream()
                    .mapToDouble(r -> r.getAccuracy() != null ? r.getAccuracy() : 0.0)
                    .average().orElse(0.0);
            int avgScore = (int) Math.round(avgAccuracy);

            double readinessScore = 0.0;
            readinessScore += Math.min(avgAccuracy * 0.4, 40);
            readinessScore += Math.min(testCount * 2, 20);

            String trend = "neutral";
            if (testCount >= 3) {
                double recent = studentResults.stream().limit(3).mapToDouble(Result::getAccuracy).average().orElse(0.0);
                List<Result> olderResults = studentResults.stream().skip(Math.max(0, testCount - 3)).collect(Collectors.toList());
                double older = olderResults.stream().mapToDouble(Result::getAccuracy).average().orElse(0.0);

                if (recent > older + 5) trend = "improving";
                else if (recent < older - 5) trend = "declining";
            }

            readinessScore += trend.equals("improving") ? 20 : (trend.equals("neutral") ? 10 : 5);

            String readinessLevel = "Low";
            if (readinessScore >= 60) readinessLevel = "High";
            else if (readinessScore >= 35) readinessLevel = "Medium";

            stat.put("testCount", testCount);
            stat.put("avgScore", avgScore);
            stat.put("readinessLevel", readinessLevel);
            stat.put("status", "Active");

            return stat;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(statsList);
    }
}
