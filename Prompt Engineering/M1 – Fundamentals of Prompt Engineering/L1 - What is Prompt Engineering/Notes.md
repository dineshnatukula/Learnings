===============================================================================================
Module 1 – Fundamentals of Prompt Engineering
===============================================================================================
Lesson 1: What is Prompt Engineering?

1.1 What is a prompt?
A prompt is an instruction or input that you provide to an AI model to get a desired response.

For example:
Prompt 1 – Basic
Explain Kubernetes.
===============================================================================================
Prompt 2 – Better
Explain Kubernetes architecture.
Cover the following:
1. Control Plane
2. Worker Nodes
3. API Server
4. Scheduler
5. Controller Manager

Explain each component with practical examples.
Assume I am a beginner.
===============================================================================================
Prompt 3 – Expert-level
Act as a senior Kubernetes architect and technical mentor.

Objective:
Teach me Kubernetes architecture in depth.

My background:
- Java Spring Boot developer
- Experience with Kafka and PostgreSQL
- Beginner in Kubernetes

Requirements:
1. Explain the architecture from first principles.
2. Describe the responsibilities of each component.
3. Explain how components communicate.
4. Show the internal execution flow when a Deployment is created.
5. Include practical kubectl commands.
6. Explain common production failures.
7. Include an architecture diagram.
8. Finish with five assessment questions.

Constraints:
- Do not skip intermediate steps.
- Explain technical terminology.
- Use production-oriented examples.
===============================================================================================
Notice the difference?

All three prompts ask about Kubernetes, but the third prompt provides much more information about the expected response.

This is the foundation of prompt engineering: controlling the quality, relevance, structure and usefulness of AI output through well-designed instructions and context.
===============================================================================================
1.2 How does an LLM understand your prompt?
Before becoming an expert prompt engineer, you need to understand how an LLM works conceptually.

LLM stands for Large Language Model.

Examples:
- GPT
- Claude
- Gemini
- Llama
An LLM does not understand instructions exactly like a human does. It processes tokens and calculates probabilities to generate subsequent tokens.

Let's understand this.

![alt text](how-llm-works.png)

Consider this prompt:
Java is a programming

The model predicts possible next tokens based on its learned patterns and the context.

For example:
Possible next token	    Illustrative probability
language	            70%
paradigm	            12%
framework	            8%
tool	                5%
Other	                5%

These numbers are illustrative, not actual GPT probabilities.

The model selects a next token based on its decoding strategy and continues generating until it finishes.

This process is called autoregressive text generation.
Simplified processing pipeline

1
Your prompt
You provide instructions and context.

2
Tokenization
Text is converted into tokens.

3
Embeddings
Tokens are represented as numerical vectors.

4
Transformer processing
Attention and neural network layers process the context.

5
Next-token prediction
The model computes a distribution over possible next tokens.

6
Output generation
Tokens are generated iteratively to form a response.

An important point: Modern LLMs use transformer architectures, which use attention mechanisms to process relationships between tokens. They do not simply read your prompt word by word like a traditional program.

1.3 What is a token?
A token is a basic unit of text processed by an LLM.

A token can represent:
- A complete word.
- Part of a word.
- A punctuation mark.
- A number or other text fragment.
For example:
Prompt Engineering is interesting.

A tokenizer might split this into something resembling:
["Prompt", " Engineering", " is", " interesting", "."]

This is only illustrative. Actual tokenization depends on the model's tokenizer.

Why should you care about tokens?
Because tokens influence:
1. API cost.
2. Context window consumption.
3. Maximum input size.
4. Maximum output size.
5. Processing latency.

Example
Suppose you are building an AI application that processes customer support tickets.
If you send 100 pages of unnecessary documentation with every request, you consume more tokens and potentially increase latency and cost.
An expert prompt engineer knows how to provide relevant context without overwhelming the model.
===============================================================================================
1.4 What is a context window?
The context window is the amount of tokenized information a model can process within a particular interaction.

It can include:
- System instructions.
- Developer instructions.
- User prompts.
- Previous conversation messages.
- Tool results.
- Other supplied context.

Example:
Suppose a hypothetical model supports a context window of 100,000 tokens.

You consume:
Content	Tokens
System instructions	5,000
Conversation history	15,000
User input	5,000
Retrieved documents	30,000
Total input context	55,000

The remaining capacity is not necessarily all available for output; the model and product may reserve space for generation and other overhead.

Expert insight: More context does not automatically mean better answers. Relevant context is generally more useful than simply providing more context.
===============================================================================================
2. Anatomy of an expert prompt
Now let's learn the most important practical concept in this lesson.

An effective prompt usually contains several building blocks.
The 7 building blocks of a prompt

01
Role
Who should the AI act as?
Example: Act as a senior Java architect.

02
Objective
What should the AI accomplish?
Example: Design a scalable payment service.

03
Context
What background information does the AI need?
Example: The system uses Spring Boot, Kafka and PostgreSQL.

04
Instructions
What steps should the AI follow?
Example: Explain the architecture and component interactions.

05
Constraints
What limitations must it respect?
Example: Use Java 17 and application.properties, not YAML.

06
Output format
How should the answer be presented?
Example: Provide diagrams, tables and code examples.

07
Examples
What does a good expected result look like?
Example: Include an example API request and response.

Let's combine all seven elements into one practical prompt.
Real-world example: Design a fraud detection system

Act as a Senior AI Architect specializing in fraud detection systems.

Objective:
Design a real-time fraud detection platform.

Expert prompt
Context:
- Backend: Java Spring Boot
- Messaging: Kafka
- Database: PostgreSQL
- ML: XGBoost
- Deployment: AWS EKS

Instructions:
1. Explain the overall architecture.
2. Explain event ingestion and processing.
3. Explain rule engine and ML engine interactions.
4. Describe feature engineering.
5. Explain model inference and decision making.
6. Include failure scenarios and recovery mechanisms.

