===============================================================================================
Lesson 6 — Kubernetes Deployments and ReplicaSets
===============================================================================================
Kubernetes creates a Pod and runs the Nginx container.

Now consider these scenarios:
Scenario						What happens with a standalone Pod?
Container 						crashes	Kubelet attempts to restart container, according to Pod's restart policy
Pod is deleted					Kubernetes does not automatically recreate that standalone Pod
Worker node fails				Standalone Pod may remain unavailable; no Deployment controller exists to replace it
You need 5 copies				You must create and manage the Pods yourself
You need to update the image	You need to manage the update yourself

The key distinction:

Container recovery is not the same as Pod recovery.

A kubelet can restart a failed container inside an existing Pod. But a standalone Pod does not have a higher-level controller to recreate the Pod when the Pod itself disappears.

This is why Kubernetes provides ReplicaSets and Deployments.
===============================================================================================
2. Understand the hierarchy
Deployment
Manages application releases and ReplicaSets

ReplicaSet
Maintains the desired number of Pods

Pod 1
Nginx

Pod 2
Nginx

Pod 3
Nginx

Example: one Deployment → one ReplicaSet → three Pods

![alt text](3replica-sets.png)

The responsibilities are different:
- Deployment: manages desired application versions, rollout, rollback and rollout strategy.
- ReplicaSet: ensures the required number of matching Pods exists.
- Pod: provides the execution environment for one or more containers.
- Container runtime: runs the actual containers.
A Deployment normally creates and manages ReplicaSets. You generally create a Deployment rather than creating a ReplicaSet directly.
===============================================================================================
3. ReplicaSet — how it works internally
A ReplicaSet has one primary responsibility:

Maintain a specified number of Pods matching a selector.

Suppose the desired replica count is 3.

ReplicaSet reconciliation example
Desired state
3
Pods

Actual state
2
Pods

ReplicaSet controller detects the difference
Creates one replacement Pod
Actual state converges towards desired state = 3

This is called the reconciliation loop.

The controller repeatedly compares:
Desired State vs Actual State

Then it takes action to reduce the difference.

For example:
- Desired 3, actual 2 → create 1 Pod.
- Desired 3, actual 4 → delete 1 excess Pod.
- Desired 3, actual 3 → no replica-count correction needed.

This is a fundamental Kubernetes design principle: declarative desired state plus continuous reconciliation.
What happens when a Pod is deleted?

Suppose you have three Pods:
nginx-rs
 ├── nginx-pod-a
 ├── nginx-pod-b
 └── nginx-pod-c

You delete nginx-pod-b.

The ReplicaSet controller observes that only two matching Pods remain and creates another Pod.

The new Pod will usually have a different name. Kubernetes does not restore the deleted Pod object; it creates a replacement.
===============================================================================================
4. ReplicaSet YAML — inspect the important fields
Here is a standalone ReplicaSet manifest for learning purposes:

apiVersion: apps/v1
kind: ReplicaSet

metadata:
	name: nginx-replicaset

spec:
	replicas: 3

	selector:
		matchLabels:
			app: nginx

	template:
		metadata:
			labels:
				app: nginx

		spec:
			containers:
				- name: nginx
					image: nginx:1.27
					ports:
						- containerPort: 80

Important fields:
Field						Purpose
apiVersion					API group and version
kind						Kubernetes resource type
metadata.name				ReplicaSet name
spec.replicas				Desired number of Pods
spec.selector				Identifies Pods managed by this ReplicaSet
spec.template				Template used to create new Pods
template.metadata.labels	Labels assigned to created Pods
template.spec				Pod specification, including containers

Important: The selector must match the labels in the Pod template. Otherwise, the ReplicaSet cannot correctly manage its intended Pods. For apps/v1, the selector is required and immutable after creation.

