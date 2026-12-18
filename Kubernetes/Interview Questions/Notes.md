===============================================================================================
Kubernetes Interview Questions and Answers – Beginner to Expert
Based on the 16 Kubernetes training modules we've been following, I've organized these questions into three levels:
1. Beginner to Intermediate – Fundamentals, architecture, Pods, Deployments, Services, configuration and storage.
2. Intermediate to Advanced – Scheduling, autoscaling, security, Helm, networking, monitoring and troubleshooting.
3. Advanced / Expert – Production architecture, EKS, reliability, performance, incident handling and real-world scenarios.
The answers are written in an interview-friendly way: simple enough to understand, but detailed enough to explain to a technical interviewer.

I'll use examples from your Spring Boot Contact Management application and production microservices environments.
===============================================================================================
Part 1: Beginner to Intermediate

1. Kubernetes Fundamentals
Q1. What is Kubernetes?
Answer:

Kubernetes is an open-source container orchestration platform used to deploy, manage, scale and monitor containerized applications.

For example, if we have a Spring Boot application running inside a Docker container, Kubernetes can:
- Deploy the application.
- Maintain the required number of instances.
- Restart failed containers.
- Distribute traffic between Pods.
- Scale applications based on demand.
===============================================================================================
Q2. Why do we need Kubernetes when Docker is already available?
Answer:

Docker helps us build and run containers, whereas Kubernetes manages containers across multiple machines.

For example, if we have 20 microservices and each service needs multiple instances, manually managing all containers becomes difficult.

Kubernetes automates:
- Container deployment.
- Scaling.
- Self-healing.
- Load distribution.
- Rolling updates.
- Service discovery.
===============================================================================================
Q3. What is the difference between Docker and Kubernetes?
Docker												Kubernetes
Builds and runs containers.							Orchestrates containers.
Provides container runtime capabilities.			Manages containerized applications across nodes.
Can run containers on one machine.					Manages workloads across a cluster.
Does not provide Kubernetes-style orchestration by itself.	Provides scheduling, scaling and self-healing.
===============================================================================================
Q4. What is a Kubernetes cluster?
Answer:

A Kubernetes cluster is a group of machines working together to run containerized applications.

It consists of:
- Control Plane – manages the cluster.
- Worker Nodes – run application workloads
===============================================================================================
Q5. What is a Node?
Answer:

A Node is a physical or virtual machine in a Kubernetes cluster where Pods run.

Each worker node typically contains:
- Kubelet.
- Container runtime.
- Kube-proxy or an equivalent networking implementation.
===============================================================================================
Q6. What is a Pod?
Answer:

A Pod is the smallest deployable unit in Kubernetes.

It contains one or more containers that share:
- Network namespace and IP address.
- Port space.
- Optionally shared storage volumes.
Usually, we run one main application container per Pod.
===============================================================================================
Q7. Can a Pod contain multiple containers?
Answer:

Yes. A Pod can contain multiple tightly coupled containers.

Example:
- Main container 		– Spring Boot application.
- Sidecar container 	– log forwarding agent.
They share the Pod's network and can communicate through localhost.
===============================================================================================
Q8. What happens when a Pod crashes?
Answer:

It depends on the Pod's controller and restart policy.

For a Deployment-managed Pod, Kubernetes tries to maintain the desired number of replicas. The container may be restarted, or the failed Pod may be replaced.
===============================================================================================
Q9. What is a Namespace?
Answer:

A Namespace logically separates resources inside a Kubernetes cluster.

For example:
- development
- uat
- production

We can deploy different applications into different namespaces.

kubectl create namespace development
kubectl get namespaces
===============================================================================================
Q10. What is the difference between a Pod and a Container?
Answer:

A container runs an application, whereas a Pod is the Kubernetes object that hosts one or more containers.

A Pod provides a shared network and storage context for its containers.
===============================================================================================
2. Kubernetes Architecture

Q11. What are the main components of Kubernetes architecture?
Answer:

Kubernetes architecture has two major parts:

Control Plane:
- API Server.
- Scheduler.
- Controller Manager.
- etcd.

Worker Node:
- Kubelet.
- Container Runtime.
- Kube-proxy or equivalent networking implementation.
===============================================================================================
Q12. What is the API Server?
Answer:

The API Server is the entry point to the Kubernetes cluster.

Whenever we execute:
kubectl get pods

kubectl communicates with the API Server, which processes the request.
===============================================================================================
Q13. What is etcd?
Answer:

etcd is a distributed key-value database that stores Kubernetes cluster state and configuration.

It stores information such as:
- Pods.
- Deployments.
- Services.
- ConfigMaps.
- Secrets.
- Cluster configuration.
===============================================================================================
Q14. What is the Scheduler?
Answer:

The Scheduler decides which worker node should run a newly created Pod.

It considers:
- CPU and memory requests.
- Node selectors.
- Node affinity.
- Taints and tolerations.
- Other scheduling constraints.
===============================================================================================
Q15. What is the Controller Manager?
Answer:

The Controller Manager runs controllers that continuously compare the actual cluster state with the desired state.

For example, if we configure three replicas but only two Pods are running, the Deployment and ReplicaSet controllers work to create the missing Pod.
===============================================================================================
Q16. What is Kubelet?
Answer:

Kubelet is an agent running on each worker node.

It communicates with the API Server and ensures that the containers specified in assigned Pods are running as expected.
===============================================================================================
Q17. What is Kube-proxy?
Answer:

Kube-proxy implements Service networking rules on nodes, traditionally using iptables or IPVS.

It helps route traffic to the appropriate backend Pods. Some Kubernetes networking implementations provide equivalent functionality without kube-proxy.
===============================================================================================
3. Kubernetes Commands and Environment
Q18. What is kubectl?
Answer:

kubectl is the command-line tool used to interact with a Kubernetes cluster.

