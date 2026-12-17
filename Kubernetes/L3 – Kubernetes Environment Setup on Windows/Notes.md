===============================================================================================
Lesson 3 – Kubernetes Environment Setup on Windows
Hands-on
Windows
Beginner

1. What are we going to install?
We'll use the following tools:
Tool	Purpose
Windows 10/11	Operating system
WSL 2	Linux environment on Windows
Docker Desktop	Container management and local Kubernetes
Kubernetes	Container orchestration
kubectl	Command-line tool to communicate with Kubernetes
VS Code	Edit Kubernetes YAML files

Our setup architecture will look like this:

![alt text](win_laptop.png)
===============================================================================================
2. Understand the three Kubernetes setup options
Before installation, let's understand the available options.
Tool				Purpose									Recommended usage
Docker Desktop 		Kubernetes Local Kubernetes cluster		Easy learning
Minikube			Local Kubernetes cluster				Learning and testing
Kind				Kubernetes nodes running as containers	Multi-node testing

My recommendation is to start with Docker Desktop Kubernetes.

Later, we'll also use Kind to understand multi-node clusters and Minikube to compare local Kubernetes environments.

Docker Desktop currently supports both Kubeadm and Kind cluster provisioning. Kubeadm provides a single-node cluster, while Kind supports multi-node clusters.
===============================================================================================
3. Step 1 – Verify WSL 2
Open Windows PowerShell.

You can open it using:

Windows Key → Search → PowerShell

Execute:
wsl --status

Then:
wsl -l -v

Expected output might look like:
  NAME      STATE           VERSION
* Ubuntu    Running         2

What does this mean?
- Ubuntu: Your Linux distribution.
- Running: Ubuntu is currently running.
- Version 2: It uses WSL 2.

If WSL is outdated, execute:
wsl --update

If you don't have WSL installed, you can install it using:
wsl --install

Restart Windows if prompted.

Docker recommends WSL 2.1.5 or newer for its WSL 2 backend.
===============================================================================================
4. Step 2 – Configure Docker Desktop
Open Docker Desktop.

Go to:

Settings → General

Check:
General Settings
Use the WSL 2 based engine
Enable

Resources → WSL Integration
Enable integration with your Ubuntu distribution
Enable

Click Apply & Restart.

This enables Docker CLI integration with your WSL distribution. 

Now open PowerShell and execute:
docker version

Then:
docker ps

If these commands execute successfully, Docker is ready.
===============================================================================================
5. Step 3 – Enable Kubernetes in Docker Desktop
Now we'll create our first Kubernetes cluster.

Open Docker Desktop.

Navigate to the Kubernetes section in the left navigation menu.

![alt text](enable_k8s.png)
===============================================================================================
Follow these steps:
1. Open Kubernetes.
2. Select Create cluster.
3. Choose the cluster provisioning method.
You'll see two options:
Option 1 – Kubeadm
Simplest starting option
- Creates a single-node Kubernetes cluster.
- Easy to understand and troubleshoot.
- Good for learning basic Kubernetes commands.

Option 2 – Kind
Recommended for our advanced exercises
- Creates a multi-node cluster.
- Worker nodes run as containers.
- Useful for understanding scheduling, node failures and multi-node deployments.

My recommendation: Select Kind if your computer has sufficient memory and CPU resources. Choose one control-plane node and two worker nodes if the Docker Desktop interface offers node-count configuration.

If you prefer a simpler first installation, choose Kubeadm. We can create a separate multi-node Kind cluster later.

Select your Kubernetes version and click Create.

Wait for the cluster to finish provisioning.

Docker Desktop's official instructions: Explore the Kubernetes view.
===============================================================================================
My recommendation: Select Kind if your computer has sufficient memory and CPU resources. Choose one control-plane node and two worker nodes if the Docker Desktop interface offers node-count configuration.

If you prefer a simpler first installation, choose Kubeadm. We can create a separate multi-node Kind cluster later.

Select your Kubernetes version and click Create.

Wait for the cluster to finish provisioning.

Docker Desktop's official instructions: Explore the Kubernetes view.
===============================================================================================
6. Step 4 – Install kubectl
What is kubectl?

kubectl is the command-line client used to communicate with the Kubernetes API Server.

For example:
kubectl get pods


This command requests information about Pods from the Kubernetes API Server.

Check whether kubectl is already installed:
kubectl version --client


