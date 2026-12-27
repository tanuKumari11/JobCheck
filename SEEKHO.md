# Code samjho, phir interview do

Is project ko resume mein daalne se pehle har file samajhna zaroori hai. Interviewer code kholkar poochega.

Koi seedha pooche ki AI use kiya ya nahi, toh sach bolo: "AI se starter code liya, phir samjha, test kiya aur yeh badlaav maine kiye." Isliye neeche ke badlaav khud karna.

## "Yeh project kyun banaya?"

Apni asli kahani batao: naukri dhoondhte waqt kaise messages aate hain, aur freshers kaise fas jaate hain. Jo tumhare saath nahi hua, woh mat bolna.

## Kis order mein padhna hai

**Din 1: engine** (`backend/.../engine`)
`SignalType` → `PatternRule` → `ContactRules` → `RiskEngine` → `RiskEngineTest`

**Din 2: API** (`backend/.../check` aur `report`)
`CheckController` → `PdfText` → `ReportService` → `ReportServiceTest`

**Din 3: database aur login**
`ScamReport` → `ReportRepository` → `SecurityConfig` → `AuthController`

**Din 4: frontend**
`App.jsx` → `Checker.jsx` → `MarkedText.jsx` → `Wall.jsx`

**Din 5: Spring ki advanced cheezein**
`StatsService` → `ReportDecided` → `DecisionListener` → `ReportCleanup`

**Din 6: Redis aur Kafka**
`AsyncAudit` → `KafkaAudit` → `AuditWriter` → `RealServicesTest`, phir `docker compose up --build` chalakar dekho

## Java ki kaunsi cheez kahan hai

Resume mein sirf woh likhna jo tum bina dekhe samjha sako.

| Cheez | Kahan | Kyun |
|---|---|---|
| OOP, interface, Strategy pattern | `Rule`, `PatternRule` | Naya rule jodne par purana code nahi badalta |
| Java 21: records, switch, text | `Signal`, `CheckResult` | Kam code, data badal nahi sakta |
| Collections, Streams, Optional | `RiskEngine`, `ReportService` | List filter, sort aur group karna |
| Regular expressions | `RiskEngine` | Message mein signs dhoondhna |
| Exception handling | `ApiExceptionHandler` | Har error ek jaise JSON mein |
| Multithreading | `RateLimiter`, `DecisionListener` | `ConcurrentHashMap` aur `@Async` |
| Spring Boot REST API | `CheckController`, `ReportController` | Website se baat karna |
| Spring Security, JWT, BCrypt | `SecurityConfig`, `TokenService` | Login aur roles |
| Spring Data JPA, Hibernate, JPQL | `ReportRepository` | Search, count, pagination |
| Transactions, optimistic locking | `ReportService`, `ScamReport` | Aadha data save na ho |
| Caching | `StatsService` | Database par kam load |
| Redis | `StatsService`, `application.properties` | Kai servers ek hi cache share karein |
| Kafka | `KafkaAudit` | Producer aur consumer, message na khoye |
| Testcontainers | `RealServicesTest` | Asli MySQL, Redis, Kafka par test |
| Events | `ReportDecided`, `DecisionListener` | Classes ek doosre par depend na karein |
| Scheduling | `ReportCleanup` | Purani reports apne aap delete |
| Actuator | `/actuator/health` | App aur database chal rahe hain ya nahi |
| JUnit 5, Mockito, MockMvc | `src/test` | Code par bharosa |
| Maven, Docker, GitHub Actions | `pom.xml`, `Dockerfile`, `ci.yml` | Build aur deploy |

**Isme nahi hai:** Microservices, Kubernetes, AWS. Inhe is project ke naam par resume mein mat likhna.

**Redis aur Kafka ke baare mein sach:** Redis live demo mein chalta hai. Kafka live demo mein band hai. Bolo: "Kafka ka producer aur consumer bana hai aur GitHub Actions mein asli Kafka par test hota hai. Live demo free server par hai, isliye wahan Kafka ki jagah background thread chalta hai. Ek environment variable se Kafka on hota hai."

## Khud karne wale badlaav

1. **Aasan:** `Domains.BRANDS` mein 3 nayi companies jodo. Unka asli domain company ki site par dekhna.
2. **Aasan:** apne ya doston ko aaye asli messages (naam aur number hatakar) `messages.tsv` mein jodo aur test chalao. Kuch galat nikle toh rule sudharo.
3. **Medium:** naya sign jodo, jaise "Do not tell anyone". `SignalType`, `RiskEngine`, ek test, aur frontend ke `text.js` mein Hindi.
4. **Mushkil:** report reject karte waqt moderator se reason lo aur database mein save karo.

