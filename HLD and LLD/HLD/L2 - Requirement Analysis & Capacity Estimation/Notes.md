===============================================================================================
HLD Lesson 2 – Requirement Analysis & Capacity Estimation
===============================================================================================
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
Let's continue with HLD Lesson 2 – Requirement Analysis & Capacity Estimation.

We've completed Lesson 1, including the URL Shortener architecture, Redis failure handling, distributed ID generation, database scaling and HTTP redirects.

Now we're moving into an extremely important skill for Senior Engineers and Technical Leads:

Before designing a system, you must be able to estimate how big the system needs to be.

An interviewer might ask:
- How many application instances do we need?
- How much Redis memory is required?
- Can PostgreSQL handle the traffic?
- How many requests per second will the application receive?
- How much storage will we need after three years?
- What happens during peak traffic?
You should be able to answer these questions mathematically, using reasonable assumptions.
===============================================================================================
HLD Lesson 2 – Requirement Analysis & Capacity Estimation
Starting now
 Senior / Lead Engineer level

1. What is requirement analysis?
Requirement analysis means understanding what the system must do, how many users it must support, and what performance and reliability constraints it must satisfy.

Let's continue with our URL Shortener.

Suppose an interviewer gives you this problem:
Design a URL Shortener like Bitly that supports 10 million users.

Should you immediately start drawing an architecture?

No.

First, clarify the requirements.
===============================================================================================
2. Step 1 – Gather functional requirements
Ask the interviewer questions such as:
1. Can users create short URLs?
2. Can users create custom aliases?
3. Can users specify expiration dates?
4. Should users be able to deactivate URLs?
5. Do we need click analytics?
6. Can anonymous users create URLs?
7. Should the same long URL generate the same short URL?
Based on the answers, define the scope.

For our exercise, assume:
Requirement	Decision
Create short URL	Required
Redirect	Required
Custom alias	Optional
Expiration	Required
Delete/deactivate	Required
Click analytics	Required
User authentication	Required for management
Public redirection	Allowed
===============================================================================================
3. Step 2 – Gather non-functional requirements
Now clarify system quality expectations.
Requirement	Example target
Registered users	10 million
Availability	99.99%
Redirect latency	P99 under 100 ms
Durability	No acknowledged URL mapping lost
Scalability	Horizontal scaling
Security	Authentication, authorization and abuse prevention
Consistency	Correct mapping after URL creation
Remember that these are design assumptions for our exercise, not universal requirements.
===============================================================================================
4. Step 3 – Understand the traffic pattern
This is where capacity estimation starts.

We need to distinguish three different numbers:
- Registered users.
- Daily active users.
- Requests per second.
Suppose:
Total registered users = 10 million

Daily active users = 2 million

Average URL creations per active user = 2

Average URL redirects per active user = 50


Let's calculate.

Daily URL creations:
\[
2,000,000 \times 2 = 4,000,000
\]

Daily redirects:
\[
2,000,000 \times 50 = 100,000,000
\]

Therefore:
Operation	Daily requests
URL creation	4 million
URL redirection	100 million
Total	104 million
Notice something important.

Redirect traffic is much higher than URL creation traffic.

This is a read-heavy system.

Our architecture should optimize the redirect path.
===============================================================================================
5. Step 4 – Calculate average QPS
QPS means Queries Per Second.

The formula is:
\[
QPS = \frac{\text{Total daily requests}}{86400}
\]

There are 86,400 seconds in a day.
URL creation QPS
\[
\frac{4,000,000}{86,400}=46.3
\]

Average URL creation rate
46.3 QPS
URL redirection QPS
\[
\frac{100,000,000}{86,400}=1157.4
\]

Average redirect rate
1,157 QPS
Total average QPS
\[
46.3+1157.4=1203.7
\]

Approximately 1,204 requests per second.

But here is an important interview question:

Should we design our infrastructure for 1,204 QPS?

No. This is only the daily average.

Traffic is not uniform throughout the day.

For example:
- Morning: moderate traffic.
- Afternoon: high traffic.
- Evening: peak traffic.
- Night: low traffic.
We need to estimate peak QPS.
===============================================================================================
6. Step 5 – Calculate peak QPS
For initial estimation, assume peak traffic is five times the average.
\[
Peak\ QPS=Average\ QPS \times Peak\ Factor
\]

URL creation:
\[
46.3 \times 5 = 231.5
\]

URL redirection:
\[
1157.4 \times 5 = 5787
\]

Our estimated peak traffic
URL creation
232
Requests/sec


URL redirection
5,787
Requests/sec



Total peak: approximately 6,019 requests/second.

