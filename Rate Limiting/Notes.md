===============================================================================================
1. Rate-limiting algorithms
===============================================================================================
1. Rate-limiting algorithms
There are five commonly used algorithms.
Algorithm				How it works										Best suited for
Fixed Window Counter	Counts requests within a fixed time window			Simple API limits
Sliding Window Log		Stores timestamps of requests						Accurate rate limiting
Sliding Window 			Counter	Combines two adjacent windows				Efficient approximate limiting
Token Bucket			Tokens are replenished over time					Allowing short bursts
Leaky Bucket			Processes requests at a controlled rate				Smoothing traffic

Let's understand each with examples.
===============================================================================================
2. Fixed Window Counter
This is the simplest algorithm.

Suppose your requirement is:
- Maximum 10 requests per user.
- Time window: 1 minute.
The algorithm maintains a counter for each user.

Example

User 1001 sends requests:
Time	Request	Counter	Result
10:00:05	1	1	Allow
10:00:10	2	2	Allow
10:00:15	3	3	Allow
10:00:20	4	4	Allow
10:00:30	10	10	Allow
10:00:40	11	11	Reject
10:01:01	12	1	Allow
At the start of the next minute, the counter resets.
Internal working
Fixed 60-second window
10:00:00

10:01:00

10 allowed

11th rejected

Counter resets at the next window boundary.

Java + Redis implementation
Redis stores a counter.
Key: rate_limit:user:1001
Value: 5
TTL: 60 seconds


Spring Boot service:
@Service
public class FixedWindowRateLimiter {

    private final StringRedisTemplate redisTemplate;

