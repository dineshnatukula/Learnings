===============================================================================================
Lesson 11: Kubernetes Scaling and Autoscaling
In this lesson, we'll learn how Kubernetes handles increasing application traffic by adding more Pods and, when necessary, more worker nodes.

We'll use a Spring Boot microservice that processes Kafka events and communicates with PostgreSQL as our example.

We'll cover:
1. Manual scaling.
2. Horizontal Pod Autoscaler (HPA).
3. Metrics Server.
4. CPU and memory-based autoscaling.
5. HPA internals and control loop.
6. Custom metrics and Kafka consumer lag.
7. Cluster Autoscaler.
8. Production architecture on AWS EKS.
===============================================================================================
1. Why do we need scaling?
Imagine your fraud evaluation service normally receives 100 requests per second.

During peak hours, traffic increases to 2,000 requests per second.

With only two Pods, the application may experience:
- High CPU utilization.
- Increased HTTP latency.
- Kafka consumer lag.
- Increased database connection usage.
- Request timeouts.
One solution is to increase the number of application instances.

This is called horizontal scaling.
===============================================================================================
2. Types of scaling
Kubernetes scaling has two major dimensions.

Horizontal scaling
Increase or decrease the number of application instances.
1		2		3		4		5

Vertical scaling
Increase CPU and memory allocated to an existing application instance.
Small			Large

![alt text](types-of-scaling.png)

Scaling type		What changes?				Kubernetes mechanism
Horizontal			Number of Pods				HPA
Vertical			CPU/memory per Pod			VPA
Cluster scaling		Number of worker nodes		Cluster Autoscaler / Karpenter

We'll focus mainly on horizontal scaling.
===============================================================================================
3. Manual scaling
Before understanding autoscaling, let's learn how to scale a Deployment manually.

Suppose you have a Deployment with two replicas:

apiVersion: apps/v1
kind: Deployment
metadata:
  name: fraud-service
spec:
  replicas: 2
  selector:
    matchLabels:
      app: fraud-service
  template:
    metadata:
      labels:
        app: fraud-service
    spec:
      containers:
        - name: fraud-service
          image: nginx:1.27
          ports:
            - containerPort: 80

For this exercise, we're using Nginx as a placeholder for the application.

Apply:
kubectl apply -f fraud-deployment.yaml


Check:
kubectl get deployments
kubectl get pods -l app=fraud-service


Expected:
NAME            READY   UP-TO-DATE   AVAILABLE
fraud-service  2/2     2            2


Increase replicas
kubectl scale deployment fraud-service --replicas=5


Verify:
kubectl get pods -l app=fraud-service


Now Kubernetes attempts to maintain five Pods.
Decrease replicas
kubectl scale deployment fraud-service --replicas=2


What happens internally?
kubectl scale
     |
     v
API Server
     |
     v
Deployment desired replicas = 5
     |
     v
Deployment Controller
     |
     v
ReplicaSet desired replicas = 5
     |
     v
ReplicaSet Controller
     |
     v
Creates additional Pods
     |
     v
Scheduler assigns Pods to nodes
     |
     v
Kubelet starts containers


Remember: the Deployment controller and ReplicaSet controller use reconciliation loops. They continuously compare desired state with actual state.
===============================================================================================
4. Horizontal Pod Autoscaler (HPA)
Manual scaling is useful, but we don't want someone to monitor CPU usage and execute scaling commands every time traffic increases.

This is where HPA comes in.

HPA automatically increases or decreases the number of Pods based on observed metrics.

Example:
              HPA
               |
        Monitors CPU usage
               |
        +------+------+
        |             |
     CPU 30%        CPU 85%
        |             |
        v             v
   Reduce Pods    Increase Pods


HPA architecture
![alt text](hpa-architecture.png)

Horizontal Pod Autoscaler
Evaluates desired replica count

Metrics API
Provides CPU and memory usage metrics

Metrics Server
Collects resource metrics from kubelets

Deployment / ReplicaSet
Replica count is adjusted

Application Pods
More or fewer replicas run
===============================================================================================
5. Metrics Server
HPA needs metrics to make scaling decisions.

For CPU and memory resource metrics, Kubernetes commonly uses Metrics Server.

Check whether it is installed:
kubectl get deployment metrics-server -n kube-system


Check available metrics:
kubectl top nodes
kubectl top pods


If these commands work, your cluster is providing resource metrics.

If Metrics Server is missing, HPA cannot calculate CPU or memory utilization from the resource metrics API.

Important distinction:
Component				Responsibility
kubelet					Exposes resource usage information
Metrics Server			Collects and aggregates resource metrics
Metrics API				Exposes metrics to Kubernetes clients
HPA controller			Calculates desired replica count