One more important point: a ReplicaSet does not normally replace an existing Pod just because you change the Pod template. It uses the template when it needs to create Pods. This is one of the reasons Deployments are preferred for application updates.
===============================================================================================
5. Deployment — why it exists
A Deployment is a higher-level Kubernetes resource that manages ReplicaSets.

It provides:
- Rolling updates.
- Rollback to previous revisions.
- Scaling.
- Declarative application updates.
- Deployment status and rollout history.
Consider updating Nginx from version 1.27 to 1.28.

A Deployment can create a new ReplicaSet for the new version, gradually scale it up, and scale down the old ReplicaSet.

Before update:

Deployment
		|
ReplicaSet v1
		|
 3 Pods (nginx:1.27)


During update:

Deployment
	 /       \
RS v1      RS v2
	|          |
Old Pods   New Pods
	|          |
Scale down  Scale up


After update:

Deployment
		|
ReplicaSet v2
		|
 3 Pods (nginx:1.28)

The old ReplicaSet is generally retained with zero replicas so that Kubernetes can support rollback, subject to revision-history retention and cleanup.
===============================================================================================
6. Deployment YAML — our main lab
Create a file named nginx-deployment.yaml:

apiVersion: apps/v1
kind: Deployment

metadata:
	name: nginx-deployment

spec:
	replicas: 3

	selector:
		matchLabels:
			app: nginx

	strategy:
		type: RollingUpdate
		rollingUpdate:
			maxSurge: 1
			maxUnavailable: 1

	template:
		metadata:
			labels:
				app: nginx

		spec:
			containers:
				- name: nginx
					image: nginx:1.27
					ports:
						- containerPort: 80

Let's understand the less obvious fields.

replicas: 3
Kubernetes should maintain three Pods.

selector.matchLabels
The Deployment uses this selector to identify the Pods managed by its ReplicaSets.

template
This is the Pod template. It describes the Pods that the Deployment wants to run.

strategy.type: RollingUpdate
Kubernetes gradually replaces old Pods with new Pods instead of deleting all old Pods at once.

maxSurge: 1
During an update, Kubernetes can temporarily run one additional Pod above the desired replica count.

maxUnavailable: 1
During an update, up to one Pod can be unavailable relative to the desired replica count.

For three replicas, this configuration allows a controlled update with up to four Pods and at least two available Pods during the rollout, subject to readiness and scheduling constraints.

The default RollingUpdate values, if you don't specify them, are 25% for both maxSurge and maxUnavailable.
===============================================================================================
7. Hands-on lab 1 — Create and inspect a Deployment
Run these commands from the directory containing nginx-deployment.yaml.

Step 1: Create the Deployment
kubectl apply -f nginx-deployment.yaml

Expected output:
deployment.apps/nginx-deployment created

Step 2: Inspect the Deployment
kubectl get deployments

Example output:
NAME               READY   UP-TO-DATE   AVAILABLE   AGE
nginx-deployment   3/3     3            3           30s

Understand these columns:
Column	            Meaning
READY								Ready Pods / desired Pods
UP-TO-DATE					Pods updated to the latest Deployment specification
AVAILABLE						Pods considered available
AGE									Time since Deployment creation

Step 3: Inspect the ReplicaSet
kubectl get replicasets

Example output
NAME                          DESIRED   CURRENT   READY
nginx-deployment-7c9d8f6b7    3         3         3

Notice that Kubernetes generated the ReplicaSet name. It contains the Deployment name and a generated suffix.

Step 4: Inspect the Pods
kubectl get pods -o wide
You should see three Pods with different names.

Step 5: Inspect the complete hierarchy
kubectl get deployments,replicasets,pods

This is a useful command when troubleshooting an application.

Step 6: Inspect the Deployment specification and events
kubectl describe deployment nginx-deployment

