===============================================================================================
Lesson 7 — Kubernetes Services and Networking
===============================================================================================
In Lesson 6, we learned how Deployments and ReplicaSets maintain Pods and manage application versions.

Now let's solve the next important problem:

How does one Pod communicate with another Pod when Pod IP addresses can change?

Imagine you have a backend application with three replicas:
===============================================================================================
					Deployment
						|
					ReplicaSet
						|
			+-----------+-----------+
			|           |           |
		Pod 1       Pod 2       Pod 3
		 10.1.0.5    10.1.0.6    10.1.0.7

Your frontend needs to communicate with the backend.

Should it connect directly to 10.1.0.5?

No. There are several problems:
- Pod IP addresses are not permanent.
- A Pod can be deleted and replaced.
- A new Pod may receive a different IP address.
- The frontend should not need to know how many backend replicas exist.
- Traffic should be distributed across available backend Pods.

Kubernetes solves this problem using Services.
===============================================================================================
1. What is a Kubernetes Service?
A Service provides a stable network endpoint for a group of Pods.

Instead of connecting directly to individual Pods, clients connect to the Service.

![alt text](fe-pod.png)

The frontend uses the Service name, not individual Pod IP addresses.
For example:
http://backend-service:8080

The Service provides:
1. A stable IP address.
2. A stable DNS name.
3. A way to select backend Pods using labels.
4. Traffic distribution across eligible endpoints.

Important: A Service is not a traditional proxy server running as a Pod. In the common implementation, Service traffic is handled by node-level networking rules or an equivalent dataplane.
===============================================================================================
2. Understand the different Service types
Kubernetes supports four commonly used Service types:
Type			Purpose	Typical use
ClusterIP		Internal cluster access	Backend microservices
NodePort		Exposes a port on each node	Development or specific external access
LoadBalancer	Requests an external load balancer	Public or private cloud access
ExternalName	Maps a Service name to an external DNS name	External service integration

Let's understand each one in detail.
===============================================================================================
A. ClusterIP
Default Service type
ClusterIP exposes a Service through an internal cluster IP.

It is generally accessible only from within the cluster network.

Example:
Frontend Pod
		 |
		 | backend-service:8080
		 |
ClusterIP Service
		 |
		 +------ Backend Pod 1
		 +------ Backend Pod 2
		 +------ Backend Pod 3

Use cases:
- Frontend to backend communication.
- Backend to database communication.
- Internal microservice communication.
- Fraud Gateway to Fraud Evaluation Service.

Example YAML:

apiVersion: v1
kind: Service

metadata:
	name: backend-service

spec:
	type: ClusterIP

	selector:
		app: backend

	ports:
		- name: http
			protocol: TCP
			port: 8080
			targetPort: 8080

Let's understand the important fields.
Field			    Meaning
type			    Service exposure type
selector		  Labels used to identify target Pods
port			    Port exposed by the Service
targetPort		Port on the destination Pod
protocol		  TCP or UDP

Very important distinction:
- port: the port clients use to connect to the Service.
- targetPort: the port on which the application listens inside the Pod.

For example:
ports:
	- port: 80
		targetPort: 8080

A client connects to Service port 80, and traffic is forwarded to Pod port 8080.

The Pod application must actually listen on 8080.

B. NodePort
NodePort exposes a Service on a port across the cluster's worker nodes.

For example:
External Client
			|
			| http://<Node-IP>:30080
			|
Worker Node
			|
NodePort: 30080
			|
ClusterIP Service
			|
			+------ Backend Pod 1
			+------ Backend Pod 2
			+------ Backend Pod 3

Example YAML:
apiVersion: v1
kind: Service

metadata:
	name: backend-nodeport

spec:
	type: NodePort

	selector:
		app: backend

	ports:
		- port: 8080
			targetPort: 8080
			nodePort: 30080
			protocol: TCP