Constraints:
- Use Java 17.
- Consider high throughput and low latency.
- Include security and observability.

Output:
- Architecture diagram
- Component responsibilities
- Event flow
- Example code
- Production considerations

Provide a detailed technical explanation suitable for an experienced backend developer learning AI engineering.

This is the kind of prompt structure you should become comfortable designing.
===============================================================================================
3. Poor prompting vs expert prompting
Let's look at five common situations.
Scenario    	Weak prompt					Better prompt
Learning		Explain Kafka				Teach Kafka internals with examples and diagrams
Coding	    	Write Java code				Write Java 17 code using Spring Boot with exception handling and unit tests
Debugging		Fix this error				Analyze the stack trace, identify the root cause, explain evidence and suggest a fix
Architecture	Design an API				Design a REST API with scalability, security and failure handling
Data analysis	Analyze this data			Identify trends, anomalies, correlations and provide evidence-based conclusions

The difference is not necessarily the length of the prompt. It is the clarity and completeness of the requirements.
===============================================================================================
4. Your first practical assignment
Let's test whether you can apply what we have learned.

Scenario:

You are developing a Contact Management System using:
- Java 17
- Spring Boot
- React
- PostgreSQL
- Docker
- Kubernetes
You want AI to design the complete system architecture.

Your task is to write a prompt containing:
1. Role
2. Objective
3. Context
4. Instructions
5. Constraints
6. Output format
===============================================================================================
Assignment 1 – Design an expert prompt
Write your own prompt below. Don't worry about making it perfect.

1. Act as Senior software architect
2. Objective is to design and develop a contact management system that should be able to handle all the CRUD operations of contacts.
3. Context: Should be able to handle P95 (can take more than 1 sec) and P99 (1% of requests can take more than 500ms)
4. Instructions
5. Constraints
6. Output format

6.5/10
Your prompt engineering score

Good foundation, but needs more precision and engineering detail.

65%


First, you have done a good job identifying the six important building blocks of a prompt.

You also included something that many beginners miss: non-functional requirements, particularly API performance and security.

However, there are some technical ambiguities that we need to correct.

Let's evaluate each section.
1. Detailed evaluation
Prompt component	Score	Evaluation
Role	8/10	Good, but could specify seniority and expertise
Objective	8/10	CRUD is clear, but business scope is incomplete
Context	5/10	Performance requirements need correction
Instructions	7/10	Technology selection is good; HMAC needs detail
Constraints	4/10	Incomplete instruction
Output format	7/10	ZIP is reasonable, but deliverables need definition


2. Important technical corrections
A. Your P95 and P99 definitions need correction
You wrote:
- P95: Can take more than 1 second.
- P99: 1% of requests can take more than 500 milliseconds.
This is not the correct way to express latency targets.

Percentiles indicate the latency below which a certain percentage of requests complete.

For example:
Metric	Target	Meaning
P95	≤ 500 ms	95% of requests complete within 500 ms
P99	≤ 1 second	99% of requests complete within 1 second
This is a more conventional and internally consistent performance requirement.

Expert tip: Always express performance requirements as measurable Service Level Objectives (SLOs).

For example:
GET /api/contacts
P95 latency <= 500ms
P99 latency <= 1000ms

You should also specify expected throughput, such as 500 requests per second, and the testing conditions.

B. HMAC validation needs more details
You wrote:
Use HMAC validations of each API that comes in.

This is a good security requirement, but HMAC is not simply request validation.

HMAC (Hash-based Message Authentication Code) provides message authentication and integrity.

Your prompt should specify:
- HMAC-SHA256 signing algorithm.
- How the client generates the signature.
- How the server verifies the signature.
- How secrets are securely stored.
- Timestamp validation to prevent replay attacks.
- Nonce or request identifier validation.
- Request body integrity.
- Secret rotation.
For example:
Each API request must include:

X-Client-Id
X-Timestamp
X-Nonce
X-Signature


The server should verify the signature against a canonical representation of the request.

Also, HMAC does not replace HTTPS, authorization or input validation.

C. Objective is too narrow
You mentioned CRUD operations.

But a production Contact Management System usually requires:
- Create contacts.
- Retrieve individual contacts.
- List contacts.
- Update contacts.
- Delete contacts.
- Search and filter contacts.
- Pagination and sorting.
- Duplicate contact detection.
- Validation and error handling.
CRUD is the starting point, not the complete system requirement.

D. Constraints are incomplete
You wrote:
Validate the request and

This instruction is unfinished.

A constraint should clearly state what the AI must or must not do.

Examples:
- Use Java 17 only.
- Use Spring Boot.
- Use PostgreSQL.
- Use application.properties instead of application.yml.
- Follow REST API design conventions.
- Implement input validation.
- Follow SOLID principles.
- Include unit and integration tests.
- Never hardcode credentials.

E. Output format needs clarification
You requested diagrams and source code in ZIP format.

That's good, but define the expected contents.

For example:
contact-management-system.zip
│
├── backend/
├── database/
├── frontend/
├── deployment/
├── architecture/
├── tests/
└── README.md

This makes the output much more predictable.

3. What you missed – expert-level prompt elements
There are five additional areas I want you to learn.
Missing element	Why it matters
Functional requirements	Defines exactly what the system should do
Non-functional requirements	Defines performance, availability and scalability
Acceptance criteria	Defines when the work is considered complete
Error-handling strategy	Defines how failures should be handled
Testing strategy	Ensures the generated solution is verifiable

One particularly important concept is acceptance criteria.

For example:
Acceptance criteria:

1. A contact can be created successfully.
2. Duplicate email addresses must be rejected.
3. An invalid email must return HTTP 400.
4. A missing contact must return HTTP 404.
5. List API must support pagination.
6. API requests must pass HMAC verification.
7. All CRUD APIs must have automated tests.


This gives the AI a way to determine whether the solution meets your expectations.
===============================================================================================
4. Your revised expert-level prompt
Below is how I would rewrite your prompt while preserving your original requirements.