Example Output:
Name:                   nginx-deployment
Namespace:              default
CreationTimestamp:      Mon, 07 Dec 2026 12:12:17 +0530
Labels:                 <none>
Annotations:            deployment.kubernetes.io/revision: 1
Selector:               app=nginx
Replicas:               3 desired | 3 updated | 3 total | 3 available | 0 unavailable
StrategyType:           RollingUpdate
MinReadySeconds:        0
RollingUpdateStrategy:  1 max unavailable, 1 max surge
Pod Template:
	Labels:  app=nginx
	Containers:
	 nginx:
		Image:         nginx:1.27
		Port:          80/TCP
		Host Port:     0/TCP
		Environment:   <none>
		Mounts:        <none>
	Volumes:         <none>
	Node-Selectors:  <none>
	Tolerations:     <none>
Conditions:
	Type           Status  Reason
	----           ------  ------
	Available      True    MinimumReplicasAvailable
	Progressing    True    NewReplicaSetAvailable
OldReplicaSets:  <none>
NewReplicaSet:   nginx-deployment-75cc477c85 (3/3 replicas created)

Events:

Type    Reason             Age   From                   Message
----    ------             ----  ----                   -------
Normal  ScalingReplicaSet  13m   deployment-controller  Scaled up replica set nginx-deployment-75cc477c85 from 0 to 3

Pay attention to:
- Replicas
- Selector
- Pod Template
- Strategy
- Conditions
- Events

The Events section can help identify image-pull failures, scheduling issues and other problems.
===============================================================================================
8. Hands-on lab 2 — Observe the ReplicaSet controller
This is an important exercise. We will intentionally delete a Pod and observe how Kubernetes recovers.

First, list the Pods:
kubectl get pods

Copy one Pod name and delete it:
kubectl delete pod <pod-name>

Immediately run:
kubectl get pods -w

The replacement Pod will have a different name.
Press Ctrl+C to stop watching.

Now inspect the ownership relationship.
kubectl get pods --show-labels

Then:
kubectl get pod <pod-name> -o yaml

Look For:
metadata:
	ownerReferences:
		- apiVersion: apps/v1
			kind: ReplicaSet
			name: nginx-deployment-7c9d8f6b7
			controller: true

This is important.

ownerReferences records the ownership relationship between Kubernetes objects. Here, the Pod is owned by a ReplicaSet.

Now inspect the ReplicaSet:
kubectl get rs nginx-deployment-7c9d8f6b7 -o yaml
You can inspect its own ownerReferences. It should point to the Deployment.

This gives us the actual ownership chain:

Deployment
		|
		| ownerReference
		v
ReplicaSet
		|
		| ownerReference
		v
Pod

Why does this matter?

When you delete a Deployment, Kubernetes can use these ownership relationships to clean up the ReplicaSets and their Pods, depending on the deletion propagation policy.
===============================================================================================
9. Hands-on lab 3 — Scaling
Suppose traffic increases and you need five Nginx replicas instead of three.

Run:
kubectl scale deployment nginx-deployment --replicas=5


Verify:
kubectl get deployment nginx-deployment
kubectl get rs
kubectl get pods

Now scale it down:
kubectl scale deployment nginx-deployment --replicas=2

Kubernetes will reduce the number of Pods to two.

Important production concept: Scaling a Deployment changes the desired replica count. The ReplicaSet controller then reconciles the actual Pod count.

You can also change replicas in the YAML file and apply it again:

The declarative YAML approach is generally preferred for maintaining configuration in source control. Be aware that applying a manifest with replicas: 3 will set the count back to three.
===============================================================================================
10. Hands-on lab 4 — Rolling updates
This is where Deployments become particularly useful.

Currently, our Deployment uses:
image: nginx:1.27

We want to update it to:
image: nginx:1.28

Step 1: Update the image

You can do this directly using:
kubectl set image deployment/nginx-deployment nginx=nginx:1.28

Here:
- deployment/nginx-deployment identifies the Deployment.
- nginx is the container name.
- nginx:1.28 is the new image.

Step 2: Watch the rollout
kubectl rollout status deployment/nginx-deployment