    public FixedWindowRateLimiter(
            StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean allowRequest(
            String userId,
            int maxRequests,
            int windowSeconds) {

        String key = "rate_limit:user:" + userId;

        Long count = redisTemplate.opsForValue()
                .increment(key);

        if (count != null && count == 1) {
            redisTemplate.expire(
                    key,
                    Duration.ofSeconds(windowSeconds));
        }

        return count != null && count <= maxRequests;
    }
}


Usage:
boolean allowed =
    limiter.allowRequest("1001", 10, 60);

if (!allowed) {
    throw new ResponseStatusException(
        HttpStatus.TOO_MANY_REQUESTS,
        "Rate limit exceeded");
}


Important production issue: The increment and expiry operations above are separate Redis commands. If the application crashes between them, the key may remain without an expiry. Also, concurrent operations need atomic treatment. We will address this when discussing production implementation.
===============================================================================================
3. Sliding Window Log
This solves an important problem in Fixed Window Counter.
Problem with Fixed Window
Suppose the limit is 10 requests per minute.

A user sends:
- 10 requests at 10:00:59.
- Another 10 requests at 10:01:01.
The system allows 20 requests within approximately 2 seconds!

This happens because the counter resets at the minute boundary.
How Sliding Window Log works
Instead of maintaining just a counter, Redis stores the timestamp of every request.

Example:
User: 1001
Limit: 10 requests
Window: 60 seconds

Redis Sorted Set:

10:00:05
10:00:10
10:00:15
10:00:20
10:00:25
10:00:30
10:00:35
10:00:40
10:00:45
10:00:50


When a new request arrives at 10:00:55:
1. Remove timestamps older than the last 60 seconds.
2. Count remaining timestamps.
3. If count is less than 10, allow the request.
4. Otherwise reject it.
5. Add the current request timestamp if allowed.
Sliding window: 60 seconds
Now - 60 sec

Now

10 requests
11th rejected

Every request is evaluated against the immediately preceding 60 seconds, not a fixed clock minute.

Redis implementation using Lua
For production, use a Redis Sorted Set and Lua script so that removing old requests, counting and adding a new request happen atomically.
-- KEYS[1] = rate limit key
-- ARGV[1] = window in milliseconds
-- ARGV[2] = maximum requests
-- ARGV[3] = unique request ID

local time = redis.call('TIME')
local now = time[1] * 1000 + math.floor(time[2] / 1000)

local window = tonumber(ARGV[1])
local limit = tonumber(ARGV[2])
local requestId = ARGV[3]

local windowStart = now - window

-- Remove expired request timestamps
redis.call(
    'ZREMRANGEBYSCORE',
    KEYS[1],
    '-inf',
    windowStart
)

-- Count requests in the current window
local count = redis.call('ZCARD', KEYS[1])

if count >= limit then
    return {0, count}
end

-- Record the new request
redis.call(
    'ZADD',
    KEYS[1],
    now,
    tostring(now) .. ':' .. requestId
)

redis.call('PEXPIRE', KEYS[1], window)

return {1, count + 1}


Java invokes this script using Spring Data Redis's DefaultRedisScript.

Advantages:
- Accurate rolling-window enforcement.
- No fixed-window boundary burst.
- Atomic operations through Redis Lua.
Disadvantages:
- Stores individual request timestamps.
- Higher Redis memory consumption.
- More expensive than a simple counter.
This is useful when precise request limits matter, but I wouldn't necessarily use it for every API.
===============================================================================================
4. Sliding Window Counter
This algorithm gives you a compromise between Fixed Window and Sliding Window Log.

It uses two counters:
- Previous window counter.
- Current window counter.
It calculates an estimated request count based on how much of the previous window overlaps the current sliding window.
Example
Configuration:
Maximum requests = 100
Window = 60 seconds


Suppose:
Previous window count = 80
Current window count  = 30

Current window elapsed = 15 seconds
Current window remaining = 45 seconds


The previous window's contribution is weighted by the remaining portion.

Formula:
\[
EstimatedCount =
PreviousCount \times \frac{RemainingTime}{Window}
+ CurrentCount
\]

Therefore:
\[
=80\times\frac{45}{60}+30
\]

\[
=60+30=90
\]

Allow request
 because 90 is below 100.

If another 11 requests arrive, the estimated count becomes 101, so the next request is rejected.
Java implementation
public boolean allowRequest(
        long previousCount,
        long currentCount,
        double elapsedSeconds,
        long limit,
        double windowSeconds) {

    double previousWeight =
            (windowSeconds - elapsedSeconds)
            / windowSeconds;

    double estimatedCount =
            previousCount * previousWeight
            + currentCount;

    return estimatedCount < limit;
}


This is the calculation logic only. In production, the two counters and window boundaries must be maintained atomically in Redis.

Advantages:
- Much less memory than Sliding Window Log.
- Better handling of window-boundary bursts.
- Efficient for high-volume APIs.
Disadvantages:
- Approximate rather than exact.
- Needs careful handling of window transitions.
===============================================================================================
5. Token Bucket Algorithm
My recommendation for your API
This algorithm is widely used in API rate limiting.

Imagine a bucket containing tokens.
- Bucket capacity = 10 tokens.
- Each request consumes 1 token.
- Tokens are replenished over time.
- If no tokens are available, reject the request.
Example
Configuration:
Bucket capacity = 10 tokens
Refill rate = 2 tokens / second
Request cost = 1 token


Initial bucket:
Token bucket
10 / 10
Full

Each green block represents one available token.

Suppose a user sends 8 requests immediately.
After 8 requests
2 / 10
2 remaining


Now the user sends another 3 requests immediately.
- Request 9: Allowed.
- Request 10: Allowed.
- Request 11: Rejected.
After one second, 2 new tokens are replenished.

The user can now make 2 more requests.
Formula
\[
Tokens =
\min(Capacity,\ PreviousTokens + RefillRate \times ElapsedTime)
\]

If:
\[
Tokens \ge RequestCost
\]

Allow the request and subtract its cost.

Otherwise reject it.
Java + Redis implementation
For a distributed application, maintain the bucket in Redis.

Redis Hash:
Key: rate_limit:token_bucket:user:1001

tokens = 5
last_refill = 1797930000000


The following Lua script performs the refill, check and deduction atomically.
-- KEYS[1] = bucket key
-- ARGV[1] = capacity
-- ARGV[2] = refill rate per second
-- ARGV[3] = request cost

local capacity = tonumber(ARGV[1])
local refillRate = tonumber(ARGV[2])
local cost = tonumber(ARGV[3])

-- Use Redis server time
local time = redis.call('TIME')
local now = time[1] * 1000 + math.floor(time[2] / 1000)

local tokens = tonumber(
    redis.call('HGET', KEYS[1], 'tokens')
)

local lastRefill = tonumber(
    redis.call('HGET', KEYS[1], 'last_refill')
)

if not tokens then
    tokens = capacity
    lastRefill = now
end

-- Calculate elapsed time
local elapsed = math.max(0, now - lastRefill) / 1000

-- Refill tokens
tokens = math.min(
    capacity,
    tokens + elapsed * refillRate
)

local allowed = 0

if tokens >= cost then
    tokens = tokens - cost
    allowed = 1
end

-- Update Redis
redis.call(
    'HSET',
    KEYS[1],
    'tokens', tokens,
    'last_refill', now
)

-- Keep the bucket alive
redis.call('EXPIRE', KEYS[1], math.ceil(capacity / refillRate) + 60)

return {allowed, tokens}


A Java service can invoke this Lua script and interpret the returned values.

Advantages:
- Supports short bursts.
- Controls average request rate.
- Low memory consumption.
- Works well across multiple Spring Boot instances using shared Redis.
Disadvantages:
- More complex than a counter.
- Requires atomic Redis operations.
- Needs careful configuration of capacity and refill rate.
===============================================================================================
6. Leaky Bucket Algorithm
This algorithm is slightly different.

Imagine water entering a bucket through a pipe and leaving through a small hole at a fixed rate.

Incoming requests are queued, and requests are processed at a controlled rate.

Example:
Incoming requests: 100 per second

Processing rate: 10 per second

Queue capacity: 50


Incoming requests
100 / sec

Request queue

Maximum 50 pending requests

Controlled processing
10 / sec


If 50 requests are already waiting, additional requests are rejected.

This is useful for smoothing traffic to downstream systems.

For your betting application, you could use this for background processing, reporting or downstream integrations. I would not queue a bet-placement request and later execute it without a fresh validation of odds, market status, balance and user intent.
7. Comparison of all five algorithms
Feature	Fixed Window	Sliding Log	Sliding Counter	Token Bucket	Leaky Bucket
Accuracy	Medium	High	Approximate	High	High
Memory	Low	High	Low	Low	Medium
Allows bursts	Yes	No, beyond limit	Limited	Yes	No
Redis implementation	Easy	Moderate	Moderate	Moderate	Moderate
Best use	Simple APIs	Strict limits	High-volume APIs	General APIs	Traffic smoothing
===============================================================================================
Feature	Fixed Window	Sliding Log	Sliding Counter	Token Bucket	Leaky Bucket
Accuracy	Medium	High	Approximate	High	High
Memory	Low	High	Low	Low	Medium
Allows bursts	Yes	No, beyond limit	Limited	Yes	No
Redis implementation	Easy	Moderate	Moderate	Moderate	Moderate
Best use	Simple APIs	Strict limits	High-volume APIs	General APIs	Traffic smoothing
8. What I recommend for your betting application
I would not use the same rate limit for every endpoint.

Consider this configuration as an illustrative starting point, to be tuned using actual traffic.
API	Algorithm	Example policy
Add basket selection	Token Bucket	Capacity 10, refill 2/sec
Remove basket selection	Token Bucket	Capacity 10, refill 2/sec
View basket	Sliding Window Counter	60 requests/min
Place bet	Token Bucket	Capacity 3, refill 1/2 sec
Login	Fixed Window	5 attempts/min
Account APIs	Sliding Window Counter	100 requests/min
These are traffic-control examples, not recommended betting limits or gambling-policy rules. Bet-placement limits should be aligned with your business requirements.
===============================================================================================
9. How to implement this in your Spring Boot architecture
Suppose you have three application instances running in Kubernetes.
                  Client / Script
                         |
                         v
                    Load Balancer
                         |
             +-----------+-----------+
             |           |           |
             v           v           v
          Spring       Spring      Spring
          Boot 1       Boot 2      Boot 3
             |           |           |
             +-----------+-----------+
                         |
                         v
                    Redis Cluster
                         |
              Shared Rate Limit State


Why Redis?

Imagine the following situation:
- Request 1 goes to Spring Boot instance 1.
- Request 2 goes to Spring Boot instance 2.
- Request 3 goes to Spring Boot instance 3.
If each instance maintains its own Java counter, all three might independently allow the maximum number of requests.

Redis provides a shared counter or token bucket.

The atomic Lua scripts ensure concurrent requests cannot incorrectly consume the same available tokens.
Java integration example
For the Token Bucket implementation, you can invoke the Lua script through Spring Data Redis:
@Service
public class TokenBucketRateLimiter {

