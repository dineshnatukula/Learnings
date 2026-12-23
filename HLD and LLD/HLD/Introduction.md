===============================================================================================
HLD & LLD Interview Preparation – Senior Software Engineer / Technical Lead
We'll approach this as a structured interview preparation program, starting from fundamentals and progressing to Senior Software Engineer, Lead Engineer, and Architect-level system design.

The objective is not simply to learn definitions or memorize architecture diagrams. You should be able to:
1. Understand a business problem and translate it into technical requirements.
2. Design scalable, highly available, fault-tolerant systems.
3. Explain architectural decisions and justify technology choices.
4. Identify bottlenecks, failure scenarios and trade-offs.
5. Design components, APIs, databases and distributed workflows.
6. Defend your architecture during challenging interview discussions.

Given your experience with Java, Spring Boot, Go, Kafka, PostgreSQL, Redis, Kubernetes and AWS/EKS, we'll use practical, production-level examples rather than limiting ourselves to theoretical examples.

1. What do companies expect from Senior Engineers and Technical Leads?

There is an important difference between the expectations at different levels.

Area				Senior Software Engineer			Technical Lead
Architecture		Design individual systems			Design end-to-end platforms
Scalability			Handle increasing traffic			Plan for future growth
Database			Schema, indexing, queries			Data architecture and partitioning
Distributed systems	Kafka, Redis, consistency			Failure handling and system-wide consistency
Microservices		Design services						Define service boundaries
Performance			Identify bottlenecks				Establish performance strategy
Reliability			Implement retries and timeouts		Define availability and recovery strategy
Security			Implement authentication			Define security architecture
Leadership			Own technical deliverables			Drive technical decisions across teams
Communication		Explain implementation				Defend architectural trade-offs

The biggest difference: A Senior Engineer is expected to design and implement a technically sound solution. A Technical Lead is expected to make the entire engineering team successful in delivering and operating that solution.
===============================================================================================
2. HLD – High-Level Design lesson plan
HLD focuses on the architecture of an entire system.

12 lessons
 Architecture + Distributed Systems

Lesson		Topic							What you'll learn
1			HLD Fundamentals				Architecture, requirements, design approach
2			Requirement Analysis			Functional and non-functional requirements
3			Capacity Estimation				TPS, QPS, storage, bandwidth, concurrency
4			Load Balancing					L4/L7, reverse proxies, API gateways
5			Database Architecture			SQL vs NoSQL, replication, sharding, partitioning
6			Caching Architecture			Redis, local cache, cache invalidation
7			Messaging Architecture			Kafka, RabbitMQ, asynchronous processing
8			Distributed Systems				Consistency, availability, CAP, distributed transactions
9			Scalability & Reliability		Horizontal scaling, failover, resilience
10			Microservices Architecture		Service boundaries, communication, service discovery
11			Cloud & Deployment Architecture	AWS, Kubernetes, CI/CD, observability, disaster recovery
12			Complete HLD Projects			End-to-end system design interviews
===============================================================================================
HLD practical projects
We'll design these systems from scratch.

1. URL Shortener
Learn API design, database selection, caching, unique IDs and scalability.

2. Real-Time Sportsbook Platform
Learn Kafka, Redis, WebSockets, event processing, ordering and millions of connected clients.

3. Notification System
Learn queues, retries, scheduling, delivery guarantees and rate limiting.

4. Uber-like Ride Booking System
Learn geospatial queries, real-time updates, concurrency and distributed transactions.

5. E-Commerce Platform
Learn payments, inventory, order management, saga patterns and consistency.

6. Contact Management System
Apply your Spring Boot, React, PostgreSQL, Redis and Kafka stack.
===============================================================================================
3. LLD – Low-Level Design lesson plan

LLD focuses on how individual components, classes, interfaces and methods are designed and implemented.

12 lessons
	Java 17 + Design Patterns

Lesson	Topic							What you'll learn
1		OOP Fundamentals				Encapsulation, inheritance, abstraction, polymorphism
2		SOLID Principles				All five principles with practical examples
3		UML & Class Diagrams			Class relationships, sequence diagrams
4		Design Patterns – Creational	Factory, Abstract Factory, Builder, Singleton
5		Design Patterns – Structural	Adapter, Decorator, Proxy, Facade
6		Design Patterns – Behavioral	Strategy, Observer, State, Chain of Responsibility
7		Clean Code & Extensibility		Maintainability, extensible design, composition
8		Concurrency & Thread Safety		Locks, synchronized, concurrent collections, executors
9		API & Component Design			Interfaces, DTOs, validation, exception handling
10		Database & Repository Design	Entity relationships, transactions, repository patterns
11		Advanced LLD					SOLID in distributed applications, extensibility, testability
12		Complete LLD Projects			Production-style object-oriented design