# Contact Management System – Architecture and Development

## 1. Role
Act as a Senior Software Architect and Full-Stack Engineer with expertise in:
- Java 17
- Spring Boot
- PostgreSQL
- REST API design
- Application security
- Distributed systems
- Performance engineering
- Software testing

## 2. Objective
Design and develop a production-quality Contact Management System supporting complete CRUD operations.
The application should provide secure, scalable and performant REST APIs for managing contacts.

## 3. Technical Context
Backend:
- Java 17
- Spring Boot
- PostgreSQL
- Maven
Configuration:
- Use application.properties instead of application.yml.

## 4. Functional Requirements
Implement the following features:
1. Create a contact.
2. Retrieve a contact by ID.
3. Retrieve all contacts.
4. Update an existing contact.
5. Delete a contact.
6. Search contacts by name, email and phone number.
7. Support pagination, sorting and filtering.
8. Prevent duplicate email addresses.
9. Validate all incoming requests.
Define appropriate database entities, relationships, constraints and indexes.

## 5. Non-Functional Requirements
### Performance
- P95 API latency <= 500 milliseconds.
- P99 API latency <= 1000 milliseconds.
- Design for an initial throughput target of 500 requests per second.
- Avoid unnecessary database queries.
- Optimize database indexes and connection pooling.
Clearly document the assumptions and testing conditions for these targets.

### Security
Implement HMAC-SHA256 request signature verification.
Each incoming API request must include:
- X-Client-Id
- X-Timestamp
- X-Nonce
- X-Signature
Implement:
- Request signature generation and verification.
- Request body integrity validation.
- Timestamp validation.
- Replay attack prevention using nonce tracking.
- Secure secret storage and rotation.
- Constant-time signature comparison.
- HTTPS communication.

Do not treat HMAC as a replacement for authentication and authorization.
## 6. Development Instructions
1. Design the application architecture.
2. Define the PostgreSQL database schema.
3. Implement REST APIs using Spring Boot.
4. Implement request validation and exception handling.
5. Implement HMAC security.
6. Implement database integration.
7. Write unit and integration tests.
8. Add API documentation using OpenAPI/Swagger.
9. Provide Docker configuration.
10. Document application setup and execution.
Follow SOLID principles, clean code practices and appropriate design patterns.

## 7. Testing Requirements
Include:
- Unit testing.
- Integration testing.
- API testing.
- Security testing.
- Performance testing.
Define acceptance criteria for each API.
Include positive and negative test scenarios.

## 8. Observability
Implement appropriate logging, metrics and health checks.
Include:
- Request latency.
- HTTP status codes.
- Database connection pool metrics.
- Error rates.
- Application health.

Avoid logging secrets, HMAC signatures or sensitive contact information.

## 9. Constraints
- Use Java 17.
- Use Spring Boot and PostgreSQL.
- Follow REST API conventions.
- Never hardcode credentials or secrets.
- Avoid unnecessary dependencies.
- Do not leave incomplete implementations or unexplained TODOs.
- Explain architectural decisions and trade-offs.
- Do not claim that tests or performance targets have passed unless they have actually been executed.

## 10. Expected Deliverables
Provide the following:
1. High-level architecture diagram.
2. Component-level architecture diagram.
3. Database ER diagram.
4. REST API specification.
5. Complete backend source code.
6. Database migration scripts.
7. Unit and integration tests.
8. Docker configuration.
9. README with setup and execution instructions.
10. Performance and security testing documentation.
Organize all deliverables into a structured project directory.
Generate a ZIP archive containing the complete project source code, documentation and diagrams.

## 11. Execution Approach
Work in the following phases:
Phase 1: Requirements analysis and assumptions.
Phase 2: Architecture and database design.
Phase 3: API design and security architecture.
Phase 4: Backend implementation.
Phase 5: Testing and validation.
Phase 6: Docker packaging and documentation.

Before proceeding to implementation, present the architecture and design for review.
Do not skip phases or make major architectural assumptions without explaining them.

===============================================================================================
5. Why is this prompt better?
Compare your original prompt with the revised version:
Area					Your original			Revised
Role					Senior architect		Specific technical expertise
Objective				CRUD					Complete functional scope
Context					Ambiguous latency		Measurable SLOs
Security				HMAC validation			Complete HMAC security requirements
Constraints				Incomplete				Explicit engineering constraints
Testing					Missing					Multiple testing strategies
Acceptance criteria		Missing					Explicit success conditions
Output					ZIP						Defined project structure and deliverables
Execution				Not specified			Six implementation phases

The biggest improvement is that we have moved from asking AI to generate something to defining what successful engineering work looks like.
===============================================================================================
6. One important advanced concept: Prompt vs Context vs Constraints
I want you to remember these distinctions.
Concept					Question it answers				Example
Prompt					What should AI do?				Design a Contact Management System
Context					What does AI need to know?		Java 17, Spring Boot, PostgreSQL
Constraints				What must AI follow?			No hardcoded secrets
Instructions			How should AI work?				Design architecture before coding
Acceptance criteria		How do we verify success?		All CRUD APIs pass tests

These concepts are closely related, but they are not interchangeable.
===============================================================================================
7. Your next challenge – think like an expert
I want to test your understanding before moving to Lesson 2.

Consider this situation:
You provide the following prompt:
- Build a Contact Management System.
- Use Java 17 and Spring Boot.
- Make it highly scalable and secure.
- Generate production-ready code.

The AI generates an application, but:
- It uses Java 21.
- It stores database passwords directly in source code.
- It has no unit tests.
- It uses no pagination.
- It does not implement HMAC.
- It provides no database indexes.

My question:
Why did the AI fail to meet your expectations?

My Answer:
Evaluate my Prompt Engineering Assignment 2. Explain my reasoning, identify gaps, and score me out of 10.

