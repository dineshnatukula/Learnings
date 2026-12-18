===============================================================================================
Lesson 17 — Final Project: Build and Deploy a Production-Style Microservices Application on Kubernetes
Final lesson in your Kubernetes roadmap
===============================================================================================
Now we'll bring together the concepts from all 16 previous lessons and apply them to a realistic application.

We'll build a Contact Management System using Spring Boot, PostgreSQL, Redis, Kafka, React, Docker and Kubernetes.

The objective is not just to deploy Pods. You'll learn how to design, deploy, scale, monitor and troubleshoot an application running on Kubernetes.
===============================================================================================
1. Project architecture
Our application will have the following components:

![alt text](project-architecture.png)

We'll use separate Deployments and Services for the application components. PostgreSQL, Redis and Kafka will initially run as supporting services in our local development environment. For a production deployment, managed services such as Amazon RDS, ElastiCache and MSK are worth considering.
===============================================================================================
Component	Technology
Backend	Java 17
Framework	Spring Boot 4.1.x
Frontend	React
Database	PostgreSQL
Cache	Redis
Messaging	Apache Kafka
Containerization	Docker
Orchestration	Kubernetes
Local cluster	Kind / Docker Desktop
Package management	Helm
Monitoring	Prometheus + Grafana
Logging	Fluent Bit + Loki
We'll use application.properties, not YAML, for Spring Boot configuration.
===============================================================================================
3. Define the application functionality
Before creating Kubernetes resources, let's define what the application does.
Contact Service
It will support:
- Create a contact.
- Fetch a contact by ID.
- Fetch all contacts.
- Update a contact.
- Delete a contact.
- Search contacts by name or email.
Example API:
Method	Endpoint	Purpose
POST	/api/contacts	Create contact
GET	/api/contacts	List contacts
GET	/api/contacts/{id}	Fetch contact
PUT	/api/contacts/{id}	Update contact
DELETE	/api/contacts/{id}	Delete contact
Example contact:
{
  "firstName": "Dinesh",
  "lastName": "Kumar",
  "email": "dinesh@example.com",
  "phone": "9876543210"
}


Notification Service
When a new contact is created:
1. Contact Service saves the contact in PostgreSQL.
2. Contact Service publishes a ContactCreated event to Kafka.
3. Notification Service consumes the event.
4. Notification Service processes the notification.
Client
  |
  v
Contact Service
  |
  +------> PostgreSQL
  |
  +------> Kafka: contact-created
                   |
                   v
             Notification Service


This is an example of asynchronous communication.

Important production consideration: A database write and Kafka publish are not automatically one atomic transaction. For reliable event delivery, we'll eventually implement the Transactional Outbox pattern.
===============================================================================================
4. Kubernetes resource design
Now let's decide which Kubernetes resources we need.

Resource			Purpose
Namespace			Isolate application resources
Deployment			Manage application replicas
Service				Provide stable network access
ConfigMap			Store non-sensitive configuration
Secret				Store sensitive configuration
PVC					Persist database storage
Ingress				External HTTP routing
HPA					Scale application replicas
NetworkPolicy		Restrict network communication
ServiceAccount		Provide workload identity
Helm Chart			Package application resources


Our namespace will be:
contact-management


Create it:
kubectl create namespace contact-management

Verify:
kubectl get namespaces
===============================================================================================
5. Create the Kubernetes project structure
We'll maintain Kubernetes manifests separately from application source code.

contact-management/
|
+-- contact-service/
|   +-- src/
|   +-- pom.xml
|   +-- Dockerfile
|
+-- notification-service/
|   +-- src/
|   +-- pom.xml
|   +-- Dockerfile
|
+-- frontend/
|   +-- src/
|   +-- package.json
|   +-- Dockerfile
|
+-- kubernetes/
|   +-- namespace.yaml
|   +-- configmap.yaml
|   +-- secret.yaml
|   +-- contact-deployment.yaml
|   +-- contact-service.yaml
|   +-- notification-deployment.yaml
|   +-- notification-service.yaml
|   +-- postgres-pvc.yaml
|   +-- postgres-deployment.yaml
|   +-- postgres-service.yaml
|   +-- redis-deployment.yaml
|   +-- redis-service.yaml
|   +-- ingress.yaml
|   +-- hpa.yaml
|
+-- helm/
    +-- contact-management/
        +-- Chart.yaml
        +-- values.yaml
        +-- templates/

This separation makes it easier to maintain application code and infrastructure configuration independently.
===============================================================================================
6. Configure the application
Let's start with Contact Service.

application.properties


spring.application.name=contact-service
server.port=8080

spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

spring.data.redis.host=${REDIS_HOST}
spring.data.redis.port=${REDIS_PORT}