LLD practical interview problems

We'll implement these using Java 17 and explain the design decisions.
1. Parking Lot Management System
2. Elevator Management System
3. Library Management System
4. ATM Machine
5. Splitwise Application
6. Food Ordering System
7. Payment Processing System
8. Notification Framework
9. Rate Limiter
10. In-memory Cache with LRU eviction

For every problem, we'll cover:
- Requirements
- Class diagram
- Interfaces and abstract classes
- Relationships between classes
- Design patterns
- Complete Java implementation
- Unit testing
- Extensibility and design trade-offs
===============================================================================================
4. What interview questions should you expect?
These are representative questions commonly used in senior engineering and technical leadership interviews.

HLD interview questions
Category				Interview question
Architecture			Design a URL shortener like Bitly.
Scalability				How would you support 10 million concurrent users?
Database				How would you scale PostgreSQL for billions of records?
Kafka					How do you handle duplicate messages and consumer failures?
Redis					How would you design a distributed caching layer?
Distributed systems		How do you maintain consistency across microservices?
Reliability				How would you achieve 99.99% availability?
Performance				An API takes 5 seconds. How would you troubleshoot it?
Microservices			How do you decide service boundaries?
Kubernetes				How do you scale services automatically?
Security				How would you secure communication between services?
Leadership				How would you handle a disagreement about architectural decisions?

LLD interview questions
Category			Interview question
OOP					Explain abstraction vs encapsulation with examples.
SOLID				Explain Dependency Inversion with practical code.
Design Patterns		When would you use Strategy instead of Factory?
Extensibility		Design a payment system supporting multiple payment providers.
Concurrency			How would you make a shared object thread-safe?
Collections			How does ConcurrentHashMap work?
Java				Explain HashMap internals and collision handling.
Design				Design a parking lot system.
Testing				How would you unit test a complex service?
Maintainability		How would you add a new feature without modifying existing implementations?

Additional Technical Lead interview questions

These are particularly important because technical leadership interviews often go beyond coding and architecture.
1. How do you review and approve an architecture proposed by another engineer?
2. How do you handle technical debt?
3. How do you migrate a monolith into microservices?
4. How do you plan a zero-downtime database migration?
5. How do you handle a production incident affecting millions of users?
6. How do you balance delivery timelines with engineering quality?
7. How do you mentor engineers who struggle with system design?
8. How do you establish coding and architectural standards across teams?
9. How do you handle disagreements between engineering teams?
10. How do you make a system resilient against cascading failures?
===============================================================================================
Senior Engineer HLD – Technical Round 2 Evaluation
This round is a noticeable improvement over your first exercise.

Your answer to Question 2 is particularly good. You are now thinking about failure scenarios instead of simply listing technologies.

However, I would challenge you on two important areas:
1. Distributed uniqueness: A load balancer does not guarantee that two application instances won't generate the same ID.
2. Capacity engineering: Handling 100,000 requests per second requires calculations and bottleneck analysis, not just increasing Kubernetes pods and Redis capacity.
Good progress
Senior Engineer level assessment

1. Interview scorecard
Question	Score	Assessment
Duplicate short-code generation	4/10	Load balancer reasoning is incorrect; pod identity is a possible solution
Redis failure handling	9/10	Excellent failure-handling approach
PostgreSQL performance	7/10	Correct techniques, needs deeper database knowledge
HTTP 301 vs 302	9/10	Very good explanation
Handling 100K RPS	5/10	Good operational checks, missing capacity design
Overall score
6.8 / 10
You are demonstrating good practical engineering knowledge. The next step is to strengthen distributed systems reasoning and quantitative capacity planning.

2. Detailed evaluation
Question 1: Two application instances generate the same short code simultaneously
4/10 – Important correction
Your answer:
Have a load balancer to redirect traffic between pods so that there won't be a chance of generating the same short code simultaneously.

This is incorrect, and I want you to understand exactly why.
Why doesn't a load balancer solve this?
Imagine two Kubernetes pods:
Load Balancer

Pod 1

Request A
Generates abc123


Pod 2

Request B
Generates abc123



Collision
Both instances independently generate the same code.


A load balancer distributes requests. It doesn't coordinate the internal ID-generation algorithms running inside each pod.

Even if requests are distributed evenly, two instances can generate the same random value.
Your second suggestion: Include pod identity
This is a valid approach, provided it is implemented carefully.

