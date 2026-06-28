package com.aptigenius.backend.config;

import com.aptigenius.backend.entities.Question;
import com.aptigenius.backend.repositories.QuestionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class StartupSeeder implements CommandLineRunner {

    private final QuestionRepository questionRepository;

    public StartupSeeder(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (questionRepository.count() == 0) {
            seedQuestions();
        }
    }

    private void seedQuestions() {
        List<Question> list = new ArrayList<>();
        Random random = new Random();

        String[] categories = {"Quantitative", "Logical", "Verbal"};
        String[] difficulties = {"Easy", "Medium", "Hard"};

        for (int i = 0; i < 200; i++) {
            String category = categories[random.nextInt(categories.length)];
            String difficulty = difficulties[random.nextInt(difficulties.length)];
            String questionText = "";
            List<String> options = new ArrayList<>();
            int correctAnswer = 0;

            if (category.equals("Quantitative")) {
                int type = random.nextInt(8);
                int n1 = random.nextInt(90) + 10;
                int n2 = random.nextInt(50) + 5;
                int n3 = random.nextInt(9) + 2;

                double answer = 0.0;
                switch (type) {
                    case 0:
                        questionText = String.format("What is %d + %d?", n1, n2);
                        answer = n1 + n2;
                        break;
                    case 1:
                        questionText = String.format("Subtract %d from %d.", n2, n1);
                        answer = n1 - n2;
                        break;
                    case 2:
                        questionText = String.format("What is %d multiplied by %d?", n1, n3);
                        answer = n1 * n3;
                        break;
                    case 3:
                        questionText = String.format("What is %d%% of %d?", n3 * 10, n2 * 10);
                        answer = (double) (n3 * 10) / 100.0 * (n2 * 10);
                        break;
                    case 4:
                        questionText = String.format("A person travels at %d km/h for %d hours. What is the distance covered?", n1, n3);
                        answer = n1 * n3;
                        break;
                    case 5:
                        questionText = String.format("If the cost price of an item is %d and it is sold for %d, what is the profit?", n2 * 10, n1 * 10);
                        answer = (n1 * 10) - (n2 * 10);
                        break;
                    case 6:
                        questionText = String.format("Find the average of %d, %d, and %d.", n1, n2, n3 * 10);
                        answer = (n1 + n2 + n3 * 10) / 3.0;
                        break;
                    default:
                        questionText = String.format("What is the square of %d?", n1);
                        answer = n1 * n1;
                        break;
                }

                long roundedAnswer = Math.round(answer);
                String correctStr = String.valueOf(roundedAnswer);
                options.add(correctStr);
                options.add(String.valueOf(roundedAnswer + 5));
                options.add(String.valueOf(roundedAnswer - 3));
                options.add(String.valueOf(Math.round(roundedAnswer * 1.5)));

                Collections.shuffle(options);
                correctAnswer = options.indexOf(correctStr);

            } else if (category.equals("Logical")) {
                int type = random.nextInt(3);
                String[] words = {"ACE", "BAD", "CAT", "DOG", "EGG", "FAN"};
                String word = words[random.nextInt(words.length)];

                if (type == 0) {
                    questionText = String.format("If A = 1, B = 2, C = 3, what is %s in numeric code?", word);
                    StringBuilder code = new StringBuilder();
                    for (char c : word.toCharArray()) {
                        code.append(c - 'A' + 1);
                    }
                    String correctStr = code.toString();
                    options.add(correctStr);
                    options.add(correctStr + "9");
                    options.add("unknown");
                    options.add("none");
                    Collections.shuffle(options);
                    correctAnswer = options.indexOf(correctStr);
                } else if (type == 1) {
                    questionText = String.format("If 'BLUE' is coded as 'CMVF', how is '%s' coded?", word);
                    StringBuilder code = new StringBuilder();
                    for (char c : word.toCharArray()) {
                        code.append((char) (c + 1));
                    }
                    String correctStr = code.toString();
                    options.add(correctStr);
                    options.add(word + "X");
                    options.add("CMVF");
                    options.add("None of the above");
                    Collections.shuffle(options);
                    correctAnswer = options.indexOf(correctStr);
                } else {
                    int multiplier = random.nextInt(5) + 2;
                    int start = random.nextInt(10) + 1;
                    questionText = String.format("Find the missing number in the sequence: %d, %d, %d, %d, ?", 
                            start, start * multiplier, start * multiplier * multiplier, start * multiplier * multiplier * multiplier);
                    String correctStr = String.valueOf(start * multiplier * multiplier * multiplier * multiplier);
                    options.add(correctStr);
                    options.add(String.valueOf(start * multiplier * multiplier * multiplier * multiplier + multiplier));
                    options.add(String.valueOf(start * multiplier * multiplier * multiplier));
                    options.add("100");
                    Collections.shuffle(options);
                    correctAnswer = options.indexOf(correctStr);
                }

            } else {
                int type = random.nextInt(3);
                String[][] pairs = {
                        {"Abundant", "Plentiful", "Scarce"},
                        {"Benevolent", "Kind", "Malicious"},
                        {"Candid", "Frank", "Deceptive"},
                        {"Diligent", "Hardworking", "Lazy"},
                        {"Genuine", "Authentic", "Fake"}
                };
                int idx = random.nextInt(pairs.length);
                String word = pairs[idx][0];
                String syn = pairs[idx][1];
                String ant = pairs[idx][2];

                if (type == 0) {
                    questionText = String.format("What is the synonym of '%s'?", word);
                    options.add(syn);
                    options.add("Dull");
                    options.add("Fast");
                    options.add("Quiet");
                    Collections.shuffle(options);
                    correctAnswer = options.indexOf(syn);
                } else if (type == 1) {
                    questionText = String.format("What is the antonym of '%s'?", word);
                    options.add(ant);
                    options.add("Happy");
                    options.add("Loud");
                    options.add("Brave");
                    Collections.shuffle(options);
                    correctAnswer = options.indexOf(ant);
                } else {
                    questionText = "Complete the sentence: 'The cat jumped ___ the wall.'";
                    options.add("over");
                    options.add("under");
                    options.add("through");
                    options.add("in");
                    Collections.shuffle(options);
                    correctAnswer = options.indexOf("over");
                }
            }

            while (options.size() < 4) {
                options.add("Option " + (options.size() + 1));
            }
            if (options.size() > 4) {
                options = options.subList(0, 4);
            }

            Question q = Question.builder()
                    .questionText(questionText)
                    .options(options)
                    .correctAnswer(correctAnswer)
                    .category(category)
                    .difficulty(difficulty)
                    .build();
            list.add(q);
        }

        questionRepository.saveAll(list);
        System.out.println("Successfully seeded 200 questions into PostgreSQL!");
    }
}