    private final StringRedisTemplate redisTemplate;

    private final RedisScript<List> script;

    public TokenBucketRateLimiter(
            StringRedisTemplate redisTemplate) {

        this.redisTemplate = redisTemplate;

        this.script = new DefaultRedisScript<>(
            LUA_SCRIPT,
            List.class
        );
    }

    public boolean allowRequest(
            String userId,
            String endpoint,
            int capacity,
            double refillRate,
            int requestCost) {

        String key = "rate_limit:"
                + endpoint + ":"
                + userId;

        List<Long> result = redisTemplate.execute(
            script,
            Collections.singletonList(key),
            String.valueOf(capacity),
            String.valueOf(refillRate),
            String.valueOf(requestCost)
        );

        return result != null
                && result.get(0) == 1;
    }
}


LUA_SCRIPT contains the Token Bucket Lua script from the previous section.

Usage:
boolean allowed = rateLimiter.allowRequest(
    "1001",
    "place-bet",
    3,
    0.5,
    1
);

if (!allowed) {
    throw new ResponseStatusException(
        HttpStatus.TOO_MANY_REQUESTS,
        "Too many requests"
    );
}


The API should return:
HTTP/1.1 429 Too Many Requests
Retry-After: 2


Ideally, calculate Retry-After from the time required to replenish the missing tokens.
===============================================================================================
10. Important: Rate limiting is not enough for bet placement
There are additional validations you should implement independently.

For example:
1. Validate that the user owns the basket.
2. Validate that the selection belongs to an active event.
3. Validate current odds before accepting the bet.
4. Validate available account balance.
5. Implement idempotency to prevent duplicate bet placement.
6. Enforce responsible gambling and account-level limits.
7. Maintain an audit trail of rejected and accepted requests.
A user should not be able to place duplicate bets simply by retrying the same HTTP request.
===============================================================================================
11. My recommendation: What should you learn and implement first?
I suggest this implementation order:
Implementation roadmap
Recommended

Your progress
8/8

[x] Implement Fixed Window Counter using Redis and Lua
[x] Implement Token Bucket using Redis and Lua
[x] Create a Spring Boot RateLimiterService
[x] Integrate rate limiting using OncePerRequestFilter or HandlerInterceptor
[x] Implement separate limits for IP, user and endpoint
[x] Deploy three Spring Boot replicas and test distributed limiting
[x] Run concurrent load tests and validate Redis atomicity
[x] Add monitoring for allowed, rejected and throttled requests

My final recommendation: Start with Token Bucket for your basket and bet APIs. Use Redis as the shared state store, Lua for atomic execution, and a Spring Boot interceptor or filter for enforcement.

Once this works, implement Sliding Window Counter for broader API traffic management.

This gives you a scalable rate-limiting solution that works across multiple Kubernetes Pods without relying on local Java memory.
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