===============================================================================================
Lesson 16 — AWS Elastic Kubernetes Service (EKS)
Next lesson in your Kubernetes roadmap
===============================================================================================
In this lesson, we'll move from your local Kind cluster to Kubernetes running on AWS EKS. We'll use production-oriented examples involving microservices, Kafka, Redis, PostgreSQL, and the operational challenges you encounter in EKS.

By the end, you should understand how EKS manages the Kubernetes control plane, how Pods get network connectivity and AWS permissions, how persistent storage works, and how to troubleshoot common EKS failures.
===============================================================================================
1. What is Amazon EKS?
Amazon Elastic Kubernetes Service (EKS) is AWS's managed Kubernetes service.

In a self-managed Kubernetes cluster, your team is responsible for operating the control plane components, including the API server, scheduler, controller manager, and etcd.

With EKS, AWS operates the Kubernetes control plane. You still manage the workloads, worker compute, networking configuration, permissions, storage, scaling, and application operations.

EKS architecture
![alt text](aws-eks-architecture.png)

Think of an EKS cluster as two major parts:
AWS-managed control plane
- Kubernetes API Server
- etcd
- Scheduler
- Controller Manager
AWS manages control-plane availability and scaling.

Kubernetes API communication

Your AWS account — VPC
Availability Zone A
EC2 worker node
- kubelet
- container runtime
- Pods

Availability Zone B
EC2 worker node
- kubelet
- container runtime
- Pods

You manage worker capacity, workloads, networking, permissions and storage.

AWS operates the control plane across multiple Availability Zones. Your worker nodes and application Pods run in your VPC.
===============================================================================================
2. Worker compute options

EKS supports several ways to run workloads:
Option					How it works									When to use
Managed Node Groups		AWS manages the EC2 node-group lifecycle		General production workloads
Self-managed nodes		You manage EC2 instances and their lifecycle	Specialized node requirements
Fargate					AWS runs Pods on managed serverless compute		Workloads that fit Fargate's constraints

Example: Suppose your sportsbook platform has these services:
- betplacement
- aggregationworker
- ptlworker
- redis
- prometheus

With Managed Node Groups, you might create separate node groups for general application workloads and memory-intensive workloads. Kubernetes scheduling decides which eligible node runs each Pod, based on resource requests, labels, affinity and taints.

A node group is not the same thing as a Kubernetes Deployment:
- Node group: manages EC2 worker capacity.
- Deployment: manages application Pod replicas.
===============================================================================================
3. EKS networking — a particularly important topic
In your local Kind cluster, networking is provided by the local cluster's CNI implementation. In EKS, the default networking implementation is the Amazon VPC CNI.

Its important job is to assign VPC IP addresses to Pods.
![alt text](eks-networking.png)

How Pod IP assignment works
1. An EC2 worker node launches in a VPC subnet.
2. The node receives an Elastic Network Interface (ENI).
3. The VPC CNI manages ENIs and available IP addresses.
4. When Kubernetes schedules a Pod, the CNI assigns it an available Pod IP.
5. The Pod can communicate using the VPC network.

For example:
VPC: 10.0.0.0/16

Subnet A: 10.0.1.0/24
  Worker Node 1: 10.0.1.10
  Pod A:         10.0.1.25
  Pod B:         10.0.1.26

Subnet B: 10.0.2.0/24
  Worker Node 2: 10.0.2.10
  Pod C:         10.0.2.25
  Pod D:         10.0.2.26

These are illustrative IPs. Actual assignment depends on the CNI configuration and available subnet capacity.

AWS's VPC CNI manages ENIs and maintains pools of available IP addresses to help Pods start quickly.

Production issue: subnet IP exhaustion
Imagine you have enough EC2 CPU and memory, but Pods remain in Pending or fail during startup because no more Pod IPs can be assigned.

Your first thought might be:
We need to increase the number of EC2 instances.

But the actual problem could be subnet IP exhaustion.

Even if your nodes have spare CPU and memory, the VPC CNI cannot assign an IP to a new Pod if the subnet has no available addresses.

This can affect:
- New Pod scheduling and startup.
- Horizontal Pod Autoscaler scale-outs.
- Deployment rollouts.
- Node provisioning.
AWS recommends planning subnet capacity based on node and Pod requirements. Prefix delegation and custom networking are possible approaches to address IPv4 capacity constraints. 
Amazon EKS+1


Useful commands:
kubectl get pods -A -o wide

kubectl get nodes -o wide

