===============================================================================================
Lesson 1 – HLD Fundamentals
Understanding how to design a large-scale software system
===============================================================================================
Level: Intermediate → Advanced | Target: Senior Engineer / Technical Lead

![alt text](hld-fundas.png)
===============================================================================================
1. What is HLD?
HLD stands for High-Level Design.

It describes the overall architecture of a software application.

It answers questions such as:
- What components should our application contain?
- How do these components communicate?
- Which database should we use?
- Where should we use Kafka?
- Where should we use Redis?
- How will the application scale?
- What happens when a component fails?
- How do we deploy and monitor the application?
In simple terms:

HLD explains how the entire system is structured and how its major components interact.

Example: Contact Management System
Suppose we want to build an application where users can:
- Register and log in.
- Create contacts.
- Update and delete contacts.
- Search contacts.
- Import contacts in bulk.
- Receive notifications.

At a high level, the architecture might look like this:
===============================================================================================
Contact Management – HLD
![alt text](contact-management-hld.png)

This is an example of an HLD diagram.

Notice that we haven't discussed Java classes, methods, interfaces or individual SQL queries.

Those belong to LLD and implementation.
===============================================================================================
2. HLD vs LLD – Understand the difference
Let's take one functionality: Create Contact.
HLD						LLD
Contact Service			ContactController
API Gateway				REST endpoint
PostgreSQL				Contact table and indexes
Redis					CacheManager
Kafka					KafkaProducer
Authentication Service	JwtAuthenticationFilter
Kubernetes				Deployment YAML

Think of it this way:
- HLD decides that we need a Contact Service.
- LLD decides how the Contact Service is internally implemented.
- Coding implements the actual classes and methods.
===============================================================================================
3. The 8 steps to solve any HLD interview question
This is the most important framework to learn.

Whenever an interviewer asks you to design a system, follow this order.

The HLD interview framework

1. Requirement Gathering
   Understand what the system must do.

2. Functional Requirements
   Identify features and business operations.

3. Non-Functional Requirements
   Define scalability, availability, latency, security and consistency.

4. Capacity Estimation
   Estimate users, requests per second, storage and network traffic.

5. High-Level Architecture
   Identify services, databases, caches, queues and communication mechanisms.

6. Database and API Design
   Define data ownership, major entities and API contracts.

7. Deep Dive
   Explain scaling, bottlenecks, consistency and failure handling.

8. Trade-offs and Improvements
   Justify decisions and discuss alternative solutions.

You should be able to follow this framework for almost any system design question.
===============================================================================================
4. Functional vs Non-Functional Requirements
This distinction is extremely important in interviews.

Let's use a URL Shortener as an example.

Functional Requirements – What should the application do?
1. Generate a short URL from a long URL.
2. Redirect users when they access a short URL.
3. Allow users to manage their URLs.
4. Track URL clicks.
5. Support expiration of URLs.

Non-Functional Requirements – How well should it work?
1. Support 10 million users.
2. Handle high read traffic.
3. Redirect URLs within 100 milliseconds under the agreed operating conditions.
4. Maintain high availability.
5. Avoid losing URL mappings.
6. Protect against malicious URLs.
7. Scale horizontally.

A common interview mistake

Candidate says:

"We will use Spring Boot, Kafka, Redis, PostgreSQL and Kubernetes."

Interviewer asks:

"Why do you need Kafka? Why do you need Redis? What problem are you solving?"

This is where many candidates struggle.

Correct approach: First identify the requirements and constraints. Then select technologies that solve those requirements.
===============================================================================================
5. Important architectural concepts you must understand
We'll cover each in detail in upcoming lessons.
Concept			Meaning
Scalability		Ability to handle increasing workload
Availability	System remains operational
Reliability		System performs correctly over time
Fault Tolerance	System continues despite component failures
Latency			Time taken to process a request
Throughput		Number of requests processed per unit of time
Consistency		Data correctness across distributed components
Durability		Committed data survives failures
Maintainability	Ease of modifying and extending the system
Observability	Ability to understand system behavior using logs, metrics and traces

Example: Scalability
Suppose your application currently receives 1,000 requests per second.
After six months, traffic increases to 50,000 requests per second.

How would you handle this?

