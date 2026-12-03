
package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.PracticeTopicRepo;
import com.Blogging.BloggingProject.BlogRepo.PracticeProblemRepo;
import com.Blogging.BloggingProject.model.PracticeTopic;
import com.Blogging.BloggingProject.model.PracticeProblem;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class PracticeDataInitializer implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(PracticeDataInitializer.class);

    private final PracticeTopicRepo topicRepo;
    private final PracticeProblemRepo problemRepo;

    public PracticeDataInitializer(
            PracticeTopicRepo topicRepo,
            PracticeProblemRepo problemRepo) {

        this.topicRepo = topicRepo;
        this.problemRepo = problemRepo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) throws Exception {

        ClassPathResource resource =
                new ClassPathResource("data/practice-problems.csv");

        int inserted = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        resource.getInputStream(),
                        StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.replace("\uFEFF", "").strip();

                if (line.isBlank() || line.startsWith("topicOrder;")) {
                    continue;
                }

                String[] data = line.split(";", -1);

                if (data.length != 7) {
                    throw new IllegalStateException(
                            "Invalid catalog row: " + line);
                }

                int topicOrder = Integer.parseInt(data[0]);
                String topicName = data[1];
                int problemOrder = Integer.parseInt(data[2]);
                int problemNumber = Integer.parseInt(data[3]);

                PracticeTopic topic = topicRepo
                        .findByName(topicName)
                        .orElseGet(() -> {

                            PracticeTopic newTopic = new PracticeTopic();

                            newTopic.setName(topicName);
                            newTopic.setSequenceOrder(topicOrder);

                            return topicRepo.save(newTopic);
                        });

                if (problemRepo.findByProblemNumber(
                        problemNumber).isPresent()) {
                    continue;
                }

                PracticeProblem problem = new PracticeProblem();

                problem.setProblemNumber(problemNumber);
                problem.setTitle(data[4]);
                problem.setDifficulty(
                        PracticeProblem.Difficulty.valueOf(data[5]));
                problem.setPracticeUrl(data[6]);
                problem.setSequenceOrder(problemOrder);
                problem.setTopic(topic);

                problemRepo.save(problem);

                inserted++;
            }
        }

        log.info("Practice catalog processed: {} new questions, {} total questions",
                inserted, problemRepo.count());
    }
}