Here:
- nodePort: 30080 is the port exposed on the nodes.
- port: 8080 is the Service port.
- targetPort: 8080 is the Pod's application port.
The default NodePort range is 30000–32767, configurable in the API Server.

Important: NodePort does not mean that Kubernetes creates a separate application container or process listening on that port. The Kubernetes networking dataplane implements the forwarding.

Typical use cases:
- Local testing.
- Development clusters.
- Certain on-premises deployments.
- Environments where an external load balancer is configured separately.
In cloud production environments, LoadBalancer Services are more commonly used for externally exposed applications.

C. LoadBalancer
LoadBalancer exposes a Service through an external load balancer, when supported by the cluster infrastructure.

For example, in AWS EKS, a Service of type LoadBalancer can request provisioning of an AWS load balancer through the appropriate cloud integration or controller.

Conceptually:
Internet / External Client
Cloud Load Balancer
Public or private endpoint
Kubernetes Service
LoadBalancer type
Pod 1
Pod 2
Pod 3

Example:

apiVersion: v1
kind: Service

metadata:
	name: backend-loadbalancer

spec:
	type: LoadBalancer

	selector:
		app: backend

	ports:
		- port: 80
			targetPort: 8080
			protocol: TCP

When you apply this manifest:
kubectl apply -f backend-loadbalancer.yaml

Kubernetes requests an external load balancer through the infrastructure integration.

Inspect it:
kubectl get services

Example output:
NAME                   TYPE           CLUSTER-IP      EXTERNAL-IP
backend-loadbalancer   LoadBalancer   10.96.100.20    <pending>

EXTERNAL-IP may remain pending if your cluster does not have a compatible load balancer implementation.

Important for your local environment: Docker Desktop / Kind does not automatically provide an AWS-style external load balancer. A LoadBalancer Service may remain pending unless you install and configure an appropriate implementation.

D. ExternalName
ExternalName is different from the other three types.

It does not select Pods or provide normal Service proxying. Instead, it creates a DNS alias to an external DNS name.

Example:
apiVersion: v1
kind: Service

metadata:
	name: external-payment

spec:
	type: ExternalName
	externalName: payments.example.com

A client inside the cluster can use:
external-payment

DNS resolution ultimately points to:
payments.example.com

Use cases:
- Integrating with external APIs.
- Referencing an external database DNS name.
- Migrating a service from an external environment into Kubernetes without changing client configuration.
One limitation: ExternalName does not create a ClusterIP or forward traffic through Kubernetes Service proxy rules.
===============================================================================================
3. Understand Service port, targetPort and nodePort
This is one of the most commonly confused Kubernetes topics.

Consider:
ports:
	- port: 80
		targetPort: 8080
		nodePort: 30080

![alt text](ports.png)

Think of it this way:
- NodePort: how external clients can enter through a node.
- Service port: how clients address the Service.
- TargetPort: where the application receives traffic in the Pod.
If your application listens on port 8080, your targetPort must direct traffic to 8080, regardless of whether the Service exposes port 80.
===============================================================================================
4. How does a Service identify its Pods?
Now let's look at one of the most important concepts: Labels and Selectors.

Suppose you have three Pods:
metadata:
	labels:
		app: backend

All three Pods have the label:
app=backend

Your Service uses:
selector:
	app: backend

Kubernetes uses this selector to identify the matching Pods.

![alt text](service-selector.png)

What if one Pod has:
labels:
	app: frontend

It will not be selected by this Service.

Important: The Service does not select Pods by Deployment name. It selects Pods using labels.

That means a Service can select Pods created by different Deployments, provided their labels match. This is useful for controlled migrations and blue-green deployments, but it must be designed carefully.
===============================================================================================
5. EndpointSlices — what happens behind the Service?
When a Service selects Pods, Kubernetes needs to maintain a list of eligible backend addresses.

This information is represented using EndpointSlices.

For example:
Service: backend-service
Selector: app=backend
				 |
				 v