Docker Desktop may already have installed kubectl.

If you get a command-not-found error, install it using:
winget install -e --id Kubernetes.kubectl


Close and reopen PowerShell, then execute:
kubectl version --client


You should see the client version.

Official documentation: Install kubectl on Windows.
===============================================================================================
7. Step 5 – Understand kubeconfig
This is an important concept.

How does kubectl know which Kubernetes cluster it should communicate with?

The answer is kubeconfig.

By default, the configuration file is located at:
C:\Users\<username>\.kube\config


It contains information such as:
- Cluster endpoint.
- Authentication details.
- User configuration.
- Context information.
Let's inspect it.
kubectl config view


List available contexts:
kubectl config get-contexts


Check the current context:
kubectl config current-context


A context tells kubectl which cluster, user and namespace to use.

For example, if you have:
docker-desktop
kind-learning-cluster
eks-production


You can switch between contexts:
kubectl config use-context docker-desktop


Don't execute the above blindly. Use a context that actually appears in your get-contexts output.

Production warning: Always verify your current context before executing destructive commands against a Kubernetes cluster.
===============================================================================================
8. Step 6 – Verify your Kubernetes cluster
Now comes the exciting part!

Execute these commands one by one.

Command 1 – Cluster information
kubectl cluster-info


This displays the Kubernetes control-plane endpoint.

Command 2 – List nodes
kubectl get nodes


Expected output for a three-node cluster might look like:
NAME                   STATUS   ROLES
learning-control-plane Ready    control-plane
learning-worker        Ready    <none>
learning-worker2       Ready    <none>


Your actual node names and roles may differ.

Command 3 – Detailed node information
kubectl get nodes -o wide


This displays additional information such as:
- Internal IP address.
- Kubernetes version.
- Operating system.
- Container runtime.
Command 4 – List all namespaces
kubectl get namespaces


Command 5 – List all Pods
kubectl get pods -A


The -A option means all namespaces.

You will see several Kubernetes system Pods.

Examples include:
- CoreDNS
- kube-proxy (if deployed)
- etcd (depending on cluster type)
- kube-apiserver (depending on cluster type)
Congratulations! You have your first local Kubernetes cluster.
===============================================================================================
9. Step 7 – Understand what you have installed
Let's connect our installation back to Lesson 2.
Lesson 2 concept	Where you see it
Control Plane	Kubernetes cluster management
Worker Node	Node listed by kubectl get nodes
API Server	kubectl cluster-info
Scheduler	Control Plane component
Controller Manager	Control Plane component
etcd	Cluster state database
kubelet	Runs on each node
Container Runtime	containerd or another runtime

One important observation: With Docker Desktop, the Control Plane can be packaged differently depending on the provisioning method. You don't necessarily see every component as a separate Windows process.
===============================================================================================
10. Hands-on assignment
Let's do a small practical exercise.

Execute these commands and collect the outputs.
Installation checklist
0/8 completed
[ ] Verify WSL version using wsl -l -v
[ ] Verify Docker using docker version
[ ] Check kubectl using kubectl version --client
[ ] Create Kubernetes cluster using Docker Desktop
[ ] Check cluster using kubectl cluster-info
[ ] List nodes using kubectl get nodes
[ ] List namespaces using kubectl get namespaces
[ ] List system Pods using kubectl get pods -A
===============================================================================================
11. What I want you to share
Before Lesson 4, please share these three outputs:
1. kubectl get nodes
2. kubectl get namespaces
3. kubectl get pods -A
You can paste the PowerShell output directly here.

I'll explain what each node, namespace and system Pod does.
Next Lesson – Lesson 4: Kubernetes Pods and Containers
Next lesson
Pods – The smallest deployable unit in Kubernetes

We'll cover:
1. What exactly is a Pod?
2. Why does Kubernetes use Pods instead of directly managing containers?
3. Single-container vs multi-container Pods.
4. Pod lifecycle and states.
5. Init containers and sidecar containers.
6. Pod YAML configuration.
7. Create your first Pod using kubectl.
8. Inspect, describe, delete and troubleshoot Pods.
9. Deploy a real Spring Boot application inside a Pod.

Important: Don't rush to Lesson 4 until your local cluster is running. We'll learn Kubernetes by actually executing commands, examining output and troubleshooting errors, just as you would in a production environment.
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