===============================================================================================
Lesson 12 — StatefulSets, DaemonSets, Jobs and CronJobs
===============================================================================================
In Lesson 11, you completed the Scaling and Autoscaling exercises. Your quiz answers were all correct — 5/5.

In this lesson, we'll learn about four Kubernetes workload controllers and, importantly, when to use each one in real production systems.
===============================================================================================
1. Understanding the four workload types
So far, we've mainly used Deployments. A Deployment is ideal for stateless applications where Pods are interchangeable.

But not every workload behaves that way.
Workload				Primary purpose											Example
Deployment				Run interchangeable application replicas 				REST API
StatefulSet				Run Pods with stable identities and storage				PostgreSQL, Kafka
DaemonSet				Run a Pod on each eligible node							Fluent Bit, node exporter
Job						Run a task until it completes							DB migration, batch processing
CronJob					Run Jobs on a schedule									Daily cleanup, scheduled reports
===============================================================================================
How to choose the workload
Does the application need stable Pod identity and storage?

Yes
 → StatefulSet
No
 → Continue

Should it run on every eligible node?

Yes
 → DaemonSet
No
 → Continue

Does it perform a task and then finish?

Yes, once
 → Job
Yes, on a schedule
 → CronJob
No, continuously
 → Deployment

![alt text](choosing-a-work-load.png)
===============================================================================================
2. StatefulSets
2.1 Why do we need StatefulSets?
Imagine running three PostgreSQL Pods.

With a Deployment:
- Kubernetes may replace a deleted Pod with a different Pod identity.
- Pods are interchangeable.
- You don't get a built-in stable identity for each replica.
- Persistent storage must be configured separately.

For some applications, this is a problem.

Consider a distributed database cluster:
- Node 0 must retain its identity.
- Node 1 must retain its identity.
- Node 2 must retain its identity.
- Each node may need its own persistent disk.
This is where StatefulSets help.

===============================================================================================
2.2 What does StatefulSet provide?

A StatefulSet provides:
1. Stable Pod names: postgres-0, postgres-1, postgres-2.
2. Stable network identity: Each Pod gets a predictable DNS identity when used with a headless Service.
3. Stable storage association: Each Pod can receive its own PersistentVolumeClaim.
4. Ordered operations: Creation, scaling and deletion can follow ordinal ordering.

For example:
StatefulSet: postgres

postgres-0
PVC: data-postgres-0

postgres-1
PVC: data-postgres-1

postgres-2
PVC: data-postgres-2

Each Pod has its own persistent storage claim.

If postgres-1 is deleted, the StatefulSet controller can recreate it with the same ordinal name and reattach its associated claim, subject to storage availability and scheduling constraints.

Important: StatefulSet does not automatically provide database replication, failover, backup or high availability. Those must be implemented by the database or an appropriate operator.
===============================================================================================
2.3 StatefulSet architecture

                 StatefulSet Controller
                          |
                    StatefulSet
                          |
             +------------+------------+
             |            |            |
         postgres-0   postgres-1   postgres-2
             |            |            |
           PVC-0        PVC-1        PVC-2
             |            |            |
           PV-0         PV-1         PV-2

             Headless Service
                    |
             Stable DNS records

===============================================================================================
2.4 Headless Service
A normal ClusterIP Service gives you one virtual IP address for accessing a group of Pods.

A headless Service uses:
clusterIP: None

Instead of providing a single virtual IP, DNS can return the individual Pod addresses.

For example:
postgres-0.db-headless.default.svc.cluster.local
postgres-1.db-headless.default.svc.cluster.local
postgres-2.db-headless.default.svc.cluster.local

This is useful when clients need to identify individual database nodes.
===============================================================================================
2.5 Hands-on lab: Create a StatefulSet
We'll use Nginx first. This keeps the exercise simple while demonstrating stable Pod identity and persistent claims.

Step 1: Create a headless Service

Create stateful-service.yaml:
apiVersion: v1
kind: Service
metadata:
  name: web-headless
spec:
  clusterIP: None
  selector:
    app: stateful-web
  ports:
    - name: web
      port: 80
      targetPort: 80

Apply it:
kubectl apply -f stateful-service.yaml
===============================================================================================
Step 2: Create the StatefulSet