Examples:
kubectl get pods
kubectl get nodes
kubectl describe pod nginx
kubectl logs nginx
kubectl delete pod nginx
===============================================================================================
Q19. What is the difference between get and describe?
Answer:
- kubectl get displays a summary of Kubernetes resources.
- kubectl describe displays detailed information, including configuration, conditions and related events.
===============================================================================================
Q20. What is the difference between kubectl apply and kubectl create?
Answer:
- kubectl create creates a resource and fails if it already exists.
- kubectl apply creates or updates resources based on the supplied configuration.
For declarative configuration management, kubectl apply is commonly preferred.
===============================================================================================
Q21. What is the difference between kubectl logs and kubectl describe?
Answer:
- kubectl logs displays application container logs.
- kubectl describe displays Kubernetes resource information, status, conditions and events.
===============================================================================================
4. Pods, Labels and Selectors
Q22. What is a Label in Kubernetes?
Answer:

A Label is a key-value pair attached to a Kubernetes resource.

Example:
labels:
  app: contact-service
  environment: development

Labels help identify and organize Kubernetes resources.
===============================================================================================
Q23. What is a Selector?
Answer:

A Selector identifies resources based on their labels.

Example:
selector:
  app: contact-service

This selector matches resources with the label app: contact-service.
===============================================================================================
Q24. What is the difference between Labels and Annotations?
Answer:
- Labels are used to identify and select Kubernetes resources.
- Annotations store additional descriptive metadata.
For example, we use labels to select Pods for a Service, while annotations can store deployment information or configuration details.
===============================================================================================
Q25. What is a Multi-container Pod?
Answer:

A Pod containing multiple containers that work closely together.

Example: An application container and a logging sidecar container.
===============================================================================================
5. Deployments and ReplicaSets
Q26. What is a Deployment?
Answer:

A Deployment manages application Pods and provides declarative updates.

It supports:
- Scaling.
- Rolling updates.
- Rollbacks.
- Self-healing through ReplicaSets.
===============================================================================================
Q27. What is a ReplicaSet?
Answer:

A ReplicaSet ensures that the required number of identical Pods are running.

For example, if we configure three replicas, it tries to maintain three matching Pods.
===============================================================================================
Q28. What is the difference between Deployment and ReplicaSet?
Answer:

A ReplicaSet maintains the desired number of Pods.

A Deployment manages ReplicaSets and provides additional functionality such as rolling updates and rollbacks.
===============================================================================================
Q29. What is a Rolling Update?
Answer:
A Rolling Update gradually replaces old application Pods with new Pods without requiring the entire application to be stopped at once.

Example:
We have four running Pods. Kubernetes gradually replaces them with Pods running the new application version.
===============================================================================================
Q30. How do you rollback a Deployment?
Answer:

We can use:
kubectl rollout undo deployment/contact-service

To check deployment history:
kubectl rollout history deployment/contact-service
===============================================================================================
Q31. What is self-healing in Kubernetes?
Answer:

Self-healing means Kubernetes automatically tries to recover from failures and maintain the desired state.

For example, if one of three Deployment-managed Pods fails, Kubernetes attempts to create a replacement.
===============================================================================================
6. Kubernetes Networking
Q32. What is a Kubernetes Service?
Answer:

A Service provides a stable network endpoint to access a group of Pods.

Since Pod IP addresses can change, Services provide a stable way for applications to communicate.
===============================================================================================
Q33. What are the different Service types?
Answer:

There are four commonly discussed Service types:
Type			Purpose
ClusterIP		Internal cluster communication.
NodePort		Exposes a Service through a port on each node.
LoadBalancer	Exposes a Service through an external load balancer, when supported.
ExternalName	Maps a Service name to an external DNS name.
===============================================================================================
Q34. What is Ingress?
Answer:

Ingress manages HTTP and HTTPS routing from outside the cluster to Services inside the cluster.

For example:
api.example.com/contacts
          |
        Ingress
          |
    Contact Service
          |
      Contact Pods

Ingress requires an Ingress Controller to implement the routing.
===============================================================================================
Q35. How do two microservices communicate inside Kubernetes?
Answer:

They typically communicate using Kubernetes Service DNS names.

For example:
http://notification-service:8080

The contact-service Pod can use this DNS name to communicate with notification-service.
===============================================================================================
Q36. What is CoreDNS?
Answer:

CoreDNS provides DNS-based service discovery inside Kubernetes.

It allows applications to discover Services using their DNS names instead of hardcoded Pod IP addresses.
===============================================================================================
7. ConfigMaps and Secrets

Q37. What is a ConfigMap?
Answer:

A ConfigMap stores non-sensitive configuration data separately from application container images.

Examples:
- Application environment.
- Database hostname.
- Feature flags.
- Application properties.
===============================================================================================
Q38. What is a Secret?
Answer:

A Secret stores sensitive information such as:
- Database passwords.
- API tokens.
- Credentials.
Kubernetes Secrets are not automatically encrypted in etcd by default. Production clusters should configure encryption at rest and appropriate access controls.
===============================================================================================
Q39. What is the difference between ConfigMap and Secret?
Answer:

ConfigMaps store non-sensitive configuration, whereas Secrets store sensitive information.

Both can be consumed through environment variables or mounted files.
===============================================================================================
Q40. How can we pass environment variables to a Spring Boot application?
Answer:

We can configure environment variables in the Deployment.

For example:
env:
  - name: SPRING_PROFILES_ACTIVE
    value: development

Spring Boot reads this as an environment variable and activates the development profile.
===============================================================================================
8. Storage Management

Q41. What is a Volume in Kubernetes?
Answer:

A Volume provides storage that can be accessed by containers inside a Pod.

Depending on the volume type, data may survive container restarts or Pod replacement.
===============================================================================================
Q42. What is a Persistent Volume (PV)?
Answer:

A Persistent Volume is a storage resource available to the Kubernetes cluster.

It represents storage provisioned manually or dynamically.
===============================================================================================
Q43. What is a Persistent Volume Claim (PVC)?
Answer:

A PVC is a request for storage made by an application.

Kubernetes matches the claim with a suitable Persistent Volume or provisions storage dynamically through a StorageClass.
===============================================================================================
Q44. What is a StorageClass?
Answer:

A StorageClass defines how storage should be dynamically provisioned.

