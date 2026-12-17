===============================================================================================================================
Lesson 8: ConfigMaps and Secrets

In this lesson, we'll learn how Kubernetes manages application configuration and sensitive information without rebuilding Docker images.
We'll use a practical example based on a Spring Boot microservice connecting to PostgreSQL.
===============================================================================================================================
1. Why do we need ConfigMaps and Secrets?
Imagine you have a Spring Boot application packaged into a Docker image:

contact-service:v1.0

Your application needs configuration such as:
- Database hostname
- Database port
- Database name
- Application environment
- Database username
- Database password
- Kafka bootstrap servers
===============================================================================================================================
A common mistake is to hardcode these values inside the application or Docker image.

Consider deploying the same application into three environments:

![alt text](docker-image-diff-configs.png)

Instead of creating three different Docker images, Kubernetes lets us inject configuration at deployment time.

There are two important Kubernetes objects:
Object			Purpose								Examples
ConfigMap		Non-sensitive configuration			DB host, port, log level
Secret			Sensitive configuration				Passwords, API tokens, credentials

Important: A Kubernetes Secret is not automatically encrypted just because its values are Base64-encoded. We'll discuss security shortly.
===============================================================================================================================
2. Architecture

                 Kubernetes Cluster
                         |
             +-----------+-----------+
             |                       |
        ConfigMap                  Secret
             |                       |
       Non-sensitive             Sensitive
       configuration             information
             |                       |
             +-----------+-----------+
                         |
                    Deployment
                         |
                       	Pod
                         |
                 Spring Boot Container
                         |
              +----------+----------+
              |                     |
         Environment             Mounted
          Variables               Files
              |                     |
              +----------+----------+
                         |
                   	Spring Boot
                    Application
                         |
					PostgreSQL
===============================================================================================================================
3. ConfigMap — practical implementation
Let's create a ConfigMap containing application configuration.

Step 1: Create a ConfigMap YAML
Create a file named configmap.yaml:

apiVersion: v1
kind: ConfigMap
metadata:
  name: contact-service-config
data:
  DB_HOST: postgres-service
  DB_PORT: "5432"
  DB_NAME: contactmgr
  APP_ENV: development
  LOG_LEVEL: DEBUG


Understand the important fields:
Field				Purpose
apiVersion: v1		Core Kubernetes API
kind: ConfigMap		Creates a ConfigMap
metadata.name		ConfigMap name
data				Key-value configuration

Notice that DB_PORT is written as a string. ConfigMap values are strings.


Step 2: Create the ConfigMap
kubectl apply -f configmap.yaml

Verify:
kubectl get configmaps

Inspect:
kubectl describe configmap contact-service-config

View YAML:
kubectl get configmap contact-service-config -o yaml
===============================================================================================================================
Step 3: Inject ConfigMap values into a Pod
Create configmap-pod.yaml:

apiVersion: v1
kind: Pod
metadata:
  name: configmap-demo
spec:
  containers:
    - name: app
      image: busybox:1.36
      command: ["sh", "-c", "sleep 3600"]
      envFrom:
        - configMapRef:
            name: contact-service-config

Apply:
kubectl apply -f configmap-pod.yaml

Check the environment variables:
kubectl exec configmap-demo -- env

You should see:
DB_HOST=postgres-service
DB_PORT=5432
DB_NAME=contactmgr
APP_ENV=development
LOG_LEVEL=DEBUG


What happened internally?
ConfigMap
    |
    | envFrom
    v
Pod Specification
    |
    v
Kubelet prepares container environment
    |
    v
Container starts with environment variables
===============================================================================================================================
Step 4: Inject only selected keys
You don't always want to inject every ConfigMap entry.

You can use configMapKeyRef:

env:
  - name: DATABASE_HOST
    valueFrom:
      configMapKeyRef:
        name: contact-service-config
        key: DB_HOST