EndpointSlice
	|
	+-- 10.1.0.5:8080
	+-- 10.1.0.6:8080
	+-- 10.1.0.7:8080

EndpointSlices are the modern scalable representation of Service endpoints.

Inspect them:
kubectl get endpointslices

Or:
kubectl get endpointslices -l kubernetes.io/service-name=backend-service

Inspect their contents:
kubectl describe endpointslice <endpoint-slice-name>

You may see:
- Endpoint addresses.
- Target Pod references.
- Endpoint ports.
- Conditions such as ready, serving and terminating.

What happens when a Pod becomes unready?
Suppose Pod 2 fails its readiness probe.

The EndpointSlice controller updates endpoint conditions. The Service dataplane can then stop selecting that endpoint for normal traffic.

This is why readiness probes are important for Service networking.

A running Pod is not necessarily a ready backend.

A Pod can be in the Running phase but not be Ready to receive application traffic.
A useful distinction
- Service: stable logical network abstraction.
- EndpointSlice: records the backend endpoint information.
- kube-proxy or an alternative dataplane: implements traffic forwarding.

These are separate responsibilities.
===============================================================================================
6. kube-proxy — how Service traffic is forwarded
Now we reach an important part of Kubernetes networking.

You may remember that your local cluster had a kube-proxy Pod in CrashLoopBackOff. We'll connect that issue to what we're learning here.
What is kube-proxy?
kube-proxy is a node-level Kubernetes component responsible for implementing Service networking rules in common Kubernetes networking setups.

It watches Service and EndpointSlice information and configures the node's networking dataplane.

Its job is to help traffic reach the correct backend Pods.

Important: kube-proxy is not necessarily a process through which every packet physically passes. In common configurations, it installs rules that handle packet forwarding.
Three concepts you should understand

iptables mode
kube-proxy creates iptables rules to implement Service forwarding, connection tracking and traffic distribution.

IPVS mode
Uses the Linux IP Virtual Server subsystem for Service load balancing. It was another kube-proxy mode, although current Kubernetes releases have deprecated IPVS mode.

eBPF-based dataplanes
Some networking implementations, such as Cilium, can implement Service forwarding using eBPF instead of relying on kube-proxy.

![alt text](kube-proxy.png)

A. iptables mode — simplified example
Suppose a Service has:
Service IP: 10.96.100.20
Service Port: 8080

Backend endpoints:
10.1.0.5:8080
10.1.0.6:8080
10.1.0.7:8080


When a client sends a request to:
10.96.100.20:8080

The node's networking rules select a backend endpoint and forward the traffic.

Conceptually:
Client
	|
	| 10.96.100.20:8080
	|
Service forwarding rules
	|
	+------ 10.1.0.5:8080
	|
	+------ 10.1.0.6:8080
	|
	+------ 10.1.0.7:8080


The actual implementation uses packet-processing rules, not a simple application-level HTTP proxy.
B. What happens when a Pod is added or removed?
Suppose a Deployment scales from three to five replicas.
1. ReplicaSet creates two additional Pods.
2. The new Pods become Ready.
3. EndpointSlice information is updated.
4. kube-proxy or the alternative dataplane observes the change.
5. Forwarding rules are updated to include the new endpoints.
This is another example of Kubernetes controllers and networking components reacting to changes in cluster state.
C. Inspect kube-proxy in your cluster
Run:
kubectl get pods -n kube-system -o wide


Inspect the configuration:
kubectl get configmap kube-proxy -n kube-system -o yaml


Look for:
mode: iptables


The mode field identifies the configured mode. If empty, kube-proxy can select its default mode based on the environment.

You can also inspect its logs:
kubectl logs -n kube-system <kube-proxy-pod-name>


In your earlier cluster investigation, the configured mode was iptables, and you had already observed KUBE-related iptables chains. That showed that some Service networking rules had been created, but it did not establish that kube-proxy was healthy or that all Service traffic was working.