In a real system, we would derive the peak factor from actual traffic measurements, time-of-day patterns and burst behavior. Five times is just our working assumption.

Interview tip: Always explicitly mention your assumptions. Interviewers don't expect perfect numbers, but they expect reasonable calculations and clear reasoning.
===============================================================================================
7. Step 6 – Calculate storage requirements
Now let's estimate how much database storage we need.

Our assumptions:
URL creations per day = 4 million

Average database record size = 500 bytes

Retention period = 3 years


Daily storage
\[
4,000,000 \times 500
\]

\[
=2,000,000,000\ bytes
\]

Approximately 2 GB per day.
Annual storage
\[
2GB \times 365 = 730GB
\]

Three-year storage
\[
730GB \times 3 = 2190GB
\]

Estimated raw storage after three years
2.19 TB
Excludes indexes, replicas, WAL, backups, free-space overhead and other operational requirements.

An important distinction:

500 bytes is our assumed logical record size, not necessarily the actual PostgreSQL on-disk size.

For production sizing, we must measure actual row and index sizes.
Senior-level follow-up
Would you store three years of data in one PostgreSQL table?

Possibly, but we should consider:
- Index growth.
- Vacuum and maintenance.
- Retention policies.
- Partitioning.
- Backup and recovery times.
- Query patterns.
We should not introduce partitioning simply because the row count is large. It must solve a specific operational or query-performance problem.
===============================================================================================
8. Step 7 – Calculate Redis memory requirements
Suppose we have 100 million URL mappings, but only 10 million are frequently accessed.

We decide to cache those 10 million.

Assume:
Average cached entry size = 500 bytes

Cached entries = 10 million


Raw memory:
\[
10,000,000 \times 500
\]

\[
=5,000,000,000\ bytes
\]

Approximately 5 GB.

However, Redis also requires memory for:
- Keys.
- Values.
- Internal data structures.
- Allocator overhead.
- Replication.
- Operational headroom.
Let's use a simplified planning multiplier of 2.5.
\[
5GB \times 2.5=12.5GB
\]

Illustrative Redis capacity estimate
12.5 GB
Before considering replica duplication and deployment-specific overhead.

If we configure a Redis replica, remember that replica memory is additional physical infrastructure capacity.

Also, Redis cluster capacity must account for per-node headroom and failover behavior.
===============================================================================================
9. Step 8 – Calculate bandwidth
Let's understand how network bandwidth affects system design.

Assume:
Peak redirect traffic = 5,787 requests/second

Average response size = 1 KB


For simplicity, assume 1 KB is the total response payload.
\[
5787 \times 1KB = 5787KB/sec
\]

Approximately 5.65 MB/sec.

Convert to Mbps:
\[
5.65 \times 8 = 45.2 Mbps
\]

This is only application response payload bandwidth.

Actual network capacity must additionally account for:
- Incoming request payloads.
- HTTP headers.
- TLS overhead.
- Network protocol overhead.
- Connection management.
- Monitoring and inter-service traffic.
- Traffic bursts.
Also, remember that a URL Shortener returns a redirect response. The destination website's content is not served by our application.
===============================================================================================
10. Step 9 – Estimate application instances
Suppose load testing establishes that one Spring Boot pod can handle 500 requests per second while meeting our latency target.

Our estimated peak traffic is:
\[
6019\ QPS
\]

Required pods:
\[
\frac{6019}{500}=12.04
\]

We need at least 13 pods under this simplified assumption.

Now add 30% headroom:
\[
13 \times 1.3=16.9
\]

Therefore, we would provision approximately 17 pods.

But there is another important question.

What if three pods fail simultaneously?

We should plan capacity for failure scenarios too.

For example, if we want 30% headroom even after losing three pods, we need to provision enough capacity such that the remaining pods can still handle the target load.

This is why production sizing should include N-1 or other appropriate failure-capacity planning, not just normal traffic.

Never calculate pod counts using CPU alone. Validate throughput, P99 latency, memory, connection pools, downstream limits and failure behavior through load testing.
===============================================================================================
11. Step 10 – Put everything together
Let's consolidate our calculations.
Parameter	Estimated value
Registered users	10 million
Daily active users	2 million
URL creations/day	4 million
Redirects/day	100 million
Average total QPS	1,204
Peak total QPS	6,019
Peak creation QPS	232
Peak redirect QPS	5,787
Three-year raw database storage	2.19 TB
Redis estimated capacity	12.5 GB
Application pods	17
These are our initial estimates, not final production sizing. Each needs validation through benchmarking and actual workload measurements.
===============================================================================================
12. How does this influence our architecture?
Now we can make architecture decisions based on our calculations.
Requirement / Observation	Architectural decision
Redirect traffic is much higher than creation traffic	Optimize the read path
5,787 peak redirect QPS	Redis caching
4 million URL creations/day	Efficient ID generation
2.19 TB raw storage over 3 years	Plan database capacity and retention
10 million frequently accessed mappings	Redis capacity planning
6,019 peak total QPS	Horizontal application scaling
High availability	Multiple application instances and database failover
Analytics	Asynchronous Kafka processing
This is the correct relationship between requirement analysis and architecture design.

