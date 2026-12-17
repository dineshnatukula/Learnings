===============================================================================================
Lesson 14 — Kubernetes Security and RBAC
Intermediate to advanced
===============================================================================================
In Lesson 13, you learned Helm, including charts, values, releases, upgrades and rollbacks.

Now we'll cover one of the most important Kubernetes production topics: Security and RBAC (Role-Based Access Control).

We'll use practical examples connected to your backend microservices and AWS EKS environment.
===============================================================================================
1. Why is Kubernetes security important?
Imagine you have a Kubernetes cluster running these services:

Kubernetes Cluster
│
├── sportsbook-api
├── betplacement
├── aggregation-worker
├── redis
├── kafka
└── postgres
===============================================================================================
Different people and applications need different levels of access.

For example:
- A developer should be able to view Pods and logs.
- A deployment pipeline should be able to update Deployments.
- A monitoring agent should be able to read metrics.
- An application should not have permission to delete Kubernetes resources.
- A cluster administrator should have broader permissions.
If everyone has administrator access, a compromised account or application could damage the entire cluster.

Kubernetes security helps enforce least privilege: grant only the permissions necessary to perform a task.
===============================================================================================
2. Understanding Kubernetes security architecture
There are several security layers.
![alt text](k8s-security-layers.png)

Let's understand each layer.
===============================================================================================
2.1 Authentication
Authentication answers:

Who is making this request?

Examples:
- A developer using kubectl.
- A CI/CD pipeline.
- A Kubernetes Pod.
- An external monitoring application.

When you execute:
kubectl get pods

Your kubectl client uses the credentials configured in your kubeconfig file.

Check your current context:
kubectl config current-context

Inspect available contexts:
kubectl config get-contexts
===============================================================================================
2.2 Authorization
Authorization answers:

Is this identity allowed to perform this operation?

For example:
kubectl get pods
may be permitted, while:


kubectl delete pods
may be denied.

Kubernetes supports several authorization modes. RBAC is the commonly used approach for defining permissions.
===============================================================================================
2.3 Admission Control
Admission control runs after authentication and authorization, before the API server persists the object.

It can validate or modify Kubernetes resources.

Examples:
- Reject a Pod running as root under a specific policy.
- Reject containers that don't specify resource limits.
- Inject configuration or security settings.
Admission controllers include built-in controllers and webhook-based policies.
===============================================================================================
3. Understanding RBAC
RBAC stands for Role-Based Access Control.

There are four important Kubernetes RBAC objects:
Object				Purpose
Role				Defines permissions within one namespace
ClusterRole			Defines permissions at cluster scope, or reusable permissions that can be bound within a namespace
RoleBinding			Grants a Role or ClusterRole to an identity within a namespace
ClusterRoleBinding	Grants a ClusterRole across the cluster

Let's understand the difference with an example.

Imagine you have two namespaces:
Kubernetes Cluster
│
├── development
│   ├── contact-service
│   └── sportsbook-api
│
└── production
    ├── contact-service
    └── sportsbook-api

You want a developer to view Pods only in the development namespace.
A Role and RoleBinding are suitable.
You don't want that developer to access production.
===============================================================================================
3.1 Role
A Role defines what actions are allowed on which Kubernetes resources inside a namespace.

Example:
apiVersion: rbac.authorization.k8s.io/v1
kind: Role

metadata:
  name: pod-reader
  namespace: development

rules:
  - apiGroups: [""]
    resources:
      - pods
    verbs:
      - get
      - list
      - watch

Field		Meaning
apiGroups	Kubernetes API group
resources	Resources the identity can access
verbs		Operations permitted
namespace	Namespace where the Role exists

The empty API group "" represents the core Kubernetes API group, which includes Pods, Services, ConfigMaps and Secrets.

Common verbs:
Verb		Meaning
get			Read a specific resource
list		List resources
watch		Watch for changes
create		Create resources
update		Update resources
patch		Partially update resources
delete		Delete resources

This Role permits reading Pods, but not deleting or creating them.
===============================================================================================
3.2 RoleBinding
Creating a Role does not automatically grant permissions to anyone.

You need a RoleBinding to associate the Role with an identity.

Example:
apiVersion: rbac.authorization.k8s.io/v1
kind: RoleBinding

metadata:
  name: developer-pod-reader
  namespace: development

subjects:
  - kind: User
    name: developer-user
    apiGroup: rbac.authorization.k8s.io

roleRef:
  kind: Role
  name: pod-reader
  apiGroup: rbac.authorization.k8s.io
