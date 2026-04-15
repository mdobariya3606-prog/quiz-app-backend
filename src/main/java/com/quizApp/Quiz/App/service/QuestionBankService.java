package com.quizApp.Quiz.App.service;

import com.quizApp.Quiz.App.dto.GetQuestionDTO;
import com.quizApp.Quiz.App.dto.SubmitAnswerDTO;
import com.quizApp.Quiz.App.model.QuestionBank;
import com.quizApp.Quiz.App.model.QuestionInfo;
import com.quizApp.Quiz.App.model.User;
import com.quizApp.Quiz.App.repository.QuestionBankRepository;
import com.quizApp.Quiz.App.repository.QuestionInfoRepository;
import com.quizApp.Quiz.App.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class QuestionBankService {
    @Autowired
    private QuestionBankRepository repository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private QuestionInfoRepository questionInfoRepository;

    private Boolean Boolean;

    public List<QuestionBank> saveAll(List<QuestionBank> questions) {
        return repository.saveAll(questions);
    }

    public Object getQuestion(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (user.getTotal() == 5) {
            return userRepository.findById(userId);
        }

        Long questionId;
        do {
            questionId = ThreadLocalRandom.current().nextLong(1, 81);
        } while (user.QuestionIdSet().contains(questionId));

        QuestionBank questionBank = repository.findById(questionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        GetQuestionDTO questionDTO = new GetQuestionDTO();

        questionDTO.setUserId(userId);
        questionDTO.setQuestionId(questionId);
        questionDTO.setQuestion(questionBank.getQuestion());
        questionDTO.setA(questionBank.getA());
        questionDTO.setB(questionBank.getB());
        questionDTO.setC(questionBank.getC());
        questionDTO.setD(questionBank.getD());

        user.increaseTotal();
        user.addQuestionId(questionId);

        userRepository.save(user);

        return questionDTO;
    }

    public List<QuestionBank> findAll() {
        return repository.findAll();
    }

    public boolean checkAns(SubmitAnswerDTO dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow();

        QuestionBank q = repository.findById(dto.getQuestionId())
                .orElseThrow();

        String question = q.getQuestion();
        String answer = q.getFullAnswer(q.getAnswer());
        String userAnswer = q.getFullAnswer(dto.getUserAnswer());

        QuestionInfo questionInfo = new QuestionInfo();
        questionInfo.setQuestionId(dto.getQuestionId());
        questionInfo.setQuestion(question);
        questionInfo.setUserAnswer(userAnswer);
        questionInfo.setTrueAnswer((answer.equals(userAnswer) ? "-" : answer));
        questionInfo.setStatus(answer.equals(userAnswer));

        user.addQuestion(questionInfo);
        if (answer.equals(userAnswer)) user.increaseScore();

        questionInfoRepository.save(questionInfo);
        userRepository.save(user);

        return answer.equals(userAnswer);
    }
}