Step 3: Inspect ReplicaSets
kubectl get replicasets

You should now see two ReplicaSets:
- Old ReplicaSet: nginx 1.27, usually scaled down to zero.
- New ReplicaSet: nginx 1.28, scaled to the desired replica count.

Step 4: Verify the image
kubectl get pods -o jsonpath="{range .items[*]}{.metadata.name}{'  '}{.spec.containers[0].image}{'\n'}{end}"

This prints the Pod name and its configured image.

The important observation is that Kubernetes did not simply change the image inside each existing Pod. It created new Pods using the updated Pod template.

===============================================================================================
11. What actually happens during a rolling update?

Let's understand the internal sequence.

Suppose:
- Desired replicas = 3
- Old image = nginx:1.27
- New image = nginx:1.28
- maxSurge = 1
- maxUnavailable = 1

The Deployment controller observes that the Pod template has changed.

It then:
1. Creates a new ReplicaSet for the new Pod template.
2. Increases the desired replicas of the new ReplicaSet.
3. Reduces the desired replicas of the old ReplicaSet.
4. Continues adjusting both ReplicaSets until the new version reaches the desired replica count and the old version reaches zero.

The ReplicaSet controllers independently create or delete Pods to match their respective replica counts.

The Deployment controller doesn't directly start containers. The lower-level Kubernetes components handle that work.
A simplified sequence:

![alt text](rolling-update.png)

Notice that rolling updates are not necessarily instantaneous. A Pod must become Ready before Kubernetes can count it as available for rollout progression.

This is why readiness probes are important. We'll study them in a later lesson.
===============================================================================================
12. Hands-on lab 5 — Rollback
What if the new version is faulty?

Kubernetes maintains rollout history for Deployments.

Check the history:
kubectl rollout history deployment/nginx-deployment

Inspect a particular revision:
kubectl rollout history deployment/nginx-deployment --revision=1

Rollback to the previous revision:
kubectl rollout undo deployment/nginx-deployment

Check the status:
kubectl rollout status deployment/nginx-deployment

Inspect the image again:
kubectl get pods -o wide

How does rollback work?

A rollback does not normally modify the existing Pods to restore their previous image. The Deployment controller reverts its Pod template to a previous revision and performs another rollout.

Useful commands:
Command											Purpose
kubectl rollout history							View rollout revisions
kubectl rollout history --revision=2			Inspect a particular revision
kubectl rollout undo							Revert to the previous revision
kubectl rollout undo --to-revision=1			Revert to a specific revision
kubectl rollout status							Monitor rollout progress
kubectl rollout restart							Trigger a restart rollout
kubectl rollout pause							Pause rollout progression
kubectl rollout resume							Resume a paused rollout

A rollback is not a replacement for a proper deployment pipeline. It is an operational recovery mechanism.
===============================================================================================
13. Deployment strategies — RollingUpdate vs Recreate
Kubernetes supports two Deployment strategies.

A. RollingUpdate
This is the default strategy.

Old Pods are gradually replaced by new Pods.
Default strategy

Advantages:
- Minimizes application downtime.
- Supports gradual replacement.
- Allows controlled rollout progression.
- Works well for stateless applications.

Example:
strategy:
  type: RollingUpdate
  rollingUpdate:
    maxSurge: 1
    maxUnavailable: 1

B. Recreate
Kubernetes terminates the old Pods before creating the new Pods.

strategy:
  type: Recreate

Potential downtime

Example:
Old version: 3 Pods
       |
Delete old Pods
       |
No Pods running temporarily
       |
Create new Pods
       |
New version: 3 Pods

When would you use Recreate?
- When old and new versions must never run simultaneously.
- When an application cannot safely support mixed versions.
- When the application has specific single-instance constraints.

For most stateless microservices, RollingUpdate is generally the better choice.
===============================================================================================
14. Deeper internals — how Kubernetes controllers communicate
Let's go one level deeper.