===============================================================================================
Architecture:

           developer-user
                  |
                  |
             RoleBinding
                  |
                  |
                Role
                  |
                  |
          get / list / watch
                  |
                  |
                 Pods
           development namespace

Now developer-user gets the permissions defined in the Role, within the development namespace.
===============================================================================================
3.3 ClusterRole
A ClusterRole defines permissions that can be used at cluster scope.

Example:
apiVersion: rbac.authorization.k8s.io/v1
kind: ClusterRole

metadata:
  name: node-reader

rules:
  - apiGroups: [""]
    resources:
      - nodes
    verbs:
      - get
      - list
      - watch

Nodes are cluster-scoped resources, so a ClusterRole is appropriate.

A ClusterRole can also be bound using a RoleBinding to grant its permissions within a particular namespace, depending on the resources and rules involved.
===============================================================================================
3.4 ClusterRoleBinding
A ClusterRoleBinding grants the permissions in a ClusterRole across the cluster.

Example:
apiVersion: rbac.authorization.k8s.io/v1
kind: ClusterRoleBinding

metadata:
  name: node-reader-binding

subjects:
  - kind: User
    name: monitoring-user
    apiGroup: rbac.authorization.k8s.io

roleRef:
  kind: ClusterRole
  name: node-reader
  apiGroup: rbac.authorization.k8s.io

This grants monitoring-user permission to read Nodes throughout the cluster.

Important: RBAC permissions are additive. There are no explicit deny rules in standard Kubernetes RBAC. If an identity receives permission through another binding, it may still have that permission.
===============================================================================================
4. Hands-on Lab 1 — Create a namespace and Role
Let's create a developer account with read-only Pod access.

Step 1: Create a namespace
kubectl create namespace development

Verify:
kubectl get namespaces
===============================================================================================
Step 2: Create a Role
Create pod-reader-role.yaml:

apiVersion: rbac.authorization.k8s.io/v1
kind: Role

metadata:
  name: pod-reader
  namespace: development

rules:
  - apiGroups: [""]
    resources:
      - pods
    verbs:
      - get
      - list
      - watch


Apply:
kubectl apply -f pod-reader-role.yaml

Verify:
kubectl get roles -n development
===============================================================================================
Step 3: Create a ServiceAccount
For our local exercise, we'll use a Kubernetes ServiceAccount as the identity.

Create developer-sa.yaml:
apiVersion: v1
kind: ServiceAccount

metadata:
  name: developer-sa
  namespace: development


Apply:
kubectl apply -f developer-sa.yaml

A ServiceAccount represents an identity for a process running inside the cluster.
It is different from a human user identity.
===============================================================================================
Step 4: Create a RoleBinding
Create pod-reader-binding.yaml:

apiVersion: rbac.authorization.k8s.io/v1
kind: RoleBinding

metadata:
  name: developer-pod-reader
  namespace: development

subjects:
  - kind: ServiceAccount
    name: developer-sa
    namespace: development

roleRef:
  kind: Role
  name: pod-reader
  apiGroup: rbac.authorization.k8s.io


Apply:
kubectl apply -f pod-reader-binding.yaml

Verify:
kubectl get rolebindings -n development
===============================================================================================
Step 5: Verify permissions
Kubernetes provides an important command:

kubectl auth can-i

Check whether the ServiceAccount can list Pods:
kubectl auth can-i list pods \
  --as=system:serviceaccount:development:developer-sa \
  -n development

Expected output:
yes

Check whether it can delete Pods:
kubectl auth can-i delete pods \
  --as=system:serviceaccount:development:developer-sa \
  -n development

Expected output:
no

Check access in production:
kubectl auth can-i list pods \
  --as=system:serviceaccount:development:developer-sa \
  -n production

Expected output:
no


The last check demonstrates namespace isolation through this RoleBinding.

Note: Your current kubectl identity must be permitted to impersonate the ServiceAccount for these tests. If you get an impersonation error, use an administrator context for the exercise.
===============================================================================================
5. ServiceAccounts — How applications authenticate
This is particularly important for backend applications.

Imagine a Spring Boot application running inside Kubernetes.

The application needs to communicate with the Kubernetes API to:
- Read Pod information.
- Watch ConfigMaps.
- Discover services.
- Interact with Kubernetes resources.
How does the application authenticate?

It can use a ServiceAccount.
===============================================================================================
5.1 ServiceAccount architecture

         Spring Boot Application
                   |
                   |
             ServiceAccount
                   |
             Token Credential
                   |
                   |
             Kubernetes API
                   |
              RBAC Checks
                   |
            Allowed / Denied
===============================================================================================
A Pod can be configured with a ServiceAccount:

apiVersion: v1
kind: Pod