For example, in AWS EKS, a StorageClass can use the EBS CSI driver to provision an EBS volume.
===============================================================================================
Q45. What happens to PVC data when a Pod is deleted?
Answer:

Deleting a Pod does not normally delete its PVC.

The persistent data can be attached to a replacement Pod, subject to the storage access mode and other constraints.
===============================================================================================
Part 2: Intermediate to Advanced

9. Health Checks and Resource Management
===============================================================================================
Q46. What are Kubernetes Probes?
Answer:

Probes are health checks Kubernetes uses to understand whether a container is healthy and ready to serve traffic.

There are three types:
Probe				Purpose
Liveness			Checks whether the application is alive.
Readiness			Checks whether the application can receive traffic.
Startup				Checks whether the application has finished starting.
===============================================================================================
Q47. What happens when a Liveness Probe fails?
Answer:

Kubernetes considers the container unhealthy and restarts it after the configured failure threshold is reached.
===============================================================================================
Q48. What happens when a Readiness Probe fails?
Answer:

The Pod is marked as not ready, and it is removed from the ready endpoints used by its Service.

The container is not necessarily restarted.
===============================================================================================
Q49. What is the difference between Liveness and Readiness?
Answer:

Liveness determines whether the application needs restarting.
Readiness determines whether the application should receive traffic.

For example, a Spring Boot application may be running but still connecting to its database. It may not be ready to receive requests.
===============================================================================================
Q50. What is a Startup Probe?
Answer:

A Startup Probe gives slow-starting applications sufficient time to initialize.

Until the Startup Probe succeeds, Kubernetes does not run the configured Liveness and Readiness probes.
===============================================================================================
Q51. What are CPU and Memory Requests?
Answer:

Requests define the amount of CPU and memory Kubernetes uses when scheduling a Pod.

Example:
resources:
  requests:
    cpu: "500m"
    memory: "512Mi"

This tells the Scheduler that the Pod requires 0.5 CPU and 512 MiB memory.
===============================================================================================
Q52. What are CPU and Memory Limits?
Answer:

Limits define the maximum resource usage allowed for a container.

Example:
resources:
  limits:
    cpu: "1"
    memory: "1Gi"

- CPU exceeding its limit is generally throttled.
- Memory exceeding its limit can result in the container being terminated with an OOMKilled status.
===============================================================================================
Q53. What is OOMKilled?
Answer:

OOMKilled means a container was terminated because it exceeded its memory limit or was selected by the system's out-of-memory handling mechanism.

Common troubleshooting commands:
kubectl describe pod <pod-name>
kubectl get pod <pod-name>
kubectl logs <pod-name> --previous
===============================================================================================
Q54. What is CPU Throttling?
Answer:

CPU throttling occurs when a container tries to consume more CPU than its configured CPU limit allows.

This can increase application latency, particularly under high traffic.
===============================================================================================
10. Scaling and Scheduling

Q55. What is HPA?
Answer:

HPA stands for Horizontal Pod Autoscaler.

It automatically increases or decreases the number of Pod replicas based on metrics such as CPU, memory or custom metrics.

Example:
kubectl autoscale deployment contact-service \
  --cpu-percent=70 \
  --min=2 \
  --max=10
===============================================================================================
Q56. What is VPA?
Answer:

VPA stands for Vertical Pod Autoscaler.

It recommends or adjusts CPU and memory resource requests for individual Pods based on observed resource usage.

Its behavior depends on the configured update mode.
===============================================================================================
Q57. What is Cluster Autoscaler?
Answer:

Cluster Autoscaler automatically adjusts the number of worker nodes based on scheduling requirements and node utilization.

For example, if Pods cannot be scheduled because the cluster lacks capacity, it may add nodes, provided the infrastructure and autoscaler configuration allow it.
===============================================================================================
Q58. What is the difference between HPA, VPA and Cluster Autoscaler?
Component				What it scales
HPA						Number of Pods.
VPA						CPU and memory resources per Pod.
Cluster Autoscaler		Number of worker nodes.
===============================================================================================
Q59. What is Node Affinity?
Answer:

Node Affinity allows us to schedule Pods on nodes that match specific label requirements.

Example: Schedule a workload only on nodes labelled workload=backend.
===============================================================================================
Q60. What are Taints and Tolerations?
Answer:

Taints are applied to nodes to restrict which Pods can be scheduled there.
Tolerations allow Pods to tolerate matching node taints.

Important: A toleration allows a Pod to be scheduled on a tainted node, but it does not guarantee that it will be scheduled there.
===============================================================================================
Q61. What is the difference between Node Selector and Node Affinity?
Answer:

Node Selector provides simple label-based node selection.

Node Affinity provides more flexible rules, including required and preferred scheduling conditions.
===============================================================================================
Q62. What is FailedScheduling?
Answer:

FailedScheduling means the Scheduler could not find a suitable node for the Pod.

Common reasons:
- Insufficient CPU.
- Insufficient memory.
- Node affinity mismatch.
- Untolerated taints.
- Node Pod capacity reached.
- Storage topology constraints.
Useful command:
kubectl describe pod <pod-name>
===============================================================================================
Q63. What is Resource Contention?
Answer:

Resource contention occurs when multiple workloads compete for limited resources such as CPU, memory, disk I/O or network bandwidth.

For example, if several Pods heavily consume CPU on the same node, application latency can increase.
=============================================================================================== 
11. Advanced Kubernetes Workloads

Q64. What is a StatefulSet?
Answer:

A StatefulSet manages stateful applications that need stable identities and persistent storage.

Examples:
- Kafka brokers.
- Database instances.
- Distributed storage systems.
Unlike ordinary Deployment Pods, StatefulSet Pods have stable ordinal identities.
===============================================================================================
Q65. What is a DaemonSet?
Answer:

A DaemonSet ensures that a Pod runs on each eligible node.

Examples:
- Log collection agents.
- Monitoring agents.
- Node-level networking agents.
Eligibility can be restricted using node selectors, affinity and taints/tolerations.
===============================================================================================
Q66. What is a Job?
Answer:

