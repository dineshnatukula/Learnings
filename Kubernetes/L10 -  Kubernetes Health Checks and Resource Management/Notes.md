===============================================================================================
Lesson 10: Kubernetes Health Checks and Resource Management
In this lesson, we'll learn how Kubernetes determines whether an application is healthy, when it should restart a container, when it should send traffic to a Pod, and how CPU and memory limits affect application performance.

We'll use a Spring Boot microservice as our example, including scenarios relevant to your Kafka consumers and PostgreSQL connections.
===============================================================================================
1. Why do we need health checks?
Imagine your Spring Boot application is running inside a Kubernetes Pod.

The Pod status is Running, but internally:
- The application might be deadlocked.
- The HTTP server might not have started.
- The application might be unable to connect to PostgreSQL.
- The application might be running but unable to process requests.
- The application might be taking a long time to initialize.

Does Running mean healthy?
No. Kubernetes needs application-level health checks.

Kubernetes provides three important probes:

Liveness Probe
Is the application still alive, or should Kubernetes restart it?

Readiness Probe
Is the application ready to receive traffic?

Startup Probe
Has the application completed its initial startup?

![alt text](probes.png)
===============================================================================================
2. Liveness Probe
The liveness probe checks whether the application is still functioning.

Imagine your application becomes deadlocked:
				Kubernetes Pod
					|
					v
				Spring Boot App
					|
					v
				Deadlocked
					|
					v
				Liveness Probe
					|
					v
				Failure
					|
					v
				Kubelet restarts
				container

When the liveness probe fails enough times, Kubernetes restarts the container.

Example: HTTP liveness probe

apiVersion: v1
kind: Pod
metadata:
  name: liveness-demo
spec:
  containers:
    - name: nginx
      image: nginx:1.27
      ports:
        - containerPort: 80
      livenessProbe:
        httpGet:
          path: /
          port: 80
          scheme: HTTP
        initialDelaySeconds: 10
        periodSeconds: 5
        timeoutSeconds: 2
        failureThreshold: 3

Important parameters:
Parameter				Meaning
initialDelaySeconds		Delay before probing begins
periodSeconds			Time between probes
timeoutSeconds			Maximum time allowed for a probe
failureThreshold		Consecutive failures before action
successThreshold		Consecutive successes required to recover; for liveness it must be 1

Apply:
kubectl apply -f liveness-pod.yaml

Check:
kubectl get pods
kubectl describe pod liveness-demo

Look for probe events and container restart counts.

What happens internally?
1. Kubelet manages the probe.
2. It sends an HTTP request to the container's configured endpoint.
3. If the probe fails repeatedly, kubelet marks the container for restart.
4. The container runtime stops and restarts the container according to the Pod's restart policy.

Important: A failed liveness probe does not directly delete the Pod. It triggers a container restart.
===============================================================================================
3. Readiness Probe
The readiness probe checks whether the application can receive traffic.

Consider a Deployment with three replicas.

                  Service
                     |
           +---------+---------+
           |         |         |
           v         v         v
         Pod 1     Pod 2     Pod 3
           |         |         |
         Ready     Failed    Ready
           |         |         |
           +---------+---------+
                     |
             Traffic goes to
             Pod 1 and Pod 3

If Pod 2 fails its readiness probe:
- Kubernetes marks the Pod as not ready.
- It is removed from the ready backend endpoints of the Service.
- The Pod is not necessarily restarted.
- When it becomes ready again, it can receive traffic.

Example

apiVersion: v1
kind: Pod
metadata:
  name: readiness-demo
  labels:
    app: readiness-demo
spec:
  containers:
    - name: nginx
      image: nginx:1.27
      ports:
        - containerPort: 80
      readinessProbe:
        httpGet:
          path: /
          port: 80
        initialDelaySeconds: 5
        periodSeconds: 5
        timeoutSeconds: 2
        failureThreshold: 3

