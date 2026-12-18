===============================================================================================
Lesson 4 — Kubernetes Pods and Containers
===============================================================================================
1. What is a Pod?
A Pod is the smallest deployable unit in Kubernetes.

Kubernetes does not normally deploy containers directly. It deploys Pods, and each Pod contains one or more containers.

![alt text](pod.png)

Think of it this way:
- Container: Runs your application.
- Pod: Provides the environment in which one or more containers run.
- Node: The machine where the Pod runs.
- Cluster: A collection of nodes managed by Kubernetes.
===============================================================================================
2. Why does Kubernetes use Pods instead of containers?
Consider your Spring Boot application.

You might have:
- Spring Boot application container.
- Log collector sidecar container.
- Service-mesh proxy container.
These containers may need to work closely together.

Kubernetes puts them inside one Pod so they can:
1. Share the same network namespace and IP address.
2. Communicate through localhost.
3. Share storage volumes.
4. Be scheduled together on the same node.
5. Be started and managed as one unit.
Important: Containers inside the same Pod have different processes but share the Pod's network namespace.
===============================================================================================
3. Single-container Pod vs multi-container Pod
![alt text](single_container_pod.png)
![alt text](multi_container_pod.png)
===============================================================================================
4. Create your first Pod
We'll deploy an Nginx web server.

Create a file named nginx-pod.yaml:

apiVersion: v1
kind: Pod
metadata:
  name: nginx-pod
  labels:
    app: nginx
spec:
  containers:
    - name: nginx
      image: nginx:1.27
      ports:
        - containerPort: 80


Understand each field
Field	                Meaning
apiVersion: v1			Kubernetes API version for Pods
kind: Pod				Resource type
metadata.name			Pod name
metadata.labels			Identifying labels
spec.containers			Containers inside the Pod
image					Container image
containerPort			Port the application listens on inside the container

===============================================================================================
5. Execute these commands
From your Git Bash terminal:

Step 1 — Create the Pod
kubectl apply -f nginx-pod.yaml

Step 2 — Check the Pod
kubectl get pods

Step 3 — Get detailed information
kubectl describe pod nginx-pod

Step 4 — Check logs
kubectl logs nginx-pod

Step 5 — Execute a command inside the container
kubectl exec -it nginx-pod -- /bin/sh

Inside the container:
hostname
ls

Exit:
exit

Step 6 — Delete the Pod
kubectl delete pod nginx-pod
===============================================================================================
6. What happens internally when you create a Pod?
kubectl apply -f nginx-pod.yaml

API Server
Validates and stores the Pod specification in etcd.

Scheduler
Selects a suitable worker node.

Kubelet
Receives the Pod assignment and asks containerd to create the container.

Container Running
The Pod becomes Ready when its readiness conditions are satisfied.
===============================================================================================
7. Your practical assignment
Complete the Nginx Pod exercise and share the output of:

kubectl get pods -o wide
kubectl describe pod nginx-pod

Then we'll cover:
- Pod lifecycle: Pending, Running, Succeeded, Failed and Unknown.
- Init containers.
- Sidecar containers.
- Liveness and readiness probes.
- Why Pods are ephemeral.
Our next major lesson after this will be Deployments and ReplicaSets, including how Kubernetes automatically recreates failed Pods.
===============================================================================================
8. Understand the difference: Docker vs Kubernetes commands
Operation				Docker				Kubernetes
List containers			docker ps			kubectl get pods
Container logs			docker logs			kubectl logs
Enter container			docker exec -it		kubectl exec -it
Inspect container		docker inspect		kubectl describe pod
Stop workload			docker stop			kubectl delete pod
View resource usage		docker stats		kubectl top pod

Note: Kubernetes commands operate on Pods and containers through the Kubernetes API. They are not simply Docker commands with different names.
===============================================================================================
6. Multi-container Pod exercise
Next, create a Pod containing two containers:
- Nginx — application container.
- BusyBox — sidecar container.

Apply it:
kubectl apply -f multi-container-pod.yaml

Check:
kubectl get pods
You should see 2/2 under READY when both containers are ready.

Execute commands in individual containers:
kubectl exec -it multi-container-pod -c nginx -- /bin/sh

kubectl exec -it multi-container-pod -c busybox -- /bin/sh

Notice the -c argument. It selects which container inside the Pod you want to access.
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

===============================================================================================