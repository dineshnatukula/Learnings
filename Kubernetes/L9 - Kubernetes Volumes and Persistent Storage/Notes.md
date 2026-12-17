========================================================================================
Lesson 9: Kubernetes Volumes and Persistent Storage
In Lesson 5, we used emptyDir to share files between containers in the same Pod.

Now we'll go deeper and learn how Kubernetes manages storage, what happens to data when a Pod is deleted, and how to persist database data beyond a Pod's lifetime.

We'll use a PostgreSQL database as our practical example.
========================================================================================
1. Why do we need Kubernetes Volumes?
Consider a PostgreSQL container running inside a Pod.

		   Kubernetes Pod
		+---------------------+
		|                     |
		| PostgreSQL          |
		| Container           |
		|                     |
		| /var/lib/postgresql |
		| /data               |
		+---------------------+

PostgreSQL stores its database files inside the container filesystem.

What happens if the container crashes and restarts?
- The container filesystem may be recreated.
- Data stored only in its writable layer may be lost.

What happens if the Pod is deleted and a replacement Pod is created?
- The new Pod does not automatically inherit the old Pod's container filesystem.
- Database data can be lost unless it is stored on persistent storage.

Solution: Kubernetes Volumes.
A Volume provides storage that containers in a Pod can access.
========================================================================================
2. Types of Kubernetes storage
We'll cover these storage concepts:
Storage type					Lifetime					Typical use
emptyDir						Pod lifetime				Temporary files, shared container data
hostPath						Node filesystem lifetime	Local development, special node-level workloads
PersistentVolume (PV)			Independent of Pod			Persistent storage resource
PersistentVolumeClaim (PVC)		Claim lifecycle				Application's storage request
StorageClass					Cluster configuration		Dynamic volume provisioning
========================================================================================
3. Architecture: How Kubernetes storage works

![alt text](application-deployment.png)

Persistent storage architecture

Application Deployment

Pod
PostgreSQL container

PersistentVolumeClaim (PVC)
Application requests storage

PersistentVolume (PV)
Actual storage resource

Physical / Cloud Storage
AWS EBS, EFS, local disk, etc.

The application normally requests storage through a PVC. Kubernetes binds the claim to a suitable PV, or dynamically provisions a PV using a StorageClass.
========================================================================================
4. emptyDir — temporary storage
emptyDir creates an initially empty directory when a Pod is assigned to a node.

Containers in the same Pod can share this directory.
Architecture

				 Pod
		+----------------------+
		|                      |
		|  Container 1         |
		|  Application         |
		|       |              |
		|       |              |
		|       v              |
		|  +-------------+     |
		|  |  emptyDir   |     |
		|  |   Volume    |     |
		|  +-------------+     |
		|       ^              |
		|       |              |
		|  Container 2         |
		|  Log Reader          |
		|                      |
		+----------------------+

YAML example
Create emptydir-pod.yaml:


apiVersion: v1
kind: Pod
metadata:
  name: emptydir-demo
spec:
  containers:
	- name: writer
	  image: busybox:1.36
	  command:
		- sh
		- -c
		- "while true; do date >> /shared/data.txt; sleep 5; done"
	  volumeMounts:
		- name: shared-storage
		  mountPath: /shared

	- name: reader
	  image: busybox:1.36
	  command:
		- sh
		- -c
		- "while true; do cat /shared/data.txt; sleep 10; done"
	  volumeMounts:
		- name: shared-storage
		  mountPath: /shared

  volumes:
	- name: shared-storage
	  emptyDir: {}

Apply:
kubectl apply -f emptydir-pod.yaml

Inspect:
kubectl get pods

Read the file from the writer:
kubectl exec emptydir-demo -c writer -- cat /shared/data.txt

Read the same file from the reader:
kubectl exec emptydir-demo -c reader -- cat /shared/data.txt

Both containers see the same file.

Important: emptyDir survives a container restart inside the same Pod, but its contents are deleted when the Pod is removed from the node.