Apply:
kubectl apply -f readiness-pod.yaml

Check:
kubectl get pods

You may see:
NAME             READY   STATUS
readiness-demo   1/1     Running

Key difference between Liveness and Readiness

Liveness												Readiness
Determines whether container needs restarting			Determines whether Pod should receive traffic
Failure can restart container							Failure removes Pod from ready Service endpoints
Used to detect unrecoverable application failure		Used to detect temporary unavailability
===============================================================================================
4. Startup Probe
What if your Spring Boot application takes 90 seconds to start?

For example:
- Loading application configuration.
- Connecting to PostgreSQL.
- Initializing caches.
- Loading rule definitions.
- Initializing Kafka consumers.

If liveness starts too early, Kubernetes might restart the application before it finishes startup.
Startup probes solve this problem.

Architecture:
               Pod starts
                   |
                   v
			Startup Probe
                   |
          +--------+--------+
          |                 |
        Failed            Success
          |                 |
     Retry probe       Startup complete
          |                 |
   Threshold reached        |
          |                 v
     Restart container   Liveness and
                         Readiness probes
                         become active

YAML example

apiVersion: v1
kind: Pod
metadata:
  name: startup-demo
spec:
  containers:
    - name: nginx
      image: nginx:1.27

      startupProbe:
        httpGet:
          path: /
          port: 80
        periodSeconds: 5
        failureThreshold: 30

      livenessProbe:
        httpGet:
          path: /
          port: 80
        periodSeconds: 10
        failureThreshold: 3

      readinessProbe:
        httpGet:
          path: /
          port: 80
        periodSeconds: 5
        failureThreshold: 3

Here:
- Startup probe gets up to 30 failures.
- It checks every 5 seconds.
- The approximate startup allowance is 150 seconds.
- Liveness and readiness checks are held back until startup succeeds.

This gives the application enough time to initialize.
===============================================================================================
5. Types of probes

Kubernetes supports three common probe mechanisms.
Probe type			How it works
httpGet				Sends an HTTP request to an endpoint
tcpSocket			Checks whether a TCP connection can be established
exec				Executes a command inside the container

HTTP example
readinessProbe:
  httpGet:
    path: /actuator/health/readiness
    port: 8080


TCP example
livenessProbe:
  tcpSocket:
    port: 8080


Exec example
livenessProbe:
  exec:
    command:
      - sh
      - -c
      - "test -f /tmp/application-healthy"


For Spring Boot applications, HTTP probes using Actuator health endpoints are commonly useful.
===============================================================================================
6. Spring Boot integration
For a Spring Boot application, add the Actuator dependency:

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>

In application.properties:
management.endpoints.web.exposure.include=health
management.endpoint.health.probes.enabled=true

This enables Kubernetes-oriented health groups.

Typical endpoints:
/actuator/health
/actuator/health/liveness
/actuator/health/readiness

Kubernetes probe	Spring Boot endpoint
Liveness			/actuator/health/liveness
Readiness			/actuator/health/readiness

Production recommendation: Be careful about including external dependencies such as PostgreSQL or Kafka in liveness checks. A temporary database outage should not cause every application instance to restart repeatedly.

Readiness may include dependency availability when the application genuinely cannot serve requests without that dependency. Design the health indicators according to the service's actual behavior.
===============================================================================================
Part 2: CPU and Memory Management
7. Why do we need resource requests and limits?
Imagine you have 10 Pods running on one Kubernetes node.

Each application consumes CPU and memory.

If Kubernetes doesn't have resource requirements, it cannot make informed scheduling decisions based on those declared requirements.

Kubernetes provides:
- CPU requests
- CPU limits
- Memory requests
- Memory limits

Example
resources:
  requests:
    cpu: "250m"
    memory: "256Mi"
  limits:
    cpu: "500m"
    memory: "512Mi"

Let's understand each one.
Resource	Request		Limit
CPU			250m		500m
Memory		256Mi		512Mi