Kubernetes uses a declarative API. When you run:
kubectl apply -f nginx-deployment.yaml

The simplified flow is:
![alt text](simplified-flow.png)
There are a few important details behind this simplified diagram.

1. API Server

The API Server is the entry point for Kubernetes API operations. It validates requests and persists accepted changes.

2. etcd

etcd stores the cluster's persistent state, including Deployments, ReplicaSets and Pods.

3. Deployment Controller

The Deployment Controller watches Deployment objects and manages their ReplicaSets.

4. ReplicaSet Controller

The ReplicaSet Controller watches ReplicaSets and ensures the required number of Pods exists.

5. Scheduler

The Scheduler selects a suitable worker node for each unscheduled Pod.

6. kubelet

The kubelet on the selected node observes the assigned Pod and works with the container runtime to run its containers.
Important: Controllers do not directly call each other like ordinary application services
Kubernetes controllers generally use the API Server to observe and update resources.

For example:
- Deployment Controller observes a Deployment.
- It creates or updates a ReplicaSet through the API.
- ReplicaSet Controller observes that ReplicaSet.
- It creates or deletes Pods through the API.
Controllers commonly use watches and work queues to respond efficiently to changes. They also periodically reconcile state so that missed events do not permanently prevent recovery.

This is the control-loop architecture that makes Kubernetes self-healing.
===============================================================================================
15. Failure scenarios — what happens in production?
Let's consider some situations you may encounter in EKS or another Kubernetes cluster.
Failure scenario	Expected behaviour
One container crashes	Kubelet attempts to restart it according to restart policy
One Pod is deleted	ReplicaSet creates a replacement
One worker node fails	Controllers attempt to restore the desired Pod count on available nodes, subject to scheduling capacity
Image does not exist	New Pod may enter ImagePullBackOff
Insufficient CPU or memory	Pod may remain Pending
New application never becomes Ready	Rolling update may stop progressing
New application crashes repeatedly	New Pods may enter CrashLoopBackOff
Deployment image update fails	Rollout may remain incomplete; rollback can be initiated

One important production scenario deserves special attention.
Scenario: Rolling update gets stuck
Imagine:
- Current version: 1.27
- New version: 1.28
- Desired replicas: 3
- New Pods are failing their readiness checks.
Check:
kubectl get deployments
kubectl get replicasets
kubectl get pods


Inspect the Deployment:
kubectl describe deployment nginx-deployment


Inspect a failing Pod:
kubectl describe pod <pod-name>
kubectl logs <pod-name>


If the new version cannot become Ready, the rollout may stop progressing.

You can check rollout status:
kubectl rollout status deployment/nginx-deployment


You can also check:
kubectl get deployment nginx-deployment -o yaml


Look at the Deployment conditions, especially Progressing and Available.

Production insight: A Deployment does not automatically roll back every failed rollout. You can configure progressDeadlineSeconds to detect stalled progress, but an alert or deployment pipeline must decide what recovery action to take.
===============================================================================================
16. Production-level fields worth knowing
These are fields you'll frequently encounter in real application manifests.
Field						Why it matters
replicas					Desired application capacity
strategy					Controls version replacement
minReadySeconds				How long a Pod must remain Ready before being considered available
progressDeadlineSeconds		Maximum time without Deployment progress before reporting a stalled rollout
revisionHistoryLimit		Number of old ReplicaSets retained for rollback history
paused						Pauses Deployment rollout progression
selector 					Determines which Pods the Deployment manages
template					Defines the Pod configuration

Example:
spec:
  replicas: 3

  revisionHistoryLimit: 5
  minReadySeconds: 10
  progressDeadlineSeconds: 600

  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxSurge: 1
      maxUnavailable: 0

  selector:
    matchLabels:
      app: payment-service

  template:
    metadata:
      labels:
        app: payment-service
    spec:
      containers:
        - name: payment-service
          image: payment-service:1.0.0

