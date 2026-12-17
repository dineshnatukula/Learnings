===============================================================================================
L15 — Kubernetes Monitoring and Troubleshooting
Production SRE focus
===============================================================================================
In Lesson 14, you learned Kubernetes security, RBAC, ServiceAccounts, Pod Security Standards and NetworkPolicies.

Now we'll cover a critical skill for production engineering: monitoring Kubernetes clusters and troubleshooting production incidents.

We'll use examples from your environment: Kafka, Redis, PostgreSQL, Spring Boot microservices, Kubernetes and AWS EKS.

By the end of this lesson, you should be able to investigate:
- Why a Pod is restarting.
- Why a container is in CrashLoopBackOff.
- Why a Pod is Pending.
- Why CPU usage is high.
- Why memory usage is increasing.
- Why Kafka consumer lag is growing.
- Why application latency (P95/P99) is increasing.
- How Prometheus and Grafana help identify the root cause.
===============================================================================================
1. Understanding Kubernetes monitoring architecture
First, understand that monitoring is not a single tool. Production monitoring usually combines metrics, logs, traces and events.

![alt text](four-observability-signals.png)

Let's understand the difference.
Signal			Example question
Metrics			Is CPU usage increasing?
Logs			What error occurred inside the application?
Traces			Which downstream service caused the request delay?
Events			Why was the Pod restarted or rejected?

For example, if a sportsbook API has high latency:
- Metrics show CPU utilization increased.
- Logs show slow Redis requests.
- Traces reveal Redis calls are taking 800 ms.
- Kubernetes events show the Redis Pod was rescheduled.

Combining these signals gives a much better picture than looking at only one dashboard.
===============================================================================================
2. Metrics Server
2.1 What is Metrics Server?
Metrics Server collects resource usage information from Kubernetes nodes and Pods.

It obtains metrics from kubelets and exposes them through the Kubernetes Metrics API.

Architecture:
             Kubernetes Nodes
                    |
          +---------+---------+
          |                   |
       Kubelet              Kubelet
          |                   |
          +---------+---------+
                    |
              Metrics Server
                    |
               Metrics API
                    |
          +---------+---------+
          |                   |
       kubectl top           HPA
          |                   |
      CPU / Memory       Autoscaling

Metrics Server is mainly used for resource metrics and autoscaling. It is not a long-term monitoring or historical metrics database.
===============================================================================================
2.2 Check whether Metrics Server is installed
Run:
kubectl get deployment metrics-server -n kube-system

Check the API:
kubectl get apiservices | grep metrics

If available, run:
kubectl top nodes

Check Pod resource usage:
kubectl top pods -A

For one namespace:
kubectl top pods -n development

For containers inside a Pod:
kubectl top pod secure-nginx --containers

Example output:
NAME           CPU(cores)   MEMORY(bytes)
contact-api    250m         350Mi
redis          100m         120Mi
kafka-worker   500m         700Mi

Understanding the values:
- 250m CPU means 250 millicores, or 0.25 CPU core.
- 350Mi means approximately 350 mebibytes of memory.
Important: Metrics Server data is sampled resource usage. It does not give you historical CPU or memory graphs.
===============================================================================================
2.3 What if kubectl top fails?
You might see:
error: Metrics API not available

Check:
kubectl get pods -n kube-system
kubectl get deployment metrics-server -n kube-system
kubectl logs deployment/metrics-server -n kube-system
kubectl describe deployment metrics-server -n kube-system

Don't install another Metrics Server immediately if your local cluster already has one. First establish whether the API is unavailable or the deployment itself is unhealthy.
===============================================================================================
3. Prometheus — Metrics collection and storage
3.1 What is Prometheus?

Prometheus collects metrics from configured targets, stores them as time-series data and allows querying them using PromQL.

Unlike Metrics Server, Prometheus can retain historical data and is suitable for building monitoring dashboards and alerts.
===============================================================================================
3.2 Prometheus architecture

              Kubernetes Cluster
                      |
        +-------------+-------------+
        |             |             |
     Contact API   Redis Exporter  Kafka Exporter
        |             |             |
        +-------------+-------------+
                      |
                Prometheus
                      |
              Time-series DB
                      |
               PromQL Queries
                      |
                  Grafana
                      |
                Dashboards

Prometheus generally uses a pull model.

It periodically scrapes metrics exposed by configured targets.

For example:
http://contact-service:8080/actuator/prometheus
Your Spring Boot application can expose metrics using Micrometer and the Prometheus registry.
===============================================================================================
3.3 Spring Boot integration

For your Java 17 Spring Boot application, add these dependencies to your Maven project:
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>

<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>