What does 250m CPU mean?
CPU is measured in cores.
1000m = 1 CPU core
500m  = 0.5 CPU core
250m  = 0.25 CPU core
100m  = 0.1 CPU core

For memory:
256Mi = 256 Mebibytes
512Mi = 512 Mebibytes
1Gi   = 1024 Mebibytes


Notes:
Mebibyte (MiB) is a unit used to measure digital storage or memory, such as RAM, database storage, backup sizes and file sizes.

1 Mebibyte = 1,048,576 bytes (1024 × 1024).
MiB vs MB
They are slightly different:
Unit	Size in bytes
1 KB	1,000 bytes
1 KiB	1,024 bytes
1 MB	1,000,000 bytes
1 MiB	1,048,576 bytes
1 GiB	1,073,741,824 bytes

Quick conversion
MiB	Approx. MB
100 MiB	104.86 MB
512 MiB	536.87 MB
1,024 MiB	1,073.74 MB
2,048 MiB	2,147.48 MB

Why does AWS use MiB?
In AWS RDS, EC2, CloudWatch and other services, you may see MiB when measuring:
- Database memory usage.
- Freeable memory.
- Read/write throughput.
- Memory allocated to processes.
- Backup and storage metrics.
Easy way to remember:
- MB = 1,000,000 bytes (decimal).
- MiB = 1,048,576 bytes (binary).
For example, if AWS reports 2,048 MiB of memory, that's exactly 2 GiB.
===============================================================================================
8. CPU Requests vs CPU Limits

CPU Request
A CPU request tells the Kubernetes scheduler how much CPU capacity to reserve for scheduling purposes.

Example:
resources:
  requests:
    cpu: "250m"

Suppose a node has 4 CPUs available.
Node CPU Capacity: 4 cores

Pod 1 request: 500m
Pod 2 request: 500m
Pod 3 request: 1000m
Pod 4 request: 1000m

Total requested: 3 cores

The scheduler considers requests when deciding whether the node can accommodate a Pod.

Important: A request is not a guaranteed exclusive CPU reservation. It is used for scheduling and influences CPU shares.

CPU Limit
A CPU limit sets the maximum CPU time a container can consume.
Example:
resources:
  limits:
    cpu: "500m"

If the application attempts to use more than its CPU limit, the Linux CPU control mechanisms throttle it.
Application wants 900m CPU
          |
          v
Configured limit: 500m
          |
          v
CPU throttling
          |
          v
Application gets limited CPU time


This can increase application latency.
Production scenario
Suppose your Kafka consumer normally needs 300m CPU but occasionally needs 800m.

If its CPU limit is 500m, it may be throttled during peak processing.

Possible symptoms:
- Increased Kafka consumer lag.
- Increased request latency.
- Slow background processing.
- Increased CPU throttling metrics.
This is why CPU limits need to be selected based on actual workload behavior.
===============================================================================================
9. Memory Requests vs Memory Limits

Memory behaves differently from CPU.

Memory Request
A memory request helps the scheduler decide whether a node has sufficient capacity for the Pod.

Example:
resources:
  requests:
    memory: "512Mi"

Memory Limit
A memory limit sets the maximum memory that a container can use.

Example:
resources:
  limits:
    memory: "1Gi"

If the container exceeds the memory limit, the Linux kernel may terminate a process in that container due to an out-of-memory condition.

Kubernetes commonly reports:
Reason: OOMKilled
Exit Code: 137

Architecture
          Application Container
                    |
                    v
             Memory Usage
                    |
          +---------+---------+
          |                   |
       Within limit        Exceeds limit
          |                   |
          v                   v
       Running             OOM Killer
                              |
                              v
                         Process killed
                              |
                              v
                        Container exits
                              |
                              v
                       Kubelet may restart
                         the container


Important: Exit code 137 means the process received SIGKILL. OOMKilled is a common explanation, but verify the container's termination reason rather than assuming every 137 is an OOM event.
Example
resources:
  requests:
    memory: "512Mi"
  limits:
    memory: "1Gi"