My answer:
It stores database passwords directly in source code. - Didn't mention where to save the password or confidential information.
There's nothing about which testing strategies to be followed.
Not specified about the db indexes.
Not specified about how the API requests should be validated before it processes and gives the response.

AI Answer:
8/10
Your score

Good improvement from Assignment 1!

80%


You are beginning to think like a software architect rather than simply asking AI to generate code.

Your answer correctly identifies four important omissions. More importantly, you explained why those omissions matter.

Let's evaluate your reasoning.
1. Evaluation of your answers
Your observation	Score	Feedback
Database passwords stored in source code	10/10	Correct. Secrets management requirements were missing.
Testing strategies not specified	10/10	Correct. AI needs explicit testing expectations.
Database indexes not specified	10/10	Correct. Database performance requirements were missing.
API request validation not specified	9/10	Correct. Include authentication, authorization, validation and error handling separately.

What you understood correctly
1. Secrets management

You identified that the prompt did not specify where confidential information should be stored.

A better requirement would be:
Never hardcode credentials.

Store database credentials in AWS Secrets Manager
or another approved secrets management system.

Retrieve secrets securely at runtime.


2. Testing strategies

You correctly identified the absence of testing requirements.

A stronger instruction:
Implement:
- Unit testing using JUnit 5 and Mockito.
- Integration testing using Testcontainers.
- API testing.
- Security testing.
- Performance testing using k6 or JMeter.

Provide test coverage reports.


3. Database indexes

Correct.

A better instruction:
Analyze frequently executed queries.

Create appropriate indexes for:
- Email
- Phone number
- Frequently used search fields

Explain the index selection and validate query performance
using PostgreSQL EXPLAIN ANALYZE.


One important distinction: Don't blindly index every column. Indexes also introduce storage and write-performance costs.

4. API validation

You correctly identified the missing validation requirements.

However, API validation is broader than checking request fields.

Consider these separate responsibilities:
Area	Responsibility
Authentication	Who is making the request?
Authorization	What is the caller allowed to do?
HMAC verification	Has the request been tampered with?
Input validation	Is the supplied data valid?
Business validation	Does the operation satisfy business rules?
Error handling	How are failures communicated?


2. What did you miss?
There are three additional issues in the scenario.
A. Java version constraint violation
The prompt explicitly specified Java 17.

The AI generated Java 21.

This is an instruction-following failure.

You should explicitly state:
Use Java 17 exclusively.

Do not use Java 21 APIs or features.

Verify the Java version configured in Maven
and the Docker image.


B. Pagination
You identified database indexes, but missed pagination.

Imagine your Contact Management System contains 10 million contacts.

Would you retrieve all 10 million records in one API response?

No.

Specify:
Implement pagination using page and size parameters.

Set a maximum page size.

Support sorting and filtering.


C. Acceptance criteria
You identified missing requirements but did not explain how to verify successful implementation.

For example:
Acceptance criteria:

1. Application must compile using Java 17.
2. All CRUD APIs must pass automated tests.
3. No credentials should be hardcoded.
4. Pagination must work correctly.
5. Database indexes must support identified query patterns.
6. HMAC verification must reject invalid signatures.


This is a particularly important prompt engineering concept.


===============================================================================================

My teaching approach: I will evaluate your reasoning, not just whether you use the correct terminology.
Once you master this, we'll move to Lesson 2: System Prompts, Developer Prompts and User Prompts, which is essential for building real AI applications.
===============================================================================================
3. Your progress
Assignment performance
Assignment 1
6.5/10

Assignment 2
8/10

Improved by 1.5 points
===============================================================================================
4. Advanced concept – Why AI sometimes ignores instructions
This is where we move beyond basic prompt writing.

Consider this prompt:
Use Java 17.

Generate a production-ready Spring Boot application.


The AI generates Java 21 code.

Why might this happen?

Some possible reasons:
1. The model may not consistently follow the instruction.
2. The prompt may not explicitly prohibit Java 21 features.
3. The generated dependencies may have incompatible version requirements.
4. The generated code may not have been compiled or tested.
Important: Prompt engineering cannot guarantee correctness. We need verification mechanisms.

This leads us to an important concept:
Prompt Engineering + Validation + Evaluation = Reliable AI Applications
For example, you can build an automated validation pipeline:
AI generates source code
Maven compilation
Verify Java 17 compatibility
Automated testing
JUnit + Testcontainers
Security and performance validation
Verified deliverable
This is how prompt engineering evolves into AI engineering.
===============================================================================================
5. Assignment 3 – Advanced prompt engineering
Now I want to test your ability to identify conflicting and ambiguous instructions.

Consider this prompt:
Act as a senior backend architect.
Build a high-performance Contact Management System.
Use Java 17 and Spring Boot.
The application should support 10,000 requests per second.
Use PostgreSQL.
Store all contact information in Redis for faster retrieval.
Ensure data consistency.
Avoid database queries wherever possible.
Generate production-ready code.

Your task: Identify at least four problems in this prompt.

Think about:
- Technical feasibility.
- Contradictory requirements.
- Missing context.
- Data consistency.
- Performance assumptions.

Assignment 3 – Identify prompt weaknesses
Write your observations and explain why each one is a problem.

Problem 1: Usage of Reids and Database..
Ddin't mention about which caching technique to be used for create / update contacts.
Problem 2: Use PostgreSQL., Store all contact information in Redis for faster retrieval.
Getting ambiguity on what path the contacts should store.
Problem 3: May not be required to specify both or at least should be combined.
Build a high-performance Contact Management System.
The application should support 10,000 requests per second.

===============================================================================================

Assignment 3 – Evaluation
7/10
Your score

Good identification of architectural ambiguity, with some important gaps remaining.

70%


You identified three genuine problems. Your strongest observation is the ambiguity between PostgreSQL and Redis.

However, there is one important distinction I want you to understand:

Prompt engineering is not just identifying missing instructions. It is also identifying contradictory requirements, technically incorrect assumptions and requirements that cannot be measured.