We'll validate that with an actual networking test rather than assuming it.
===============================================================================================
7. Kubernetes DNS — how Pods find Services by name
Imagine you have these applications:
frontend
backend
payment
fraud-evaluation

Should frontend store the backend Service IP address?

No. Kubernetes provides DNS-based Service discovery.

For example, if your Service is called:
backend-service

And it exists in the namespace:
production

Its fully qualified DNS name is:
backend-service.production.svc.cluster.local

The general format is:
<service-name>.<namespace>.svc.cluster.local

Let's understand each part:
Part					Meaning
backend-service			Service name
production				Namespace
svc						Indicates a Service

cluster.local	Default cluster DNS domain (may be configured differently)

DNS examples
Suppose the frontend and backend are in the same namespace, production.

The frontend can use:
http://backend-service:8080

If they are in different namespaces:
http://backend-service.production:8080

Or use the full DNS name:
http://backend-service.production.svc.cluster.local:8080

What component provides Kubernetes DNS?
Typically, Kubernetes uses CoreDNS.

Inspect it:
kubectl get pods -n kube-system

Look for CoreDNS Pods.

Inspect the Service:
kubectl get svc -n kube-system

You should find a Service named kube-dns. This Service normally exposes the CoreDNS deployment.

Inspect it:
kubectl describe svc kube-dns -n kube-system

The Service name remains kube-dns for compatibility, even though CoreDNS is the DNS server implementation.
How does DNS resolution work?

Simplified flow:

Frontend application
				|
				| backend-service
				|
Container DNS resolver
				|
				v
CoreDNS
				|
				| Looks up Kubernetes Service records
				|
				v
Service ClusterIP
				|
				v
Backend Service

A Service DNS record normally resolves to its ClusterIP. A headless Service behaves differently, as we'll see next.

Production insight: If an application can connect using an IP but not using a Service name, investigate DNS resolution, CoreDNS health, DNS configuration and namespace names.
===============================================================================================
8. Headless Services — an important advanced concept
A normal ClusterIP Service provides a virtual IP.

But sometimes applications need to discover individual Pod addresses instead of connecting through one virtual IP.

This is where a Headless Service is useful.

You create one by setting:
clusterIP: None

Example:
apiVersion: v1
kind: Service

metadata:
  name: database-service

spec:
  clusterIP: None

  selector:
    app: database

  ports:
    - port: 5432
      targetPort: 5432

Unlike a normal ClusterIP Service, a headless Service does not allocate a virtual ClusterIP.

DNS can return individual Pod addresses for the matching endpoints.
database-service
       |
       +------ 10.1.0.5
       +------ 10.1.0.6
       +------ 10.1.0.7

When do we use Headless Services?
Common examples:
- Stateful applications.
- PostgreSQL clusters.
- Kafka clusters.
- Redis clusters.
- StatefulSets requiring stable network identities.

For example, a StatefulSet may have Pods such as:
kafka-0
kafka-1
kafka-2

A headless Service can provide stable DNS records for individual members.

Example DNS names:
kafka-0.kafka-headless.production.svc.cluster.local
kafka-1.kafka-headless.production.svc.cluster.local
kafka-2.kafka-headless.production.svc.cluster.local

This is particularly useful for distributed applications that need to know the identity of each member.

Remember the difference:
Normal ClusterIP					Headless
Has a virtual IP					No virtual IP
DNS returns Service IP				DNS can return endpoint IPs
Provides a common Service endpoint	Supports direct endpoint discovery
Common for stateless microservices	Common for StatefulSet discovery

A headless Service does not itself provide load balancing through a ClusterIP. Applications or clients can select among the returned endpoints.
===============================================================================================
9. NetworkPolicy — who is allowed to communicate?
So far, we have discussed how Pods communicate.

Now consider a security question:

Should every Pod be allowed to communicate with every other Pod?

Not necessarily.