Possible solutions:
- Horizontal application scaling.
- Load balancing.
- Redis caching.
- Database read replicas.
- Database partitioning.
- Asynchronous processing using Kafka.
- Rate limiting.
The challenge is deciding which solution is appropriate for the actual bottleneck.

Simply adding more servers is not always sufficient.
===============================================================================================
6. Your first HLD interview exercise
Let's test your understanding before moving to Lesson 2.

Interview question: Design a URL Shortener like Bitly.
![alt text](short-url-creation.png)

Imagine you are attending a Senior Software Engineer interview.

The interviewer asks:
"Design a URL Shortener application that supports 10 million users."

Answer these five questions.

Your interview practice
Lesson 1

1. What are the main functional requirements?
List the core features the application must support.
The application should support generation of a short url based on the long url and sent as part of response to the request.
It shouldn't generate the duplication of short urls.
It should be able to redirect from short url to the desired long url.

2. What non-functional requirements would you define?
Consider scalability, availability, latency and security.
Scalability - Should be able to handle the peak traffic.
Availability - The services should run even when some of the instances failed.
Latency - The services should design to serve the request in less than 100mill seconds as P99.
Security - It should handle some authentication mechanism to not to allow unauthorized short urls to avoid hitting our services.

3. Which database would you select and why?
Consider PostgreSQL, MySQL, MongoDB or another option.
Postgresql / MySQL as it is fast enough to handle the data serving when requested. I would prefer Postgresql as it supports read heavy

4. Would you use Redis? Why?
Explain which operations could benefit from caching.
When the user hits with the short url, it should easily fetch from cache instead of going to the DB and serve the request. This reduces the latency of the request.

5. How would you handle 10 million users?
Explain your scaling strategy at a high level.
The most popular URLs should cache in redis. Redis should have atleast 10M urls to serve the request faster. Each entry in redis can have a TTL of say 5 mins.

I'll evaluate your answers based on:
- Technical correctness.
- Architectural understanding.
- Scalability.
- Trade-off analysis.
- Senior Engineer / Technical Lead expectations.
===============================================================================================
Phase					Focus								Outcome
HLD Lessons 1–4			Fundamentals and architecture		Understand how to design systems
HLD Lessons 5–8			Database and distributed systems	Design production-grade distributed systems
HLD Lessons 9–12		Reliability and real projects		Crack HLD interviews
LLD Lessons 1–6			OOP, SOLID, design patterns			Strong object-oriented design
LLD Lessons 7–12		Advanced design and projects		Crack LLD interviews

One important expectation: At the end, you should be able to take an unfamiliar system design question, clarify its requirements, draw its architecture, estimate its capacity, explain its failure scenarios and defend your decisions without depending on memorized answers.

Let's complete Lesson 1's exercise first. Then we'll move to HLD Lesson 2 – Requirement Analysis: Functional Requirements, Non-Functional Requirements, Constraints and Trade-offs.
===============================================================================================
HLD Lesson 1 – Interview Evaluation: URL Shortener
Good foundation
Senior Engineer preparation

Your answers demonstrate that you understand the basic architecture of a URL Shortener, particularly caching, availability and redirection.

However, if I were interviewing you for a Senior Software Engineer or Technical Lead position, I would expect more depth in three areas:
1. Capacity estimation and traffic calculations.
2. Distributed system design and data consistency.
3. Short URL generation and collision prevention.

You have the right basic concepts. Now we need to develop the ability to explain why a particular architectural decision is appropriate.
1. Interview scorecard
Here is how I would evaluate your answers.
Question					Score	Interviewer assessment
Functional requirements		7/10	Correct core functionality; missing some features
Non-functional requirements	7/10	Good concepts; needs measurable definitions
Database selection			5/10	Correct database choices, but reasoning needs improvement
Redis caching				8/10	Correct understanding of cache benefits
Handling 10M users			5/10	Good starting point, but scalability involves much more
Overall	6.4/10	Good foundation; needs senior-level depth

Let's examine each answer.

2. Detailed evaluation and corrections
Question 1: What are the main functional requirements?
7/10
Your answer:
- Generate a short URL from a long URL.
- Avoid duplicate short URLs.
- Redirect from short URL to the desired long URL.

What you got right