Har badlaav alag commit mein karo.

## Interview ke sawaal

**AI ya machine learning kyun nahi use kiya?**
Mere paas labelled data nahi tha, aur user ko reason batana zaroori tha. Rules har result samjha sakte hain. Zyada reports aane par unse model train karke rules se compare kiya ja sakta hai.

**Accuracy kitni hai?**
Sach bolo: "40 example messages maine project ke liye likhe the, unmein 22 mein se 22 scam pakde aur 18 mein 1 galat alarm aaya. Yeh real-life accuracy nahi hai." Yeh jawab "99% accurate" se kahin behtar hai.

**"We never charge a fee" ko scam kyun nahi bolta?**
`PatternRule.isNegated` usi hisse mein "no", "never", "nahi" dhoondhta hai. Sentence "but", "," ya "and" par toot jaata hai, isliye "no fee but deposit" pakda jaata hai.

**Score kaise banta hai?**
Har sign bachi hui doori ka ek hissa kam karta hai. 0.75 aur 0.45 se `1 - 0.25 x 0.55 = 0.86`, yaani 86. Seedha jodte toh 120 ho jaata.

**Same message naye number ke saath aaya toh?**
Teen-teen words ke group banakar Jaccard similarity nikalta hoon: common groups / total groups. 40% se upar ho toh user ko batata hai.

**1 lakh reports ho gayin toh?**
Abhi sirf nayi 300 reports se compare hota hai. Zyada ke liye MinHash ya search engine jaisa kuch chahiye hoga.

**Ek user doosre ka saved check delete kar sakta hai?**
Nahi. Delete query mein id ke saath username bhi hai. Test: `usersSeeAndDeleteOnlyTheirOwnChecks`.

**Do moderator ek saath approve karein toh?**
`@Version` se optimistic locking hai. Doosre ko 409 milta hai.

**N+1 query problem?**
Har report ke signals alag table mein hain. `@BatchSize(50)` se ek hi query mein 50 reports ke signals aa jaate hain.

**Cache kab clear hota hai?**
Moderator decide karta hai, transaction commit hota hai, tab `DecisionListener.clearStats` cache khali karta hai. Commit se pehle karte toh koi purana number dobara cache kar sakta tha.

**Event kyun, seedha method call kyun nahi?**
`ReportService` ko pata hi nahi ki uske baad kya-kya hota hai. Kal email bhejna ho toh bas ek naya listener banega.

**`@Async` mein error aaye toh?**
Moderator ka decision save rehta hai, error log mein jaata hai, par audit log ki woh row chhoot sakti hai. Log bilkul zaroori ho toh use usi transaction mein save karna chahiye.

**Do servers hon toh kya tootega?**
Cache aur `RateLimiter` har server ki apni memory mein hain, toh numbers alag ho sakte hain. Cache ke liye `CACHE_TYPE=redis` kar dungi. `RateLimiter` ko bhi Redis mein le jaana padega, woh abhi nahi kiya hai.

**Redis band ho jaye toh?**
App chalta rehta hai. `AppConfig` mein `LoggingCacheErrorHandler` error ko log karta hai aur data database se aata hai. Test: `RedisDownTest`.

**Kafka same message do baar de toh?**
`AuditLog.reportId` unique hai. Doosri baar save hota hi nahi, aur `AuditWriter` error ko chup-chaap chhod deta hai. Ise idempotent consumer kehte hain.

**Kafka mein key kyun di?**
Same key wale messages same partition mein jaate hain, isliye unka order nahi bigadta.

**Database save ho gaya par Kafka band tha toh?**
Message kho sakta hai. Iska pakka ilaaj Transactional Outbox pattern hai: message ko pehle usi transaction mein database mein likho, phir Kafka ko bhejo. Yeh abhi nahi banaya hai.

**Password kaise save hota hai?**
BCrypt hash. Asli password kahin save nahi hota.

## Resume mein (deploy hone ke BAAD)

> **JobCheck: Fake Job Offer Detector** | Live Demo | GitHub
> - Built a full-stack app with Java, Spring Boot, MySQL and React that finds 12 warning signs in job messages, screenshots and PDF offer letters, and explains each one.
> - Designed a rule engine that handles English and Hinglish, negation, and look-alike company domains, covered by JUnit and Mockito tests.
> - Added Redis caching and Kafka messaging with an idempotent consumer, tested with Testcontainers; used transactional events and scheduled jobs, with optimistic locking for concurrent moderation.
> - Secured REST APIs with Spring Security, JWT and three roles, and built a moderated reporting system that hides personal data before saving.