For example:
Frontend  ─────> Backend       Allowed
Backend   ─────> PostgreSQL    Allowed
Frontend  ─────> PostgreSQL    Denied


Kubernetes provides NetworkPolicy resources to express network access rules.

Example:
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy

metadata:
  name: allow-frontend-to-backend

spec:
  podSelector:
    matchLabels:
      app: backend

  policyTypes:
    - Ingress

  ingress:
    - from:
        - podSelector:
            matchLabels:
              app: frontend

      ports:
        - protocol: TCP
          port: 8080


What does this mean?
- Select Pods labelled app=backend.
- Apply ingress policy to those Pods.
- Allow incoming TCP traffic on port 8080.
- Allow it from Pods labelled app=frontend in the same namespace, because no namespace selector is specified.
Important: NetworkPolicy enforcement requires a compatible network plugin. Creating a NetworkPolicy object does not guarantee enforcement if the installed networking implementation does not support it.

We'll revisit NetworkPolicy in our Kubernetes Security lesson.
===============================================================================================
10. Hands-on lab — Create your first Kubernetes Service
Now let's implement everything.

We'll create:
- One Deployment.
- Three Nginx Pods.
- One ClusterIP Service.
- One temporary client Pod to test communication.

Step 1: Create a Deployment
Create nginx-service-deployment.yaml:

apiVersion: apps/v1
kind: Deployment

metadata:
  name: nginx-service-demo

spec:
  replicas: 3

  selector:
    matchLabels:
      app: nginx-service-demo

  template:
    metadata:
      labels:
        app: nginx-service-demo

    spec:
      containers:
        - name: nginx
          image: nginx:1.27
          ports:
            - containerPort: 80

Apply it:
	kubectl apply -f nginx-service-deployment.yaml

Verify:
kubectl get deployments
kubectl get pods -o wide

Step 2: Create a ClusterIP Service
Create nginx-clusterip.yaml:

apiVersion: v1
kind: Service

metadata:
  name: nginx-service

spec:
  type: ClusterIP

  selector:
    app: nginx-service-demo

  ports:
    - name: http
      protocol: TCP
      port: 80
      targetPort: 80

Apply:
kubectl apply -f nginx-clusterip.yaml

Verify:
kubectl get services

Example:
NAME			TYPE		CLUSTER-IP		EXTERNAL-IP		PORT(S)		AGE
kubernetes		ClusterIP	10.96.0.1		<none>			443/TCP		3d6h
nginx-service	ClusterIP	10.96.56.33		<none>			80/TCP		6s

Your actual ClusterIP will be different.


Step 3: Verify the Service's endpoints

Run:
kubectl get endpoints nginx-service

You should see three backend Pod IP addresses.

For example:
NAME            ENDPOINTS
nginx-service   10.1.0.5:80,10.1.0.6:80,10.1.0.7:80


Note that the legacy Endpoints API is deprecated in newer Kubernetes releases. Prefer EndpointSlices for inspection:
kubectl get endpointslices -l kubernetes.io/service-name=nginx-service


Step 4: Test Service communication from inside the cluster
Start a temporary BusyBox client:
kubectl run test-client \
  --image=busybox:1.36 \
  --restart=Never \
  --command -- sleep 3600


Wait until it is ready:
kubectl get pod test-client -w


Open a shell:
kubectl exec -it test-client -- sh


Inside the container, execute:
wget -qO- http://nginx-service

You should receive the Nginx welcome page HTML.


Test DNS:
nslookup nginx-service


Test the fully qualified DNS name:
nslookup nginx-service.default.svc.cluster.local

Exit:
exit

Expected result
The test client should resolve the Service name and retrieve the Nginx welcome page.

Important for your environment: Because your local kube-proxy previously showed CrashLoopBackOff, the Service request might fail even if the Pods are Running and the Service and EndpointSlices exist. If it fails, don't spend time repeatedly changing the YAML. Capture the outputs of the diagnostic commands in Section 13; we can distinguish a Service dataplane issue from a DNS issue.
===============================================================================================
11. Hands-on lab — NodePort
Let's expose the same Nginx application using NodePort.