Create statefulset.yaml:
apiVersion: apps/v1
kind: StatefulSet
metadata:
  name: web
spec:
  serviceName: web-headless
  replicas: 3

  selector:
    matchLabels:
      app: stateful-web

  template:
    metadata:
      labels:
        app: stateful-web

    spec:
      containers:
        - name: nginx
          image: nginx:1.27

          ports:
            - containerPort: 80

          volumeMounts:
            - name: web-data
              mountPath: /usr/share/nginx/html

  volumeClaimTemplates:
    - metadata:
        name: web-data
      spec:
        accessModes:
          - ReadWriteOnce

        resources:
          requests:
            storage: 1Gi

Apply:
kubectl apply -f statefulset.yaml

Important storage note: Your local Kind/Docker Desktop cluster may not have a default StorageClass. If PVCs remain Pending, inspect the available StorageClasses:

kubectl get storageclass
kubectl get pvc
kubectl describe pvc web-data-web-0

Don't troubleshoot this extensively yet. We'll cover storage provisioning in more depth when working with production storage.
===============================================================================================
Step 3: Inspect the StatefulSet

kubectl get statefulsets
kubectl get pods
kubectl get pvc
kubectl get services

Expected Pod names:
web-0
web-1
web-2

Expected PVC names:
web-data-web-0
web-data-web-1
web-data-web-2

Step 4: Check stable DNS
Create a temporary client:

kubectl run dns-client \
  --image=busybox:1.36 \
  --restart=Never \
  -- sleep 3600

Run:
kubectl exec dns-client -- nslookup web-0.web-headless.default.svc.cluster.local

Try the other replicas too.

Step 5: Delete one StatefulSet Pod
kubectl delete pod web-1

Then:
kubectl get pods -w

You should see web-1 recreated.
Check that its PVC still exists:
kubectl get pvc

The original claim should remain associated with the recreated Pod.
===============================================================================================
2.6 StatefulSet production considerations
- StatefulSet is suitable for workloads that need stable identity and storage.
- Use a headless Service for stable per-Pod DNS.
- Configure backup and restore independently.
- Understand storage topology and zone constraints.
- Use database operators for complex database lifecycle management.
- Don't assume that three database Pods automatically form a highly available cluster.
===============================================================================================
3. DaemonSets
3.1 What is a DaemonSet?
A DaemonSet ensures that a Pod runs on each eligible Kubernetes node.

Suppose your Kubernetes cluster has three worker nodes.

You want a log collection agent on every node. You don't want to manually create three Pods or maintain a Deployment with exactly three replicas.

A DaemonSet handles this automatically.
DaemonSet: fluent-bit
Node 1
Fluent Bit Pod

Node 2
Fluent Bit Pod

Node 3
Fluent Bit Pod

![alt text](DaemonSet-fluentd.png)

One DaemonSet Pod on each eligible node.

Common production use cases:
- Fluent Bit / Fluentd for log collection.
- Node Exporter for node-level metrics.
- Monitoring agents.
- CNI networking agents.
- Security and infrastructure agents.
===============================================================================================
3.2 DaemonSet YAML
Create daemonset.yaml:
apiVersion: apps/v1
kind: DaemonSet
metadata:
  name: node-agent
spec:
  selector:
    matchLabels:
      app: node-agent

  template:
    metadata:
      labels:
        app: node-agent

    spec:
      containers:
        - name: agent
          image: busybox:1.36
          command:
            - sh
            - -c
            - |
              while true; do
                echo "Node agent running"
                sleep 30
              done
Apply:
kubectl apply -f daemonset.yaml

Inspect:
kubectl get daemonsets
kubectl get pods -o wide
kubectl describe daemonset node-agent

You'll see one Pod for each eligible node.

Important: A DaemonSet does not necessarily run on every node. Node selectors, affinity rules and taints/tolerations can restrict which nodes are eligible.
===============================================================================================
3.3 How does DaemonSet work internally?
When a new eligible node joins the cluster:
1. The DaemonSet controller observes the node.
2. It determines whether that node should run the DaemonSet Pod.
3. It creates the required Pod.
4. The Scheduler and kubelet participate in placing and running it.
When an eligible node disappears, Kubernetes reconciles the desired DaemonSet state against the remaining nodes.
===============================================================================================
4. Jobs
4.1 What is a Job?
A Deployment continuously maintains Pods.

