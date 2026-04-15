# Quiz Application API

Backend REST API for conducting quizzes with random question generation, answer validation, and score tracking.

The system ensures each user receives unique questions and maintains quiz history for performance evaluation.

---

## Features

- User registration with unique ID generation
- Random question selection
- Prevent repeated questions for same user
- Submit answers and calculate score
- Store question attempt history
- Track correct and incorrect answers
- REST API architecture

---

## Tech Stack

Java  
Spring Boot  
Spring Data JPA  
Hibernate  
MySQL  
Maven  

---

## Architecture

Controller → Service → Repository → Database

Controller
Handles API requests

Service
Contains quiz logic and scoring rules

Repository
Handles database operations

Entity
Represents database tables

DTO
Controls request and response structure

---

## Entities

User
Stores user details and score

QuestionBank
Stores quiz questions and options

QuestionInfo
Stores user's attempted questions and results

---

## API Endpoints

### User

POST /user/start
Register user and start quiz

GET /user
Get all users

---

### Questions

POST /questionBank
Add questions to database

GET /questionBank
Get all questions

GET /questionBank/{userId}
Get random question for user

PUT /questionBank/submit
Submit answer and check correctness

---

## Quiz Flow

1. User registers
2. System generates unique user ID
3. User receives random question
4. System prevents duplicate questions
5. User submits answer
6. Score updates automatically
7. Quiz history stored in database

---

## Example JSON

### Register user

POST /user/start

{
"userName": "Meet"
}

---

### Submit answer

PUT /questionBank/submit

{
"userId": 101,
"questionId": 5,
"userAnswer": "a"
}

---

## Learning Outcomes

DTO usage
Entity relationships
Random question generation logic
Score tracking logic
REST API design
Database mapping
Service layer architecture

---

## Difficulty Level

Medium

Covers business logic beyond CRUD by implementing quiz flow, scoring, and user-specific question tracking.

---

## Future Improvements

Timer based quiz
Leaderboard
JWT authentication
Pagination for questions
Category based quizzes
Difficulty levels
