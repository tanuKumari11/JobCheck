# JobCheck

Paste a job message or upload an offer letter. JobCheck finds the warning signs of a fake job, marks the words, and explains each one in English or Hindi.

**Live demo:** https://jobcheck-tanu.onrender.com · **API docs:** https://jobcheck-api-8ci2.onrender.com/swagger-ui.html

The demo runs on a free server that sleeps when nobody uses it. The website opens at once; checking your own message may take about a minute the first time.

## What it does

- **Checks messages** in English and Hinglish: asking for money or an OTP, no interview, fake company emails, hidden links, unreal salaries and more
- **Reads PDF** offer letters, and **screenshots**. Pictures are read on the visitor's own device and are never uploaded
- **Checks an email or website**: is `careers@lnfosys.com` really Infosys?
- **Marks the exact words** and turns a traffic signal red, yellow or green
- **Finds copies**: tells you when a message is almost the same as one already reported
- **Community reports**, public only after a moderator approves them. Phone numbers, email names and IDs are hidden before saving
- **Search** reports by words or trick, and "I got this too" votes, one per person
- **Listen** to the result, or warn a friend on WhatsApp
- **Accounts** to save checks, and a demo moderator login for visitors
- **Quiz**: can you spot the fake?

## Built with

Java 21, Spring Boot 3, Spring Security with JWT, Spring Data JPA and Hibernate, MySQL, Redis, Apache Kafka, Spring Events, Actuator, Apache PDFBox, JUnit 5, Mockito, Testcontainers, Swagger, Docker, GitHub Actions, React, Vite and Tesseract.js.

## Why it is built this way

- **One rule per sign** (Strategy pattern). A new rule does not change the others.
- **It understands "no".** "We never ask for a registration fee" is not a warning. "No joining fee, but a refundable deposit" is.
- **It compares names with domains.** `tcs.hr@gmail.com` and `tcs.com.apply-now.xyz` are not TCS; `nextstep.tcs.com` is.
- **Scores add up without passing 100.** Each sign closes part of the distance that is left: `1 - (1 - 0.75) x (1 - 0.45)`.
- **Similar, not equal.** Scammers change the name and number, so messages are compared by groups of three words (Jaccard similarity).
- **Rules, not an AI model.** Every answer can be explained, it costs nothing to run, and there was no labelled data to train on.
- **Demo moderators cannot publish** anything a real person sent. The check is on the server, not only in the website.

- **Events after commit.** When a moderator decides, an event clears the cached statistics and writes the audit log on another thread, but only after the decision is saved.
- **Cached statistics.** Every visitor sees them, but they change only when a moderator decides.
- **A scheduled job** deletes reports that were not approved within 30 days.

- **Redis and Kafka are optional.** The live demo uses Redis, and a background thread in place of Kafka. If Redis is down, the app asks the database instead. `CACHE_TYPE=redis` and `KAFKA_ENABLED=true` switch them on. The Kafka consumer can receive a message twice without writing it twice.

## How it is tested

`RealServicesTest` starts MySQL, Redis and Kafka in Docker and sends a decision through all three.

Unit tests cover the rules, the hiding of personal details, similarity, rate limiting and moderation. One test runs 40 messages that were written by hand for this project: 22 scams and 18 normal ones. It catches all 22, with 1 false alarm. These are not real messages, so this is not an accuracy figure for real life.

```
cd backend && mvn test
```

## Run it

You need Java 21, Maven and Node 22. No database setup is needed; it uses in-memory H2 until `DB_URL` is set.

```
cd backend && mvn spring-boot:run        # http://localhost:8080/swagger-ui.html
```
```
cd frontend
cp .env.example .env
npm install && npm run dev               # http://localhost:5173
```

With real MySQL, Redis and Kafka: `docker compose up --build`

## Limits

- New tricks that no rule knows are missed. A green light is not proof that a job is real.
- Weights are a judgement, not learned from data.
- It knows the domains of 12 companies. Scanned PDFs cannot be read. Screenshots are read in English only.
- Names of people inside a message are not hidden automatically, which is one reason a moderator reads every report.