Create nginx-nodeport.yaml:

apiVersion: v1
kind: Service

metadata:
  name: nginx-nodeport

spec:
  type: NodePort

  selector:
    app: nginx-service-demo

  ports:
    - port: 80
      targetPort: 80
      nodePort: 30080
      protocol: TCP

Apply:
kubectl apply -f nginx-nodeport.yaml


Verify:
kubectl get svc nginx-nodeport


Expected output includes:
TYPE       PORT(S)
NodePort   80:30080/TCP


The conceptual URL is:
http://<NODE-IP>:30080


You can inspect your node:
kubectl get nodes -o wide


In Docker Desktop / Kind, the node IP is inside Docker's networking environment. It may not be directly reachable from your Windows browser. The Service object can be created successfully even if that URL is inaccessible from your host.

For a reliable local test, use port forwarding:
kubectl port-forward service/nginx-nodeport 8080:80

Keep this command running and open another terminal:
curl http://localhost:8080
===============================================================================================
12. Advanced lab — Observe what happens when a Pod disappears
Let's verify that the Service follows its selected Pods.

First, inspect the endpoints:
kubectl get endpointslices -l kubernetes.io/service-name=nginx-service

Now delete one of the three Nginx Pods:
kubectl get pods
kubectl delete pod <one-nginx-pod-name>


Watch the Pods:
kubectl get pods -w


The Deployment's ReplicaSet should create a replacement.

Check EndpointSlices again:
kubectl get endpointslices -l kubernetes.io/service-name=nginx-service

The new Pod should eventually appear as an endpoint once it is eligible to receive traffic.

This demonstrates the complete relationship:
Deployment
    |
ReplicaSet
    |
Creates replacement Pod
    |
Pod becomes Ready
    |
EndpointSlice is updated
    |
Service dataplane uses the eligible endpoint


This is how Kubernetes maintains a stable Service even when the underlying Pods change.
===============================================================================================
13. Troubleshooting — production-style commands
When a Service does not work, don't immediately assume that the Service YAML is wrong.

Investigate each layer separately.
What to check	Command
Service exists	kubectl get svc
Service configuration	kubectl describe svc nginx-service
Pod labels	kubectl get pods --show-labels
Service endpoints	kubectl get endpointslices
Pod readiness	kubectl get pods
DNS Pods	kubectl get pods -n kube-system
DNS Service	kubectl get svc kube-dns -n kube-system
kube-proxy status	kubectl get pods -n kube-system -l k8s-app=kube-proxy
kube-proxy logs	kubectl logs -n kube-system <pod-name>

Common problems
Problem 1: Service has no endpoints
Likely causes:
- Service selector doesn't match Pod labels.
- Pods don't exist.
- Pods are not eligible to receive traffic.
- Pods are not Ready.

Problem 2: DNS resolution fails
Investigate:
- CoreDNS Pods.
- kube-dns Service.
- Pod DNS configuration.
- Namespace and Service name.
- Network connectivity to DNS.

Problem 3: Service IP does not respond
Investigate:
- EndpointSlices.
- Pod application port.
- kube-proxy or alternative dataplane.
- NetworkPolicy.
- CNI and Pod networking.

Problem 4: Pod IP works but Service IP doesn't
This is a particularly useful diagnostic clue.

If Pod-to-Pod connectivity works but ClusterIP connectivity fails, investigate Service routing and its dataplane, including kube-proxy where applicable.

It narrows the problem, but does not prove kube-proxy is the cause.
===============================================================================================
14. Production architecture — how this fits your microservices
Consider a simplified fraud detection platform:

![alt text](production-arch-fraud-detection.png)

External Traffic
Users / API clients

LoadBalancer / Ingress
External entry point

