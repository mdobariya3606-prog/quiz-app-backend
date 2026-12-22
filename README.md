# Quiz App Backend

A Spring Boot API for running quizzes. Each player gets a round of random questions with no repeats, instant feedback, and a scored summary at the end.

## Fair play

- Correct answers are never included in a question or a listing.
- Only the first answer counts, and only for a question the player was actually given.
- Asking for the next question before answering returns the same one, so refreshing can't skip a hard question.
- Players are identified by a random ID that only they receive.

## Run it

Needs Java 17+ and MySQL 8.

```bash
export DB_USERNAME=root DB_PASSWORD=your-password
export QUIZ_ADMIN_KEY=choose-one
./mvnw spring-boot:run
```

A round has 5 questions; change that with `QUIZ_QUESTIONS_PER_ROUND`. Coming from an earlier version? Start with an empty database, because the tables have changed. Tests use an in-memory database: `./mvnw test`

## API

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/questions` | Add questions (needs the `X-Admin-Key` header) |
| `POST` | `/quiz/start` | Begin a round: `{"userName": "Asha"}`. Returns your `userId` |
| `POST` | `/quiz/{userId}/next` | Get the next question |
| `POST` | `/quiz/answer` | Answer: `{"userId": "...", "questionId": 1, "userAnswer": "b"}` |
| `GET` | `/quiz/{userId}/result` | Score and answers so far |

```bash
curl -X POST localhost:8080/questions -H 'Content-Type: application/json' -H 'X-Admin-Key: choose-one' \
     -d '[{"question":"What is 2 + 2?","a":"3","b":"4","c":"5","d":"6","answer":"b"}]'
```