Metrics Server is intended for autoscaling and basic resource metrics, not long-term monitoring. Prometheus is better suited to detailed historical metrics and dashboards.
===============================================================================================
6. Create an HPA using CPU utilization
Let's configure a Deployment to scale between 2 and 10 Pods.
Step 1: Ensure CPU requests are configured
HPA calculates CPU utilization as a percentage of the CPU request.

For example:
resources:
  requests:
    cpu: "250m"
    memory: "256Mi"
  limits:
    cpu: "500m"
    memory: "512Mi"


If CPU requests are missing, CPU utilization as a percentage of requests cannot be calculated for those containers.

Step 2: Create the HPA
Create hpa.yaml:

apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: fraud-service-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: fraud-service

  minReplicas: 2
  maxReplicas: 10

  metrics:
    - type: Resource
      resource:
        name: cpu
        target:
          type: Utilization
          averageUtilization: 60

Apply:
kubectl apply -f hpa.yaml

Check:
kubectl get hpa

Detailed information:
kubectl describe hpa fraud-service-hpa

You should see details such as:
Reference: Deployment/fraud-service
Min replicas: 2
Max replicas: 10
Metrics:
  Resource cpu on pods:
    target average utilization: 60%


What does averageUtilization: 60 mean?
It means HPA tries to keep average CPU usage around 60% of the CPU requests.

Suppose:
- CPU request = 250m
- Target utilization = 60%
- Target CPU usage = 150m
If average actual CPU usage increases to 225m:
CPU Utilization = 225/250 * 100 = 90%

This is above the 60% target, so HPA may increase the number of Pods.
===============================================================================================
7. How does HPA calculate replicas?
This is one of the most important concepts.

Kubernetes uses a proportional scaling formula:
Desired Replicas = floor (Current Replicas * Current Metric / Target Metric)

Example:
- Current replicas = 2
- Current CPU utilization = 90%
- Target CPU utilization = 60%

Desired Replicas = 2 * 90 / 60 = 3


Try the HPA replica calculation
Current replicas 2
Current average CPU utilization 90%
Target CPU utilization 60%
Calculated replicas 3
Change+1

Simplified formula only. Actual HPA decisions also account for min/max replicas, tolerance, missing metrics, readiness, stabilization and scaling policies.
===============================================================================================
8. HPA behavior and stabilization
HPA does not necessarily scale up and down immediately for every metric change.

It has configurable behavior.

Example:
behavior:
  scaleDown:
    stabilizationWindowSeconds: 300
    policies:
      - type: Percent
        value: 50
        periodSeconds: 60

  scaleUp:
    stabilizationWindowSeconds: 0
    policies:
      - type: Percent
        value: 100
        periodSeconds: 60

This example:
- Allows scale-up without a stabilization delay.
- Limits scale-up to a configured percentage over a period.
- Keeps scale-down more conservative with a stabilization window.

Why is this important?
- Imagine traffic spikes for 30 seconds and then drops
- Without appropriate scaling behavior, Pods might repeatedly increase and decrease.
- This is called flapping.
- Stabilization helps prevent unnecessary scaling changes.
===============================================================================================
9. Memory-based autoscaling
HPA can also scale based on memory utilization.

Example:
metrics:
  - type: Resource
    resource:
      name: memory
      target:
        type: Utilization
        averageUtilization: 75

This attempts to maintain average memory usage at 75% of the memory requests.

Production caution: Memory is not always a good signal for scaling. Applications may retain heap memory even when traffic decreases. Increasing replicas may also increase total cluster memory consumption rather than solve a memory leak.
===============================================================================================
Part 2: Advanced Autoscaling
10. Custom metrics — Kafka consumer lag
This is particularly relevant to your Kafka-based microservices.

Imagine your Kafka consumer service processes events from a topic.

Kafka Topic
    |
    v
Consumer Group
    |
    +------ Pod 1
    |
    +------ Pod 2
    |
    +------ Pod 3

Suppose:
- Incoming messages = 10,000 per second.
- Processing capacity = 2,000 messages per second.
- Consumer group capacity = 6,000 messages per second.

Kafka lag will increase.
CPU utilization might still be only 40%, but the consumer is falling behind.
CPU-based HPA may not scale because CPU is below its target.
This is why custom metrics are useful.

Custom metric architecture
                 Kafka
                   |
                   v
             Consumer Group
                   |
                   v
             Consumer Lag
                   |
                   v
           Prometheus Exporter
                   |
                   v
              Prometheus
                   |
                   v
             Prometheus Adapter
                   |
                   v
               Custom Metrics API
                   |
                   v
                  HPA
                   |
                   v
             More Consumer Pods

You can use metrics such as:
- Kafka consumer lag.
- Messages waiting in a queue.
- Requests per second.
- HTTP request latency.
- Active requests.
- Work queue depth.

