package com.quizApp.Quiz.App.repository;

import com.quizApp.Quiz.App.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByUserName(String userName);

    boolean existsById(long userId);

    User findByUserName(String userName);
}