We are not randomly choosing Redis, Kafka or Kubernetes. We are selecting them based on requirements and workload.
===============================================================================================
13. Important interview concepts: Read/Write Ratio
One more concept before your assignment.

Suppose our system handles:
URL creation = 4 million/day

URL redirects = 100 million/day


Total:
\[
104M
\]

Read percentage:
\[
\frac{100}{104}\times100=96.15\%
\]

Write percentage:
\[
\frac{4}{104}\times100=3.85\%
\]

Our URL Shortener workload
Reads
96.15%

Writes
3.85%


This is a read-heavy workload.

Therefore, our architecture should optimize:
- Read latency.
- Cache hit ratio.
- Database read capacity.
- Network efficiency.
- Read replica utilization where consistency requirements permit.
However, don't forget that even 3.85% writes could be a significant write workload at millions of operations per day.
===============================================================================================
14. Senior Engineer interview exercise
Now I want you to perform capacity estimation yourself.

We'll change the scenario slightly.

Interview question:

Design a URL Shortener with the following requirements:
Registered users:          	20 million
Daily active users:        	5 million
URLs created per user/day: 	3
Redirects per user/day:    	40
Peak traffic multiplier:   	4
Average URL record size:   	600 bytes
Frequently accessed URLs:  	15 million
Average Redis entry size:  	700 bytes
Retention:                 	2 years


Calculate the following:
1. Total URL creations per day.
	5,000,000 * 3 = 15 Million (15,000,000)
2. Total URL redirects per day.
	5,000,000 * 40 = 200 Million (200,000,000)
3. Average creation QPS.
	Query Operations Per Second = 15,000,000 / 86400 = 173.6
4. Average redirect QPS.
	QPS for Redirects = 200,000,000 / 86400 = 2314.81
5. Peak total QPS.
	Peak Traffic = QPS * 4
				173.61+2,314.81=2,488.42
				Now apply the peak multiplier of 4:
				2,488.42 * 4 = 9,953.68
6. Total database storage for two years.
		Avg Record Bytes = 600
			15,000,000 * 730 = 10,950,000,000
That's 10.95 billion records over two years.
		Now calculate storage:
			10,950,000,000 * 600 =6,570,000,000,000 bytes
			Convert to decimal terabytes:	
				6,570,000,000,000*10^12 =6.57 TB
7. Redis raw memory requirement for 15 million URLs.
	15,000,000 * 700 bytes = 10 GB.
8. If one application pod handles 800 RPS, how many pods are required with 25% headroom?
	Given:
	- Peak traffic = 9,953.68 RPS
	- Capacity per pod = 800 RPS
	- Additional capacity headroom = 25%
	First calculate the traffic capacity needed, including headroom:
		9,953.68 * 1.25 = 12,442.1
	Now divide by the capacity per pod:
		12,442.1 * 800=15.55
	We cannot deploy 15.55 pods, so round up.
===============================================================================================
Capacity estimation assignment
8 questions

1. Total URL creations per day
Daily active users × URLs created per user.


2. Total URL redirects per day

Daily active users × redirects per user.


3. Average creation QPS

Creation requests per day ÷ 86,400.


4. Average redirect QPS

Redirect requests per day ÷ 86,400.


5. Peak total QPS

(Average creation QPS + average redirect QPS) × 4.


6. Database storage for two years

Daily creations × 600 bytes × 730 days.


7. Redis raw memory

15 million × 700 bytes.


8. Required application pods

Peak QPS ÷ 800, then add 25% headroom and round up.


Submit calculations
===============================================================================================
15. Additional production scenario
Before we move forward, let's revisit an important distributed-systems problem from our previous lesson.

Your URL Shortener has three Kubernetes pods.
1. User creates URL through Pod 1.
2. Pod 1 saves the record in PostgreSQL.
3. PostgreSQL commits successfully.
4. Pod 1 crashes before populating Redis.
5. User clicks the short URL.
6. Request reaches Pod 3.
7. Pod 3 returns HTTP 404.


What would you change to prevent this?