A Job runs a task until it completes successfully.

Example: A one-time database migration or report generation task.
===============================================================================================
Q67. What is a CronJob?
Answer:

A CronJob schedules Jobs to execute repeatedly at specified times.

Example: Generate a report every hour.
===============================================================================================
Q68. What is the difference between Deployment, Job and CronJob?
Resource			Purpose
Deployment			Runs continuously.
Job					Runs until a task completes.
CronJob				Runs Jobs on a schedule.
===============================================================================================
Q69. What is a Headless Service?
Answer:

A Headless Service is a Service configured with:
clusterIP: None

It does not provide a normal virtual Service IP. Instead, DNS can return individual Pod addresses.

It is commonly used with StatefulSets.
===============================================================================================
12. Helm and Deployment Management

Q70. What is Helm?
Answer:

Helm is a Kubernetes package manager used to define, install, upgrade and manage Kubernetes applications.

It helps reuse Kubernetes templates across multiple environments.
===============================================================================================
Q71. What is a Helm Chart?
Answer:

A Helm Chart is a package containing Kubernetes resource templates, configuration defaults and chart metadata.

Example:
contact-management/
├── Chart.yaml
├── values.yaml
└── templates/
    ├── deployment.yaml
    ├── service.yaml
    └── configmap.yaml
===============================================================================================
Q72. What is values.yaml?
Answer:

values.yaml contains default configuration values used by Helm templates.

For example:
contact:
  replicas: 2
  image: contact-service:1.0
===============================================================================================
Q73. What is the difference between values.yaml and templates?
Answer:
- values.yaml stores configurable values.
- templates/ contains Kubernetes resource definitions with placeholders.
Helm combines them to generate Kubernetes manifests.
===============================================================================================
Q74. How do you deploy an application using Helm?
Answer:
helm upgrade --install contact-management \
  ./helm/contact-management \
  -n development --create-namespace

This installs the release if it doesn't exist, or upgrades it if it does.
===============================================================================================
Q75. How do you rollback a Helm release?
Answer:
helm history contact-management -n development

Then:
helm rollback contact-management 1 -n development
This rolls the release back to revision 1.
===============================================================================================
Q76. How do you validate Helm templates without deploying?
Answer:
helm lint ./helm/contact-management

helm template contact-management \
  ./helm/contact-management

helm lint checks chart structure and common issues. helm template renders the Kubernetes YAML locally.
===============================================================================================
13. Kubernetes Security

Q77. What is RBAC?
Answer:

RBAC stands for Role-Based Access Control.
It controls who can perform which operations on Kubernetes resources.

For example, a developer may be allowed to view Pods but not delete Deployments in production.
===============================================================================================
Q78. What is a Role?
Answer:

A Role defines permissions within a particular Namespace.
Example: Allow users to get, list and watch Pods in the development namespace.
===============================================================================================
Q79. What is a ClusterRole?
Answer:

A ClusterRole defines permissions at cluster scope or permissions that can be reused through RoleBindings.
It can grant access to cluster-scoped resources or namespaced resources across namespaces, depending on how it is bound.
===============================================================================================
Q80. What is the difference between RoleBinding and ClusterRoleBinding?
Answer:
- RoleBinding grants permissions within a specific namespace.
- ClusterRoleBinding grants the referenced ClusterRole permissions across the cluster.
===============================================================================================
Q81. What is a ServiceAccount?
Answer:

A ServiceAccount provides an identity for an application or process running inside a Pod.
It allows workloads to authenticate to the Kubernetes API Server when authorized.
===============================================================================================
Q82. What is a NetworkPolicy?
Answer:

A NetworkPolicy controls network traffic allowed to or from selected Pods.

Example:
Allow only the contact-service Pods to communicate with the PostgreSQL Pods.
NetworkPolicy enforcement requires a compatible networking plugin.
===============================================================================================
Q83. What is Security Context?
Answer:

A Security Context defines security-related settings for a Pod or container.

Examples:
- Run as a non-root user.
- Drop Linux capabilities.
- Configure privilege escalation.
- Set filesystem permissions.
===============================================================================================
Q84. How do you check whether a user can delete Pods?
Answer:
kubectl auth can-i delete pods -n production

It checks whether the current identity has permission to delete Pods in production.
===============================================================================================
14. Monitoring and Troubleshooting
Q85. What are Kubernetes Events?
Answer:

Events are messages generated by Kubernetes components to describe important activities or problems in the cluster.

Examples:
- Scheduled.
- Pulling.
- FailedScheduling.
- FailedMount.
- BackOff.
- Unhealthy.
Command:
kubectl get events -A
===============================================================================================
Q86. What is CrashLoopBackOff?
Answer:

CrashLoopBackOff means a container repeatedly starts, crashes and gets restarted. Kubernetes progressively increases the delay between restart attempts.

Common causes:
- Application startup failure.
- Incorrect configuration.
- Missing environment variables.
- Database connectivity failure.
- Memory issues.
===============================================================================================
Q87. What is ImagePullBackOff?
Answer:

ImagePullBackOff means Kubernetes could not download the container image and is waiting before retrying.

Common causes:
- Incorrect image name.
- Incorrect image tag.
- Private registry authentication failure.
- Network connectivity problems.
===============================================================================================
Q88. What is FailedMount?
Answer:

FailedMount means Kubernetes failed to mount the required volume or storage into the Pod.

Common causes:
- PVC not bound.
- Storage unavailable.
- Incorrect volume configuration.
- Permission issues.
===============================================================================================
Q89. What is BackOff?
Answer:

BackOff means Kubernetes is waiting before retrying an operation that previously failed.

The exact operation depends on the event context.
===============================================================================================
Q90. What is the difference between kubectl logs and centralized logging?
Answer:

kubectl logs retrieves container logs from Kubernetes while available.

Centralized logging tools such as Loki and Elasticsearch collect and retain logs across Pods and nodes, making historical investigation easier.
===============================================================================================
Q91. What is Prometheus?
Answer:

Prometheus is a monitoring and metrics collection system.