For example:
Short Code = Pod ID + Local Sequence


Imagine:
Pod 1: P1-000001
Pod 2: P2-000001
Pod 3: P3-000001


These are unique as long as pod identifiers are unique and never improperly reused with overlapping sequence ranges.

But there are challenges:
- Pods restart.
- Pods scale up and down.
- Pod identities can be reused.
- Sequence counters need durable or coordinated allocation.
- The generated code may expose internal infrastructure information.
Production-level solutions
There are three common approaches.

Approach A – Database sequence + Base62 encoding

This is my preferred starting solution for our URL Shortener.
Database-generated unique ID
Pod 1 / Pod 2 / Pod 3
PostgreSQL Sequence

Atomically allocates unique IDs

Base62 Encoding

Unique Short Code

abc123


PostgreSQL guarantees that concurrent sequence calls receive distinct values, including calls from different application instances.

Example:
CREATE SEQUENCE short_url_seq;

SELECT nextval('short_url_seq');


Each request gets a different ID.

Then encode the number into Base62.

Advantages:
- Simple implementation.
- Unique IDs across application instances.
- No coordination between application pods for each ID beyond the sequence service.
Disadvantage:

- Database sequence allocation introduces a dependency and potentially a throughput bottleneck at very high creation rates.

Approach B – Distributed ID generator

Use a Snowflake-style ID generator.

The ID consists of:
Timestamp + Worker ID + Sequence


Example:
Timestamp | Worker ID | Sequence


Each worker has a unique worker ID, and the sequence differentiates IDs generated within the same time unit.

This is useful when URL creation throughput becomes extremely high.

However, worker ID allocation, clock synchronization and failover need careful handling.

Approach C – Random Base62 + Unique constraint

Generate a random code:
abc123


Insert it into PostgreSQL.

If the unique constraint fails because of a collision, generate another code and retry.
CREATE TABLE urls (
    id BIGSERIAL PRIMARY KEY,
    short_code VARCHAR(20) UNIQUE NOT NULL,
    original_url TEXT NOT NULL
);


This is simple and can work very well with sufficiently long random codes.
My ideal interview answer
"I would not depend on the load balancer for uniqueness. I would use a centralized ID allocation mechanism such as a PostgreSQL sequence followed by Base62 encoding. For much higher write throughput, I would consider a Snowflake-style distributed ID generator. Regardless of the approach, I would enforce a unique constraint on the short_code column as the final correctness guarantee."
Question 2: Redis becomes unavailable at 50,000 redirect requests per second
9/10 – Excellent answer
This was your strongest response.

I particularly liked this statement:
We should never allow every application request to fall back directly to PostgreSQL.

That demonstrates an understanding of cascading failures.

Your architecture is already thinking about resilience.
Let's examine your proposed flow
You proposed:
- L1 local cache.
- Redis circuit breaker.
- Controlled database fallback.
- Database circuit breaker.
All four are good choices.

Your failure-handling table is also correct.
One improvement: Add request coalescing
Imagine 1,000 requests arrive simultaneously for:
short.ly/abc123


The URL is not available in the local cache or Redis.

Without protection:
1000 requests
      |
      v
1000 Redis misses
      |
      v
1000 PostgreSQL queries


This can overload the database.

Instead, use request coalescing, also known as single-flight loading.
1000 requests for abc123
          |
          v
    One DB query
          |
          v
    Cache populated
          |
          v
  All waiting requests
  receive the same result


In Java, this can be implemented using a keyed in-flight request mechanism with CompletableFuture, or an appropriate caching library.

Be careful to:
- Bound the number of concurrent database fallbacks.
- Set Redis and database timeouts.
- Use a circuit breaker with a controlled half-open recovery state.
- Prevent a cache stampede.
- Avoid allowing stale or expired mappings to be served.
Another important improvement: Negative caching
Suppose somebody continuously requests:
short.ly/invalid123


The application checks Redis, misses, checks PostgreSQL, finds nothing.

This repeated lookup wastes database resources.

You can temporarily cache a not-found result.
Key: invalid123
Value: NOT_FOUND
TTL: 30 seconds


But only do this with a short TTL and careful invalidation so that a newly created URL isn't incorrectly treated as missing.
Production-level architecture
Multi-level caching and fallback
Incoming Redirect Request

L1 – Local Cache

Caffeine / in-memory cache

L2 – Redis Cluster

Controlled PostgreSQL Fallback

Bulkhead + bounded concurrency + circuit breaker

Return Redirect / Temporary Failure