A custom metric HPA example:

apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: kafka-consumer-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: kafka-consumer
  minReplicas: 2
  maxReplicas: 10
  metrics:
    - type: External
      external:
        metric:
          name: kafka_consumer_group_lag
          selector:
            matchLabels:
              consumer_group: fraud-evaluation
        target:
          type: AverageValue
          averageValue: "1000"

This is an illustrative configuration. It requires an external metrics provider that exposes this metric through the Kubernetes External Metrics API. The metric's units, aggregation and labels must be designed consistently with the HPA target.

Important Kafka scaling consideration
Increasing the number of consumer Pods does not always increase processing capacity.

For example:

Kafka Topic: 4 partitions

Consumer Pods: 2
    |
    v
Two active consumers may process
two partitions each.

Consumer Pods: 4
    |
    v
Four active consumers may process
one partition each.

Consumer Pods: 8
    |
    v
Only four consumers can actively
own partitions in this group.

For a conventional consumer group, active parallel consumption is bounded by the number of partitions.

So HPA maxReplicas should be designed with Kafka partition count and consumer behavior in mind.
===============================================================================================
11. Cluster Autoscaler
Now imagine HPA wants to create 10 additional Pods.
But your Kubernetes cluster has no available CPU or memory on its worker nodes.

What happens?
                 HPA
                  |
                  v
          Creates additional Pods
                  |
                  v
               Scheduler
                  |
                  v
          Insufficient resources
                  |
                  v
             Pods Pending
                  |
                  v
          Cluster Autoscaler
                  |
                  v
          Adds worker nodes
                  |
                  v
          Scheduler places Pods

Cluster Autoscaler increases or decreases the number of worker nodes based on scheduling requirements and node utilization.

HPA vs Cluster Autoscaler
Component				What does it scale?
HPA						Application Pods
Cluster Autoscaler		Worker nodes
VPA						CPU and memory recommendations or requests

AWS EKS example
In AWS EKS, Cluster Autoscaler can add EC2 worker nodes when Pods cannot be scheduled due to insufficient capacity.

Another common AWS option is Karpenter, which provisions nodes based on pending Pod requirements and configured constraints.

VPA:

VPA stands for Vertical Pod Autoscaler in Kubernetes.

It automatically adjusts the CPU and memory resource requests (and optionally limits) of containers based on their actual resource consumption.
1. What does VPA do?
Suppose you have a Spring Boot application running in Kubernetes.

Initially, you configure:

resources:
  requests:
    cpu: 250m
    memory: 512Mi
  limits:
    cpu: 500m
    memory: 1Gi

After monitoring actual resource consumption, VPA identifies that the application needs more resources.

It might recommend:

resources:
  requests:
    cpu: 750m
    memory: 1Gi

VPA can apply these recommendations automatically, depending on its update mode.

2. VPA vs HPA
This is an important distinction.
Feature				VPA								HPA
Full form			Vertical Pod Autoscaler			Horizontal Pod Autoscaler
What changes?		CPU/memory per pod				Number of pods
Scaling approach	Vertical scaling				Horizontal scaling
Example				500Mi → 1Gi						2 pods → 5 pods
Primary metrics		CPU and memory usage			CPU, memory or custom metrics

3. VPA architecture
VPA has three main components:
1. Recommender: Monitors historical and current resource usage and recommends CPU/memory requests.
2. Updater: Identifies pods that need resource adjustments and can evict them to recreate with updated resources.
3. Admission Controller: Applies recommended resource values when pods are created.

4. Important consideration
VPA can restart pods when applying resource changes, depending on its update mode.

Also, be careful when using VPA and HPA together on the same CPU or memory metrics. They can conflict because VPA changes resource requests while HPA uses those requests to calculate utilization.

Remember:
- HPA = Increase/decrease the number of pods.
- VPA = Increase/decrease resources allocated to each pod.
- Cluster Autoscaler = Increase/decrease the number of Kubernetes worker nodes.
These three concepts are fundamental to Kubernetes autoscaling.
===============================================================================================
12. Complete production scaling architecture

![alt text](prod-scaling-arch.png)
===============================================================================================
Part 3: Hands-on lab
We'll create an Nginx Deployment, expose it through a Service, and configure HPA.

Lab 1: Create a Deployment with resource requests
Create scaling-deployment.yaml:


apiVersion: apps/v1
kind: Deployment
metadata:
  name: scaling-demo
spec:
  replicas: 2
  selector:
    matchLabels:
      app: scaling-demo
  template:
    metadata:
      labels:
        app: scaling-demo
    spec:
      containers:
        - name: nginx
          image: nginx:1.27
          ports:
            - containerPort: 80
          resources:
            requests:
              cpu: "100m"
              memory: "64Mi"
            limits:
              cpu: "500m"
              memory: "256Mi"

