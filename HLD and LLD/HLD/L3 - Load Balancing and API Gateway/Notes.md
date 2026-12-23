===============================================================================================
HLD Lesson 3 – Load Balancing and API Gateway
===============================================================================================
In Lesson 2, we estimated that our URL Shortener needs to handle approximately 9,954 peak requests per second and initially requires around 16 application pods under our stated capacity assumptions.

Now we need to answer a critical architecture question:

How do incoming requests reach the correct application instance, and how do we control, secure, and distribute that traffic?

This is where load balancers and API gateways come in.

By the end of this lesson, you should be able to explain their responsibilities, design a request-routing architecture, handle unhealthy pods, and answer senior-level interview questions about traffic distribution.
===============================================================================================
1. Understand the architecture first

![alt text](architecture.png)

                  Client / Browser
                         |
                         v
                       DNS
                         |
                         v
                  	WAF / Firewall
                         |
                         v
                	Load Balancer
                         |
                         v
                  	API Gateway
                         |
                         v
              	Kubernetes Ingress
                         |
                         v
               	Kubernetes Service
                         |
             +-----------+-----------+
             |           |           |
             v           v           v
           Pod 1       Pod 2       Pod 3
             |           |           |
             +-----------+-----------+
                         |
                   Redis / Database

These components have different responsibilities. They are not interchangeable.
===============================================================================================
2. What is a load balancer?
A load balancer distributes incoming requests across multiple backend servers or application instances.

Imagine you have three Spring Boot application pods:
- Pod 1: processing requests.
- Pod 2: processing requests.
- Pod 3: processing requests.
Without a load balancer, clients might need to know individual pod addresses. That makes scaling and failure handling difficult.

A load balancer provides one stable entry point and distributes requests across available backends.

Example:
                 Incoming requests
                  /    |    \
                 /     |     \
                v      v      v
          +-----------------------+
          |     Load Balancer     |
          +-----------------------+
               |     |     |
               v     v     v
             Pod 1 Pod 2 Pod 3


Instead of every client connecting to a specific pod, the load balancer decides where to send each request.
Why do we need it?
1. Traffic distribution: Avoid sending all requests to one pod.
2. High availability: Stop routing traffic to unhealthy instances.
3. Scalability: Add or remove pods without changing client configuration.
4. Fault tolerance: Continue serving requests when an instance fails.
5. Centralized traffic management: Apply routing and connection policies.
===============================================================================================
3. Types of load balancing
A. Layer 4 load balancing – Transport layer
Layer 4 works primarily with TCP/UDP information, such as:
- Source IP address.
- Destination IP address.
- Source port.
- Destination port.
- Protocol.
It does not need to understand HTTP URLs or application-level paths.

Example:
Client
  |
  | TCP connection
  v
L4 Load Balancer
  |
  +------> Server 1
  |
  +------> Server 2
  |
  +------> Server 3


Typical use cases:
- TCP applications.
- High-throughput network traffic.
- Database connections.
- Applications where HTTP-level routing isn't required.
Examples include AWS Network Load Balancer and HAProxy operating in TCP mode.
B. Layer 7 load balancing – Application layer
Layer 7 understands application protocols such as HTTP and HTTPS.