Think about:
- Transactional outbox pattern.
- Read-after-write consistency.
- Redis cache population.
- PostgreSQL primary versus read replica.
- Idempotency.
We'll discuss this after your calculations because it connects capacity planning with distributed system correctness.
===============================================================================================
What comes after Lesson 2?
Upcoming
HLD Lesson 3 – Load Balancing & API Gateway Architecture
We'll study:
1. L4 vs L7 load balancing.
2. Reverse proxy architecture.
3. NGINX and AWS ALB/NLB.
4. Kubernetes Service and Ingress.
5. Round Robin, Least Connections and IP Hash.
6. Sticky sessions.
7. Health checks and failover.
8. API Gateway versus Load Balancer.
9. Rate limiting and throttling.
10. Production architecture and interview scenarios.
===============================================================================================
HLD Lesson 2 – Capacity Estimation Evaluation
Your answers for Questions 1–4 are correct. The main mistakes are in peak QPS, database storage, Redis memory precision, and application pod sizing.

The important senior-engineer lesson: capacity estimation is not just arithmetic. You must show the assumptions, distinguish average from peak traffic, keep units consistent, and explain what the result means operationally.

4 correct
 4 need correction

1. Evaluation summary
#	Your answer	Evaluation	Correct answer
1	15 million/day	Correct	15 million/day
2	200 million/day	Correct	200 million/day
3	173.6 QPS	Correct	173.61 QPS
4	2,314.81 QPS	Correct	2,314.81 QPS
5	860 million QPS	Incorrect	~9,954 QPS
6	611.88 GB	Incorrect	6.57 TB raw
7	10 GB	Approximate	10.5 GB raw
8	3.11 pods	Incorrect	16 pods*
Assuming 25% additional capacity above the estimated peak traffic and 800 RPS per pod.
2. Detailed correction and ideal calculations
Question 1: Total URL creations per day
Given:
- Daily active users = 5 million
- URLs created per user per day = 3
Calculation:
\[
5,000,000 \times 3 = 15,000,000
\]

Correct
Ideal answer: 15 million URL creations/day.
Question 2: Total URL redirects per day
Given:
- Daily active users = 5 million
- Redirects per user per day = 40
Calculation:
\[
5,000,000 \times 40 = 200,000,000
\]

Correct
Ideal answer: 200 million redirects/day.
Question 3: Average creation QPS
QPS means queries or requests per second.

There are 86,400 seconds in one day.
\[
\frac{15,000,000}{86,400}=173.61
\]

Correct
Ideal answer: Approximately 174 creation requests/second.
Question 4: Average redirect QPS
\[
\frac{200,000,000}{86,400}=2,314.81
\]

Correct
Ideal answer: Approximately 2,315 redirect requests/second.
Question 5: Peak total QPS
Incorrect – important correction
You answered 860 million. The key mistake is that you need to calculate peak requests per second, not peak requests per day.

First calculate average total QPS:
\[
173.61+2,314.81=2,488.42
\]

Now apply the peak multiplier of 4:
\[
2,488.42 \times 4 = 9,953.68
\]

Correct answer: ~9,954 QPS
Breakdown:
Traffic type	Average QPS	Peak QPS
URL creation	173.61	694.44
URL redirects	2,314.81	9,259.24
Total	2,488.42	9,953.68
Senior engineer insight: Don't just say the system handles 9,954 QPS. State that approximately 93% of peak traffic is redirect traffic. This tells us where to focus performance engineering: Redis caching, efficient redirect handling, and database read protection.
Question 6: Database storage for two years
Incorrect – significant underestimation
Given:
- URL creations/day = 15 million
- Average record size = 600 bytes
- Retention = 2 years = 730 days
First calculate total records:
\[
15,000,000 \times 730
=10,950,000,000
\]

That's 10.95 billion records over two years.

Now calculate storage:
\[
10,950,000,000 \times 600
=6,570,000,000,000\ bytes
\]

Convert to decimal terabytes:
\[
\frac{6,570,000,000,000}{10^{12}}
=6.57\ TB
\]

Correct answer: 6.57 TB raw
In binary units, that's approximately 5.98 TiB.

Your answer of 611.88 GB is significantly lower than the calculated raw storage requirement.

Important production consideration:

6.57 TB is only the logical record storage estimate. Actual PostgreSQL disk provisioning must also account for:
- Primary-key and secondary indexes.
- Row and page overhead.
- WAL generation and retention.
- Replicas.
- Backups and point-in-time recovery.
- Temporary space for maintenance and index creation.
Don't simply multiply 6.57 TB by an arbitrary factor and call it the production requirement. Estimate each component based on the schema, indexing strategy, workload and backup policy.
Question 7: Redis raw memory
Given:
- Frequently accessed URLs = 15 million
- Average Redis entry size = 700 bytes
Calculation:
\[
15,000,000 \times 700
=10,500,000,000\ bytes
\]