A Job is different: it creates Pods to complete a task successfully.

Examples:
- Database migration.
- One-time data export.
- Historical data cleanup.
- Batch processing.
- Generating a report.
For example, imagine you need to clean up old records from a PostgreSQL database once.

You don't need a continuously running Pod for that task. You need a Job.
===============================================================================================
4.3 Job YAML
Create job.yaml:
apiVersion: batch/v1
kind: Job
metadata:
  name: cleanup-job

spec:
  completions: 1
  parallelism: 1
  backoffLimit: 3
  ttlSecondsAfterFinished: 300

  template:
    spec:
      restartPolicy: Never

      containers:
        - name: cleanup
          image: busybox:1.36
          command:
            - sh
            - -c
            - |
              echo "Starting cleanup"
              sleep 10
              echo "Cleanup completed"

Apply:
kubectl apply -f job.yaml

Inspect:
kubectl get jobs
kubectl get pods
kubectl describe job cleanup-job
kubectl logs job/cleanup-job
===============================================================================================
4.4 Important Job properties
Property					Purpose
completions					Number of successful completions required
parallelism					Maximum number of concurrently running Pods
backoffLimit				Number of retries before the Job is considered failed
activeDeadlineSeconds		Maximum time the Job may run
ttlSecondsAfterFinished		Automatically clean up a finished Job after the specified seconds
===============================================================================================
Example:
spec:
  completions: 5
  parallelism: 2

This means Kubernetes must achieve five successful completions, with at most two Pods running concurrently.

For batch work, the application should be designed to handle retries safely. A Pod can fail after performing part of its work, so blindly repeating a database operation may cause duplicate processing.
===============================================================================================
5. CronJobs
5.1 What is a CronJob?
A CronJob creates Jobs on a schedule.

Think of it as Kubernetes' equivalent of a Linux cron scheduler.

Production examples:
- Daily database cleanup.
- Hourly data aggregation.
- Nightly report generation.
- Periodic reconciliation.
- Scheduled archival of old records.
===============================================================================================
5.2 CronJob architecture

              CronJob Controller
                      |
                 Schedule
                      |
                 Every hour
                      |
                      v
                    Job
                      |
                      v
                    Pod
                      |
					  v
                 Execute task
                      |
					  v 
                   Complete
===============================================================================================
5.3 CronJob YAML
Create cronjob.yaml:

apiVersion: batch/v1
kind: CronJob
metadata:
  name: hourly-cleanup

spec:
  schedule: "0 * * * *"

  concurrencyPolicy: Forbid

  successfulJobsHistoryLimit: 3
  failedJobsHistoryLimit: 2

  jobTemplate:
    spec:
      backoffLimit: 2
      ttlSecondsAfterFinished: 600

      template:
        spec:
          restartPolicy: Never

          containers:
            - name: cleanup
              image: busybox:1.36
              command:
                - sh
                - -c
                - |
                  echo "Scheduled cleanup started"
                  date
                  sleep 10
                  echo "Scheduled cleanup completed"

Apply:
kubectl apply -f cronjob.yaml


Inspect:
kubectl get cronjobs
kubectl describe cronjob hourly-cleanup
kubectl get jobs
kubectl get pods

This schedule means the Job starts at the beginning of every hour.

For testing, you can change the schedule to:
schedule: "*/2 * * * *"
This runs every two minutes.
===============================================================================================
5.4 CronJob concurrency policies
This is particularly important in production.
Policy		Behaviour
Allow		Allow multiple Jobs to overlap
Forbid		Skip a new run if the previous Job is still running
Replace		Replace the currently running Job with a new one