kubectl get daemonset aws-node -n kube-system

kubectl logs -n kube-system \
  -l k8s-app=aws-node \
  --tail=100


aws-node is the DaemonSet associated with the VPC CNI.
===============================================================================================
4. Public and private subnets
A common production architecture uses:
- Public subnets for internet-facing load balancers.
- Private subnets for worker nodes and application Pods.
- NAT Gateway or VPC endpoints for required outbound connectivity.

![alt text](public-and-private-networks.png)

For example, your application Pods can run in private subnets without having public IP addresses. An internet-facing load balancer can receive external traffic and forward it to the application.

The Kubernetes API endpoint can also be configured for public access, private access, or both. Restricting access to the endpoint is an important security consideration.
===============================================================================================
5. How external traffic reaches an EKS application
Consider a React application calling your Spring Boot service.

A common request path is:

Internet
   |
   v
AWS Application Load Balancer
   |
   v
Kubernetes Ingress
   |
   v
Kubernetes Service
   |
   v
Spring Boot Pods

The AWS Load Balancer Controller can provision and manage AWS load balancers from Kubernetes resources.
Understand the distinction:

Kubernetes resource	Typical AWS integration
Service with type: ClusterIP	Internal cluster access
Service with type: LoadBalancer	Commonly provisions an AWS Network Load Balancer, depending on configuration

Ingress	Can provision an Application Load Balancer through the AWS Load Balancer Controller

An Ingress object by itself does not create an AWS ALB. You need a compatible Ingress controller, such as the AWS Load Balancer Controller.
===============================================================================================
6. IAM integration — AWS permissions for Kubernetes
This is one of the most important differences between local Kubernetes and EKS.

There are two separate permission questions:
1. Who can access the Kubernetes cluster?
2. What AWS services can an application Pod access?

These are not the same permission system.
A. Human or CI/CD access to the cluster

For example, a developer runs:
kubectl get pods -A
The request involves AWS identity and EKS access configuration, followed by Kubernetes authorization.

EKS supports access entries and access policies to manage cluster access. Kubernetes RBAC can also be used to control what an authenticated identity can do.

For example:
- Developer: view Pods and Deployments.
- DevOps: manage Deployments and Services.
- Administrator: manage cluster resources.
===============================================================================================
B. Application Pod access to AWS services
Imagine your betplacement application needs to read a secret from AWS Secrets Manager.

A poor approach is to give the EC2 worker node's IAM role broad permissions and let every Pod inherit them.

A better approach is to give the specific application Pod its own AWS identity with only the permissions it needs.

EKS provides two common approaches:
- EKS Pod Identity: associates an IAM role with a Kubernetes ServiceAccount through the EKS Pod Identity Agent.
- IRSA: IAM Roles for Service Accounts, which uses the cluster's OIDC identity provider.

For example:
betplacement Pod
       |
       v
Kubernetes ServiceAccount
       |
       v
EKS Pod Identity / IRSA
       |
       v
IAM Role
       |
       v
AWS Secrets Manager

This allows the application to access only the AWS resources permitted by its IAM role. Pod Identity has platform and workload compatibility requirements, so check those before choosing it. 
Amazon EKS+1
===============================================================================================
7. Persistent storage in EKS
Remember our previous lesson on PVs, PVCs and StorageClasses.

Those Kubernetes concepts remain the same in EKS. The underlying storage is provided by AWS storage services.
AWS storage	Kubernetes integration	Typical use
Amazon EBS	EBS CSI driver	Block storage, commonly for databases
Amazon EFS	EFS CSI driver	Shared filesystem access
S3	Usually application or CSI-based integration	Object storage, backups and files
Example:
PostgreSQL Pod
     |
     v
PersistentVolumeClaim
     |
     v
StorageClass
     |
     v
EBS CSI Driver
     |
     v
Amazon EBS Volume


Important: EBS volumes are Availability Zone-specific. If a Pod using an EBS-backed volume is rescheduled to a node in a different AZ, volume topology can prevent it from attaching there. Storage scheduling and AZ placement therefore matter.
===============================================================================================
8. Scaling in EKS
There are multiple layers of scaling.
1. HPA — Horizontal Pod Autoscaler

Increases or decreases the number of application Pods based on metrics such as CPU, memory or custom metrics.

2. Cluster Autoscaler or Karpenter

Provisions additional worker-node capacity when the cluster cannot schedule Pods due to insufficient capacity.

3. EC2 worker nodes

Additional compute capacity becomes available to run workloads.


Example:

Your betplacement service has three replicas. During a major sporting event, incoming traffic increases.
1. CPU utilization increases.
2. HPA increases replicas from 3 to 10.
3. Existing nodes do not have enough capacity.
4. Some Pods remain Pending.
5. Cluster Autoscaler or Karpenter provisions more nodes.
6. The scheduler places the new Pods on available nodes.
One important detail: adding nodes does not automatically solve every Pending Pod. Subnet IP capacity, AZ constraints, taints, resource requests and storage topology can still prevent scheduling.
===============================================================================================
9. EKS monitoring and logging
The observability concepts from Lesson 15 apply to EKS as well.
Requirement	Common solution
Kubernetes resource metrics	Metrics Server
Metrics collection	Prometheus
Dashboards	Grafana
AWS infrastructure metrics and logs	CloudWatch
Container log forwarding	Fluent Bit
Distributed tracing	OpenTelemetry with Tempo or Jaeger
Kubernetes state metrics	kube-state-metrics
For an EKS cluster, also consider enabling the relevant control-plane logs, including API server, audit, authenticator, scheduler and controller-manager logs.

For your production services, you would correlate:
- Pod CPU and memory.
- JVM heap and garbage collection.
- Kafka consumer lag.
- Redis latency and connection count.
- API P95/P99 latency.
- Kubernetes restarts and scheduling events.
This helps distinguish an application problem from a node, networking, storage or cluster problem.
===============================================================================================
10. Hands-on lab — inspect an existing EKS cluster
We'll start with read-only inspection of an existing cluster. Since you have worked with EKS in ap-south-2, I'll use that region in the commands.
Read-only lab
Step 1 — Check AWS CLI
aws --version


Step 2 — Verify your AWS identity
aws sts get-caller-identity


This tells you which AWS account and IAM identity your CLI is using.
Step 3 — List EKS clusters
aws eks list-clusters --region ap-south-2


If you have access, this returns the cluster names in that region.
Step 4 — Inspect a cluster
Replace <cluster-name> with an actual cluster name:
aws eks describe-cluster \
  --name <cluster-name> \
  --region ap-south-2 \
  --query 'cluster.{Version:version,Status:status,Endpoint:endpoint,Subnets:resourcesVpcConfig.subnetIds,PublicAccess:resourcesVpcConfig.endpointPublicAccess,PrivateAccess:resourcesVpcConfig.endpointPrivateAccess}'


This helps you inspect:
- Kubernetes version.
- Cluster status.
- API endpoint.
- Subnets.
- Public and private API endpoint access.
Step 5 — Configure kubectl
aws eks update-kubeconfig \
  --region ap-south-2 \
  --name <cluster-name>


This updates your local kubeconfig. It does not create or modify the EKS cluster itself.
Step 6 — Inspect worker nodes
kubectl get nodes -o wide


kubectl get nodes \
  -L eks.amazonaws.com/nodegroup,topology.kubernetes.io/zone


Look for:
- Node status.
- EC2 instance information.
- Node group.
- Availability Zone.
- Kubernetes version.
Step 7 — Inspect EKS system components
kubectl get pods -n kube-system -o wide


kubectl get daemonsets -n kube-system


Pay particular attention to:
- aws-node — VPC CNI.
- kube-proxy — Kubernetes Service networking.
- coredns — cluster DNS.
- eks-pod-identity-agent — if Pod Identity is installed.
Step 8 — Inspect storage
kubectl get storageclass
kubectl get csidriver
kubectl get pv
kubectl get pvc -A


These commands show which storage drivers and StorageClasses are available.
Step 9 — Inspect node groups
aws eks list-nodegroups \
  --cluster-name <cluster-name> \
  --region ap-south-2


Then:
aws eks describe-nodegroup \
  --cluster-name <cluster-name> \
  --nodegroup-name <nodegroup-name> \
  --region ap-south-2


This helps you inspect node-group status, instance types, scaling configuration and subnets.
Cost warning

Do not create a new EKS cluster just to practise these commands. EKS clusters and supporting resources can incur charges, including the control plane, EC2 instances, NAT Gateways, EBS volumes and load balancers. This lab is designed to inspect an existing cluster.
===============================================================================================
11. Production troubleshooting scenarios
These are common situations worth knowing before operating EKS independently.

Scenario A — Pods remain Pending
kubectl describe pod <pod-name> -n <namespace>
kubectl get nodes
kubectl describe nodes
kubectl get events -A --sort-by=.lastTimestamp


