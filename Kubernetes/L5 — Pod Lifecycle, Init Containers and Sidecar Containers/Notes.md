===============================================================================================
Lesson 5 — Pod Lifecycle, Init Containers and Sidecar Containers
===============================================================================================
In Lesson 4, we covered creating Pods, running containers, accessing container shells, viewing logs and managing multiple containers.

Now let's understand what happens to containers throughout their lifecycle and how Kubernetes manages them.
===============================================================================================
1. Pod lifecycle
A Pod moves through different phases during its lifetime.
Pending
Pod is accepted, but containers haven't all started yet.

Running
Pod is bound to a node and at least one container is running or starting.

Succeeded
All containers terminated successfully.

Failed
All containers terminated and at least one failed.

Unknown is another phase, used when Kubernetes cannot determine the Pod's state.

![alt text](pod-lifecycle.png)
===============================================================================================
Check the phase:
kubectl get pods

For more details:
kubectl get pod nginx-pod -o jsonpath="{.status.phase}"

Important distinction:
- Pod phase = overall Pod lifecycle status.
- Container state = Waiting, Running or Terminated.
- Container readiness = whether the container is ready to serve traffic.
===============================================================================================
2. Init Containers
An Init Container runs before the application's main containers start.

Typical use cases:
- Wait until PostgreSQL is available.
- Check whether a dependency is reachable.
- Download configuration files.
- Prepare directories or data.

![alt text](init-container.png)

Practical exercise
Create init-pod.yaml:

Apply it:
kubectl apply -f init-pod.yaml

Observe the Pod:
kubectl get pods -w

View Init Container logs:
kubectl logs init-demo -c init-check

Inspect the Pod:
kubectl describe pod init-demo

Notice that the application container starts only after the Init Container completes successfully.
===============================================================================================
3. Sidecar Containers
A sidecar is an additional container that supports the main application container.

Examples:
Main application	        Sidecar responsibility
Spring Boot	                Collect application logs
Go service	                Proxy network traffic
Java application	        Refresh configuration
Backend API                 Monitor or export metrics

![alt text](k8s-pod.png)
===============================================================================================
Practical exercise — Application + Sidecar
Create sidecar-pod.yaml:

Apply:
kubectl apply -f sidecar-pod.yaml

Check:
kubectl get pods

Read the sidecar logs:
kubectl logs sidecar-demo -c log-reader

Read the application logs:
kubectl logs sidecar-demo -c app

Both containers share the same volume, so the sidecar can read the application log file.
===============================================================================================
4. Container restart policies
Kubernetes supports three Pod restart policies:
Policy	            Behaviour
Always	            Restart containers whenever they terminate
OnFailure	        Restart when a container exits unsuccessfully
Never	            Never restart containers

Example:
spec:
  restartPolicy: OnFailure

The default is Always.

Note: Restart policies apply to containers within a Pod. They do not automatically recreate a deleted Pod. A Deployment or another controller handles that.
===============================================================================================
5. Useful troubleshooting commands
Command	                            		Purpose
kubectl get pods -o wide	        		See Pod placement and IP
kubectl describe pod POD_NAME	    		Inspect events and container states
kubectl logs POD_NAME                       Read application logs
kubectl logs POD_NAME -c CONTAINER_NAME	    Read a specific container's logs
kubectl logs POD_NAME --previous			Read logs from the previous container instance
kubectl get pod POD_NAME -o yaml			Inspect the complete Pod specification
kubectl delete pod POD_NAME					Delete a Pod
===============================================================================================
6. Hands-on assignment
Lesson 5 progress

[x] Create an Init Container and observe its execution
[x] Read Init Container logs
[x] Create a two-container Sidecar Pod
[x] Verify that both containers share the same volume
[x] Inspect Pod phase and container states
[x] Experiment with restartPolicy
===============================================================================================
7. Knowledge check
1. Which container runs before the main application container?

Sidecar

Init Container

Proxy Container

Correct — Init Containers complete before application containers start.


2. Can two containers in a Pod communicate using localhost?

Yes

No

Correct — Containers in the same Pod share a network namespace.


3. Which restart policy restarts a container only when it fails?

Always

Never

OnFailure

Correct — OnFailure restarts containers after unsuccessful termination.


4. What happens when an Init Container fails?

Application starts anyway

Kubernetes retries it according to restart policy

Pod is automatically deleted

Correct — Application containers wait until all Init Containers complete successfully.

Your score: 4/4
===============================================================================================
Next lesson — Lesson 6: Kubernetes Deployments and ReplicaSets.

We'll learn how Kubernetes maintains multiple application replicas, replaces failed Pods, performs rolling updates and rolls back faulty releases.
===============================================================================================
Absolutely. From Lesson 6 onward, we'll go deeper—not just learning kubectl commands, but understanding how Kubernetes works internally, why each component exists, how controllers reconcile state, and how these concepts apply to production environments such as AWS EKS.

For each lesson, we'll follow this structure:
1. Core concepts and architecture – what it is and why it exists.
2. Internal working – controllers, API objects, reconciliation loops and lifecycle.
3. YAML deep dive – explain important fields and their implications.
4. Hands-on lab – execute commands and inspect actual Kubernetes objects.
5. Failure scenarios – break something intentionally and troubleshoot it.
6. Production practices – common configurations, trade-offs and operational concerns.
7. Knowledge check – practical questions, not just definitions.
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