In application.properties:
management.endpoints.web.exposure.include=health,info,prometheus
management.endpoint.health.probes.enabled=true
management.endpoint.prometheus.access=unrestricted

The exact access configuration can vary with your Spring Boot version and security setup; ensure the endpoint is exposed only to authorized monitoring systems.

Check the endpoint:
curl http://localhost:8080/actuator/prometheus

Example metrics:
jvm_memory_used_bytes
jvm_memory_max_bytes
http_server_requests_seconds_count
http_server_requests_seconds_sum
process_cpu_usage

Now Prometheus can scrape these metrics.
===============================================================================================
3.4 Prometheus scrape configuration
A simplified Prometheus configuration:
scrape_configs:
  - job_name: contact-service
    metrics_path: /actuator/prometheus

    static_configs:
      - targets:
          - contact-service:8080

In production Kubernetes, service discovery is usually preferable to hardcoding Pod IP addresses or individual targets.
===============================================================================================
4. PromQL — Querying metrics
PromQL is Prometheus's query language.

Let's understand some practical queries.
===============================================================================================
4.1 CPU usage
rate(container_cpu_usage_seconds_total[5m])

This measures average CPU consumption per second over the last five minutes, in CPU cores.

For example:
0.5 = half a CPU core
1.0 = one CPU core
2.0 = two CPU cores
===============================================================================================
4.2 Memory usage
container_memory_working_set_bytes

This reports the container's working-set memory in bytes.
===============================================================================================
4.3 HTTP request rate
rate(http_server_requests_seconds_count[5m])

This calculates the request rate over the last five minutes for matching metric series.
===============================================================================================
4.4 Error rate
A conceptual query for HTTP 5xx error ratio:

sum(rate(http_server_requests_seconds_count{status=~"5.."
}[5m]))
/
sum(rate(http_server_requests_seconds_count[5m]))

This gives the fraction of requests returning HTTP 5xx responses, assuming the metric has the status label.
===============================================================================================
4.5 P95 latency

histogram_quantile(
  0.95,
  sum by (le) (
    rate(http_server_requests_seconds_bucket[5m])
  )
)

This calculates the 95th percentile from histogram buckets.
It means approximately 95% of observed requests completed at or below this latency.
===============================================================================================
Similarly, P99:

histogram_quantile(
  0.99,
  sum by (le) (
    rate(http_server_requests_seconds_bucket[5m])
  )
)

Important: The exact metric names and labels depend on your instrumentation. For multiple services or endpoints, you should preserve appropriate labels when grouping.
===============================================================================================
5. Grafana — Visualization and dashboards
Grafana visualizes metrics from Prometheus and many other data sources.
===============================================================================================
5.1 How are Grafana dashboards created?
You previously asked whether Redis dashboards are created manually by support or automatically.

The answer is: both are possible.

A typical process:
1. Deploy Grafana.
2. Configure Prometheus as a data source.
3. Import an existing dashboard or create a custom dashboard.
4. Configure queries and panels.
5. Set up alerting where required.
Dashboards can also be provisioned as code and managed through Git.

![alt text](grafana-dashboard-1-0.png)
![alt text](grafana-dashboard-1-1.png)
![alt text](grafana-dashboard-1-2.png)
===============================================================================================
5.2 Common Grafana dashboard panels
For a Kubernetes microservice, you might have:
Panel				Metric
CPU usage			CPU cores used
Memory usage		Working-set memory
Pod restarts		Restart count
Request rate		Requests/sec
Error rate			HTTP 5xx ratio
P95 latency			95th percentile
P99 latency			99th percentile
Kafka consumer lag	Pending messages
Redis memory		Used memory
Redis connections	Connected clients
===============================================================================================
5.3 Does Grafana collect metrics?
No.

Grafana visualizes metrics from data sources. Prometheus generally collects and stores metrics.
Application
    |
    v
Prometheus
    |
    v
Grafana
    |
    v
Dashboard
===============================================================================================
6. Kubernetes logging
Metrics tell you what is happening.
Logs help you understand why it is happening.
For example, Prometheus might show that your contact-service has a sudden increase in errors.
You then need logs to identify the exception.
===============================================================================================
6.1 View Pod logs
kubectl logs contact-service-pod

Follow logs:
kubectl logs -f contact-service-pod

View logs from a specific container:
kubectl logs contact-service-pod -c contact-service

View logs from the previous crashed container:
kubectl logs contact-service-pod --previous

For a Deployment:
kubectl logs deployment/contact-service
===============================================================================================
6.2 Centralized logging architecture
In production, you usually don't depend on kubectl logs for every investigation.