You identified the three most important operations:
- URL creation.
- Unique short URL generation.
- URL redirection.
These are the core features of the system.

What is missing?

There is an important distinction between two types of duplication.

Consider:
Long URL:
https://example.com/products/mobile

Short URL 1:
https://short.ly/abc123

Short URL 2:
https://short.ly/abc123


The same short code must never map to two different long URLs.

However, should the same long URL always produce the same short URL?

Not necessarily.

For example:
Request 1:
https://example.com/products/mobile
        |
        v
https://short.ly/abc123

Request 2:
https://example.com/products/mobile
        |
        v
https://short.ly/xyz789


Both are valid if the business requirements allow multiple short links for the same destination.

You need to clarify this requirement with the interviewer.

Additional functional requirements:
1. Create a short URL.
2. Redirect short URL to the original URL.
3. Support custom aliases, if required.
4. Support URL expiration.
5. Allow users to deactivate or delete URLs.
6. Track click analytics, if required.
7. Prevent malicious URL creation.
8. Optionally support user-specific URL management.
Senior Engineer expectation: Always distinguish mandatory requirements from optional features. Do not overengineer the initial solution.
Question 2: What non-functional requirements would you define?
7/10
Your answer:
- Scalability.
- Availability.
- P99 latency below 100 ms.
- Security.
Good selection.

Let's improve the reasoning.
A. Scalability
You mentioned handling peak traffic.

That is correct, but it needs quantification.

For example:
- 10 million registered users.
- 1 million daily active users.
- 100,000 URL creation requests per day.
- 10 million redirect requests per day.
These are hypothetical assumptions, not actual traffic requirements.

A system with 10 million registered users might receive only a few hundred requests per second. Another system with 100,000 users might receive millions of requests per second.

Important: Number of users ≠ Requests per second.
B. Availability
Your answer:
Services should run even when some instances fail.

Correct.

Let's make it more precise.

Suppose we have three application instances:
             Load Balancer
                   |
          +--------+--------+
          |        |        |
        App-1    App-2    App-3
          UP       UP       DOWN


The application should continue serving requests through App-1 and App-2.

But what if PostgreSQL goes down?

The application instances are healthy, but the entire application may still be unavailable.

Therefore, availability must cover:
- Application instances.
- Load balancers.
- Database.
- Redis.
- Network.
- Dependent services.
For example, we might define a 99.99% availability target, subject to the agreed service-level measurement.
C. Latency
Your P99 target of 100 ms is a good starting point.

But I would ask:

Does this 100 ms include the complete request lifecycle or only application processing?

We should define the measurement boundary.

For example:
Metric	Example target
P50 redirect latency	20 ms
P95 redirect latency	50 ms
P99 redirect latency	100 ms
These are illustrative targets.

P99 means 99% of measured requests complete within the specified latency.
D. Security
Your authentication suggestion needs correction.

A URL Shortener generally allows public users to open short URLs without logging in.

If we require authentication for every redirect, we defeat the purpose of sharing short links.

Instead, consider:
- Authentication for URL management.
- Authorization for private or user-owned links.
- Rate limiting to prevent abuse.
- URL validation.
- Malware/phishing detection.
- Protection against brute-force code enumeration.
- HTTPS.
Interviewer follow-up: How would you prevent someone from creating millions of malicious short URLs?

You should be prepared to discuss rate limiting, abuse detection and URL reputation checks.
E. Two additional non-functional requirements
You should also mention:

Durability: Once a URL mapping is successfully created, it should not be lost after a server restart.

Consistency: A successfully created short URL should resolve to the correct original URL.

These are particularly important for a URL Shortener.
Question 3: Which database would you select and why?
5/10
Your answer:
PostgreSQL / MySQL as it is fast enough. I prefer PostgreSQL as it supports read heavy.

I would challenge this answer during an interview.

Why?

PostgreSQL is not inherently a read-heavy database, nor is MySQL inherently write-heavy.

Both support read-heavy and write-heavy workloads when appropriately designed.

Your database selection should be based on data characteristics and system requirements.
My recommendation: PostgreSQL


PostgreSQL
Recommended starting choice
Reliable persistent storage for URL mappings.