Fraud Gateway Service
ClusterIP

Rule Engine
ClusterIP

ML Engine
ClusterIP

Internal data services
PostgreSQL / Redis / Kafka

A typical architecture uses:
- LoadBalancer or Ingress for external traffic.
- ClusterIP for internal microservice communication.
- Headless Services where individual StatefulSet member discovery is required.
- NetworkPolicies to restrict unnecessary communication.
- CoreDNS for Service discovery.

A Service gives you a stable network identity, even when the number or IP addresses of the Pods change.
===============================================================================================
15. Cleanup
Delete the resources created in this lesson:
kubectl delete svc nginx-service nginx-nodeport
kubectl delete deployment nginx-service-demo
kubectl delete pod test-client

Verify:
kubectl get svc
kubectl get deployments
kubectl get pods

If you still have the port-forward command running, stop it with Ctrl+C.
===============================================================================================
17. Knowledge check
Lesson 7 quiz
5 questions

1. What is the primary purpose of a ClusterIP Service?
Expose a Pod directly to the Internet
Provide a stable internal endpoint for accessing Pods
Create a new Deployment
Correct
ClusterIP provides a stable internal Service IP and DNS identity.

2. What does targetPort represent?
Port on the Pod where the application receives traffic
Port on every worker node
Port used by the API Server
Correct
targetPort identifies the destination port on the selected Pod.

3. Which Kubernetes object contains the backend addresses for a Service?
Deployment
EndpointSlice
ConfigMap
Correct
EndpointSlices represent the network endpoints associated with a Service.

4. What does kube-proxy commonly configure in iptables mode?
Application logs
Service traffic forwarding rules
Container images
Correct
kube-proxy configures node networking rules for Service forwarding.

5. What is the key difference between a normal ClusterIP and a Headless Service?
Headless Services do not allocate a virtual ClusterIP
Headless Services cannot use DNS
Headless Services only support NodePort
Correct
A headless Service uses clusterIP: None and supports endpoint discovery through DNS.

5 / 5 correct
===============================================================================================
What we'll cover in Lesson 8
ConfigMaps and Secrets — configuration management in Kubernetes.