This maps the ConfigMap key DB_HOST to the environment variable DATABASE_HOST.
===============================================================================================================================
4. Mount ConfigMap as files
ConfigMaps can also be mounted as files instead of environment variables.

Example:
apiVersion: v1
kind: Pod
metadata:
  name: configmap-volume-demo
spec:
  containers:
    - name: app
      image: busybox:1.36
      command: ["sh", "-c", "sleep 3600"]
      volumeMounts:
        - name: config-volume
          mountPath: /etc/app-config
  volumes:
    - name: config-volume
      configMap:
        name: contact-service-config

Apply:
kubectl apply -f configmap-volume-pod.yaml

Inspect the mounted files:
kubectl exec configmap-volume-demo -- ls /etc/app-config

Read a value:
kubectl exec configmap-volume-demo -- cat /etc/app-config/DB_HOST
===============================================================================================================================
The directory contains files corresponding to the ConfigMap keys.

/etc/app-config/
    |
    +--- DB_HOST
    +--- DB_PORT
    +--- DB_NAME
    +--- APP_ENV
    +--- LOG_LEVEL
===============================================================================================================================
5. Secrets — managing sensitive information
Now imagine your application needs PostgreSQL credentials.

You should not put credentials into a ConfigMap.

Instead, create a Kubernetes Secret.

Step 1: Create a Secret
For learning purposes, create one using the command:

kubectl create secret generic contact-db-secret --from-literal=DB_USERNAME=contact_user --from-literal=DB_PASSWORD=MyDemoPassword123

Verify:
kubectl get secrets

Inspect metadata:
kubectl describe secret contact-db-secret

Notice that Kubernetes shows the keys and data sizes, rather than displaying the secret values in the description.


Step 2: Understand Base64 encoding
You can inspect the stored representation:
kubectl get secret contact-db-secret -o yaml

The values will look encoded.

Base64 is encoding, not encryption. Anyone who can read the Secret can decode it.

For example:
echo -n 'MyDemoPassword123' | base64

To decode:
echo -n 'TXlEZW1vUGFzc3dvcmQxMjM=' | base64 --decode

Do not use real production credentials in these learning exercises.
===============================================================================================================================
Step 3: Inject Secret values into a Pod
Create secret-pod.yaml:

apiVersion: v1
kind: Pod
metadata:
  name: secret-demo
spec:
  containers:
    - name: app
      image: busybox:1.36
      command: ["sh", "-c", "sleep 3600"]
      envFrom:
        - secretRef:
            name: contact-db-secret

Apply:
kubectl apply -f secret-pod.yaml

Check that the variables exist:
kubectl exec secret-demo -- sh -c 'echo $DB_USERNAME'

For this demo, it will print the username. Avoid printing passwords in production terminals, logs, or shared screenshots.
===============================================================================================================================
Step 4: Inject one Secret key
You can also use secretKeyRef:

env:
  - name: DB_PASSWORD
    valueFrom:
      secretKeyRef:
        name: contact-db-secret
        key: DB_PASSWORD

This injects only the specified Secret key.
===============================================================================================================================
6. ConfigMap and Secret together in a Deployment
This is a more realistic example.

                  Deployment
                      |
                      v
                    Pod
                      |
              Spring Boot Container
                      |
          +-----------+-----------+
          |                       |
      ConfigMap                 Secret
          |                       |
       DB_HOST                 DB_USERNAME
       DB_PORT                 DB_PASSWORD
       DB_NAME
          |                       |
          +-----------+-----------+
                      |
                 PostgreSQL

Example Deployment:

apiVersion: apps/v1
kind: Deployment
metadata:
  name: contact-service
spec:
  replicas: 2
  selector:
    matchLabels:
      app: contact-service
  template:
    metadata:
      labels:
        app: contact-service
    spec:
      containers:
        - name: contact-service
          image: busybox:1.36
          command: ["sh", "-c", "sleep 3600"]
          envFrom:
            - configMapRef:
                name: contact-service-config
            - secretRef:
                name: contact-db-secret