Memory-backed emptyDir
You can also create an emptyDir backed by memory:
volumes:
  - name: shared-storage
	emptyDir:
		medium: Memory
		sizeLimit: 128Mi

This uses a tmpfs filesystem. Memory-backed volume usage counts against the memory limit of the container that writes to it.
========================================================================================
5. hostPath — node-level storage
hostPath mounts a directory from the Kubernetes worker node into a Pod.

Architecture
              Kubernetes Node
        +-------------------------+
        |                         |
        |   Host filesystem       |
        |                         |
        |   /data/postgres        |
        |         |               |
        |         |               |
        |         v               |
        |   +-------------+       |
        |   |    Pod      |       |
        |   |             |       |
        |   | PostgreSQL  |       |
        |   | Container   |       |
        |   +-------------+       |
        |                         |
        +-------------------------+

Example:

apiVersion: v1
kind: Pod
metadata:
  name: hostpath-demo
spec:
  containers:
    - name: app
      image: busybox:1.36
      command: ["sh", "-c", "echo hello > /data/test.txt && sleep 3600"]
      volumeMounts:
        - name: node-storage
          mountPath: /data

  volumes:
    - name: node-storage
      hostPath:
        path: /tmp/k8s-demo
        type: DirectoryOrCreate

Important limitations:
- The data belongs to that particular node.
- A Pod rescheduled to another node may not see the same files.
- It creates node-level security and operational risks.
- It is generally not recommended as the storage mechanism for production databases.
========================================================================================
6. PersistentVolume (PV) and PersistentVolumeClaim (PVC)
This is the most important part of today's lesson.

Think about the relationship like this:
- PV: Storage resource available in the cluster.
- PVC: Application's request for storage.
- Pod: Uses the PVC to access storage.

Example architecture
                  Kubernetes Cluster
                          |
                +---------+---------+
                |                   |
             Pod 1                Pod 2
                |                   |
                +---------+---------+
                          |
                        PVC
                          |
                          |
                         PV
                          |
                    Actual Disk

A PVC can be used by multiple Pods depending on the storage access mode and the underlying storage implementation. The diagram is conceptual; the exact sharing behavior depends on the storage.

Step 1: Create a PersistentVolume
For this local learning exercise, we'll use a hostPath PV.

Create pv.yaml:

apiVersion: v1
kind: PersistentVolume
metadata:
  name: postgres-pv
spec:
  capacity:
    storage: 1Gi
  volumeMode: Filesystem
  accessModes:
    - ReadWriteOnce
  persistentVolumeReclaimPolicy: Retain
  storageClassName: manual
  hostPath:
    path: /mnt/data/postgres
    type: DirectoryOrCreate

Important fields:
Field								Meaning
capacity.storage					Storage capacity
volumeMode							Filesystem or Block
accessModes							How the volume can be accessed
persistentVolumeReclaimPolicy		What happens to PV after claim release
storageClassName					Storage class associated with PV
hostPath							Node directory used for this lab

Access modes:
Access mode							Meaning
ReadWriteOnce (RWO)					Read/write mounting from one node
ReadOnlyMany (ROX)					Read-only mounting from multiple nodes
ReadWriteMany (RWX)					Read/write mounting from multiple nodes
ReadWriteOncePod (RWOP)				Read/write mounting by one Pod

Note: These access modes describe mounting capabilities, not necessarily application-level locking or database consistency. Support depends on the storage driver.

Apply:
kubectl apply -f pv.yaml

Check:
kubectl get pv


Step 2: Create a PersistentVolumeClaim
Create pvc.yaml:


apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: postgres-pvc
spec:
  accessModes:
    - ReadWriteOnce
  storageClassName: manual
  resources:
    requests:
      storage: 500Mi

Apply:
kubectl apply -f pvc.yaml


Check:
kubectl get pvc


Expected relationship:
PV: postgres-pv
    Capacity: 1Gi
    Status: Bound
          |
          v