metadata:
  name: api-client
  namespace: development

spec:
  serviceAccountName: developer-sa

  containers:
    - name: client
      image: busybox:1.36
      command:
        - sh
        - -c
        - sleep 3600

The Pod uses the developer-sa identity.

Kubernetes normally provides a projected, short-lived ServiceAccount token to the Pod when token automounting is enabled.

Inspect the Pod:
kubectl describe pod api-client -n development

Modern Kubernetes uses projected ServiceAccount tokens rather than relying on the old long-lived token Secret approach.
===============================================================================================
5.2 Disable unnecessary API credentials
If an application does not need to communicate with the Kubernetes API, disable automatic token mounting.

apiVersion: v1
kind: Pod

metadata:
  name: application-pod

spec:
  automountServiceAccountToken: false

  containers:
    - name: application
      image: nginx:1.27

This reduces the credentials available inside the container.

You can also set this on the ServiceAccount itself:
apiVersion: v1
kind: ServiceAccount

metadata:
  name: application-sa

automountServiceAccountToken: false

A Pod-level setting can override the ServiceAccount setting.
===============================================================================================
6. Pod Security
RBAC controls access to Kubernetes API resources.

But what about the security of the containers themselves?

For example:
- Can a container run as root?
- Can it access the host filesystem?
- Can it use privileged mode?
- Can it access host networking?
These are workload security concerns.
===============================================================================================
6.1 Security context
Kubernetes supports security settings at both Pod and container level.

Example:
apiVersion: v1
kind: Pod

metadata:
  name: secure-nginx

spec:
  securityContext:
    runAsNonRoot: true
    runAsUser: 101
    seccompProfile:
      type: RuntimeDefault

  containers:
    - name: nginx
      image: nginxinc/nginx-unprivileged:1.27

      ports:
        - containerPort: 8080

      securityContext:
        allowPrivilegeEscalation: false
        readOnlyRootFilesystem: true
        capabilities:
          drop:
            - ALL

Let's understand the settings:
Setting								Purpose
runAsNonRoot						Prevent running as UID 0
runAsUser							Set the Linux user ID
seccompProfile						Apply a system-call filtering profile
allowPrivilegeEscalation: false		Prevent gaining additional privileges
readOnlyRootFilesystem				Make the container root filesystem read-only
capabilities.drop: ALL				Remove Linux capabilities

This is an illustrative hardened configuration. Some applications need writable temporary directories or additional capabilities, so validate compatibility before applying it.
===============================================================================================
6.2 Pod Security Standards
Kubernetes defines three Pod Security Standards:

Standard		Description
Privileged		Unrestricted permissions
Baseline		Prevents known privilege escalations
Restricted		Strong security restrictions
Pod Security 	Admission can enforce these standards at namespace level.

Example:
kubectl label namespace development pod-security.kubernetes.io/enforce=restricted
This applies the Restricted policy to new Pods in that namespace.

Inspect:
kubectl get namespace development --show-labels
A Pod that violates the enforced policy will be rejected when submitted.

Important: Your earlier StatefulSet and DaemonSet practice manifests may not satisfy Restricted requirements. This is expected; the policy is intentionally strict.
===============================================================================================
7. Network Policies
RBAC controls access to the Kubernetes API.

NetworkPolicy controls permitted network traffic between Pods and other network endpoints, subject to support from the cluster's networking plugin (CNI).

Imagine this architecture:
              Kubernetes Cluster
                     |
          +----------+----------+
          |                     |
     sportsbook-api        aggregation-worker
          |                     |
          +----------+----------+
                     |
                   Redis


You may want:
- sportsbook-api to access Redis.
- aggregation-worker to access Redis.
- Other Pods to be prevented from accessing Redis.
A NetworkPolicy can restrict traffic.

Example:
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy

metadata:
  name: allow-redis-access
  namespace: development

spec:
  podSelector:
    matchLabels:
      app: redis

  policyTypes:
    - Ingress

  ingress:
    - from:
        - podSelector:
            matchLabels:
              app: sportsbook-api

        - podSelector:
            matchLabels:
              app: aggregation-worker

      ports:
        - protocol: TCP
          port: 6379

This policy selects Redis Pods and allows ingress to TCP port 6379 from Pods with either specified label in the same namespace.

If the namespace has no other policies selecting Redis Pods, this is an ingress-isolating policy: other ingress traffic is denied.

Important: NetworkPolicy enforcement depends on CNI support. Creating a NetworkPolicy object does not guarantee that traffic will be blocked if the networking plugin doesn't implement NetworkPolicy.
===============================================================================================
8. Security in AWS EKS
In EKS, there are additional identity and access-management concepts.

