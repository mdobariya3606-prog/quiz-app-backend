package com.quizApp.Quiz.App.service;

import com.quizApp.Quiz.App.dto.*;
import com.quizApp.Quiz.App.model.Attempt;
import com.quizApp.Quiz.App.model.QuestionBank;
import com.quizApp.Quiz.App.model.User;
import com.quizApp.Quiz.App.repository.AttemptRepository;
import com.quizApp.Quiz.App.repository.QuestionBankRepository;
import com.quizApp.Quiz.App.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class QuizService {

    private final QuestionBankRepository questions;
    private final UserRepository users;
    private final AttemptRepository attempts;
    private final int roundLength;

    public QuizService(
            QuestionBankRepository questions, UserRepository users, AttemptRepository attempts,
            @Value("${quiz.questions-per-round}") int roundLength) {
        this.questions = questions;
        this.users = users;
        this.attempts = attempts;
        this.roundLength = roundLength;
    }

    @Transactional
    public List<QuestionBank> addQuestions(List<QuestionBank> newQuestions) {
        return questions.saveAll(newQuestions);
    }

    @Transactional
    public StartedDTO start(String userName) {
        if (questions.count() < roundLength) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Add at least " + roundLength + " questions first");
        }

        User user = users.save(new User(userName.trim()));

        return new StartedDTO(user.getUserId(), user.getUserName(), roundLength);
    }

    /** Repeats the open question until it is answered, so refreshing can't be used to skip a hard one. */
    @Transactional
    public GetQuestionDTO nextQuestion(String userId) {
        User user = lock(userId);
        List<Attempt> soFar = attempts.findByUserUserIdOrderById(userId);
        Attempt open = soFar.stream().filter(attempt -> !attempt.isAnswered()).findFirst().orElse(null);
        int number = open == null ? soFar.size() + 1 : soFar.size();

        if (open == null) {
            if (soFar.size() >= roundLength) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "This round is finished");
            }

            open = attempts.save(new Attempt(user, drawUnseen(userId)));
        }

        QuestionBank question = open.getQuestion();

        return new GetQuestionDTO(question.getQuestionId(), number, roundLength, question.getQuestion(),
                question.getA(), question.getB(), question.getC(), question.getD());
    }

    /** Counts only the first answer to a question the player was actually given. */
    @Transactional
    public AnswerResultDTO submit(SubmitAnswerDTO request) {
        lock(request.userId());

        Attempt attempt = attempts.findByUserUserIdOrderById(request.userId()).stream()
                .filter(candidate -> candidate.getQuestion().getQuestionId().equals(request.questionId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "You haven't been asked that question"));

        if (attempt.isAnswered()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You've already answered that question");
        }

        attempt.answer(request.userAnswer());

        return new AnswerResultDTO(attempt.isCorrect(), correctText(attempt));
    }

    @Transactional(readOnly = true)
    public ResultDTO result(String userId) {
        User user = users.findById(userId).orElseThrow(this::unknownPlayer);
        List<ResultDTO.Line> lines = attempts.findByUserUserIdOrderById(userId).stream()
                .filter(Attempt::isAnswered)
                .map(attempt -> new ResultDTO.Line(
                        attempt.getQuestion().getQuestion(),
                        attempt.getQuestion().textOf(attempt.getChosen()),
                        correctText(attempt),
                        attempt.isCorrect()))
                .toList();
        long score = lines.stream().filter(ResultDTO.Line::correct).count();

        return new ResultDTO(user.getUserName(), score, roundLength, lines.size() == roundLength, lines);
    }

    private QuestionBank drawUnseen(String userId) {
        List<Long> unseen = questions.findUnseenIds(userId);

        if (unseen.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "There are no more questions");
        }

        return questions.findById(unseen.get(ThreadLocalRandom.current().nextInt(unseen.size()))).orElseThrow();
    }

    private String correctText(Attempt attempt) {
        return attempt.getQuestion().textOf(attempt.getQuestion().getAnswer());
    }

    private User lock(String userId) {
        return users.findForUpdate(userId).orElseThrow(this::unknownPlayer);
    }

    private ResponseStatusException unknownPlayer() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown player. Start a round first");
    }
}
