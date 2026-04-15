package com.quizApp.Quiz.App.model;

import jakarta.persistence.*;

@Entity
@Table(name = "question_bank")
public class QuestionBank {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long questionId;

    private String question;
    private String a;
    private String b;
    private String c;
    private String d;
    private String answer;

    public String getFullAnswer(String answer) {
        switch (answer) {
            case "a" -> {
                return getA();
            }
            case "b" -> {
                return getB();
            }
            case "c" -> {
                return getC();
            }
            case "d" -> {
                return getD();
            }
        }
        return null;
    }

    public QuestionBank() {
    }

    public long getQuestionId() {
        return questionId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getA() {
        return a;
    }

    public void setA(String a) {
        this.a = a;
    }

    public String getB() {
        return b;
    }

    public void setB(String b) {
        this.b = b;
    }

    public String getC() {
        return c;
    }

    public void setC(String c) {
        this.c = c;
    }

    public String getD() {
        return d;
    }

    public void setD(String d) {
        this.d = d;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }
}