It collects metrics such as:
- CPU usage.
- Memory usage.
- Request count.
- Application latency.
- Error rates.
===============================================================================================
Q92. What is Grafana?
Answer:

Grafana is a visualization and dashboard platform.

It connects to data sources such as Prometheus and Loki to display metrics, logs and alerts.
===============================================================================================
Q93. What is the difference between Metrics and Logs?
Answer:
- Metrics are numerical measurements over time, such as CPU usage and request latency.
- Logs are timestamped records of application or system events.
Both are useful for troubleshooting production issues.
Part 3: Advanced / Expert Interview Questions
These questions are especially important for Senior Software Engineer, Backend Engineer, SRE and Platform Engineer interviews.
===============================================================================================
15. Production Kubernetes Architecture
Q94. What happens internally when you execute kubectl apply -f deployment.yaml?
Answer:

The following sequence happens:
1. kubectl sends the Deployment definition to the API Server.
2. API Server validates the request.
3. Admission controllers perform applicable checks and modifications.
4. The API Server persists the desired state in etcd.
5. Deployment Controller notices the new Deployment.
6. It creates or updates a ReplicaSet.
7. ReplicaSet Controller creates the required Pods.
8. Scheduler assigns unscheduled Pods to suitable nodes.
9. Kubelet on the selected nodes instructs the container runtime to create containers.
10. The application starts running.
===============================================================================================
Q95. What happens when a worker node goes down?
Answer:

When a worker node becomes unavailable:
1. The control plane detects node health problems through node status and heartbeats.
2. The Node Controller updates the node condition.
3. Pods on the unavailable node may eventually be marked for eviction.
4. A Deployment's ReplicaSet attempts to maintain the required number of replicas.
5. Replacement Pods can be scheduled on healthy nodes, subject to available capacity and constraints.
Important: Recovery is not necessarily immediate. Detection and eviction involve configured timing and tolerations.
===============================================================================================
Q96. What happens if the Kubernetes API Server goes down?
Answer:

Existing containers may continue running because kubelet and the container runtime can continue managing already-running workloads.

However:
- kubectl operations may fail.
- New scheduling decisions cannot be processed normally.
- Controllers cannot reconcile cluster state.
- New changes cannot be reliably applied.
The impact depends on which control-plane components are unavailable.
===============================================================================================
Q97. What happens if etcd goes down?
Answer:

The Kubernetes control plane loses access to its persistent cluster state.

Consequences include:
- API operations that require etcd may fail.
- Controllers cannot reliably read or persist changes.
- Scheduling and resource management may be disrupted.
Existing containers can continue running, but cluster management is affected.
===============================================================================================
Q98. What is Desired State and Actual State?
Answer:

Desired State is what we declare in Kubernetes configuration.
Actual State is what is currently running in the cluster.

Example:
spec:
  replicas: 3

Desired state = 3 Pods.
Actual state = 2 Pods.

Kubernetes controllers continuously try to reconcile the actual state with the desired state.
===============================================================================================
Q99. What is the Kubernetes Reconciliation Loop?
Answer:

It is the continuous process of checking the actual state against the desired state and taking corrective action.

Example:
Desired replicas = 3
Actual replicas  = 2
        |
        v
ReplicaSet Controller detects mismatch
        |
        v
Creates another Pod
        |
        v
Actual replicas = 3
===============================================================================================
Q100. How does Kubernetes provide high availability?
Answer:

Kubernetes supports high availability through:
- Multiple control-plane instances.
- Multiple worker nodes.
- Multiple application replicas.
- Pod anti-affinity or topology spread constraints.
- Load balancing through Services.
- Health checks and self-healing.
- Highly available external storage and dependencies.
Simply deploying three replicas does not guarantee high availability if all three Pods run on the same worker node.
===============================================================================================
16. Advanced Networking
Q101. How does traffic reach a Pod from outside the Kubernetes cluster?
Answer:

A typical HTTP request flow is:
External Client
      |
      v
Cloud Load Balancer
      |
      v
Ingress Controller
      |
      v
Kubernetes Service
      |
      v
Contact Management Pod
      |
      v
Spring Boot Application

The actual architecture depends on whether the application uses Ingress, Gateway API, a LoadBalancer Service or another networking arrangement.
===============================================================================================
Q102. How does a Kubernetes Service identify its backend Pods?
Answer:

A Service uses label selectors to identify matching Pods.

Example:
selector:
  app: contact-service

Kubernetes maintains Service endpoints through EndpointSlices, which identify the backend Pod IP addresses and ports.
===============================================================================================
Q103. What is kube-proxy and how does it work?
Answer:

Kube-proxy implements Service networking rules on nodes.

Traditionally, it uses iptables or IPVS to route traffic destined for a Service to its backend Pods.
===============================================================================================
Q104. What is the difference between Pod IP and Service IP?
Answer:
- Pod IP identifies an individual Pod and can change when the Pod is replaced.
- Service IP provides a stable virtual endpoint for accessing matching backend Pods.
===============================================================================================
Q105. What is Network Policy isolation?
Answer:

Network Policy isolation means restricting communication between Pods based on defined rules.

For example:
Contact Service  ---> PostgreSQL  Allowed
Notification     ---> PostgreSQL  Denied

This reduces unnecessary communication between services.
===============================================================================================
17. Advanced Scheduling and Resource Management
Q106. How does Kubernetes decide which node should run a Pod?
Answer:

The Scheduler performs two broad stages:
1. Filtering – removes nodes that do not satisfy the Pod's requirements.
2. Scoring – ranks eligible nodes based on scheduling preferences and scoring plugins.
The highest-ranked suitable node is selected.
===============================================================================================
Q107. Why can a Pod remain Pending even when CPU and memory appear available?
Answer:

Because CPU and memory are not the only scheduling requirements.

Other reasons include:
- Node affinity mismatch.
- Untolerated taints.
- PVC or storage topology constraints.
- Maximum Pod capacity reached.
- Pod topology spread constraints.
- Resource requests exceeding allocatable capacity.
Also, scheduling is based on resource requests and allocatable capacity, not simply current CPU or memory usage.
===============================================================================================
Q108. What is the difference between Requests and Limits from a production perspective?
Answer:

Requests influence scheduling and resource guarantees.

Limits constrain container resource usage.

For example, if we configure:
resources:
  requests:
    cpu: "500m"
    memory: "512Mi"
  limits:
    cpu: "1"
    memory: "1Gi"

Kubernetes schedules based on the requested resources, while the container is constrained by the limits.

Incorrect resource sizing can cause CPU throttling, OOMKilled containers or scheduling failures.
===============================================================================================
Q109. What happens when a node runs out of memory?
Answer:

The Linux kernel may invoke the Out-Of-Memory Killer to terminate processes to recover memory.

Kubernetes may report node memory pressure and take eviction actions.

A container terminated due to exceeding its own memory limit can show OOMKilled, while node-level OOM situations can affect workloads differently.
===============================================================================================
Q110. Can we use HPA and VPA together?
Answer:

Yes, but they need careful configuration.

If both HPA and VPA adjust behavior based on CPU or memory utilization, they can influence each other.

For example:
- HPA increases the number of Pods.
- VPA changes CPU or memory requests.
A common approach is to use HPA for replica scaling and VPA in recommendation-only mode initially, then evaluate how resource adjustments affect autoscaling.
===============================================================================================
Q111. Why is Cluster Autoscaler not always able to scale the cluster?
Answer:

Possible reasons include:
- Cloud provider quota reached.
- Maximum node group size reached.
- No suitable instance type available.
- Invalid node group configuration.
- Pod scheduling constraints that no available node type can satisfy.
- Cloud infrastructure provisioning failures.
===============================================================================================
18. Production Troubleshooting Scenarios
These are particularly important because interviewers often give you an incident and ask how you would investigate it.
===============================================================================================
Q112. Your Spring Boot Pod is in CrashLoopBackOff. How will you troubleshoot it?
Answer:

I would follow this sequence:

Step 1: Check Pod status
kubectl get pods -n production

Step 2: Check Pod details and events
kubectl describe pod <pod-name> -n production

Step 3: Check previous container logs
kubectl logs <pod-name> -n production --previous

Step 4: Check resource usage
kubectl top pod <pod-name> -n production

Step 5: Investigate the root cause

I would check:
- Application startup exceptions.
- Database connectivity.
- Incorrect ConfigMaps or Secrets.
- Liveness Probe failures.
- Memory limits.
- Container exit codes.
I would fix the root cause instead of repeatedly restarting the Pod.
===============================================================================================
Q113. Your application is running, but users are receiving HTTP 503 errors. What will you check?
Answer:

I would investigate the complete traffic path:
1. Check whether the Pods are running.
2. Check whether the Pods are Ready.
3. Check Service endpoints and EndpointSlices.
4. Check Ingress Controller logs.
5. Check readiness probes.
6. Check whether the application is accepting requests.
7. Check upstream dependencies.

Useful commands:
kubectl get pods -n production
kubectl get svc -n production
kubectl get endpointslices -n production
kubectl describe ingress -n production

A running Pod does not necessarily mean it is ready to receive traffic.
Q114. Your application latency suddenly increases. How will you troubleshoot?
Answer:

I would investigate multiple layers.

Kubernetes:
- CPU throttling.
- Memory pressure.
- Pod restarts.
- Node resource contention.
- Network issues.
Application:
- Thread pool exhaustion.
- Slow database queries.
- Connection pool saturation.
- Garbage collection pauses.
Monitoring:
- P95 and P99 latency.
- Request rate.
- Error rate.
- CPU and memory metrics.
I would correlate application metrics, logs and infrastructure metrics to identify the bottleneck.
===============================================================================================
Q115. Your Pod is Pending because of Insufficient Memory. What will you do?
Answer:

First, I would check the Pod resource requests and node allocatable memory.
kubectl describe pod <pod-name>
kubectl describe nodes
kubectl top nodes

Then I would:
- Verify whether memory requests are too high.
- Check resource allocation by other Pods.
- Check whether node capacity needs to be increased.
- Consider Cluster Autoscaler if configured.
I would not blindly reduce memory requests because this could create memory pressure later.
===============================================================================================
Q116. One Pod is consuming very high CPU. What will you do?
Answer:

I would:
1. Identify the Pod using kubectl top pods.
2. Check its CPU requests and limits.
3. Check whether CPU throttling is happening.
4. Examine application metrics and logs.
5. Investigate expensive queries, loops or high request volume.
6. Scale replicas if additional capacity is needed and the application can scale horizontally.
===============================================================================================
Q117. A Deployment has four replicas, but only two Pods are running. How will you investigate?
Answer:

I would check:
kubectl get deployment
kubectl get replicasets
kubectl get pods -o wide
kubectl describe deployment <deployment-name>

Then I would inspect events for:
- FailedScheduling.
- ImagePullBackOff.
- CrashLoopBackOff.
- Resource constraints.
- Admission or quota restrictions.
The goal is to identify why the desired number of replicas cannot be achieved.
===============================================================================================
Q118. Your application cannot connect to Redis inside Kubernetes. What will you check?
Answer:

I would verify:
1. Redis Pod is running and Ready.
2. Redis Service exists.
3. Service selector matches Redis Pod labels.
4. Service port and targetPort are correct.
5. DNS resolution works.
6. NetworkPolicy allows traffic.
7. Redis is listening on the expected interface and port.
8. Credentials and authentication are correct.

For example:
kubectl get pods -n production
kubectl get svc redis-service -n production
kubectl get endpointslices -n production
kubectl get networkpolicies -n production

I would also test connectivity from a temporary diagnostic Pod.
===============================================================================================
Q119. Your container was OOMKilled. How will you identify the reason?
Answer:

I would check:
kubectl describe pod <pod-name>
kubectl logs <pod-name> --previous
kubectl top pod <pod-name>