One additional senior-level consideration:

L1 caches exist independently in each pod. If an URL is deactivated, invalidation must propagate to every pod, or local cache TTL must limit the stale-data window.

Interview verdict: Very good. This answer is close to what I would expect from a senior engineer who has operated distributed systems in production.
Question 3: PostgreSQL has 100 million URL records
7/10 – Good answer
You identified three correct techniques:
1. Indexing.
2. Read replicas.
3. Redis caching.
Now let's go deeper.
A. Indexing
Your suggestion:
Create an index on the short URL.

Correct.

But we should choose the right index and understand the query plan.
CREATE UNIQUE INDEX idx_urls_short_code
ON urls(short_code);


This uses a B-tree index by default.

Query:
SELECT original_url
FROM urls
WHERE short_code = 'abc123';


PostgreSQL can use an index scan to locate the matching record instead of scanning the entire table.

You should validate it using:
EXPLAIN ANALYZE
SELECT original_url
FROM urls
WHERE short_code = 'abc123';


B. Read replicas
Your suggestion is correct, but there is an important consistency problem.

Consider this:
1. User creates a short URL.
2. PostgreSQL primary commits the record.
3. User immediately opens the short URL.
4. Application reads from a replica.
5. Replica has not received the latest change.
6. Application returns 404.


Why?

PostgreSQL replication is generally asynchronous when configured that way, so replicas can lag behind the primary.

Production solution:
- Use the primary for URL creation.
- Use the primary for immediate read-after-write requirements.
- Use replicas for suitable read-heavy traffic.
- Monitor replication lag.
- Fall back to the primary for critical reads where appropriate.
Do not assume a read replica always has the latest data.
C. Redis
Correct again.

But think about the following:

What if 100 million records exist but only 1 million URLs are accessed frequently?

Do we cache all 100 million?

No.

We cache the working set.

This saves memory and improves cache efficiency.
D. What about partitioning?
You didn't explicitly mention it.

For 100 million rows, partitioning may help with management, retention and some query patterns.

However, partitioning by created_at is not necessarily useful for a lookup by short_code.

If the query is:
WHERE short_code = 'abc123'


and partitioning is by creation date, PostgreSQL may need to examine multiple partitions unless the partition key can be determined.

This is an important design detail.

For this workload, I would initially keep the table unpartitioned with an appropriate unique index, then measure performance before introducing partitioning or sharding.

Senior Engineer takeaway: More database partitions do not automatically mean faster queries.
Question 4: HTTP 301 vs 302
9/10 – Very good
Your explanation is accurate.

You understood:
- Permanent versus temporary redirect.
- Browser caching.
- SEO implications.
- Server visibility.
There is one important additional point.
What would you choose for a URL Shortener?
My initial preference would be 302 Found, or potentially 307 Temporary Redirect depending on the intended HTTP method semantics.

Why 302?

Suppose:
short.ly/abc123
       |
       v
example.com/page1


Tomorrow, the URL owner changes the destination:
short.ly/abc123
       |
       v
example.com/page2


With 301, browsers and intermediate caches may retain the old redirect.

With 302, we generally have more flexibility to change the destination.

But 302 is not a guarantee that nothing will be cached. Cache-Control headers still matter.
Production consideration
For a URL Shortener, I would typically start with:
HTTP/1.1 302 Found
Location: https://example.com/page1
Cache-Control: no-store


This provides more control over subsequent redirect requests and avoids unintended caching of redirects by clients or intermediaries.

If the product explicitly supports permanent links and accepts client caching behavior, we can offer 301 as an option.
Question 5: How would you handle 100,000 requests per second?
5/10 – Needs significant improvement
Your answer:
- Redis.
- Sufficient application pods.
- Load balancing.
- Cache hit/miss monitoring.
These are operational checks, not yet a complete capacity design.

The interviewer is expecting you to demonstrate that you can estimate the workload and identify bottlenecks.

Let's do that.
Step 1: Understand the traffic
Assume:
Total traffic = 100,000 requests/second

Redirect requests = 95,000 RPS
Create URL requests = 5,000 RPS


This is an illustrative 95:5 read/write workload.
Step 2: Estimate application capacity
Suppose:
One application pod
    |
    v
Can safely handle 2,000 RPS


This is only an assumed benchmark. Actual capacity depends on CPU, memory, request complexity, connection pools, network and latency targets.

Required pods:
\[
\frac{100,000}{2,000}=50
\]

We need 50 pods at this assumed capacity.

But we should not deploy only 50 pods.

Suppose we plan for 30% headroom:
\[
50 \times 1.3=65
\]