For now, we're using BusyBox to demonstrate configuration injection. Later, we'll replace it with an actual Spring Boot application.
===============================================================================================================================
7. What happens when configuration changes?
This is an important production concept.

Suppose you change:
LOG_LEVEL=DEBUG
to:
LOG_LEVEL=INFO

What happens to running Pods?
Configuration method						Automatically reflects update?
Environment variable from ConfigMap			No
Environment variable from Secret			No
ConfigMap mounted as volume					Eventually, yes
Secret mounted as volume					Eventually, yes
Mounted using subPath						No automatic update

For environment variables, the container must be restarted to receive the new values.

A common approach is:
kubectl rollout restart deployment contact-service

This creates replacement Pods that receive the updated environment.

Mounted files update asynchronously, so applications must be able to reread the files if they need to use the new configuration.
===============================================================================================================================
8. Production security considerations
For production environments such as AWS EKS, pay special attention to these practices:

Area				Recommended practice
Secret storage		Enable encryption at rest in etcd
Access control		Apply least-privilege RBAC
External secrets	Consider AWS Secrets Manager
Rotation			Implement a credential rotation process
Logging				Never print passwords or tokens
Git					Never commit real credentials
Configuration		Separate configuration by environment

A typical production integration might look like this:
			AWS Secrets Manager
                         |
                         v
			External Secrets Operator
					|
					v
			Kubernetes Secret
					|
					v
			Application Pod
					|
					v
			Spring Boot App

External Secrets Operator is one option for synchronizing secrets from external providers into Kubernetes Secrets. Another option is the Secrets Store CSI Driver.			
===============================================================================================================================
9. Hands-on lab — your turn
Complete these tasks in your local Kubernetes cluster.

Lesson 8 practical checklist
[x] Create contact-service-config ConfigMap using YAML.
[x] Verify it using kubectl get and describe.
[x] Create configmap-demo Pod using envFrom.
[x] Verify DB_HOST and APP_ENV inside the Pod.
[x] Mount the ConfigMap as files in another Pod.
[x] Create contact-db-secret using kubectl create secret generic.
[x] Create secret-demo Pod using secretRef.
[x] Verify DB_USERNAME inside the Pod.
[x] Change LOG_LEVEL in the ConfigMap and observe the environment-variable behavior.
===============================================================================================================================
Cleanup commands
After completing the lab:

kubectl delete pod configmap-demo
kubectl delete pod configmap-volume-demo
kubectl delete pod secret-demo
kubectl delete deployment contact-service
kubectl delete configmap contact-service-config
kubectl delete secret contact-db-secret
===============================================================================================================================
10. Knowledge check
Lesson 8 quiz

1. Which Kubernetes object should store a database password?
ConfigMap
Secret
Deployment
Service
Correct — Secrets are intended for sensitive information.

2. Is Base64 encoding the same as encryption?
Yes
No
Only in production
Only in etcd
Correct — Base64 is reversible encoding. It does not protect the value.

3. What happens when a ConfigMap-backed environment variable is updated?
The running process automatically gets the new value
The Pod automatically restarts
The running container retains its original value
The Deployment is deleted
Correct — Environment variables are established when the container starts.

4. Which field injects all ConfigMap entries as environment variables?
envFrom
volumeMounts
selector
ports
Correct — envFrom with configMapRef imports all ConfigMap keys.

5. Which approach can expose updated ConfigMap values to a running Pod without restarting it?
Environment variables
A mounted ConfigMap volume
A new Deployment name
A NodePort Service
Correct — Mounted ConfigMap volumes are updated eventually, except when mounted using subPath.

5/5 correct
===============================================================================================================================
Next lesson: Lesson 9 — Volumes and Persistent Storage, where we'll learn emptyDir, hostPath, PersistentVolumes, PersistentVolumeClaims, StorageClasses, and how databases store data beyond Pod lifetimes.
===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================

===============================================================================================================================