PVC: postgres-pvc
    Request: 500Mi
    Status: Bound

Kubernetes can bind a PVC to a PV with greater capacity than the requested size, provided the other matching criteria are met.

Step 3: Use PVC inside a Pod
Create pvc-pod.yaml


apiVersion: v1
kind: Pod
metadata:
  name: storage-demo
spec:
  containers:
    - name: app
      image: busybox:1.36
      command: ["sh", "-c", "sleep 3600"]
      volumeMounts:
        - name: persistent-storage
          mountPath: /data

  volumes:
    - name: persistent-storage
      persistentVolumeClaim:
        claimName: postgres-pvc

Apply:
kubectl apply -f pvc-pod.yaml


Write some data:
kubectl exec storage-demo -- sh -c 'echo "Kubernetes persistent storage" > /data/test.txt'


Read it:
kubectl exec storage-demo -- cat /data/test.txt

Step 4: Delete the Pod and recreate it
Delete the Pod:
kubectl delete pod storage-demo

Recreate it:
kubectl apply -f pvc-pod.yaml

Read the file again:
kubectl exec storage-demo -- cat /data/test.txt

Expected result
You should still see:
Kubernetes persistent storage

The Pod was replaced, but the PVC and PV still reference the persistent storage.

Local cluster warning: This exercise uses hostPath on your single-node local cluster. It demonstrates the PV/PVC lifecycle, but it is not a production storage architecture. On a multi-node cluster, hostPath is node-specific.
========================================================================================
7. StorageClass — dynamic provisioning
So far, we manually created a PV.

Imagine an application requests 100Gi of storage. Do we need an administrator to create a PV manually every time?

Not necessarily.
Kubernetes supports dynamic provisioning through StorageClasses.

Static provisioning

Administrator
      |
      v
Creates PV
      |
      v
Application creates PVC
      |
      v
PVC binds to PV


Dynamic provisioning:

Application creates PVC
      |
      v
StorageClass
      |
      v
Provisioner / CSI Driver
      |
      v
Automatically creates storage
      |
      v
PV created and bound to PVC

A StorageClass describes how storage should be provisioned.
Example for AWS EKS using the EBS CSI provisioner:

apiVersion: storage.k8s.io/v1
kind: StorageClass
metadata:
  name: gp3-storage
provisioner: ebs.csi.aws.com
parameters:
  type: gp3
  encrypted: "true"
volumeBindingMode: WaitForFirstConsumer
allowVolumeExpansion: true
reclaimPolicy: Delete

This is an example, not something to apply on your local cluster. It requires the EBS CSI driver and appropriate AWS permissions.


A PVC using this class could look like:
apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: app-data
spec:
  accessModes:
    - ReadWriteOnce
  storageClassName: gp3-storage
  resources:
    requests:
      storage: 20Gi


What is a CSI driver?
CSI means Container Storage Interface.

It allows Kubernetes to communicate with external storage providers through a standard interface.

Examples:
- AWS EBS CSI Driver
- AWS EFS CSI Driver
- Azure Disk CSI Driver
- Google Persistent Disk CSI Driver

            Kubernetes
                 |
                 v
            CSI Interface
                 |
       +---------+---------+
       |         |         |
      EBS       EFS     Azure Disk
       |         |         |
       v         v         v
    Block     Shared    Block
    Storage   Storage   Storage
========================================================================================
8. Reclaim policies — what happens when a PVC is deleted?
This is particularly important when working with production databases.

Two common policies are:
Policy	Behavior
Retain	PV and underlying storage are retained for manual recovery or cleanup
Delete	The provisioned storage is deleted when the claim is released, subject to the provisioner

Consider:
Pod
 |
PVC
 |
PV
 |
EBS Volume

When the PVC is deleted:
- With Retain, the PV typically moves to Released; the data is retained.
- With Delete, the provisioner may delete the PV and the underlying volume.