A typical architecture:
![alt text](centralized-logging-architecture.png)

          Kubernetes Nodes
                |
         +-------+-------+
         |               |
       Pod A           Pod B
         |               |
         +------+--------+
                |
            Log Agent
        	(Fluent Bit)
                |
            	v
            Loki / Elasticsearch
                |
                v
              Grafana
                |
             Log Search

Common tools:
- Fluent Bit: log collection and forwarding.
- Loki: log aggregation.
- Elasticsearch / OpenSearch: log indexing and search.
- Grafana: log visualization.
- OpenTelemetry Collector: telemetry collection and routing.
A DaemonSet is commonly used for a node-level log agent, because it can run on each eligible node.
===============================================================================================
7. Kubernetes events and troubleshooting
This is one of the most important practical sections.

When a Pod fails, start with:
kubectl get pods -A

Then:
kubectl describe pod POD_NAME -n NAMESPACE

In General, k8s events are as follows:
Event			Simple meaning
Scheduled		Kubernetes selected a node for the Pod.
Pulling			Downloading the Docker image.
Pulled			Successfully downloaded the image.
Created			Container was created.
Started			Container started running.
Failed			Something went wrong.
BackOff			Kubernetes is waiting before retrying.
Killing			Kubernetes is stopping a container.

Look at the Events section.
You may see:

FailedScheduling	k8s could not find a suitable worker node to run your Pod.
FailedMount			k8s failed to mount the required volume or storage into the Pod
BackOff				k8s waits before retrying a failed container or operation
Unhealthy			Container failed a health check (liveness or readiness probe)
Killing				k8s is stopping a container
Pulling				k8s is downloading the container image.
Failed				An operation failed due to an error

Check recent events:
kubectl get events -A \
  --sort-by=.metadata.creationTimestamp

Events are useful for recent troubleshooting, but they are not a durable replacement for centralized logs or metrics. Their retention is limited.
===============================================================================================
7.1 CrashLoopBackOff
Example:
NAME              READY   STATUS             RESTARTS
contact-service   0/1     CrashLoopBackOff   5

What does it mean?

The container starts, crashes, and Kubernetes repeatedly attempts to restart it. Backoff delays are introduced between restart attempts.

Possible causes:
- Application exception.
- Incorrect configuration.
- Database connection failure during startup.
- Missing environment variable.
- Invalid command or entrypoint.
- Failed startup or liveness probe.

Investigation:
kubectl describe pod contact-service
kubectl logs contact-service --previous
kubectl get events --sort-by=.metadata.creationTimestamp

If it is a Java application, inspect startup logs, JVM options and dependency connection errors.
===============================================================================================
7.2 OOMKilled
Example:

Last State: Terminated
Reason: OOMKilled
Exit Code: 137

This means the container was killed because it exceeded its memory limit, or otherwise encountered an out-of-memory kill.

Example resource configuration:
resources:
  requests:
    memory: 512Mi
  limits:
    memory: 512Mi

If the Java application needs more memory than its container limit allows, it may be killed.

Investigate:
kubectl describe pod contact-service
kubectl top pod contact-service --containers

Also inspect JVM heap, direct memory, metaspace, native memory and container memory usage.

Remember: Java heap usage is not the same as total container memory usage.
===============================================================================================
7.3 CPU throttling

Suppose your Pod has:
resources:
  requests:
    cpu: 500m
  limits:
    cpu: 500m

The container is limited to approximately half a CPU core.
If the application needs more CPU, it can be throttled.
Symptoms:
- Increased request latency.
- Higher P95/P99.
- Slower Kafka processing.
- Increased processing time.
- Growing request queues.

Check:
kubectl top pods
kubectl describe pod contact-service

In Prometheus, a common metric for measuring CPU throttling is:
rate(container_cpu_cfs_throttled_periods_total[5m])
/
rate(container_cpu_cfs_periods_total[5m])

This calculates the proportion of CPU scheduling periods in which throttling occurred, for matching container series.
===============================================================================================
7.4 Pending Pods
Example:
NAME              READY   STATUS
contact-service   0/1     Pending

Possible causes:
- Insufficient CPU.
- Insufficient memory.
- PVC not bound.
- Node selector mismatch.
- Untolerated taints.
- Affinity rules preventing scheduling.

Investigate:
kubectl describe pod contact-service
kubectl get nodes
kubectl describe nodes
kubectl get pvc

Look at the scheduling events.
===============================================================================================
8. Production incident investigation — A practical example
Let's work through a realistic scenario from a sportsbook backend.
Production incident scenario

Sportsbook API latency is increasing

Normal P95
100 ms

Current P95
850 ms