We'll go deeper into:
1. Environment variables versus mounted configuration files.
2. ConfigMap creation using YAML and kubectl.
3. Secret types and Base64 encoding.
4. Mounting Secrets as files.
5. Updating ConfigMaps and Secrets.
6. Why environment-variable updates don't automatically change inside existing containers.
7. AWS Secrets Manager integration and External Secrets Operator.
8. Production security practices.
We'll connect these concepts to your Spring Boot application.properties configuration and AWS Secrets Manager usage.
===============================================================================================
Lesson 7 — Kubernetes Services and Networking Architecture

                         EXTERNAL CLIENT
                               |
                               |
                        Internet / Client
                               |
                               v
                  +-------------------------+
                  |  LoadBalancer / Ingress |
                  |  External Traffic Entry |
                  +-------------------------+
                               |
                               v
                  +-------------------------+
                  |   Kubernetes Service    |
                  |    Type: LoadBalancer   |
                  +-------------------------+
                               |
                               v
        =================================================
                     KUBERNETES CLUSTER
        =================================================

                  +-------------------------+
                  |     Worker Node 1       |
                  |                         |
                  |  +-------------------+  |
                  |  |    kube-proxy     |  |
                  |  | iptables / Rules  |  |
                  |  +-------------------+  |
                  |           |             |
                  |           v             |
                  |  +-------------------+  |
                  |  |   Service:        |  |
                  |  |   ClusterIP       |  |
                  |  |   10.96.0.20      |  |
                  |  +-------------------+  |
                  |           |             |
                  |     +-----+-----+       |
                  |     |           |       |
                  |     v           v       |
                  |  +------+    +------+   |
                  |  | Pod 1|    | Pod 2|   |
                  |  |      |    |      |   |
                  |  | Nginx|    | Nginx|   |
                  |  | :80  |    | :80  |   |
                  |  +------+    +------+   |
                  +-------------------------+
                               |
                               |
                  +-------------------------+
                  |     Worker Node 2       |
                  |                         |
                  |  +-------------------+  |
                  |  |    kube-proxy     |  |
                  |  | iptables / Rules  |  |
                  |  +-------------------+  |
                  |           |             |
                  |           v             |
                  |       +-------+         |
                  |       | Pod 3 |         |
                  |       | Nginx |         |
                  |       | :80   |         |
                  |       +-------+         |
                  +-------------------------+


        =================================================
                  SERVICE DISCOVERY / DNS
        =================================================

                  +-------------------------+
                  |      CoreDNS            |
                  |   kube-dns Service      |
                  +-------------------------+
                               |
                               |
                     DNS Resolution
                               |
                               v
           nginx-service.default.svc.cluster.local
                               |
                               v
                     ClusterIP Address
                         10.96.0.20


        =================================================
                   SERVICE BACKEND DISCOVERY
        =================================================

                  +-------------------------+
                  |   Kubernetes Service   |
                  |   nginx-service        |
                  |   Selector:            |
                  |   app=nginx            |
                  +-------------------------+
                               |
                               v
                  +-------------------------+
                  |      EndpointSlice      |
                  +-------------------------+
                       |       |       |
                       v       v       v
                    Pod 1    Pod 2    Pod 3
                   10.1.0.5 10.1.0.6 10.1.0.7


        =================================================
                     NODEPORT ACCESS
        =================================================

                  External Client
                         |
                         v
              +----------------------+
              |     Worker Node      |
              |                      |
              |  NodePort: 30080     |
              +----------------------+
                         |
                         v
              +----------------------+
              |   ClusterIP Service  |
              |       Port: 80       |
              +----------------------+
                         |
                         v
                  Selected Pod
                    TargetPort: 80


        =================================================
                  HEADLESS SERVICE
        =================================================

                  +-------------------------+
                  |   Headless Service     |
                  |   clusterIP: None       |
                  +-------------------------+
                               |
                               v
                       EndpointSlice
                         |    |    |
                         v    v    v
                       Pod 0 Pod 1 Pod 2
                         |    |    |
                         v    v    v
                       Individual DNS Records
===============================================================================================
Service types — architecture summary

                 KUBERNETES SERVICES
                         |
       +-----------------+------------------+
       |                 |                  |
       v                 v                  v
   ClusterIP          NodePort         LoadBalancer
       |                 |                  |
       v                 v                  v
 Internal access    Node IP:Port      External LB
       |                 |                  |
       +-----------------+------------------+
                         |
                         v
                    Backend Pods


                 ExternalName
                       |
                       v
                External DNS Name
===============================================================================================
Complete networking component relationship

Deployment
    |
    v
ReplicaSet
    |
    v
Pods
    |
    | Labels
    | app=nginx
    |
    v
Service Selector
    |
    v
Service
    |
    +----------------------+
    |                      |
    v                      v
EndpointSlice           CoreDNS
    |                      |
    v                      v
Backend Pod IPs       Service DNS Name
    |
    v
kube-proxy / Alternative Dataplane
    |
    v
iptables / eBPF / Other Networking Rules
    |
    v
Traffic Forwarding to Backend Pods
===============================================================================================
Key components to remember:
1. Deployment 		— manages application versions and ReplicaSets.
2. ReplicaSet 		— maintains the desired number of Pods.
3. Pod 				— runs application containers.
4. Service 			— provides stable network access.
5. EndpointSlice 	— maintains backend endpoint information.
6. kube-proxy 		— implements Service forwarding in common networking setups.
7. CoreDNS 			— provides Kubernetes DNS-based service discovery.
8. CNI 				— provides Pod networking and connectivity.
9. NetworkPolicy 	— controls permitted network communication when supported by the network plugin.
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