For production databases, understand the reclaim policy before deleting PVCs.
========================================================================================
9. Production architecture: PostgreSQL on AWS EKS
Here is a simplified architecture for a database running on EKS with persistent EBS storage.

                    AWS EKS Cluster
                           |
                           |
                     PostgreSQL Pod
                           |
                           |
                    PersistentVolumeClaim
                           |
                           |
                    PersistentVolume
                           |
                           |
                      EBS CSI Driver
                           |
                           |
                     AWS EBS Volume
                           |
                           |
                    Persistent Database
                        Files

Important production considerations:
1. Use the appropriate CSI driver.
2. Configure storage encryption.
3. Understand Availability Zone constraints for EBS volumes.
4. Configure database backups independently of PVCs.
5. Monitor storage capacity and I/O performance.
6. Plan recovery and disaster recovery.
7. Avoid assuming that a PVC provides database replication or high availability.

Important: A single EBS volume is normally attached to one EC2 node at a time. For a highly available PostgreSQL deployment, you need database-level replication and failover, not just a PVC.
========================================================================================
10. Hands-on lab
Complete these tasks in your local cluster.
Lesson 9 practical checklist
0/9 completed

[ ] Create an emptyDir Pod with two BusyBox containers.
[ ] Write a file from one container and read it from the other.
[ ] Delete the Pod and understand why the emptyDir data disappears.
[ ] Create a hostPath Pod and write a file to its mounted directory.
[ ] Create a PersistentVolume using hostPath.
[ ] Create a PersistentVolumeClaim and verify it becomes Bound.
[ ] Create a Pod that mounts the PVC.
[ ] Write a file, delete the Pod, recreate it, and verify the file remains.
[ ] Inspect PV, PVC and Pod relationships using kubectl describe.

Useful troubleshooting commands
kubectl get pv
kubectl get pvc
kubectl describe pv postgres-pv
kubectl describe pvc postgres-pvc
kubectl get pods -o wide
kubectl describe pod storage-demo
kubectl get storageclass
kubectl get events --sort-by=.metadata.creationTimestamp

Common issues:
Problem						Possible cause
PVC Pending					No matching PV or StorageClass
Pod Pending					PVC not yet bound or volume cannot be mounted
Mount failure				CSI driver or node-level issue
Permission denied			Filesystem ownership or security context
Data disappeared			Ephemeral storage or underlying volume was deleted
========================================================================================
Cleanup
After finishing the exercises:

kubectl delete pod emptydir-demo
kubectl delete pod hostpath-demo
kubectl delete pod storage-demo
kubectl delete pvc postgres-pvc

Because our PV uses Retain, it may remain in Released state after the PVC is deleted. Inspect it before manually cleaning up the underlying node directory. Do not delete the PV or its data until you have confirmed you no longer need them.
========================================================================================
11. Knowledge check
Lesson 9 quiz
5/5 answered

1. What happens to emptyDir data when a Pod is deleted?
It remains in the cluster
It is deleted
It moves to a PVC
It is backed up automatically
Correct — emptyDir exists for the lifetime of the Pod.

2. What does a PVC represent?
A storage request
A worker node
A container image
A network endpoint
Correct — A PersistentVolumeClaim requests storage resources.

3. Which Kubernetes object represents the actual persistent storage resource?
Pod
ConfigMap
PersistentVolume
Deployment
Correct — PV represents the storage resource.

4. What is the purpose of a StorageClass?
To configure network policies
To enable storage provisioning behavior
To configure container memory
To create Pods
Correct — StorageClasses define how storage is dynamically provisioned.

5. Does a PVC alone provide PostgreSQL high availability?
Yes
No
Correct — Persistent storage does not provide database replication or failover.

5/5 correct
========================================================================================
Next lesson: Lesson 10 — Health Checks and Resource Management. We'll cover liveness, readiness and startup probes, CPU and memory requests and limits, OOMKilled, throttling, and how Kubernetes decides whether a container is healthy.
========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================

========================================================================================