Then investigate:
- Memory limit.
- Actual memory usage.
- JVM heap configuration.
- Direct memory and native memory.
- Memory leaks.
- Request processing spikes.
For a Java application, I would also evaluate JVM heap sizing relative to the container memory limit.
===============================================================================================
Q120. Your application works locally but fails inside Kubernetes. What could be the reason?
Answer:

Possible reasons include:
- Incorrect environment variables.
- Missing Secrets or ConfigMaps.
- Incorrect Service DNS.
- NetworkPolicy restrictions.
- Incorrect container port.
- File permission issues.
- Incorrect image or application profile.
- Insufficient resources.
- External dependency connectivity.
I would compare the local and Kubernetes runtime configurations.
===============================================================================================
19. AWS EKS and Production Deployment

Q121. What is Amazon EKS?
Answer:

Amazon Elastic Kubernetes Service (EKS) is AWS's managed Kubernetes service.

AWS manages the Kubernetes control plane, while worker workloads run on EC2 nodes or supported alternatives such as Fargate.
Q122. What is the difference between EKS and self-managed Kubernetes?
Answer:

In self-managed Kubernetes, we are responsible for operating the control plane and worker infrastructure.

In EKS, AWS manages the Kubernetes control plane, including its availability and integration with AWS services.

We still manage workload configuration, security, networking choices, worker capacity and application operations.
===============================================================================================
Q123. What are EKS Node Groups?
Answer:

Node Groups are collections of worker nodes managed as a group.

They can be used to organize capacity by:
- Instance type.
- Workload type.
- Availability Zone.
- Scaling requirements.
===============================================================================================
Q124. What is AWS Fargate in EKS?
Answer:

AWS Fargate provides serverless compute for supported Kubernetes Pods.

We don't manage EC2 worker nodes for those Pods.

However, Fargate has workload, networking and configuration constraints that must be considered.
===============================================================================================
Q125. How does an AWS Load Balancer Controller work?
Answer:

The AWS Load Balancer Controller watches Kubernetes resources and provisions or configures AWS load balancers.

For example:
- Ingress resources can be used to provision an Application Load Balancer.
- Service resources of type LoadBalancer can be used to provision a Network Load Balancer, depending on configuration.
===============================================================================================
Q126. How does IAM work with EKS?
Answer:

IAM controls access to AWS resources.

EKS supports IAM integration for:
- Cluster authentication and Kubernetes access.
- Pod-level AWS permissions using mechanisms such as EKS Pod Identity or IRSA.
For example, a Pod can be granted permission to access a specific S3 bucket without embedding AWS credentials inside the application.
===============================================================================================
Q127. How do you securely manage application Secrets in EKS?
Answer:

I would avoid storing actual credentials in Git or plain-text Helm values.

A production approach could include:
- AWS Secrets Manager.
- EKS Pod Identity or IRSA where needed.
- External Secrets Operator or Secrets Store CSI Driver.
- Kubernetes RBAC.
- Encryption at rest.
- Secret rotation.
===============================================================================================
Q128. How would you deploy a Spring Boot microservice on EKS?
Answer:

My approach would be:
1. Build the Spring Boot application.
2. Create a Docker image.
3. Push the image to Amazon ECR.
4. Create Kubernetes Deployment and Service resources.
5. Configure ConfigMaps and Secrets.
6. Configure resource requests and limits.
7. Configure readiness, liveness and startup probes.
8. Deploy through Helm.
9. Configure Ingress or LoadBalancer.
10. Integrate monitoring, logging and alerts.
Part 4: Expert-Level Scenario Questions
These are the types of questions that distinguish someone who knows Kubernetes commands from someone who can operate Kubernetes in production.
===============================================================================================
Q129. You have 10 microservices. One service is consuming excessive CPU and affecting other services. How would you prevent this?
Answer:

I would use resource requests and limits to control resource consumption.

I would also:
- Configure HPA for horizontal scaling.
- Monitor CPU throttling.
- Use separate node pools for resource-intensive workloads if needed.
- Apply appropriate scheduling constraints.
- Monitor node-level resource contention.
- Investigate the application's CPU-intensive operations.
For stronger isolation, I would consider dedicated nodes and workload-specific scheduling policies.
===============================================================================================
Q130. Your Kafka consumer is experiencing high lag. Can Kafka lag affect the Kubernetes cluster?
Answer:

Yes, indirectly.

High Kafka lag itself does not necessarily affect Kubernetes, but the underlying consumer behavior can create resource pressure.

For example:
- Increasing consumer concurrency can increase CPU usage.
- Large message batches can increase memory consumption.
- Repeated retries can increase CPU and network usage.
- Excessive logging can affect disk I/O.
- Too many Pods can create node resource contention.
I would monitor Kafka lag together with Pod CPU, memory, restarts, throughput and processing latency.
===============================================================================================
Q131. How would you deploy a microservice without downtime?
Answer:

I would use:
- Multiple application replicas.
- Rolling updates.
- Readiness and liveness probes.
- Proper maxSurge and maxUnavailable settings.
- Graceful application shutdown.
- Appropriate termination grace period.
- Backward-compatible database changes.
Example:
strategy:
  type: RollingUpdate
  rollingUpdate:
    maxSurge: 1
    maxUnavailable: 0


This allows Kubernetes to create an additional Pod before removing an old one, subject to available capacity.

However, zero downtime also depends on application readiness, traffic routing, database compatibility and graceful connection handling.
===============================================================================================
Q132. How would you handle a production deployment that introduces a memory leak?
Answer:

I would:
1. Identify the affected Deployment and Pods.
2. Check memory usage trends.
3. Examine JVM memory and garbage collection metrics.
4. Compare the new version against the previous version.
5. Roll back if the issue is causing production impact.
6. Investigate heap dumps and memory profiles.
7. Fix the leak and validate in a lower environment.
8. Redeploy with appropriate monitoring.
Useful command:
kubectl rollout undo deployment/contact-service \
  -n production
===============================================================================================
Q133. How do you ensure that multiple replicas are distributed across different worker nodes?
Answer:

I would use Pod anti-affinity or topology spread constraints.

For example, topology spread constraints can distribute Pods across worker nodes or Availability Zones.