A simplified architecture:
          Developer / CI Pipeline
                    |
                AWS IAM
                    |
                    v
                 EKS API
                    |
             Kubernetes RBAC
                    |
                    v
              Kubernetes
                    |
          +---------+---------+
          |                   |
      Application          Monitoring
          |                   |
     ServiceAccount       ServiceAccount
          |
       Pod Identity
          |
          v
      AWS Services
    S3 / SQS / Secrets

There are two separate authorization concerns:
1. Kubernetes RBAC controls what an identity can do inside Kubernetes.
2. AWS IAM controls what an identity can do in AWS.

For Pods needing AWS permissions, EKS supports mechanisms such as:
- EKS Pod Identity.
- IAM Roles for Service Accounts (IRSA).
For example, a cleanup application might need to delete objects from a particular S3 bucket.

Rather than giving the entire worker node broad S3 permissions, you can assign an appropriately restricted IAM role to the application's Kubernetes ServiceAccount.

This follows the least-privilege principle.
===============================================================================================
9. Troubleshooting and security verification
These are useful commands in production.

Check current identity and context
kubectl config current-context
kubectl auth whoami


Check permissions
kubectl auth can-i get pods
kubectl auth can-i delete pods -n production
kubectl auth can-i create deployments -n development


Check ServiceAccounts
kubectl get serviceaccounts -A
kubectl describe serviceaccount developer-sa -n development


Check Roles and bindings
kubectl get roles -A
kubectl get rolebindings -A
kubectl get clusterroles
kubectl get clusterrolebindings


Check Pod security context
kubectl get pod secure-nginx -o yaml
kubectl describe pod secure-nginx


Check NetworkPolicies
kubectl get networkpolicies -A
kubectl describe networkpolicy allow-redis-access -n development
===============================================================================================
10. Production security checklist
For your microservices running in Kubernetes/EKS, keep these principles in mind:
- Avoid granting cluster-admin to application ServiceAccounts.
- Give developers namespace-scoped permissions wherever possible.
- Don't mount ServiceAccount tokens unless required.
- Run containers as non-root where possible.
- Avoid privileged containers.
- Use read-only root filesystems where practical.
- Drop unnecessary Linux capabilities.
- Enforce Pod Security Standards.
- Use NetworkPolicies to restrict unnecessary network traffic.
- Store secrets securely and encrypt them at rest.
- Use EKS Pod Identity or IRSA for AWS permissions.
- Audit Kubernetes API access and changes.
===============================================================================================
11. Hands-on completion checklist
Lesson 14 progress
12/12

[x] Create development namespace
[x] Create a Role allowing read-only Pod access
[x] Create a ServiceAccount
[x] Bind the Role to the ServiceAccount
[x] Verify list pods returns yes
[x] Verify delete pods returns no
[x] Verify the ServiceAccount cannot read Pods in production
[x] Create a Pod using a dedicated ServiceAccount
[x] Create a Pod with automountServiceAccountToken disabled
[x] Inspect Pod security context
[x] Apply a Pod Security Admission label
[x] Create and inspect a NetworkPolicy
===============================================================================================
12. Knowledge check
Lesson 14 quiz

1. What does Kubernetes RBAC primarily control?
CPU allocation
Permissions to access Kubernetes API resources
Pod networking
Container image building

Correct
RBAC defines which identities can perform which operations on Kubernetes resources.


2. Which object grants permissions within a namespace?
ClusterRoleBinding
RoleBinding
ServiceAccount
NetworkPolicy

Correct
A RoleBinding grants a Role or ClusterRole's permissions within its namespace.


3. Which identity is commonly used by applications running inside Kubernetes?
ClusterRole
ServiceAccount
Deployment
Node

Correct
ServiceAccounts provide identities for processes running inside Pods.


4. What does automountServiceAccountToken: false do?
Disables networking
Prevents automatic mounting of the ServiceAccount token
Deletes the ServiceAccount
Disables RBAC

Correct
It prevents automatic mounting of the token into the Pod.


5. What does a NetworkPolicy control?
Kubernetes API permissions
Pod network traffic
CPU limits
Persistent storage

Correct
NetworkPolicies define allowed ingress and egress traffic, subject to CNI enforcement.
===============================================================================================
Next lesson: Lesson 15 — Kubernetes Monitoring and Troubleshooting.

We'll cover Prometheus, Grafana, Metrics Server, logs, events, container restarts, CrashLoopBackOff, OOMKilled, CPU throttling, P95/P99 latency and production incident investigation. We'll also connect the concepts to your existing Kafka, Redis and Spring Boot services.
===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================