It can inspect:
- URL path.
- HTTP method.
- HTTP headers.
- Hostname.
- Cookies.
Example:
                   Client
                     |
                     v
              L7 Load Balancer
                     |
           +---------+---------+
           |                   |
           v                   v
     /api/users/*        /api/orders/*
           |                   |
           v                   v
       User Service       Order Service


It can route requests based on application-level information.

Examples:
- /api/users → User Service
- /api/orders → Order Service
- /api/payments → Payment Service
Examples include AWS Application Load Balancer, NGINX and Envoy.
Feature	L4	L7
Layer						Transport			Application
Understands HTTP paths		No					Yes
Routing						IP/port/protocol	URL, host, headers, etc.
Application awareness		Limited				Higher
Typical use					TCP/UDP traffic		HTTP/HTTPS traffic
===============================================================================================
Feature	L4	L7
Layer	Transport	Application
Understands HTTP paths	No	Yes
Routing	IP/port/protocol	URL, host, headers, etc.
Application awareness	Limited	Higher
Typical use	TCP/UDP traffic	HTTP/HTTPS traffic
4. Load-balancing algorithms
A load balancer needs a strategy to decide which backend receives the next request.
A. Round Robin
Requests are distributed sequentially across available servers.
Request 1  ---> Pod 1
Request 2  ---> Pod 2
Request 3  ---> Pod 3
Request 4  ---> Pod 1
Request 5  ---> Pod 2
Request 6  ---> Pod 3


Advantages
- Simple to implement.
- Distributes requests evenly when servers have similar capacity.
Disadvantages
- Doesn't consider current server load.
- A slow or overloaded pod may receive the same number of requests as a healthy pod.
B. Weighted Round Robin
Give each server a weight based on its capacity.

Suppose:
Pod	Weight
Pod 1	5
Pod 2	3
Pod 3	2
Out of every 10 requests:
- Pod 1 receives approximately 5.
- Pod 2 receives approximately 3.
- Pod 3 receives approximately 2.
Useful when backend servers have different processing capacities.
C. Least Connections
Send a new request to the backend with the fewest active connections.

Example:
Pod	Active connections
Pod 1	100
Pod 2	40
Pod 3	70
The next connection goes to Pod 2.

This is useful when connections have significantly different durations.

Important: Least connections doesn't necessarily mean least CPU usage. A pod with fewer connections can still be doing expensive work.
D. Weighted Least Connections
Combines server capacity and active connections.

For example, a server with twice the capacity of another can be allowed to handle more connections.
E. IP Hash
The load balancer calculates a hash using the client's IP address and uses it to select a backend.
Client A ---> Pod 1
Client B ---> Pod 2
Client C ---> Pod 3
Client A ---> Pod 1


This can provide a degree of client affinity, but it does not guarantee session persistence in all circumstances. Backend changes, NAT and hash configuration can affect routing.
Which algorithm would you choose?
For a typical stateless Spring Boot application deployed on Kubernetes:
- Round Robin or a suitable weighted strategy is often sufficient.
- Health checks must remove unhealthy backends.
- Autoscaling should add capacity as traffic increases.
- Avoid depending on a particular pod receiving a user's requests.
For long-lived connections or highly variable request durations, evaluate least-connections or load-aware routing.
===============================================================================================
5. What is a health check?
A health check allows a load balancer or orchestrator to determine whether a backend can receive traffic.

Consider:
Load Balancer
     |
     +---- Pod 1: Healthy
     |
     +---- Pod 2: Healthy
     |
     +---- Pod 3: Unhealthy


The load balancer should stop routing new requests to Pod 3.

There are two important kinds of health checks.

A. Liveness check

Answers:
Is the application process alive, or is it stuck and unable to recover?

In Kubernetes, a failed liveness probe can cause the container to restart.

B. Readiness check

Answers:
Is this application instance ready to receive traffic?

A failed readiness probe removes the pod from normal Service endpoint selection. It does not necessarily restart the container.
Spring Boot implementation
Spring Boot Actuator can expose health endpoints.

For example, add the Actuator dependency and configure Kubernetes probes to use:
management.endpoint.health.probes.enabled=true
management.endpoints.web.exposure.include=health


The probe endpoints are typically:
/actuator/health/liveness
/actuator/health/readiness


Kubernetes configuration:
apiVersion: apps/v1
kind: Deployment
metadata:
  name: url-shortener
spec:
  replicas: 3
  selector:
    matchLabels:
      app: url-shortener
  template:
    metadata:
      labels:
        app: url-shortener
    spec:
      containers:
        - name: url-shortener
          image: url-shortener:1.0
          ports:
            - containerPort: 8080

          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: 8080
            initialDelaySeconds: 30
            periodSeconds: 10

          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: 8080
            initialDelaySeconds: 10
            periodSeconds: 5


Senior-level warning: Don't make liveness depend on PostgreSQL, Redis or Kafka availability. A database outage could otherwise cause Kubernetes to repeatedly restart healthy application processes. Readiness can account for dependencies when the application genuinely cannot serve requests without them, but avoid making every transient dependency issue remove all pods from service.

Also configure graceful shutdown and sufficient termination grace periods so that a pod stops accepting new traffic before it exits.
===============================================================================================
6. What is an API Gateway?
A load balancer primarily distributes traffic. An API Gateway provides a controlled entry point for API traffic and can enforce policies before forwarding requests to backend services.

Think of an API Gateway as a traffic controller for your microservices.

Typical responsibilities:
1. Authentication and authorization.
2. Rate limiting and throttling.
3. Request routing.
4. Request and response transformation.
5. API versioning.
6. TLS termination (depending on architecture).
7. Logging and tracing.
8. CORS handling.
9. Request validation.
10. Sometimes caching.
Example:
                  Mobile App / Browser
                           |
                           v
                     API Gateway
                           |
           +---------------+---------------+
           |               |               |
           v               v               v
      User Service    Order Service    Payment Service
           |               |               |
           v               v               v
        Database         Database         Database


Example using our URL Shortener
Suppose we expose these APIs:
POST   /api/v1/urls
GET    /{shortCode}
DELETE /api/v1/urls/{shortCode}
GET    /api/v1/urls/{shortCode}/analytics


The gateway can route them as follows:
API	Destination
POST /api/v1/urls	URL Creation Service
GET /{shortCode}	Redirect Service
DELETE /api/v1/urls/{shortCode}	URL Management Service
GET /api/v1/urls/{shortCode}/analytics	Analytics Service
The gateway can also apply different rate limits to creation and redirect APIs.

For example:
- URL creation: 10 requests/second per authenticated user.
- Redirects: a much higher limit, with protection against abuse.
- Analytics: stricter limits to protect expensive queries.
These are illustrative limits, not universal production settings.
===============================================================================================
7. Load Balancer vs API Gateway
This is a common senior-engineer interview question.
Capability	Load Balancer	API Gateway
Distribute traffic	Yes	Can, but not its primary purpose
Health-based backend selection	Yes	Depends on implementation
HTTP path routing	L7 load balancer	Yes
Authentication	Limited or integration-dependent	Common responsibility
Rate limiting	Sometimes	Common responsibility
Request transformation	Limited	Common responsibility
API versioning	Possible	Common responsibility
Backend connection management	Yes	Yes
API policies	Limited	Yes
Important distinction: Their capabilities overlap. An L7 load balancer can route by path, terminate TLS and apply some security rules. An API Gateway can also distribute requests. The distinction is about the responsibilities and policy features you need, not an absolute technical boundary.
8. How Kubernetes handles load balancing
Since our application runs on Kubernetes, this is particularly important.

Kubernetes has three relevant concepts:
- Deployment
- Service
- Ingress
A. Deployment
A Deployment maintains the desired number of application pods.
apiVersion: apps/v1
kind: Deployment
metadata:
  name: url-shortener
spec:
  replicas: 3
  selector:
    matchLabels:
      app: url-shortener
  template:
    metadata:
      labels:
        app: url-shortener
    spec:
      containers:
        - name: url-shortener
          image: url-shortener:1.0
          ports:
            - containerPort: 8080


The Deployment ensures that three replicas are maintained.
B. Kubernetes Service
A Service provides a stable network endpoint for a group of pods.
apiVersion: v1
kind: Service
metadata:
  name: url-shortener-service
spec:
  type: ClusterIP
  selector:
    app: url-shortener
  ports:
    - port: 80
      targetPort: 8080


The Service selects pods with this label:
app: url-shortener


Kubernetes maintains the corresponding endpoints and distributes connections to eligible pods.
             url-shortener-service
                       |
              +--------+--------+
              |        |        |
              v        v        v
            Pod 1    Pod 2    Pod 3


A Service does not necessarily distribute every HTTP request independently. Its connection handling and distribution behavior depend on the networking implementation. With persistent HTTP connections, multiple requests can continue over the same connection to one backend.
C. Kubernetes Ingress
Ingress provides HTTP/HTTPS routing rules into the Kubernetes cluster. It requires an Ingress Controller to implement those rules.

Example:
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: url-shortener-ingress
spec:
  ingressClassName: nginx
  rules:
    - host: short.example.com
      http:
        paths:
          - path: /
            pathType: Prefix
            backend:
              service:
                name: url-shortener-service
                port:
                  number: 80


This routes requests for short.example.com to the Kubernetes Service.

Remember:
- Deployment manages pods.
- Service provides stable networking and selects eligible pods.
- Ingress defines external HTTP routing rules.
- Ingress Controller implements those rules.
Ingress is not itself a load balancer implementation.
===============================================================================================
9. How this works in AWS EKS
Let's map this to a realistic AWS architecture.

![alt text](AWS-EKS.png)
A typical architecture:
                Internet
                   |
                   v
             Route 53 (DNS)
                   |
                   v
          AWS Application Load Balancer
                   |
                   v
             Ingress Rules
                   |
                   v
          Kubernetes Service
                   |
          +--------+--------+
          |        |        |
          v        v        v
        Pod 1    Pod 2    Pod 3
          |        |        |
          +--------+--------+
                   |
             Redis / RDS


Some important AWS components:
AWS component	Responsibility
Route 53	DNS resolution
AWS WAF	Web application firewall
ALB	HTTP/HTTPS Layer 7 load balancing
NLB	Layer 4 TCP/UDP load balancing
AWS Load Balancer Controller	Provisions and manages AWS load balancers from Kubernetes resources
EKS Service	Internal service discovery and pod traffic distribution
For example, an ALB can route traffic to Kubernetes workloads using the AWS Load Balancer Controller.

Depending on the chosen target type, the ALB can route to pod IPs directly or to node-level targets. Therefore, don't assume every EKS architecture has exactly the same ALB → Ingress → Service → Pod traffic path.
===============================================================================================
10. Rate limiting and throttling
An API Gateway often protects backend services using rate limiting.

Imagine one user sends 100,000 URL creation requests in a short period.

Without rate limiting:
Malicious Client
       |
       v
  API Gateway
       |
       v
URL Creation Service
       |
       v
  PostgreSQL


The database could become overloaded.

With rate limiting:
Malicious Client
       |
       v
  API Gateway
       |
       v
 Rate Limiter
       |
       +---- Allowed requests ----> Backend
       |
       +---- Excess requests -----> HTTP 429


Common algorithms:
Algorithm		How it works
Fixed Window	Allows N requests within a fixed time window
Sliding Window	Tracks requests over a moving time window
Token Bucket	Requests consume tokens; tokens replenish over time
Leaky Bucket	Processes requests at a controlled rate

Example: Token Bucket
Suppose the limit is 10 requests/second with a bucket capacity of 20.
- Initially, 20 tokens are available.
- Each request consumes one token.
- Tokens replenish at 10 per second.
- When no tokens remain, additional requests are rejected or delayed.
For a distributed application with 16 pods, don't implement user-level rate limits using only an in-memory counter in each pod. Each pod would maintain a separate counter, allowing a user to exceed the intended global limit.

Use a shared rate-limiting mechanism, such as Redis or a gateway's distributed rate-limiting facility.
===============================================================================================
11. Senior-level production scenario
Let's combine everything we learned.

Our URL Shortener currently has:
- 16 application pods.
- Peak traffic of approximately 9,954 RPS.
- PostgreSQL primary and two replicas.
- Redis cluster.
- Kubernetes running on EKS.
Suddenly, traffic increases to 15,000 RPS.

What happens?

Step 1 – Load balancer

Distributes incoming traffic among healthy backend targets.

Step 2 – API Gateway

Applies authentication, rate limiting and routing policies.

Step 3 – Kubernetes

The Service distributes traffic among eligible pods.

Step 4 – HPA

Kubernetes Horizontal Pod Autoscaler can increase pod replicas based on configured metrics.

For example:
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: url-shortener-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: url-shortener
  minReplicas: 16
  maxReplicas: 50
  metrics:
    - type: Resource
      resource:
        name: cpu
        target:
          type: Utilization
          averageUtilization: 65


This is a CPU-based example. In a production system, you might also scale using custom metrics such as requests per second, request queue depth or concurrency.

Step 5 – Protect downstream systems

Scaling application pods does not automatically increase PostgreSQL or Redis capacity.

For example, increasing from 16 to 40 pods could increase database connections and overwhelm PostgreSQL.

You should therefore consider:
- Connection pooling and maximum connection limits.
- Redis throughput and connection limits.
- Database query latency.
- Rate limiting and admission control.
- Cache hit ratio.
- Backpressure and bounded concurrency.
Senior engineer principle: Scale the complete request-processing system, not just the application pods.
===============================================================================================
12. Lesson 3 interview questions
Try answering these without looking up the answers. I will evaluate your reasoning, not just whether you remember definitions.
Your Lesson 3 assessment
0/6 answered

1. What is the difference between Layer 4 and Layer 7 load balancing? Give a practical example of each.
Think about TCP/IP information versus HTTP paths and headers.

2. You have 10 Spring Boot pods. One pod is running but its application is unable to serve requests because its thread pool is exhausted. How should Kubernetes and the load balancer handle it?
Think about readiness, liveness and what each probe actually detects.

3. What is the difference between Kubernetes Deployment, Service and Ingress?
Think about pod lifecycle, stable networking and HTTP routing.

4. You have 16 application pods. Each pod has a local rate limiter allowing 100 requests/second per user. Can you guarantee a global limit of 100 requests/second per user? Why?
Think about how many independent counters exist.

5. Traffic increases from 10,000 to 30,000 RPS. HPA scales from 16 to 40 pods, but PostgreSQL becomes overloaded. Why, and how would you prevent it?
Think about downstream connection pools, cache misses and database capacity.

6. When would you choose AWS ALB instead of NLB? Can you use both in the same architecture?
Think about HTTP routing versus TCP/UDP forwarding.

Submit answers for evaluation
After this, we'll move to HLD Lesson 4 – Database Architecture, covering SQL vs NoSQL, database selection, replication, partitioning, sharding, indexes, consistency and database scaling.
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