\[
=10.5\ GB
\]

Correct answer: 10.5 GB raw
Your answer of 10 GB is close, but you should retain the exact calculation.

In binary units, 10.5 GB is approximately 9.78 GiB.

Production consideration: Actual Redis memory usage will be higher because of:
- Key and value object overhead.
- Redis data structures.
- Allocator fragmentation.
- Replication.
- Persistence requirements.
- Operational memory headroom.
Also, 15 million frequently accessed URLs should be treated as a cache working-set assumption. You should validate whether all 15 million entries actually fit and remain useful in the cache.
Question 8: Required application pods
Incorrect
Given:
- Peak traffic = 9,953.68 RPS
- Capacity per pod = 800 RPS
- Additional capacity headroom = 25%
First calculate the traffic capacity needed, including headroom:
\[
9,953.68 \times 1.25=12,442.1
\]

Now divide by the capacity per pod:
\[
\frac{12,442.1}{800}=15.55
\]

We cannot deploy 15.55 pods, so round up.
Correct answer: 16 pods
Important distinction: This assumes 800 RPS is the sustainable capacity per pod and the 25% means 25% extra capacity above peak demand.

If 800 RPS is the maximum tested capacity and you want to keep each pod at or below 75% utilization, the calculation changes:
\[
\frac{9,953.68}{800 \times 0.75}
=16.59
\]

You would then need 17 pods.

For a real production deployment, I would also check whether the remaining pods can handle traffic after one or more pods fail. Pod count alone does not establish high availability.
3. Ideal senior engineer answer – interview format
This is how I would present the entire exercise in an HLD interview:
Metric	Estimated capacity
Daily URL creations	15 million
Daily redirects	200 million
Average creation QPS	174
Average redirect QPS	2,315
Average total QPS	2,488
Peak creation QPS	695
Peak redirect QPS	9,259
Peak total QPS	9,954
Two-year logical DB storage	6.57 TB
Redis raw memory	10.5 GB
Application pods with 25% extra capacity	16
A strong senior-level explanation would be:
This is a read-heavy system, with approximately 200 million redirects and 15 million URL creations per day. The average traffic is around 2,488 requests per second, and assuming a peak multiplier of four, the system must support approximately 9,954 requests per second.

Redirect traffic accounts for the majority of the workload, so I would optimize the redirect path using Redis cache-aside and efficient database access.

Based on an average logical record size of 600 bytes and a two-year retention period, the URL data requires approximately 6.57 TB of raw logical storage, excluding indexes, WAL, replicas and backups.

The Redis working set requires approximately 10.5 GB of raw memory, excluding Redis overhead and replication.

Assuming each application pod can sustainably process 800 RPS, I would initially estimate 16 pods with 25% additional capacity. I would validate this through load testing, including P95/P99 latency, CPU, memory, database connection utilization and Redis throughput.

I would also consider separating redirect and URL creation workloads into independently scalable services.

4. What I expect you to understand as a Senior Engineer
These are the important distinctions to remember:
Concept	What you must understand
Daily traffic vs QPS	Requests/day must be divided by 86,400
Average vs peak	Peak multiplier applies to QPS
GB vs GiB	Decimal and binary units are different
Raw vs provisioned storage	Indexes, overhead, WAL and backups matter
Redis memory	Entry size is not necessarily actual allocated memory
Pod capacity	Use measured sustainable RPS, not theoretical maximum
Headroom	Define whether it means extra capacity or a utilization ceiling
Read-heavy architecture	Redirect path deserves more performance attention
5. Your next interview challenge
Before we move to Lesson 3, I want you to solve this production-design scenario.

Your URL Shortener is deployed on Kubernetes with:
- 16 application pods.
- PostgreSQL primary and two read replicas.
- Redis cluster.
- 9,954 peak QPS.
- 93% redirect traffic.
Scenario: Suddenly, one read replica becomes unavailable, Redis experiences high latency, and redirect traffic increases to 15,000 QPS.

Explain:
1. What happens to incoming redirect requests?
2. How should the application handle Redis timeouts?
3. Should all cache misses go to PostgreSQL primary?
4. How do you prevent PostgreSQL from getting overwhelmed?
5. How would you scale the application pods?
6. What metrics and alerts would you monitor?
This scenario tests whether you can move beyond calculating capacity and actually design a system that survives production failures.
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