Let's evaluate your answers.
1. Evaluation of your observations
Problem 1: Redis and database usage
Your observation:
Didn't mention which caching technique to be used for create/update contacts.

Correct observation
You correctly identified missing caching strategy details.

However, there is a deeper issue.

Redis is generally used as a cache, while PostgreSQL is generally used as the primary persistent database in this architecture.

You need to define:
- Cache-aside or write-through strategy.
- Cache invalidation strategy.
- Cache expiration (TTL).
- What happens when Redis becomes unavailable.
- How stale data is prevented.
For example:
Use PostgreSQL as the source of truth.

Use Redis with a cache-aside strategy for
frequently accessed contact records.

On contact creation or update:
1. Persist changes in PostgreSQL.
2. Invalidate or refresh the corresponding Redis cache.
3. Ensure subsequent reads do not return stale data.

Define cache failure and consistency handling.


One correction: You don't necessarily need to cache every create/update operation. Caching should be driven by read patterns and measured performance requirements.
Problem 2: PostgreSQL vs Redis ambiguity
Your observation:
Getting ambiguity on what path the contacts should store.

Correct observation
This is one of the most important issues in the prompt.

The original prompt says:
- Use PostgreSQL.
- Store all contact information in Redis.
It does not establish which system owns the authoritative data.

An expert prompt should define:
PostgreSQL:
- Primary persistent data store.
- Stores all authoritative contact records.
- Handles transactional operations.

Redis:
- Distributed caching layer.
- Stores temporary copies of frequently accessed contacts.
- Must not be treated as the primary source of truth.


This is called defining the source of truth.
Problem 3: High performance vs 10,000 requests per second
Your observation:
May not be required to specify both or at least should be combined.

Partially correct
I understand your thinking, but these two statements serve different purposes.
- "Build a high-performance system" is a qualitative objective.
- "Support 10,000 requests per second" is a quantitative requirement.
They should both be retained.

However, 10,000 RPS alone is insufficient.

Consider these questions:
1. Are 10,000 requests read requests, write requests, or a combination?
2. Is this the total cluster throughput or per-pod throughput?
3. What are the P95 and P99 latency targets?
4. How many concurrent users are expected?
5. What infrastructure is available?
A better requirement:
Performance requirements:

- Support 10,000 requests per second across the cluster.
- 80% read requests and 20% write requests.
- P95 latency <= 200ms.
- P99 latency <= 500ms.
- Support 5,000 concurrent users.

Validate these targets using load testing.

Document infrastructure assumptions and identify
bottlenecks before claiming the targets are achievable.


These are illustrative targets, not guaranteed performance.

2. Important problems you missed
There are three additional issues.
Problem 4: Data consistency contradiction
The prompt says:
- Store all contact information in Redis.
- Use PostgreSQL.
- Ensure data consistency.
- Avoid database queries wherever possible.
What happens when Redis has updated data but PostgreSQL has old data?

Or PostgreSQL has updated data but Redis still has an old cached copy?

This is a cache consistency problem.

You need to define:
- Cache invalidation.
- Write ordering.
- Concurrent updates.
- Cache failure recovery.
- Acceptable consistency guarantees.
Problem 5: "Avoid database queries wherever possible"
This is an ambiguous instruction.

Should the application avoid all database queries?

Obviously not.

PostgreSQL is the primary database, so writes and cache misses still need database access.

A better instruction:
Optimize database access without compromising data integrity.

Use:
- Connection pooling.
- Appropriate indexing.
- Query optimization.
- Pagination.
- Redis caching for frequently accessed records.

Do not sacrifice consistency for performance.


Problem 6: No architecture or infrastructure context
You specified 10,000 RPS, but not the deployment environment.

For example, consider:
- AWS EKS.
- Number of application pods.
- CPU and memory limits.
- PostgreSQL instance capacity.
- Redis cluster configuration.
- Network latency.
A system designed for 10,000 RPS on a single machine will be very different from a horizontally scalable EKS deployment.

3. Your evaluation summary
Evaluation area	Score
Identifying architectural ambiguity	9/10
Identifying caching requirements	8/10
Identifying performance requirements	7/10
Identifying conflicting instructions	6/10
Identifying missing context	6/10

Your biggest improvement area is identifying contradictions and technical feasibility.
4. Expert-level revised prompt
Here is how I would rewrite the original prompt.
High-Performance Contact Management System
1. Role
Act as a Senior Distributed Systems Architect and Performance Engineer with expertise in Java, Spring Boot, PostgreSQL, Redis, Kafka and AWS EKS.
2. Objective
Design a highly scalable, high-performance Contact Management System capable of supporting 10,000 requests per second across the application cluster.
3. Technology Stack
- Java 17
- Spring Boot
- PostgreSQL
- Redis
- Docker
- Kubernetes
- AWS EKS
4. Data Architecture
PostgreSQL:
- Primary persistent database.
- Source of truth for all contact records.
- Responsible for transactional consistency.
Redis:
- Distributed caching layer.
- Stores frequently accessed contact records.
- Must not be treated as the primary source of truth.
Define an appropriate caching strategy.

Evaluate cache-aside and write-through approaches.

Explain:
- Cache invalidation.
- TTL configuration.
- Cache consistency.
- Concurrent updates.
- Redis failure handling.
- Cache recovery.
5. Functional Requirements
Implement:
- Create contacts.
- Retrieve contacts.
- Update contacts.
- Delete contacts.
- Search contacts.
- Pagination and filtering.
6. Performance Requirements
- Target 10,000 requests per second across the cluster.
- Assume 80% reads and 20% writes initially.
- Target P95 latency of 200ms.
- Target P99 latency of 500ms.
Define load-testing conditions and validate performance using k6 or JMeter.

Identify potential bottlenecks in the application, database, cache and infrastructure.
7. Database Optimization
- Design appropriate PostgreSQL indexes.
- Optimize frequently executed queries.
- Use connection pooling.
- Implement pagination.
- Analyze queries using EXPLAIN ANALYZE.
- Avoid unnecessary database calls.
Do not compromise data integrity to improve performance.