Why PostgreSQL?
1. ACID transactions.
2. Unique constraints.
3. Indexing capabilities.
4. Read replicas.
5. Partitioning.
6. Mature transaction management.
7. Strong consistency for URL mapping operations.
Proposed database table
CREATE TABLE urls (
    id BIGSERIAL PRIMARY KEY,
    short_code VARCHAR(20) NOT NULL UNIQUE,
    original_url TEXT NOT NULL,
    user_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

CREATE INDEX idx_urls_created_at
ON urls(created_at);


The most important constraint is:
UNIQUE(short_code)


This ensures that two records cannot have the same short code.

We would also evaluate an index on short_code, but PostgreSQL automatically creates an index for a UNIQUE constraint.
How will we retrieve a URL?
SELECT original_url
FROM urls
WHERE short_code = 'abc123'
AND is_active = TRUE;


This lookup uses the unique index.

Senior Engineer answer:

I would initially choose PostgreSQL because URL mappings require durable storage and unique short-code enforcement. For read-heavy workloads, I would introduce caching and potentially read replicas. I would evaluate database partitioning or sharding only when actual data volume and throughput justify the additional complexity.

That is a much stronger answer.
Question 4: Would you use Redis? Why?
8/10
This is your strongest answer.

You correctly identified the purpose of Redis: reduce database access and improve response latency.

Let's understand the architecture more precisely.
URL Redirection – Cache-aside pattern
User requests short URL

short.ly/abc123

Application Service

Redis Cache Lookup

Key: abc123

Cache HIT
Return URL

Redirect to original URL


Cache MISS
PostgreSQL

Fetch mapping and populate Redis




Example Redis data:
KEY                 VALUE
---------------------------------------------
abc123              https://example.com/page1
xyz789              https://example.com/page2
pqr456              https://example.com/page3


Application logic:
String originalUrl = redis.get(shortCode);

if (originalUrl == null) {

    originalUrl = repository
        .findOriginalUrlByShortCode(shortCode);

    if (originalUrl != null) {
        redis.set(shortCode, originalUrl);
    }
}

return originalUrl;


This is simplified pseudocode. Production code must also handle expiration, inactive URLs, cache errors and concurrent cache misses.
One important question: What happens when the URL expires?
Suppose:
1. A URL is cached in Redis.
2. The user deactivates the URL.
3. The application deletes it from PostgreSQL.
4. Redis still contains the mapping.
The application might continue redirecting to an inactive URL.

Therefore, you need a cache invalidation strategy.

Options:
- Delete the Redis key when the URL is deactivated.
- Use appropriate TTLs.
- Include URL status and expiration information in the cached value.
- Ensure all application instances follow the same invalidation mechanism.
This is the type of follow-up question that distinguishes a senior engineer from someone who only knows Redis basics.
Question 5: How would you handle 10 million users?
5/10
You suggested:
- Cache popular URLs.
- Store at least 10 million URLs in Redis.
- Use a five-minute TTL.
Your caching strategy is reasonable as a starting point, but there are some important gaps.
Gap 1: Do we need to store all 10 million URLs in Redis?
No.

We should cache the frequently accessed URLs, also known as the working set.

For example:
Total URL mappings: 100 million

Frequently accessed: 5 million

Redis:
    Cache frequently accessed mappings

PostgreSQL:
    Store all URL mappings


The database remains the source of truth.

Redis is an optimization layer.
Gap 2: Why exactly five minutes?
There is no universal reason to use a five-minute TTL.

TTL depends on:
- URL update frequency.
- Expiration requirements.
- Cache memory.
- Access patterns.
- Acceptable stale-data window.
For example:

A popular URL that rarely changes might remain cached longer.

An expiring URL must never be served beyond its expiration time.

A safer approach is to make the cache expiration no later than the URL's remaining validity.
Gap 3: How much memory do we need?
Let's make an assumption:
- 10 million cached URLs.
- Average original URL length: 200 bytes.
- Short code and metadata: approximately 100 bytes.
- Estimated total per entry: 300 bytes.
Therefore:
\[
10,000,000 \times 300 = 3,000,000,000\ bytes
\]

Approximately 3 GB of raw data.

However, actual Redis memory consumption will be higher due to object, key, allocator and data-structure overhead.

You must also reserve memory for operational headroom and replication.

This is why capacity estimation matters.
Gap 4: What about application scalability?
You haven't mentioned this yet.

A more complete architecture would include:
- Multiple stateless application instances.
- Load balancer.
- Redis caching layer.
- PostgreSQL primary and read replicas.
- Horizontal scaling using Kubernetes.
- Rate limiting.
- Monitoring and alerting.
Gap 5: What happens if Redis goes down?
The application should ideally fall back to PostgreSQL.

But be careful: if Redis suddenly becomes unavailable, all traffic may hit PostgreSQL.

This is called a cache stampede or cache-failure overload scenario, depending on the exact behavior.

We need:
- Connection timeouts.
- Circuit breakers.
- Database connection limits.
- Request rate limiting.
- Controlled fallback.
- Recovery and cache warming strategies where appropriate.

3. What your complete architecture should look like
Let's combine the improvements into a single architecture.
URL Shortener – Proposed HLD
Clients / Browser

Load Balancer / API Gateway
Stateless URL Shortener Service
Multiple Spring Boot instances running on Kubernetes

Redis Cluster
Cache
Frequently accessed URL mappings


PostgreSQL
Source of truth
Persistent URL mappings


Kafka – Optional asynchronous analytics
Click events, analytics and reporting
Monitoring – Prometheus / Grafana / Logs / Tracing


Notice that Kafka is optional for the core URL creation and redirection functionality. We should not introduce it unless asynchronous analytics or another event-driven requirement justifies it.

4. One important missing topic: How do you generate unique short URLs?
This is a question I would definitely ask in a Senior Engineer interview.

Suppose we have this URL:
https://example.com/products/mobile


We want to generate:
https://short.ly/abc123


How do we generate abc123?

There are several approaches.
Approach	Description
Database ID + Base62	Generate unique numeric ID and encode it
Random Base62	Generate random characters and enforce uniqueness
Hashing	Hash original URL and derive a short code
My preferred starting approach would be unique ID generation followed by Base62 encoding.

For example:
Database ID = 100000

Base62 encoding:

100000 -> bC0


The exact result depends on the encoding implementation.

Base62 uses:
0-9
a-z
A-Z


This gives us 62 possible characters.

For distributed deployments, ID generation must be coordinated. Options include a database sequence or a distributed ID generator.

If using random codes, enforce a unique constraint and retry when a collision occurs.

Remember:
A hash alone does not guarantee uniqueness.

5. Ideal Senior Engineer interview answer
Now let's combine everything into an answer you could give during an actual interview.
Design a URL Shortener

Model answer

1. Functional Requirements
- Generate a short URL from a long URL.
- Redirect short URLs to their original destinations.
- Ensure each short code maps to exactly one destination.
- Support URL expiration and deactivation.
- Optionally support custom aliases and analytics.

2. Non-Functional Requirements
- High availability.
- Horizontal scalability.
- P99 redirect latency below 100 ms, measured at the defined service boundary.
- Durable URL mappings.
- Correctness and consistency.
- Security against malicious URLs and abuse.

3. Database Selection
I would initially choose PostgreSQL because URL mappings require durable storage, unique constraints and transactional guarantees.

I would create an index on the short code and use read replicas if read throughput requires them.

4. Caching Strategy
I would use Redis as a cache-aside layer.

On a redirect request, the application first checks Redis. If the mapping exists, it returns the destination. Otherwise, it fetches the mapping from PostgreSQL and populates Redis.

I would use TTL-based expiration and explicit invalidation when URLs are modified or deactivated.

5. Scalability Strategy
- Deploy multiple stateless application instances.
- Use a load balancer.
- Scale application instances horizontally.
- Use Redis for frequently accessed mappings.
- Use PostgreSQL read replicas when necessary.
- Partition or shard the database when justified by measured capacity.
- Use Kafka for asynchronous analytics.
- Introduce rate limiting and monitoring.

6. Failure Handling

If an application instance fails, the load balancer routes traffic to healthy instances.

If Redis fails, the application uses a controlled database fallback.

If a database replica fails, traffic can be routed to available replicas.

Database primary failure requires a tested failover mechanism.

7. Short URL Generation
I would use a unique ID generator and Base62 encoding to generate short codes. A database unique constraint would provide an additional correctness guarantee.

This is the kind of structured answer I would expect from a strong Senior Software Engineer.

6. Additional questions an interviewer might ask
Once you finish your initial design, the interviewer may challenge you with these questions.

These are important because they test whether you actually understand the architecture.
No.	Follow-up question	Concept being tested
1	What happens if two requests generate the same short code?	Distributed uniqueness
2	What if Redis goes down?	Fault tolerance
3	What if PostgreSQL becomes unavailable?	High availability
4	How do you handle 100K redirects per second?	Scalability
5	How do you prevent cache stampede?	Caching
6	How do you handle URL expiration?	Data consistency
7	Would you use 301 or 302 redirects?	HTTP semantics
8	How would you prevent malicious URL creation?	Security
9	How would you store billions of URL mappings?	Database scaling
10	How would you avoid losing click analytics?	Event-driven architecture
===============================================================================================
7. Your next assignment – Senior Engineer challenge
I want you to answer these five questions before we proceed.

Senior Engineer – Technical Round 2
Answer in your own words. You don't need to know everything yet.

1. Two application instances generate the same short code simultaneously. How would you prevent duplicate mappings?
Think about distributed systems and database constraints.
Have a load balancer to redirect the traffic between pods so that there won't be a chance of generating the same short code simultaneously.
We can involve the pod identity in generating the short urls.

2. Redis suddenly becomes unavailable while your system receives 50,000 redirect requests per second. What happens?
Think about database overload, circuit breakers and fallback.
We should never allow every application request to fall back directly to PostgreSQL.
I would introduce multiple protection mechanisms.
	a. L1 local cache (in-memory cache)
	b. Circuit breaker for Redis
	c. Controlled database fallback
	d. Database circuit breaker
Situation	Expected behavior
Local cache hit	Redirect immediately
Redis healthy, cache hit	Redirect immediately
Redis unavailable, local cache hit	Redirect using local cache
Redis unavailable, local cache miss, DB capacity available	Query DB and redirect
Redis unavailable, DB fallback limit reached	Reject or return temporary error
DB also unavailable	Serve only cached mappings; fail uncached requests

3. PostgreSQL contains 100 million URL records. How would you improve lookup performance?
Think about indexes, partitioning, replicas and caching.
	a. Creating an index on the short url so that its easy to fetch the records based on the index lookup.
	b. Instead of relying on the master database point to a slave (read replica) so that there won't be much load on the master.
	c. Cache the requests in redis so that the serving of requests will be fast enough. Keep a TTL for the redis cache entries.

4. What is the difference between HTTP 301 and 302 redirects? Which would you choose and why?
Think about browser caching and changing destinations.
HTTP 301 and 302 are redirect status codes. Both tell the browser that the requested resource is available at another URL, but they differ in whether the redirect is considered permanent or temporary.

This is an important question for your URL Shortener HLD interview.
1. Difference between HTTP 301 and 302
Feature				HTTP 301										HTTP 302
Meaning				Moved Permanently								Found (Temporary Redirect)
Redirect type		Permanent										Temporary
Browser caching		Can be cached permanently or heuristically		Generally temporary; caching depends on headers
SEO impact			Transfers canonical signals to new URL			Generally does not signal a permanent move
Browser behaviour	May reuse cached redirect						Generally checks the redirect again
Server visibility	Subsequent requests may bypass the server		Subsequent requests generally reach the server

5. How would you design the system to handle 100,000 requests per second?
Think about application, cache, database and network bottlenecks.
	a. Check if redis cache is implemented.
	b. Check if the application is running with sufficient pods (instances)
	c. Check if the load balancer distributes the traffic to all the instances.
	d. Check the number of redis cache hits / misses accordingly.
===============================================================================================
7. Senior Software Engineer / HLD Interview Questions
Try answering these questions:
1. What happens when a circuit breaker is OPEN?
2. What is the difference between OPEN and HALF-OPEN?
3. How do you calculate the failure rate?
4. What happens if the downstream service recovers before the wait duration expires?
5. Can we configure different circuit breakers for different downstream services?
6. What is the difference between Circuit Breaker and Bulkhead?
7. How would you implement a circuit breaker when 10 million users are accessing your application?
8. Is a circuit breaker state shared between multiple application instances?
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