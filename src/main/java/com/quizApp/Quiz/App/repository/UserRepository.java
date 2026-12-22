package com.quizApp.Quiz.App.repository;

import com.quizApp.Quiz.App.model.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {

    /** One request at a time per player, so double clicks can't draw two questions. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.userId = ?1")
    Optional<User> findForUpdate(String userId);
}