Example:
Imagine a cleanup Job normally takes 10 minutes, but your schedule runs every 5 minutes.
- Allow:	Multiple cleanup Jobs may run simultaneously.
- Forbid:	The next scheduled execution is skipped if the previous one is still active.
- Replace: 	The currently running Job is terminated and replaced by the new one.
For production cleanup tasks, Forbid is often a sensible starting point, but the right policy depends on the workload.
===============================================================================================
5.5 Other important CronJob fields
- startingDeadlineSeconds:	How late a missed scheduled Job can still be started.
- suspend:					Prevents future scheduled executions while enabled.
- timeZone:					Specifies the timezone used to interpret the schedule, if supported by your Kubernetes version.
===============================================================================================
6. Compare all five workload controllers
Feature							Deployment	StatefulSet					DaemonSet			Job		CronJob
Runs continuously				Yes			Yes							Yes					No		No
Stable Pod identity				No			Yes							Not ordinal-based	No		No
Persistent storage association	Manual		Built-in claim templates	Manual				Manual	Manual
Runs on each eligible node		No			No							Yes					No		No
Executes to completion			No			No							No					Yes		Yes
Scheduled execution				No			No							No					No		Yes
===============================================================================================
7. Troubleshooting commands
These commands are useful for all four workload types.

kubectl get statefulsets
kubectl get daemonsets
kubectl get jobs
kubectl get cronjobs

Inspect a specific workload:

kubectl describe statefulset web
kubectl describe daemonset node-agent
kubectl describe job cleanup-job
kubectl describe cronjob hourly-cleanup

Check Pods:
kubectl get pods -o wide
kubectl get events --sort-by=.metadata.creationTimestamp


Check logs:
kubectl logs web-0
kubectl logs job/cleanup-job


Delete the practice resources when finished:
kubectl delete cronjob hourly-cleanup
kubectl delete job cleanup-job
kubectl delete daemonset node-agent
kubectl delete statefulset web
kubectl delete service web-headless
kubectl delete pod dns-client

Deleting a StatefulSet does not automatically delete its PVCs. Inspect them separately:
kubectl get pvc

Only delete the practice PVCs once you are sure you no longer need their data.
===============================================================================================
8. Production scenarios

Let's connect these concepts to the backend systems you work with.
Real-world requirement								Kubernetes workload
Run multiple sportsbook API replicas				Deployment
Run a database cluster with stable node identities	StatefulSet
Run Fluent Bit on every EKS worker node				DaemonSet
Execute a one-time historical PII cleanup			Job
Run a scheduled daily cleanup						CronJob
Execute a database migration before deployment		Job

A particularly important distinction for production cleanup:

Job vs CronJob
- If you want to execute a cleanup once during a planned production release, use a Job.
- If you want to execute the cleanup every day at a specific time, use a CronJob.

Both need safeguards such as idempotency, audit logging, scoped deletion criteria, timeouts and retry handling.
===============================================================================================
9. Hands-on completion checklist
Lesson 12 practical progress
9/10

[ ] Create the headless Service
[x] Create the StatefulSet with three replicas
[x] Verify stable Pod names
[x] Inspect the PVCs created by volumeClaimTemplates
[x] Delete one StatefulSet Pod and observe recreation
[x] Create a DaemonSet and inspect its Pods
[x] Create a Job and verify successful completion
[x] Create a CronJob with a two-minute schedule
[x] Inspect the Jobs created by the CronJob
[x] Delete the practice resources safely

===============================================================================================
Lesson 12 quiz

1. Which workload provides stable Pod identities such as postgres-0 and postgres-1?
Deployment
StatefulSet
DaemonSet
Job

Correct
StatefulSets provide stable ordinal Pod identities.


2. You need a log collection agent on every eligible Kubernetes node. Which workload should you use?
Deployment
Job
DaemonSet
CronJob

Correct
DaemonSets maintain a Pod on every eligible node.


3. Which field controls how many Job Pods can run concurrently?
completions
parallelism
backoffLimit
restartPolicy

Correct
parallelism controls concurrent Pods. completions controls the number of successful completions required.


4. Which CronJob policy prevents a new Job from starting while the previous one is still running?
Allow
Replace
Forbid
Suspend

Correct
Forbid skips a scheduled run when the previous Job is still active.


5. You need to execute a database cleanup once during a production release. Which workload is appropriate?
Deployment
StatefulSet
CronJob
Job

Correct
A Job is designed for a task that runs to completion.

5/5 correct
===============================================================================================
Next lesson: Lesson 13 — Helm, Kubernetes package management, charts, values files, templates, releases and upgrades.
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