Therefore, approximately 65 pods under this simplified sizing model.

We must validate the capacity through load testing rather than treating this estimate as a production guarantee.
Step 3: Redis capacity
Assume:
95,000 redirect requests/second

Cache hit ratio = 95%


Redis hits:
\[
95,000 \times 0.95=90,250
\]

Database lookups due to cache misses:
\[
95,000 \times 0.05=4,750
\]

This significantly reduces database load.

But we must test Redis throughput, memory, network bandwidth and failover capacity at the expected load.
Step 4: Database capacity
PostgreSQL must handle:
- 5,000 URL creation requests per second.
- 4,750 cache misses per second.
- Other operational queries.
We would benchmark whether one primary can handle the write load and evaluate replicas for read traffic.

We might also batch or asynchronously process non-critical analytics.
Step 5: Load balancer
The load balancer must distribute traffic across healthy application instances.

We should examine:
- Connection capacity.
- TLS termination overhead.
- Connection reuse.
- Request distribution.
- Health checks.
- Network bandwidth.
- Regional traffic distribution.
Step 6: Kubernetes scaling
Use Horizontal Pod Autoscaler (HPA) based on suitable metrics:
- CPU utilization.
- Memory utilization.
- Request rate per pod.
- Request latency.
- Queue depth, if applicable.
Do not rely only on CPU utilization. A service can be overloaded due to database connections or network waits while CPU utilization remains relatively low.
Step 7: Monitoring
Monitor:
Component	Metrics
Application	RPS, P95/P99 latency, errors
Redis	Hit ratio, memory, evictions, latency
PostgreSQL	Connections, query latency, CPU, replication lag
Kubernetes	Pod count, CPU, memory, restarts
Load balancer	Incoming RPS, connection errors, latency
Network	Throughput, packet drops, bandwidth
Final architecture for 100K RPS
100,000 RPS architecture
Global Traffic Manager / Load Balancer

Traffic distribution

Kubernetes Service

App Pods

Horizontal scaling


App Pods

Horizontal scaling


App Pods

Horizontal scaling



Redis Cluster

L2 caching


PostgreSQL

Primary + read replicas



Monitoring / Autoscaling / Alerting


3. What I want you to remember from this interview
These are five principles that should become second nature.
Principle	Remember
Load balancing	Distributes traffic; does not guarantee data uniqueness
Database constraints	Final protection against duplicate mappings
Redis	Improves performance but introduces cache consistency and failure considerations
Read replicas	Improve read capacity but may introduce replication lag
Horizontal scaling	Must be supported by database, cache, network and downstream capacity
4. HLD Lesson 1 – Final assessment
Your current strengths and gaps
Caching and resilience
Strong

You understand L1/L2 caching, circuit breakers and controlled fallback.
Database fundamentals
Good

Need deeper understanding of replication, indexing and partitioning.
Distributed systems
Needs work

Need to strengthen unique ID generation, consistency and concurrency.
Capacity estimation
Needs work

Need to calculate QPS, storage, bandwidth, memory and infrastructure capacity.
HTTP and API fundamentals
Strong

Good understanding of redirect semantics.

5. Before Lesson 2 – One practical design challenge
I want to challenge you with a slightly different problem.

Scenario:
Your URL Shortener is running in three Kubernetes pods.
A user creates a URL through Pod 1.
The request succeeds, and the short URL is returned.
Immediately, the same user clicks that short URL, but the request reaches Pod 2.
Pod 2 returns HTTP 404.
Assume PostgreSQL has committed the record successfully.
Why could this happen, and how would you fix it?

Think about:
- L1 cache.
- Redis.
- PostgreSQL read replicas.
- Eventual consistency.
- Cache population and invalidation.
- Read-after-write consistency.
This question is especially important because it connects several concepts we've discussed.

After this, we'll start:
Next lesson
HLD Lesson 2 – Requirement Analysis & Capacity Estimation
We will cover:
1. Functional vs non-functional requirements in depth.
2. How to gather requirements from an interviewer.
3. QPS and peak traffic calculations.
4. Read/write ratios.
5. Storage and bandwidth estimation.
6. Redis memory calculations.
7. How to estimate infrastructure requirements.
Practical exercise: Design a URL Shortener for 10 million users, with actual traffic and storage calculations.

My advice: Your biggest opportunity for improvement now is not learning more technologies. It is learning to reason quantitatively and explain what happens when distributed components interact or fail. That is a major differentiator at Lead Engineer level.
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

===============================================================================================

===============================================================================================

===============================================================================================