This avoids placing every replica on the same node or failure domain.
===============================================================================================
Q134. How would you design Kubernetes for a high-traffic application?
Answer:

I would consider:
1. Multiple replicas across Availability Zones.
2. HPA for application scaling.
3. Cluster Autoscaler or an appropriate node autoscaling solution.
4. Resource requests and limits.
5. Readiness and liveness probes.
6. Ingress and load balancing.
7. Pod topology spread constraints.
8. Network Policies.
9. Prometheus and Grafana.
10. Centralized logging.
11. External managed databases and caches where appropriate.
12. Disaster recovery and backup strategies.
The design must also account for application bottlenecks, database capacity and external dependencies.
===============================================================================================
Q135. How would you troubleshoot an entire cluster where multiple applications are experiencing latency?
Answer:

I would investigate at cluster, node and application levels.

Cluster level:
- Node readiness.
- Node pressure conditions.
- Pod scheduling failures.
- Network issues.
Node level:
- CPU and memory utilization.
- Disk pressure.
- Container runtime health.
- Network bandwidth.
Application level:
- P95/P99 latency.
- Thread pool saturation.
- Connection pool exhaustion.
- Garbage collection.
- Downstream service latency.
I would use Prometheus, Grafana, Loki, Kubernetes Events and application tracing to correlate the problem.
===============================================================================================
Q136. How would you perform a Kubernetes disaster recovery?
Answer:

I would establish a recovery strategy covering:
- Kubernetes configuration and deployment manifests.
- Helm charts and version-controlled values.
- Database backups and point-in-time recovery.
- Persistent volume snapshots.
- Secrets and external configuration backups.
- Container images.
- DNS and load balancer configuration.
- Documented recovery procedures.
I would regularly test restoration, rather than assuming that backups are sufficient.
===============================================================================================
Part 5: Important Practical Commands for Interviews
These are commands you should be comfortable executing without referring to documentation.
Purpose								Command
List Pods							kubectl get pods -A
List Nodes							kubectl get nodes
List Deployments					kubectl get deployments -A
Describe Pod						kubectl describe pod <pod>
View logs							kubectl logs <pod>
View previous logs					kubectl logs <pod> --previous
Follow logs							kubectl logs -f <pod>
View Events							kubectl get events -A
Sort Events							kubectl get events --sort-by='.lastTimestamp'
Check CPU/Memory					kubectl top nodes
Check Pod resources					kubectl top pods -A
Check Services						kubectl get svc -A
Check EndpointSlices				kubectl get endpointslices -A
Check PVCs							kubectl get pvc -A
Check HPA							kubectl get hpa -A
Check NetworkPolicies				kubectl get networkpolicies -A
Check RBAC							kubectl get rolebindings -A
Check rollout						kubectl rollout status deployment/<name>
Rollback							kubectl rollout undo deployment/<name>
Debug resources						kubectl describe nodes
===============================================================================================
Part 6: What I Would Prioritize for Your Interview Preparation
Considering your senior backend engineering experience, I would not spend equal time on all 16 modules.
===============================================================================================
Priority 1 – Must be very strong
Highest priority
- Kubernetes architecture and internal working.
- Pods, Deployments and ReplicaSets.
- Services, DNS and Ingress.
- Requests, Limits and OOMKilled.
- Probes and self-healing.
- HPA, VPA and Cluster Autoscaler.
- Scheduling, Taints and Tolerations.
- Troubleshooting CrashLoopBackOff and FailedScheduling.
===============================================================================================
  Priority 2 – Production engineering
  High priority
- Helm and environment-specific deployment.
- RBAC and NetworkPolicies.
- Persistent Volumes and StorageClasses.
- Prometheus, Grafana and Loki.
- Rolling updates and rollback.
- EKS architecture and IAM.
===============================================================================================
  Priority 3 – Advanced knowledge
  Additional depth
- StatefulSets and DaemonSets.
- Kubernetes networking internals.
- etcd and control-plane failure.
- Pod topology spread.
- Disaster recovery.
- Cluster-level performance troubleshooting.
===============================================================================================
Q1. A Pod is in Pending state. Which component decides where it should run?
Kubelet
Scheduler
API Server
Controller Manager

Correct
The Scheduler selects a suitable worker node for an unscheduled Pod.


Q2. A container is running, but it should not receive traffic yet. Which probe handles this?
Liveness
Readiness
Startup
None

Correct
Readiness determines whether a Pod should receive Service traffic.


Q3. Your container exceeds its memory limit. What is the likely result?
CPU throttling
OOMKilled
FailedScheduling
ImagePullBackOff

Correct
Exceeding the container memory limit can result in OOMKilled.


Q4. Which component ensures the desired number of Pods are maintained?
ReplicaSet Controller
CoreDNS
Kube-proxy
Ingress Controller

Correct
The ReplicaSet controller maintains the desired number of matching Pods.


Q5. Which Kubernetes resource runs a task repeatedly on a schedule?
Deployment
DaemonSet
CronJob
StatefulSet

Correct
A CronJob creates Jobs according to a schedule.


Q6. Which component stores Kubernetes cluster state?
Scheduler
etcd
Kubelet
CoreDNS

Correct
etcd is the Kubernetes cluster's distributed key-value store.


Q7. Which autoscaler increases the number of application Pods?
VPA
HPA
Cluster Autoscaler
Kube-proxy

Correct
HPA adjusts the number of Pod replicas based on configured metrics.


Q8. Which resource provides a stable endpoint for accessing Pods?
ConfigMap
Secret
Service
ReplicaSet

Correct
A Service provides a stable virtual endpoint for matching Pods.
===============================================================================================
My recommendation
For your target of moving toward senior-level engineering and production ownership, focus especially on being able to explain what happens internally, why a failure occurs, how to investigate it, and how to prevent it.

Memorizing kubectl commands alone will not be enough for advanced interviews.

A good next step is to conduct a mock Kubernetes interview with 20 questions at a time, where you answer first and receive corrections, follow-up questions and scenario-based challenges.
===============================================================================================