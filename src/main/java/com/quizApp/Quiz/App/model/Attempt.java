package com.quizApp.Quiz.App.model;

import jakarta.persistence.*;

/** A question given to a player. The chosen option is null until they answer. */
@Entity
@Table(name = "attempts", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "question_id"}))
public class Attempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "question_id")
    private QuestionBank question;

    @Column(length = 1)
    private String chosen;

    protected Attempt() {
    }

    public Attempt(User user, QuestionBank question) {
        this.user = user;
        this.question = question;
    }

    public QuestionBank getQuestion() {
        return question;
    }

    public String getChosen() {
        return chosen;
    }

    public void answer(String option) {
        this.chosen = option;
    }

    public boolean isAnswered() {
        return chosen != null;
    }

    public boolean isCorrect() {
        return question.getAnswer().equals(chosen);
    }
}
