package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.LearningMistakeRepo;
import com.Blogging.BloggingProject.dto.LearningMistakeRequest;
import com.Blogging.BloggingProject.model.Goal;
import com.Blogging.BloggingProject.model.LearningMistake;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class LearningMistakeService {

    private final LearningMistakeRepo mistakeRepo;
    private final GoalService goalService;

    private static final int[] REVISION_INTERVALS = {1, 3, 7, 14};

    public LearningMistakeService(
            LearningMistakeRepo mistakeRepo,
            GoalService goalService) {

        this.mistakeRepo = mistakeRepo;
        this.goalService = goalService;
    }

    @Transactional
    public void createMistake(
            int goalId,
            LearningMistakeRequest request,
            String username) {

        Goal goal = goalService.getOwnedGoal(goalId, username);

        LearningMistake mistake = new LearningMistake();

        mistake.setConcept(request.getConcept().trim());
        mistake.setMistake(request.getMistake().trim());
        mistake.setCorrection(request.getCorrection().trim());
        mistake.setGoal(goal);

        mistake.setNextRevisionDate(
                LocalDate.now().plusDays(REVISION_INTERVALS[0]));

        mistakeRepo.save(mistake);
    }

    @Transactional(readOnly = true)
    public List<LearningMistake> getGoalMistakes(
            int goalId, String username) {

        goalService.getOwnedGoal(goalId, username);

        return mistakeRepo
                .findByGoal_IdAndGoal_User_UsernameOrderByCreatedAtDesc(
                        goalId, username);
    }

    @Transactional(readOnly = true)
    public LearningMistake getOwnedMistake(
            int id, String username) {

        return mistakeRepo
                .findByIdAndGoal_User_Username(id, username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Mistake not found"));
    }

    @Transactional(readOnly = true)
    public List<LearningMistake> getDueRevisions(
            String username) {

        return mistakeRepo
                .findByGoal_User_UsernameAndMasteredFalseAndNextRevisionDateLessThanEqualOrderByNextRevisionDateAsc(
                        username, LocalDate.now());
    }

    @Transactional
    public int reviewMistake(
            int id, boolean understood, String username) {

        LearningMistake mistake = getOwnedMistake(id, username);

        LocalDate today = LocalDate.now();

        int goalId = mistake.getGoal().getId();

        if (mistake.isMastered()
                || mistake.getNextRevisionDate() == null
                || mistake.getNextRevisionDate().isAfter(today)
                || today.equals(mistake.getLastReviewedDate())) {

            return goalId;
        }

        mistake.setLastReviewedDate(today);

        if (!understood) {

            mistake.setRevisionCount(0);
            mistake.setMastered(false);
            mistake.setNextRevisionDate(today.plusDays(1));

            return goalId;
        }

        int count = mistake.getRevisionCount() + 1;

        mistake.setRevisionCount(count);

        if (count >= REVISION_INTERVALS.length) {

            mistake.setMastered(true);
            mistake.setNextRevisionDate(null);

        } else {

            mistake.setNextRevisionDate(
                    today.plusDays(REVISION_INTERVALS[count]));
        }

        return goalId;
    }

    @Transactional
    public int updateMistake(
            int id,
            LearningMistakeRequest request,
            String username) {

        LearningMistake mistake = getOwnedMistake(id, username);

        mistake.setConcept(request.getConcept().trim());
        mistake.setMistake(request.getMistake().trim());
        mistake.setCorrection(request.getCorrection().trim());

        mistake.setMastered(false);
        mistake.setRevisionCount(0);
        mistake.setLastReviewedDate(null);
        mistake.setNextRevisionDate(LocalDate.now().plusDays(1));

        return mistake.getGoal().getId();
    }

    @Transactional
    public int deleteMistake(int id, String username) {

        LearningMistake mistake = getOwnedMistake(id, username);

        int goalId = mistake.getGoal().getId();

        mistakeRepo.delete(mistake);

        return goalId;
    }
}