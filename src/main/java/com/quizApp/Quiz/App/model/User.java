package com.quizApp.Quiz.App.model;

import jakarta.persistence.*;

/** One player taking one round. The random ID is what lets them, and nobody else, continue it. */
@Entity
@Table(name = "user_info")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    private String userId;

    @Column(nullable = false, length = 50)
    private String userName;

    protected User() {
    }

    public User(String userName) {
        this.userName = userName;
    }

    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }
}