If the application consumes 1.2Gi, it exceeds its limit and can be killed.

For JVM applications, remember that container memory usage includes more than Java heap:
- Java heap
- Metaspace
- Thread stacks
- Direct buffers
- Native libraries
- JVM and other process overhead
This is particularly important for your Spring Boot services.
===============================================================================================
10. What happens when a Pod has no resource requests or limits?
Consider three situations:
Configuration	Behavior
No requests or limits	Scheduler has no declared resource request for that container; no container-level limit is set
Requests only	Scheduler considers the requested capacity, but there is no container-level cap from a limit
Requests and limits	Scheduler considers requests; runtime enforces limits

Kubernetes can also apply default requests and limits through a LimitRange in a namespace.
===============================================================================================
11. QoS Classes — Guaranteed, Burstable, BestEffort
Kubernetes assigns every Pod a Quality of Service (QoS) class based on container resource requests and limits.

Guaranteed
Highest priority

CPU and memory requests equal their limits for every container.
requests:
  cpu: "500m"
  memory: "512Mi"
limits:
  cpu: "500m"
  memory: "512Mi"


Burstable
Intermediate

At least one container has a request or limit, but the Pod does not meet Guaranteed criteria.
requests:
  cpu: "250m"
  memory: "256Mi"
limits:
  cpu: "500m"
  memory: "512Mi"


BestEffort
Lowest priority

No container in the Pod has CPU or memory requests or limits.

During node memory pressure, QoS class influences eviction priority. BestEffort Pods are generally considered before Burstable and Guaranteed Pods, but actual eviction decisions also consider usage relative to requests and other factors.

Check a Pod's QoS class:
kubectl get pod POD_NAME -o jsonpath='{.status.qosClass}'
===============================================================================================
12. How to troubleshoot resource issues
These are important commands for production debugging.

Check Pod resource usage
kubectl top pods


For a particular namespace:
kubectl top pods -n production


For nodes:
kubectl top nodes


These commands require a functioning Metrics Server.
Check resource configuration
kubectl describe pod POD_NAME


Look for:
Requests:
  cpu:     250m
  memory:  256Mi

Limits:
  cpu:     500m
  memory:  512Mi


Check restart count
kubectl get pods


Check container termination details
kubectl describe pod POD_NAME


Look for:
Last State:
  Terminated:
    Reason: OOMKilled
    Exit Code: 137


Check previous container logs
kubectl logs POD_NAME --previous


This is useful when a container restarts and you need to inspect the previous instance's logs.
Check events
kubectl get events --sort-by=.metadata.creationTimestamp
===============================================================================================
Part 3: Production architecture
Consider your fraud evaluation microservice deployed in AWS EKS.
                    AWS EKS Cluster
                           |
                     Deployment
                           |
                    ReplicaSet
                           |
              +------------+------------+
              |            |            |
              v            v            v
           Pod 1         Pod 2         Pod 3
              |            |            |
          Spring Boot  Spring Boot  Spring Boot
              |            |            |
          Liveness     Liveness     Liveness
          Readiness    Readiness    Readiness
          Startup      Startup      Startup
              |            |            |
              +------------+------------+
                           |
                    Resource Management
                           |
                  CPU Requests / Limits
                  Memory Requests / Limits
                           |
                  Scheduler / Kubelet
                           |
                 Container Runtime


In production, monitoring should capture:
- Container CPU usage.
- CPU throttling.
- Container memory usage.
- OOM kills and restarts.
- Probe failures.
- Pod readiness.
- Application latency.
- Kafka consumer lag.
For your existing Prometheus and Grafana environment, these signals help distinguish application problems from Kubernetes resource constraints.
===============================================================================================
Part 4: Hands-on practical lab
Let's test health checks and resource limits on your local cluster.
Lab 1: Liveness probe
Create liveness-lab.yaml:

apiVersion: v1
kind: Pod
metadata:
  name: liveness-lab
spec:
  containers:
    - name: nginx
      image: nginx:1.27
      livenessProbe:
        httpGet:
          path: /
          port: 80
        initialDelaySeconds: 5
        periodSeconds: 5
        failureThreshold: 3



Run:
kubectl apply -f liveness-lab.yaml
kubectl get pods
kubectl describe pod liveness-lab


Observe the probe configuration and events.
===============================================================================================
Lab 2: Readiness probe
Create readiness-lab.yaml:

apiVersion: v1
kind: Pod
metadata:
  name: readiness-lab
  labels:
    app: readiness-lab
spec:
  containers:
    - name: nginx
      image: nginx:1.27
      readinessProbe:
        httpGet:
          path: /
          port: 80
        initialDelaySeconds: 5
        periodSeconds: 5

Run:
kubectl apply -f readiness-lab.yaml
kubectl get pods

Observe the READY column.
===============================================================================================
Lab 3: Resource requests and limits
Create resources-lab.yaml:

apiVersion: v1
kind: Pod
metadata:
  name: resources-lab
spec:
  containers:
    - name: app
      image: busybox:1.36
      command: ["sh", "-c", "sleep 3600"]
      resources:
        requests:
          cpu: "100m"
          memory: "64Mi"
        limits:
          cpu: "200m"
          memory: "128Mi"

Apply:
kubectl apply -f resources-lab.yaml

Inspect:
kubectl describe pod resources-lab

If Metrics Server is installed:
kubectl top pod resources-lab
===============================================================================================
Lab 4: Observe QoS classes
Run:
kubectl get pods -o custom-columns=NAME:.metadata.name,QOS:.status.qosClass

Compare the QoS classes of your Pods.
Cleanup
kubectl delete pod liveness-lab readiness-lab resources-lab
===============================================================================================
13. Lesson 10 practical checklist
Lesson 10 checklist
10/10 completed



[x] Create a Pod with an HTTP liveness probe.
[x] Inspect probe configuration using kubectl describe.
[x] Create a Pod with a readiness probe.
[x] Understand the difference between Running and Ready.
[x] Create a Pod with a startup probe.
[x] Configure CPU requests and limits.
[x] Configure memory requests and limits.
[x] Inspect Pod QoS classes.
[x] Run kubectl top pods and kubectl top nodes, if Metrics Server is available.
[x] Identify OOMKilled and restart information using kubectl describe.
===============================================================================================
Lesson 10 quiz
5/5 answered

1. What happens when a liveness probe fails repeatedly?
Pod receives no traffic only
Container is restarted
Deployment is deleted
Node is restarted
Correct — Repeated liveness failures trigger a container restart.

2. What happens when a readiness probe fails?
Container is always restarted
Pod is deleted
Pod is removed from ready Service endpoints
Node becomes NotReady
Correct — Readiness controls whether a Pod is eligible to receive Service traffic.

3. What is the primary purpose of a startup probe?
Measure CPU usage
Allow slow-starting applications time to initialize
Increase memory limits
Restart the node
Correct — Startup probes protect slow-starting applications from premature liveness failures.

4. What happens when a container exceeds its CPU limit?
It is always OOMKilled
It can be CPU throttled
The Pod is automatically deleted
The node restarts
Correct — CPU limits are enforced through CPU throttling.

5. What is a common Kubernetes termination reason when a container exceeds its memory limit?
Completed
Evicted always
OOMKilled
ImagePullBackOff
Correct — The container can be terminated due to an out-of-memory condition.

5/5 correct
===============================================================================================
Next lesson: Lesson 11 — Scaling and Autoscaling.

We'll explore manual scaling, Horizontal Pod Autoscaler (HPA), Metrics Server, CPU-based scaling, custom metrics, Cluster Autoscaler, and how Kubernetes scales your microservices during traffic spikes.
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