Apply:
kubectl apply -f scaling-deployment.yaml

Check:
kubectl get deployments
kubectl get pods -l app=scaling-demo
===============================================================================================
Lab 2: Create a Service
kubectl expose deployment scaling-demo \
  --name=scaling-demo-service \
  --port=80 \
  --target-port=80

Check:
kubectl get svc scaling-demo-service
===============================================================================================
Lab 3: Create HPA

kubectl autoscale deployment scaling-demo \
  --cpu=50% \
  --min=2 \
  --max=10

Check:
kubectl get hpa
You can also use the YAML approach from Section 6.

If you see <unknown> for CPU utilization, check Metrics Server and confirm the Deployment has CPU requests.
===============================================================================================
Lab 4: Generate traffic
Open one terminal and run:

kubectl run load-generator \
  --image=busybox:1.36 \
  --restart=Never \
  --command -- sh -c \
  "while true; do wget -q -O- http://scaling-demo-service; done"

And:
kubectl get pods -l app=scaling-demo -w

The continuous requests may cause CPU usage to increase. Whether HPA scales depends on actual CPU usage, metrics availability and the target.

Stop the load generator when finished:
kubectl delete pod load-generator
Watch the HPA again to observe whether the replica count eventually decreases.
===============================================================================================
Lab 5: Manual scaling alongside HPA
Try:
kubectl scale deployment scaling-demo --replicas=5

If HPA is active, it may subsequently adjust the replica count according to its own desired state.
Important: Avoid using manual scaling as a lasting control mechanism while HPA manages the same Deployment.

Cleanup:
kubectl delete hpa scaling-demo
kubectl delete svc scaling-demo-service
kubectl delete deployment scaling-demo
kubectl delete pod load-generator --ignore-not-found
===============================================================================================
13. Troubleshooting reference
Symptom										What to investigate
HPA shows <unknown>							Metrics Server, CPU requests, metrics API
HPA does not scale up						Metric target, maxReplicas, HPA events
Pods remain Pending							Node capacity, scheduling constraints
HPA scales but latency remains high			Database bottleneck, Kafka partitions, downstream capacity
Too many Pods								HPA maximum, custom metric calculation, scaling policies
Pods repeatedly scale up and down			Stabilization windows and metric fluctuations

Useful commands:
kubectl get hpa
kubectl describe hpa scaling-demo
kubectl get apiservices
kubectl top pods
kubectl top nodes
kubectl get pods -o wide
kubectl describe pod POD_NAME
kubectl get events --sort-by=.metadata.creationTimestamp
===============================================================================================
14. Lesson 11 practical checklist
Lesson 11 checklist
10/10 completed

[x] Scale a Deployment manually from 2 to 5 replicas.
[x] Scale it down from 5 to 2 replicas.
[x] Verify Metrics Server using kubectl top pods.
[x] Create an HPA with minReplicas and maxReplicas.
[x] Configure CPU requests for the Deployment.
[x] Generate traffic using a BusyBox load generator.
[x] Watch HPA metrics and Pod replica counts.
[x] Inspect HPA events using kubectl describe hpa.
[x] Understand how Pending Pods relate to Cluster Autoscaler.
[x] Explain why Kafka partition count limits active consumer parallelism.
===============================================================================================
15. Knowledge check
Lesson 11 quiz

1. Which Kubernetes component automatically adjusts the number of Pods based on metrics?
Kubelet
HPA
CoreDNS
kube-proxy
Correct — HPA manages horizontal scaling of workloads.

2. What does Metrics Server provide to HPA for resource-based scaling?
Historical application logs
CPU and memory resource metrics
Database backups
Kafka messages
Correct — Metrics Server exposes resource metrics through the Metrics API.

3. What happens when HPA wants more Pods but the cluster has no available capacity?
HPA deletes existing Pods
New Pods may remain Pending until capacity becomes available
Kubernetes automatically increases CPU limits
Kafka creates new partitions
Correct — The scheduler cannot place Pods until sufficient capacity is available.

4. What is the primary purpose of Cluster Autoscaler?
Increase application replicas
Increase or decrease worker nodes
Change container images
Restart failed containers
Correct — Cluster Autoscaler manages node capacity.

5. A Kafka consumer group has four partitions. What is the maximum number of consumers that can actively own a partition in parallel?
2
4
8
Unlimited
Correct — At most four consumers can actively own partitions in parallel for that group.

5/5 correct
Retry quiz
===============================================================================================
Next lesson: Lesson 12 — StatefulSets, DaemonSets, Jobs and CronJobs.

We'll learn how Kubernetes manages databases and other stateful workloads, runs one Pod per node, and executes scheduled or one-time tasks.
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