Normal CPU
40%

Current CPU
95%

![alt text](prod-incident-scenario.png)
Illustrative incident values, not live monitoring data.



Let's investigate systematically.

Step 1: Check application health
kubectl get pods -n production
Suppose all Pods are Running.
Does that mean everything is healthy?
No. A Pod can be Running while the application is slow or unable to process requests efficiently.


Step 2: Check CPU and memory
kubectl top pods -n production
Suppose the sportsbook API containers are consuming high CPU.
Next inspect their CPU requests and limits:
kubectl describe pod sportsbook-api-pod -n production


Step 3: Check CPU throttling
Query Prometheus:
rate(container_cpu_cfs_throttled_periods_total[5m])
/
rate(container_cpu_cfs_periods_total[5m])
If throttling is significant, inspect CPU limits and application workload before deciding whether to increase them.


Step 4: Check Kafka lag
Suppose the sportsbook API sends events to Kafka, and an aggregation worker processes them.
If Kafka consumer lag increases, the downstream processing pipeline can become delayed.
A common Prometheus metric from a Kafka monitoring exporter might be:
kafka_consumergroup_lag
The exact metric name depends on the exporter.

Investigate:
- Consumer lag by partition.
- Number of active consumers.
- Partition count.
- Consumer processing time.
- Rebalances and errors.
- CPU and memory of consumer Pods.


Step 5: Check Redis
Inspect Redis metrics:
- Connected clients.
- Commands per second.
- Memory utilization.
- Evictions.
- Cache hit/miss ratio.
- Command latency.
For example, Redis latency could be increasing because of resource contention or expensive commands.


Step 6: Check distributed traces
If you have OpenTelemetry tracing, follow an individual request:

Sportsbook API
      |
      v
OfferValidation
      |
      v
	Redis
      |
      v
	Kafka
      |
      v
Aggregation Worker

You might find that the API itself is fast, but a downstream Redis call is taking most of the request time.

The important lesson: Don't assume that high CPU is automatically the root cause. Correlate CPU, throttling, request latency, logs, Kafka lag and downstream service timings.
===============================================================================================
9. Alerting — How do teams know something is wrong?
Monitoring is useful only if someone is notified when an important threshold is breached.
Prometheus Alertmanager is commonly used to handle alerts generated by Prometheus rules.

Example alert rule:
groups:
  - name: kubernetes-alerts

    rules:
      - alert: HighCPUUsage
        expr: |
          100 *
          rate(container_cpu_usage_seconds_total[5m])
          /
          kube_pod_container_resource_limits{
            resource="cpu"
          } > 85

        for: 5m

        labels:
          severity: warning

        annotations:
          summary: "High CPU usage detected"
          description: "Container CPU usage is above 85% of its limit."

This is an illustrative rule. In a real environment, filter out empty container names and irrelevant series, handle missing limits, and verify the metric names exposed by your installed exporters.

The for: 5m condition means the alert must remain active for five minutes before firing.

Typical alert severities:
Severity		Example
Critical		Production API unavailable
High			Significant P99 latency increase
Warning			CPU utilization elevated
Informational	Pod restarted

Good alerting should focus on user impact and actionable symptoms rather than generating alerts for every minor metric fluctuation.
===============================================================================================
10. Production monitoring stack
A common Kubernetes observability stack looks like this:

![alt text](prod-monitoring-stack.png)

Component				Responsibility
Metrics Server			Recent CPU/memory metrics for Kubernetes
Prometheus				Scraping and storing time-series metrics
Grafana					Dashboards and visualization
Alertmanager			Alert routing and grouping
Fluent Bit				Log collection
Loki / OpenSearch		Centralized log storage and search
OpenTelemetry			Collecting and exporting telemetry
Tempo / Jaeger			Distributed trace storage and analysis
kube-state-metrics		Kubernetes object-state metrics
Node Exporter			Host-level metrics

A common deployment approach is the Prometheus Community kube-prometheus-stack Helm chart, which packages Prometheus, Grafana, Alertmanager and related components.

Official resources:
- Prometheus documentation		https://prometheus.io/docs/introduction/overview/?utm_source=chatgpt.com
- Grafana documentation			https://grafana.com/docs/grafana/latest/?utm_source=chatgpt.com
- OpenTelemetry documentation	https://opentelemetry.io/docs/?utm_source=chatgpt.com
- Prometheus community Helm charts	https://github.com/prometheus-community/helm-charts?utm_source=chatgpt.com
===============================================================================================
11. Hands-on Lab — Monitor your Kubernetes cluster
We'll first inspect what is already available in your local cluster. We won't install a full monitoring stack until we know your cluster has enough resources.
Step 1: Inspect cluster resources
kubectl get nodes
kubectl top nodes
kubectl get pods -A