Notice this configuration:
maxSurge: 1
maxUnavailable: 0

It allows one extra Pod during rollout and does not intentionally reduce the number of available replicas below the desired count.

However, this does not guarantee zero downtime. The cluster must have sufficient resources, and the new Pods must become Ready. Application compatibility, traffic routing and graceful termination also matter.
===============================================================================================
17. How this relates to your backend microservices

Imagine you have these services:
Fraud Gateway
Fraud Evaluation Service
Graph Engine
Rule Engine
ML Engine

You could deploy each application independently.

For example:
Deployment: fraud-evaluation
    |
ReplicaSet
    |
    ├── Pod 1
    ├── Pod 2
    └── Pod 3

If you deploy a new version of Fraud Evaluation Service:

fraud-evaluation:1.0.0
             |
        Rolling Update
             |
fraud-evaluation:1.1.0

Kubernetes handles the Pod replacement process.

The Deployment manages the version and desired replicas, while the ReplicaSet ensures that the right number of Pods exists.

In a production environment, you'd combine this with:
- Readiness and liveness probes.
- CPU and memory requests and limits.
- Horizontal Pod Autoscaler (HPA).
- Services for stable network access.
- PodDisruptionBudgets for certain voluntary disruptions.
- Deployment pipelines and image versioning.
- Monitoring and rollout alerts.

We'll study these topics in their respective lessons.
===============================================================================================
18. Practical assignment
Complete these exercises on your local cluster.
Lesson 6 practical progress

[x] Create the nginx Deployment with three replicas
[x] Inspect the Deployment, ReplicaSet and Pods
[x] Inspect ownerReferences on a Pod and its ReplicaSet
[x] Delete one Pod and observe its replacement
[x] Scale the Deployment from 3 to 5 replicas
[x] Scale it down from 5 to 2 replicas
[x] Update Nginx from 1.27 to 1.28
[x] Inspect the rollout history
[x] Rollback to the previous version
[x] Verify the final Pod image and replica count
===============================================================================================
Lesson 6 quiz
5 questions

1. What is the primary responsibility of a ReplicaSet?

Manage application versions

Maintain the desired number of matching Pods

Schedule Pods to worker nodes

Correct

A ReplicaSet maintains the desired number of Pods matching its selector.



2. You delete one Pod managed by a Deployment. What happens?

Nothing happens

The Deployment itself creates a container

The ReplicaSet controller creates a replacement Pod

Correct

The ReplicaSet controller observes the replica count falling below the desired count and creates a replacement.



3. Which Kubernetes resource manages rolling updates and rollback?

Deployment

Pod

Service

Correct

A Deployment manages ReplicaSets and provides rollout and rollback capabilities.



4. What does maxSurge: 1 mean when replicas = 3?

Only one Pod can run

One additional Pod may temporarily run above the desired count

One Pod must always be unavailable

Correct

maxSurge permits one extra Pod above the desired replica count during a RollingUpdate.



5. A new Pod is failing readiness checks during rollout. What is a likely consequence?

The rollout may stop progressing

Kubernetes automatically deletes the Deployment

The old ReplicaSet is always deleted immediately

Correct

The Deployment waits for availability conditions; an unsuccessful new version can cause rollout progress to stall.

===============================================================================================
20. Cleanup
After completing the exercises, remove the Deployment:

kubectl get deployments
kubectl get replicasets
kubectl get pods

Kubernetes should remove the Deployment's managed ReplicaSet and Pods through its ownership and deletion mechanisms.
===============================================================================================
My recommendation for our next lesson: Lesson 7 — Kubernetes Services and Networking. We'll go deeper into ClusterIP, NodePort, LoadBalancer, Endpoints/EndpointSlices, kube-proxy, DNS, service discovery, iptables/IPVS, and how traffic actually reaches a Pod.

We'll also revisit your local cluster's kube-proxy issue briefly when we reach that topic, without allowing it to delay the learning.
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