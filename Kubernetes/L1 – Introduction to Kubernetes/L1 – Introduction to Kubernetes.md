Lesson 1 – Introduction to Kubernetes
	Beginner level -> Theory + Architecture

1. What is Kubernetes?
Kubernetes is an open-source container orchestration platform.

Let's break this definition down.
- Container: A lightweight, isolated environment in which an application runs.
- Orchestration: Automatically managing, coordinating and controlling multiple containers.
- Platform: A system that provides tools and infrastructure to deploy and manage applications.

Simple definition:
Kubernetes automatically deploys, manages, scales, monitors and maintains containerized applications across multiple machines.

It is commonly abbreviated as K8s.

===============================================================================================

2. Why do we need Kubernetes?
Let's consider a real-world example.

Imagine you have developed a Spring Boot application called payment-service.

You have Dockerized your application.

Initially, everything works fine:

Without Kubernetes
Docker Host
Payment Service Container

You manually manage the container, restarts, scaling and deployments.

Now your application becomes popular, and you face the following problems:
Problem	What happens?
Container crashes   Application becomes unavailable
High traffic	    Application becomes slow
More traffic	    You manually start more containers
Deployment  		You manually manage new versions
Server failure		Your application may go down
Resource usage		You must monitor CPU and memory

How do we solve these problems?
Kubernetes!

Kubernetes automates most of these operational responsibilities.

With Kubernetes
					Kubernetes Cluster
		Desired state: 3 payment-service replicas
		Pod 1		Pod 2		Pod 3
		Payment		Payment		Payment

Kubernetes maintains the desired number of application instances and can replace failed Pods.

For example:
- If one Pod crashes, Kubernetes can create another.
- If you need five replicas instead of three, you can scale the Deployment.
- If you deploy a new application version, Kubernetes can perform a rolling update.
- If traffic increases, autoscaling can increase the number of Pods when configured.
===============================================================================================
3. What exactly does Kubernetes manage?

Some of the most important responsibilities are:
1. Container orchestration.
2. Application deployment.
3. Self-healing.
4. Horizontal scaling.
5. Load balancing and service discovery.
6. Rolling updates and rollbacks.
7. Resource management.
8. Configuration management.
9. Storage orchestration.

Remember: Kubernetes manages the lifecycle of your applications. It does not develop your application or replace Docker image building.
===============================================================================================
4. Understand the basic Kubernetes terminology
Before learning Kubernetes architecture, understand these eight terms.

1. Cluster
	A collection of machines working together to run Kubernetes workloads.
2. Node
	A machine (physical or virtual) inside a Kubernetes cluster. It runs your workloads.
3. Pod
	The smallest deployable unit in Kubernetes. A Pod contains one or more containers.
4. Deployment
	Manages application replicas and supports rolling updates and rollbacks.
5. Service
	Provides a stable network endpoint to access a group of Pods.
6. Namespace
	Logically separates resources inside a cluster.
7. ConfigMap
	Stores non-sensitive application configuration.
8. Secret
	Stores sensitive configuration such as passwords, tokens and credentials. Additional encryption and access controls should be configured.

We'll explore each of these in detail in upcoming lessons.
===============================================================================================
5. Kubernetes vs Docker
This is one of the most important concepts.
Docker									Kubernetes
Builds container images					Deploys and manages containerized applications
Runs containers							Orchestrates Pods across nodes
Manages individual containers			Manages application workloads
Docker Engine is a container platform	Kubernetes is an orchestration platform
Docker Compose manages -				Kubernetes manages workloads across a cluster
multi-container applications on a host

Important: Kubernetes does not require Docker Engine to run containers. It commonly uses containerd or CRI-O through the Container Runtime Interface (CRI).

The typical workflow is:

1. Develop application
Spring Boot / Golang

2. Build Docker image
Dockerfile

3. Push image
Container Registry

4. Deploy to Kubernetes
Deployment YAML

5. Kubernetes runs the application
Pods → Nodes → Cluster

===============================================================================================
6. Real-world example using your microservices architecture
Imagine you have a sports betting platform containing these services:
Application				Technology
Bet Placement			Spring Boot
Aggregation Worker		Golang
Payment Service			Spring Boot
Kafka					Apache Kafka
Database				PostgreSQL
Cache					Redis

Kubernetes can manage all these workloads.

For example:
- Bet Placement: 		3 Pods
- Aggregation Worker: 	2 Pods
- Payment Service: 		3 Pods
- Kafka: 				Stateful workloads
- Redis: 				Stateful workloads
- PostgreSQL: 			Stateful workloads
You can deploy these applications in one Kubernetes cluster, with suitable resource isolation, networking, storage and security.

This is the type of architecture we'll eventually build as our practical project.
===============================================================================================
1. What is Kubernetes primarily used for?
Writing application code
Container orchestration
Building Docker images
Managing Java dependencies

Correct
Kubernetes orchestrates containerized applications, including deployment, scaling and self-healing.

2. What is the smallest deployable unit in Kubernetes?
Cluster
Node
Pod
Deployment

Correct
A Pod is the smallest deployable unit and can contain one or more containers.

3. If a Pod crashes, what can Kubernetes do?
Automatically recreate a replacement Pod if managed by a controller
Rewrite your application code
Rebuild your Docker image
Delete the entire cluster

Correct
A controller such as a Deployment maintains the desired number of replicas.

4. Does Kubernetes require Docker Engine to run containers?
Yes, always
No, it can use containerd or CRI-O
Only for Java applications
Only on AWS

Correct
Kubernetes uses CRI-compatible runtimes such as containerd and CRI-O.

5. What is the purpose of a Deployment?
Store passwords
Manage replicas and application updates
Provide persistent storage
Create Docker images

Correct
Deployments manage ReplicaSets, application replicas and rollout strategies.

5/5 correct
===============================================================================================
Your practical assignment
Before moving to Lesson 2, answer these questions in your own words:
1. What is Kubernetes?
2. What is the difference between a container and a Pod?
3. What is the difference between a Node and a Cluster?
4. Why do we need Kubernetes when we already have Docker?
My teaching approach: We won't just memorize Kubernetes commands. We'll understand why each component exists, what happens internally, how it works in production, and how to troubleshoot failures.

Next lesson: Lesson 2 – Kubernetes Architecture: Control Plane, Worker Nodes, API Server, Scheduler, Controller Manager, etcd and kubelet.

We'll also start practical exercises using a local Kubernetes cluster before moving to AWS EKS.
===============================================================================================