Investigate:
- Insufficient CPU or memory.
- Node-group capacity.
- Node taints and Pod tolerations.
- Subnet IP exhaustion.
- PVC or AZ constraints.
Scenario B — kubectl returns Unauthorized or Forbidden

These errors are different:
Error	What to investigate
Unauthorized	AWS identity, EKS authentication and access configuration
Forbidden	Kubernetes authorization, access policy or RBAC permissions
Useful checks:
aws sts get-caller-identity
kubectl auth can-i get pods -A
kubectl config current-context


Scenario C — LoadBalancer Service remains Pending
kubectl get svc -A
kubectl describe svc <service-name> -n <namespace>
kubectl get events -A --sort-by=.lastTimestamp


Investigate:
- AWS Load Balancer Controller installation and health.
- IAM permissions for the controller.
- Subnet discovery and subnet tags.
- Security group rules.
- Service annotations and configuration.
Scenario D — PVC remains Pending
kubectl get pvc -A
kubectl describe pvc <pvc-name> -n <namespace>
kubectl get storageclass
kubectl get pods -n kube-system


Investigate:
- EBS/EFS CSI driver health.
- StorageClass configuration.
- IAM permissions.
- Availability Zone compatibility.
- Volume provisioning events.
Scenario E — Pods cannot communicate with other services
kubectl get pods -A -o wide
kubectl get daemonset aws-node -n kube-system
kubectl logs -n kube-system -l k8s-app=aws-node --tail=100
kubectl get networkpolicy -A


Investigate VPC CNI health, Pod IP availability, security groups, routes, NetworkPolicies and DNS.
===============================================================================================
12. Knowledge check
Try these five questions before looking at the answers. Select your answers and submit them to check your understanding.
Lesson 16 quiz
5/5 answered

1. Who manages the Kubernetes control plane in Amazon EKS?
Application development team
AWS
Kubernetes scheduler
EC2 worker nodes

Correct

AWS manages the EKS control plane, while you manage workloads and worker compute.


2. Which component normally assigns VPC IP addresses to Pods in EKS?
CoreDNS
kube-proxy
Amazon VPC CNI
HPA

Correct

The VPC CNI manages ENIs and assigns VPC addresses to Pods.


3. Your Pods cannot start because the subnet has no available IP addresses. What is the likely issue?
CPU throttling
Subnet IP exhaustion
Invalid Docker image
Kafka consumer lag

Correct

The VPC CNI needs available IP addresses to assign to new Pods.


4. What is the recommended way to grant one application Pod access to AWS Secrets Manager?
Give every Pod administrator access
Use the EC2 node role for all application permissions
Use EKS Pod Identity or IRSA with least-privilege IAM permissions
Store AWS credentials in the container image

Correct

Pod Identity or IRSA provides workload-specific AWS permissions.


5. What happens when HPA increases replicas but existing nodes have insufficient capacity?
HPA creates EC2 instances itself
Pods may remain Pending until node capacity is added
The Kubernetes API server automatically scales the VPC
The Pods are moved to the control plane

Correct

HPA scales Pods. Cluster Autoscaler or Karpenter can provision additional worker capacity.


5/5 correct
===============================================================================================
13. Practical completion checklist
Lesson completion
10/10

[x] I understand the difference between EKS control plane and worker nodes.
[x] I can explain Managed Node Groups, self-managed nodes and Fargate.
[x] I understand how VPC CNI assigns Pod IP addresses.
[x] I understand public and private subnet architecture.
[x] I can explain how ALB, NLB, Ingress and Services work together.
[x] I understand EKS access permissions versus Pod AWS permissions.
[x] I understand EBS CSI, EFS CSI and PVCs.
[x] I can explain HPA and node autoscaling.
[x] I can inspect an existing EKS cluster using AWS CLI and kubectl.
[x] I can troubleshoot Pending Pods, IP exhaustion, IAM and storage problems.
===============================================================================================
What comes next?
Lesson 17 — Final Microservices Project: Production-style Kubernetes deployment

We'll bring the lessons together by deploying a microservices application with:
- Spring Boot and Java 17.
- PostgreSQL and Redis.
- Kafka integration.
- Deployments, Services, ConfigMaps and Secrets.
- Probes, resource limits and autoscaling.
- Helm-based deployment.
- Monitoring, logging and troubleshooting.
The goal is to understand how all the Kubernetes concepts fit together in a realistic application environment.

Reference documentation: Amazon EKS documentation · EKS networking best practices · EKS Pod Identity.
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