8. Scalability and Infrastructure
Design for deployment on AWS EKS.

Explain:
- Horizontal Pod Autoscaling.
- CPU and memory resource management.
- PostgreSQL connection management.
- Redis scaling.
- Load balancing.
- High availability.
- Failure recovery.

9. Reliability and Consistency
Define:
- Database transaction boundaries.
- Cache consistency guarantees.
- Retry strategies.
- Idempotency.
- Concurrent update handling.
- Redis and PostgreSQL failure scenarios.

10. Testing
Include:
- Unit testing.
- Integration testing.
- API testing.
- Performance testing.
- Cache consistency testing.
- Failure and recovery testing.

11. Expected Deliverables
1. High-level architecture diagram.
2. Detailed component architecture.
3. Database ER diagram.
4. Cache architecture.
5. API specifications.
6. Complete source code.
7. Docker and Kubernetes manifests.
8. Performance testing scripts.
9. Benchmark results, if tests are executed.
10. Technical documentation.
12. Execution Strategy
Work in phases:
1. Requirements analysis.
2. Architecture design.
3. Database and cache design.
4. API implementation.
5. Performance optimization.
6. Testing and benchmarking.
7. Kubernetes deployment.
Explain architectural decisions and trade-offs before implementation.

Do not assume that 10,000 RPS is achievable without validating the design through load testing.

5. New concept: Ambiguity vs Contradiction vs Missing Context
This is an important distinction in advanced prompt engineering.
Category	Meaning	Example
Ambiguity	Instruction has multiple interpretations	Make the application fast
Contradiction	Two requirements conflict	Avoid DB queries but use PostgreSQL as the source of truth
Missing context	Essential information is absent	No workload distribution for 10,000 RPS
Infeasibility	Requirement may not be technically achievable	10,000 RPS with unspecified hardware and latency guarantees

An expert prompt engineer identifies all four before sending a prompt.

===============================================================================================

Next lesson: Module 1, Lesson 2 – System Prompts vs Developer Prompts vs User Prompts.

We are gradually moving from writing good prompts to designing reliable AI systems.
===============================================================================================
6. Assignment 4 – Advanced challenge
Let's make this more interesting.

You are building a real-time fraud detection platform.

Your prompt is:
Build a fraud detection system.

Use Java Spring Boot, Kafka, Redis and PostgreSQL.

The system should process 100,000 events per second.

All events must be processed in real time.

Never lose any events.

Ensure exactly-once processing.

Keep latency below 10 milliseconds.

Deploy on AWS EKS.


Identify at least five problems with this prompt.

Think about:
- Exactly-once processing.
- Kafka guarantees.
- End-to-end latency.
- Throughput versus latency.
- Data persistence.
- Failure scenarios.
- Infrastructure requirements.
Assignment 4 – Think like a distributed systems architect

Identify the problems and explain why each requirement is ambiguous, contradictory or technically challenging.

===============================================================================================
Exactly-once processing
Process each event exactly once. Once done, commit the offset to the kafka so that it wont' process again.
Kafka guarantees - once the message is consumed, processed and committed, then the same message is not consumed again.
End-to-end latency - Missing about the P95 and P99 values. How many eevnts should be processed or whatever
Throughput versus latency - Should be able to consume event at live and the processing latency should be <100ms. Create that many pods and can start consuming the events. Events may raise 10000 events per min.
Data persistence - Nothing mentioned about the persisting of data that comes in or the events.
	Better aggregate the events based on the fields that comes from the message. It should consider the main 
Failure scenarios - Store the consumed messages on failure in dead letter topic.
Infrastructure requirements - should scale up the pods when required and scale down when not required.
===============================================================================================
Assignment 4 – Evaluation
7.5/10
Your score

Good distributed-systems thinking, with one important conceptual misunderstanding about Kafka.

75%

This assignment is more challenging than the previous three because it requires you to think about distributed systems, not just prompt structure.

You identified almost all the major areas:
- Exactly-once processing.
- Kafka offset management.
- P95/P99 latency.
- Throughput.
- Data persistence.
- Event aggregation.
- Dead Letter Topics.
- Kubernetes autoscaling.
Your thinking is moving in the right direction.

However, I want to correct one important misconception before we proceed.
1. Detailed evaluation of your answers
Problem 1: Exactly-once processing
Your answer:
Process each event exactly once. Once done, commit the offset to Kafka so that it won't process again.

Important correction required
This is not sufficient to guarantee exactly-once processing.

Let's understand with a real production scenario.

Suppose Kafka contains an event:
{
  "eventId": "EVT-1001",
  "customerId": "CUST-101",
  "amount": 5000
}


Your consumer performs these operations:
1. Consumes the event.
2. Processes the event.
3. Saves the result into PostgreSQL.
4. Commits the Kafka offset.
Now imagine this happens:
Failure scenario
1. Kafka event consumed
   
   Event EVT-1001 is received.
2. PostgreSQL transaction committed
   
   Fraud evaluation result is saved successfully.
3. Application crashes
   Application crashes before committing the Kafka offset.
4. Consumer restarts
   
   Kafka delivers EVT-1001 again because its offset was not committed.
5. Duplicate processing
   
   PostgreSQL may receive the same business operation again.

This is why committing offsets after processing does not, by itself, guarantee exactly-once processing.
What is the correct approach?
There are several strategies:
Strategy	Explanation
At-most-once	Commit before processing; events may be lost
At-least-once	Process before committing; duplicates are possible
Exactly-once	Use transactional mechanisms and appropriate deduplication

For Kafka:
- Kafka transactions can provide exactly-once semantics for Kafka-to-Kafka processing.
- For PostgreSQL or other external systems, use techniques such as idempotent processing, deduplication and transactional outbox/inbox patterns where appropriate.
Important: Exactly-once business effects across Kafka and PostgreSQL require more than Kafka's offset commit mechanism.