management.endpoints.web.exposure.include=health,info,prometheus
management.endpoint.health.probes.enabled=true
management.endpoint.health.show-details=never
management.endpoint.prometheus.access=unrestricted

The values will come from Kubernetes environment variables.
Notice that we haven't hardcoded the database password or hostname.
===============================================================================================
ConfigMap


apiVersion: v1
kind: ConfigMap
metadata:
  name: contact-config
  namespace: contact-management
data:
  DB_URL: "jdbc:postgresql://postgres:5432/contactdb"
  DB_USERNAME: "contactuser"
  REDIS_HOST: "redis"
  REDIS_PORT: "6379"

===============================================================================================
Secret
For a lab only, we can create a Secret using:

kubectl create secret generic contact-secret \
  --namespace contact-management \
  --from-literal=DB_PASSWORD='change-me'

This is a demonstration value, not a production password. Kubernetes Secrets are base64-encoded when represented in YAML, not automatically encrypted at rest. Use encryption at rest and a proper secrets-management solution in production.
===============================================================================================
7. Containerize the Contact Service
Create a Dockerfile:

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/contact-service.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
===============================================================================================
Build the application:
mvn clean package

Build the image:
docker build -t contact-service:v1 .

Verify:
docker images

Expected:
REPOSITORY        TAG    IMAGE ID
contact-service   v1     xxxxxxxxx

For a local Kind cluster, the image must be available to the cluster nodes. Load it:
kind load docker-image contact-service:v1

The image name in the Kubernetes Deployment must match the image you loaded.

For Kind, load the image:
kind load docker-image contact-service:v1

If using Docker Desktop's built-in Kubernetes, the image built locally is generally available directly to the cluster.
===============================================================================================
Step 9. Create Contact Service Deployment
Create kubernetes/contact-deployment.yaml:


apiVersion: apps/v1
kind: Deployment
metadata:
  name: contact-service
  namespace: contact-management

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
          image: contact-service:v1
          imagePullPolicy: IfNotPresent

          ports:
            - containerPort: 8080

          envFrom:
            - configMapRef:
                name: contact-config
            - secretRef:
                name: contact-secret

          resources:
            requests:
              cpu: "250m"
              memory: "256Mi"
            limits:
              cpu: "500m"
              memory: "512Mi"

          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: 8080
            initialDelaySeconds: 30
            periodSeconds: 10

          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: 8080
            initialDelaySeconds: 45
            periodSeconds: 15


Configuration				Purpose
replicas: 2					Run two Contact Service Pods
image						Use our locally built Docker image
envFrom						Load ConfigMap and Secret values
resources.requests			Minimum resources requested
resources.limits			Maximum resources allowed
readinessProbe				Determines whether Pod can receive traffic
livenessProbe				Determines whether container needs restarting

Note: Spring Boot Actuator must expose the health probe endpoints. Also, the PostgreSQL database must be available before the application can become healthy.
===============================================================================================
Step 10. Create Contact Service
Create kubernetes/contact-service.yaml:

apiVersion: v1
kind: Service
metadata:
  name: contact-service
  namespace: contact-management

spec:
  type: ClusterIP

  selector:
    app: contact-service

  ports:
    - protocol: TCP
      port: 8080
      targetPort: 8080

This Service provides a stable internal DNS name:
contact-service.contact-management.svc.cluster.local

Other Pods in the same namespace can simply use:
http://contact-service:8080
===============================================================================================
Step 11. Apply the resources
kubectl apply -f kubernetes/contact-deployment.yaml

kubectl apply -f kubernetes/contact-service.yaml


Verify:
kubectl get deployments -n contact-management

kubectl get pods -n contact-management -o wide

kubectl get svc -n contact-management


Check the Deployment:
kubectl describe deployment contact-service -n contact-management


Check logs:
kubectl logs deployment/contact-service -n contact-management

If the application is not starting, inspect:
kubectl get pods -n contact-management

kubectl describe pod <pod-name> -n contact-management
===============================================================================================
Where we are in Lesson 17
PROJECT CHECKPOINT
Stage								Status
Architecture and functionality		Covered
Kubernetes resource design			Covered
ConfigMap and Secret				Covered
Docker image creation				Covered
Contact Service Deployment			Current stage
PostgreSQL deployment				Pending
Redis deployment					Pending
Notification Service + Kafka		Pending
React frontend						Pending
Ingress and networking				Pending
Helm deployment						Pending
Monitoring and logging				Pending
Production troubleshooting			Pending

Before we proceed: Have you already completed the mvn clean package and docker build commands, or should we start from building the Contact Service application itself?

I want to continue from your actual project progress rather than skip steps.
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