Step 2: Inspect namespace resource usage
kubectl top pods -A --sort-by=cpu
kubectl top pods -A --sort-by=memory


Step 3: Create a monitoring test Deployment
Create monitoring-demo.yaml:

apiVersion: apps/v1
kind: Deployment
metadata:
  name: monitoring-demo
spec:
  replicas: 2
  selector:
    matchLabels:
      app: monitoring-demo
  template:
    metadata:
      labels:
        app: monitoring-demo
    spec:
      containers:
        - name: nginx
          image: nginx:1.27
          ports:
            - containerPort: 80
          resources:
            requests:
              cpu: 100m
              memory: 64Mi
            limits:
              cpu: 300m
              memory: 128Mi


Apply:
kubectl apply -f monitoring-demo.yaml

Check:
kubectl get pods -l app=monitoring-demo
kubectl top pods -l app=monitoring-demo


Step 4: Generate some application traffic
Create a client:
kubectl run monitoring-client \
  --image=busybox:1.36 \
  --restart=Never \
  --command -- sh -c \
  "while true; do wget -q -O- http://monitoring-demo; sleep 1; done"


For this command, first expose the Deployment:
kubectl expose deployment monitoring-demo \
  --name=monitoring-demo \
  --port=80 \
  --target-port=80


Check traffic and metrics:
kubectl top pods -l app=monitoring-demo
kubectl logs monitoring-client


Step 5: Observe Pod restart behaviour
kubectl get pods -w


In another terminal:
kubectl describe deployment monitoring-demo
kubectl get events --sort-by=.metadata.creationTimestamp

You now have a small workload to use when exploring Kubernetes monitoring.


Step 6: Clean up
kubectl delete pod monitoring-client
kubectl delete service monitoring-demo
kubectl delete deployment monitoring-demo
===============================================================================================
12. Troubleshooting command reference
Keep this handy during production incidents.
Problem						Commands
Pod not starting			kubectl describe pod POD
Container crash				kubectl logs POD --previous
High CPU					kubectl top pods -A --sort-by=cpu
High memory					kubectl top pods -A --sort-by=memory
Node issue					kubectl describe node NODE
PVC issue					kubectl describe pvc PVC
Service issue				kubectl get endpointslices -A
NetworkPolicy issue			kubectl get networkpolicies -A
Recent events				kubectl get events -A --sort-by=.metadata.creationTimestamp
Deployment rollout issue	kubectl rollout status deployment/NAME
Container restart count		kubectl get pods -A
===============================================================================================
13. Knowledge check
Lesson 15 quiz
5 questions

1. Which component provides recent CPU and memory metrics for kubectl top?
Grafana
Metrics Server
Fluent Bit
Alertmanager

Correct
Metrics Server exposes resource metrics through the Kubernetes Metrics API.


2. Which tool scrapes and stores time-series metrics?
Prometheus
Grafana
Loki
kubectl

Correct
Prometheus scrapes configured targets and stores time-series metrics.


3. Which command helps retrieve logs from a previously crashed container?
kubectl top pod
kubectl describe node
kubectl logs POD --previous
kubectl get services

Correct
The --previous option retrieves logs from the previous container instance when available.


4. What does OOMKilled generally indicate?
CPU throttling
Container exceeded its memory allowance or was otherwise OOM-killed
DNS failure
NetworkPolicy rejection

Correct
OOMKilled indicates the container was terminated due to an out-of-memory kill.


5. What does P99 latency represent?
Average latency
99% of observed requests completed at or below this latency
The slowest request only
Total request count

Correct
P99 is the 99th percentile: approximately 99% of observations are at or below that value.

5/5 correct
===============================================================================================
Lesson 15 completion checklist
Practical progress
10/10

[x] Understand Metrics Server and kubectl top
[x] Understand Prometheus scraping and storage
[x] Expose Spring Boot Actuator Prometheus metrics
[x] Understand basic PromQL queries
[x] Understand Grafana dashboards
[x] Inspect Kubernetes Pod logs and previous logs
[x] Investigate CrashLoopBackOff and OOMKilled
[x] Understand CPU throttling
[x] Inspect Kubernetes events
[x] Complete the monitoring-demo practical lab
===============================================================================================
Next lesson: Lesson 16 — AWS EKS (Elastic Kubernetes Service).

We'll cover EKS architecture, managed control plane, worker nodes, node groups, Fargate, IAM integration, VPC networking, LoadBalancers, EBS/EFS, EKS autoscaling and deploying a production-style microservice.
===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================