This distinction is extremely important in your fraud detection platform.
Problem 2: Kafka guarantees
Your answer:
Once the message is consumed, processed and committed, then the same message is not consumed again.

Partially correct
A committed offset tells Kafka where the consumer group should resume.

It does not mean Kafka permanently deletes the message or guarantees that no other consumer group can consume it.

Also, Kafka can redeliver messages under failure and rebalance scenarios.

A stronger requirement:
Define the Kafka delivery semantics.

Use at-least-once delivery as the default.

Implement idempotent event processing using eventId.

Commit offsets only after successful processing.

For Kafka-to-Kafka processing, evaluate
Kafka transactional exactly-once semantics.

For PostgreSQL writes, implement appropriate
deduplication and transactional consistency.


Problem 3: End-to-end latency
Your answer:
Missing about the P95 and P99 values.

Correct
Exactly right.

You identified that "below 10 milliseconds" needs measurable latency requirements.

For example:
Metric	Target
P50	≤ 20 ms
P95	≤ 50 ms
P99	≤ 100 ms
P99.9	≤ 200 ms

These are illustrative targets.

Also, clarify what latency means:
- Kafka ingestion latency?
- Consumer processing latency?
- Database persistence latency?
- Complete fraud decision latency?
These are different measurements.
Problem 4: Throughput versus latency
Your answer:
Processing latency should be less than 100ms. Events may reach 10,000 events per minute.

Good observation
You identified throughput and latency as separate requirements.

Let's calculate:

10,000 events per minute:
\[
\frac{10,000}{60} = 166.67 \text{ events/sec}
\]

But the original prompt asked for 100,000 events per second.
Requirement mismatch
These are dramatically different workloads.
Requirement	Throughput
Original prompt	100,000 events/sec
Your proposed workload	166.67 events/sec

An expert prompt engineer should identify this discrepancy and ask for clarification rather than silently changing the requirement.

Also, creating more Kubernetes pods does not automatically increase Kafka consumption capacity.

Why?

Kafka consumer parallelism is constrained by the number of partitions.

For example:
Kafka partitions	Maximum active consumers in one consumer group
4	4
8	8
16	16
32	32

If you deploy 50 consumer pods but have only 16 partitions, at most 16 consumers can actively consume those partitions in that consumer group.

The remaining consumers will be idle.

This is an important connection between Kafka and Kubernetes.
Problem 5: Data persistence
Your answer:
Nothing mentioned about persisting data that comes in or the events. Better aggregate the events based on fields.

Correct observation
You identified two different requirements:
1. Event persistence.
2. Event aggregation.
However, they need separate specifications.

For example:
Event persistence:
- Persist incoming events in Kafka.
- Define retention policies.
- Persist fraud evaluation results in PostgreSQL.
- Define event archival requirements.

Event aggregation:
- Group events by customerId.
- Aggregate transaction amounts.
- Use configurable time windows.
- Define window expiration and late-arriving event handling.


Think about this fraud scenario:

A customer makes five transactions within two minutes.

Individually, each transaction may look normal.

But collectively, the pattern may indicate suspicious behaviour.

That is why event aggregation is important in fraud detection.
Problem 6: Failure scenarios
Your answer:
Store the consumed messages on failure in a dead letter topic.

Good observation, but incomplete
A Dead Letter Topic (DLT) is useful, but not every failure should immediately go there.

Consider two failure types:
Failure	Recommended approach
Temporary database outage	Retry with backoff
Invalid event structure	Send to DLT
Missing mandatory field	Send to DLT
Temporary network issue	Retry
Repeated processing failure	Apply retry limit, then DLT

Also define:
- Maximum retry count.
- Retry delay.
- Retry topic strategy.
- DLT monitoring.
- Manual replay mechanism.
- Original event metadata preservation.
A production-grade system should never silently discard failed events.
Problem 7: Infrastructure requirements
Your answer:
Scale up pods when required and scale down when not required. Report to the client why requests are failing.

Correct direction
You correctly identified autoscaling and client-facing failure reporting.

However, Kubernetes HPA based only on CPU utilization may not be sufficient for Kafka consumers.

For Kafka workloads, consider:
- Consumer lag.
- Messages per second.
- Processing latency.
- CPU and memory utilization.
- Number of partitions.
- Database connection capacity.
For EKS, you can evaluate KEDA for event-driven scaling based on Kafka lag.

Also, scaling consumers without increasing Kafka partitions does not necessarily increase processing parallelism.

2. What you missed
There are four additional concepts I want you to understand.
Missing concept	Why it matters
Event ordering	Events for the same customer may need to be processed in sequence
Partition strategy	Determines parallelism and ordering
Backpressure	Prevents consumers from being overwhelmed
Observability	Helps identify lag, failures, latency and bottlenecks

One more important consideration: the original prompt says "real time" but does not define whether it means 10 ms, 100 ms or one second.

Always convert qualitative requirements into measurable requirements.
3. Expert-level revised prompt
Here is how I would rewrite the original fraud detection prompt.
Real-Time Fraud Detection Platform – Architecture and Development
1. Role
Act as a Senior Distributed Systems Architect and Kafka Engineer with expertise in:
- Java and Spring Boot
- Apache Kafka
- Redis
- PostgreSQL
- Event-driven architecture
- Stream processing
- Fraud detection
- AWS EKS
- High-throughput distributed systems
2. Objective
Design a highly available, scalable, fault-tolerant real-time fraud detection platform capable of processing high-volume transaction events.

The platform must identify suspicious transaction patterns and generate fraud decisions with low latency.
3. Technology Stack
- Java 17
- Spring Boot
- Apache Kafka
- PostgreSQL
- Redis
- Docker
- Kubernetes
- AWS EKS
4. Throughput and Performance Requirements
The initial requirement specifies 100,000 events per second and end-to-end latency below 10 milliseconds.

Before implementation, identify whether these targets are technically achievable with the proposed architecture and infrastructure.

Define:
- Average event throughput.
- Peak event throughput.
- Burst traffic.
- P95 latency.
- P99 latency.
- Consumer processing latency.
- End-to-end fraud decision latency.
- Expected concurrent processing capacity.
Do not assume that all performance targets are achievable without benchmarking.
5. Kafka Architecture
Define:
- Topic design.
- Partition strategy.
- Replication factor.
- Consumer groups.
- Offset management.
- Partition assignment strategy.
- Event ordering guarantees.
- Consumer rebalancing.
- Consumer lag monitoring.
Explain how partition count affects consumer parallelism.
6. Event Processing Guarantees
Evaluate:
- At-most-once delivery.
- At-least-once delivery.
- Exactly-once processing.
For Kafka-to-Kafka processing, evaluate Kafka transactions and exactly-once semantics.

For PostgreSQL persistence, implement appropriate idempotency and deduplication mechanisms.

Use eventId as a unique event identifier.

Explain how duplicate processing is prevented during:
- Application crashes.
- Consumer restarts.
- Kafka rebalances.
- Database failures.
- Network failures.
Clearly distinguish message delivery guarantees from exactly-once business effects.
7. Event Persistence and Aggregation
Define how incoming events are persisted.

Specify:
- Kafka retention policy.
- Event archival strategy.
- PostgreSQL persistence requirements.
- Fraud decision persistence.
- Event replay strategy.
Implement event aggregation based on relevant fields such as:
- customerId
- accountId
- deviceId
- transactionId
- transactionAmount
- eventTimestamp
Evaluate tumbling, sliding and session windows.

Define late-arriving event handling and aggregation accuracy.
8. Fraud Detection Processing
Design the processing pipeline:
1. Receive transaction events.
2. Validate incoming events.
3. Enrich events with customer and device information.
4. Aggregate historical and real-time features.
5. Execute fraud rules.
6. Execute ML model inference.
7. Generate fraud decisions.
8. Persist decisions.
9. Publish decision events.
Define the expected responsibilities of each component.
9. Failure Handling
Implement:
- Retry mechanisms with exponential backoff.
- Retry limits.
- Dead Letter Topics.
- Idempotent processing.
- Consumer recovery.
- Database failure handling.
- Redis failure handling.
- Event replay.
Preserve original event metadata and provide a mechanism for replaying failed events.
10. Scalability and Infrastructure
Design the platform for AWS EKS.

Include:
- Horizontal Pod Autoscaling.
- KEDA-based Kafka consumer scaling.
- Kafka partition management.
- CPU and memory resource limits.
- Database connection pooling.
- Redis scaling.
- Backpressure handling.
- High availability.
- Disaster recovery.
Explain how scaling decisions are made using consumer lag, processing latency and resource utilization.
11. Observability
Implement metrics and monitoring for:
- Events received per second.
- Events processed per second.
- Kafka consumer lag.
- Processing failures.
- Retry counts.
- DLT message counts.
- P95 and P99 latency.
- Database performance.
- Redis performance.
- Pod CPU and memory utilization.
Define alerts for abnormal processing delays and failures.

Provide meaningful failure information through operational dashboards and appropriate client-facing status responses.
12. Testing Requirements
Include:
- Unit testing.
- Integration testing.
- Kafka consumer testing.
- Duplicate event testing.
- Failure recovery testing.
- Load testing.
- Stress testing.
- Performance benchmarking.
- Event ordering testing.
Use realistic traffic distributions and document benchmark conditions.
13. Expected Deliverables
1. High-level architecture diagram.
2. Detailed component architecture.
3. Kafka topic and partition design.
4. Event processing sequence diagrams.
5. Database schema.
6. Complete source code.
7. Kubernetes deployment manifests.
8. Retry and DLT implementation.
9. Monitoring dashboards.
10. Performance testing scripts.
11. Production deployment documentation.
14. Execution Strategy
Work in phases:

Phase 1: Requirements clarification and feasibility assessment.

Phase 2: Architecture and technology design.

Phase 3: Kafka and event processing design.

Phase 4: Database and persistence design.

Phase 5: Implementation.

Phase 6: Testing and performance benchmarking.

Phase 7: AWS EKS deployment and observability.

Identify technical contradictions before implementation.

Explain all architectural trade-offs.

Do not claim exactly-once processing, zero event loss or performance targets without demonstrating how they are achieved and verified.





4. Your learning progress
You have now completed four assignments.
Prompt Engineering assessment history
Assignment 1 – Prompt fundamentals

6.5/10




Assignment 2 – Missing requirements

8/10




Assignment 3 – Ambiguity and contradictions

7/10




Assignment 4 – Distributed systems prompting

7.5/10





Average score
7.25/10


5. Next lesson – System Prompts vs Developer Prompts vs User Prompts
Now we are ready to move to a very important concept.

When you build an AI application using an LLM API, you don't necessarily send one large prompt.

You can separate instructions into different message roles.

For example:
System-level instructions
Defines the model's overall behavior

"You are a helpful AI assistant."


Developer instructions
Defines application-specific behavior

"Always return fraud evaluation results using the specified JSON schema."


User instructions
Defines what the user wants

"Evaluate this transaction for potential fraud."

We will learn:
1. What each instruction level means.
2. How instruction priority works.
3. What happens when instructions conflict.
4. How to design reusable prompts.
5. How to implement these concepts using Java and OpenAI APIs.
One recommendation: Keep challenging yourself with technical scenarios from Kafka, Redis, PostgreSQL and Kubernetes. Your existing backend engineering knowledge is a valuable foundation for learning advanced prompt engineering.
===============================================================================================

===============================================================================================
My goal for you: Eventually, when somebody gives you a vague requirement like "Build a scalable AI system", you should be able to identify the missing requirements, technical trade-offs, constraints and validation criteria before writing a single line of code. That is expert-level prompt engineering.
===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================