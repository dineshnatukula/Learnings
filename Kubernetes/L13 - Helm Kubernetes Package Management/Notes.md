===============================================================================================
Lesson 13 — Helm: Kubernetes Package Management
Intermediate to advanced
===============================================================================================
In the previous lesson, you learned StatefulSets, DaemonSets, Jobs and CronJobs.

Now we'll learn Helm, one of the most commonly used tools for managing Kubernetes applications in real production environments, including AWS EKS.
===============================================================================================
1. Why do we need Helm?
Imagine you have a Spring Boot microservice called contact-service.

To deploy it in Kubernetes, you might need multiple YAML files:
contact-service/
    deployment.yaml
    service.yaml
    configmap.yaml
    secret.yaml
    ingress.yaml
    hpa.yaml

Now imagine you have 20 microservices.

You would have to maintain hundreds of YAML files.

There are additional challenges:
- Different environments need different configurations.
- Development may use 1 replica, while production uses 5.
- Image tags change with every release.
- Resource limits differ between environments.
- Maintaining duplicated YAML becomes difficult.
Helm addresses these problems.

Helm is a package manager for Kubernetes.

It helps you package, configure, install, upgrade and roll back Kubernetes applications.

Think of it like:
Technology		Purpose
Maven			Manages Java dependencies and builds
npm				Manages Node.js packages
Helm			Manages Kubernetes application packages

Helm doesn't replace Kubernetes. It generates and manages Kubernetes resources.
===============================================================================================
2. Helm architecture
Let's understand the main components.

![alt text](helm-architecture.png)

There are three important concepts:
1. Helm Client (CLI): The command-line interface you use.
2. Chart: A package containing Kubernetes templates and configuration.
3. Release: An installed instance of a Helm chart.

For example:
                  Helm CLI
                     |
                     v
                 Helm Chart
                     |
					 v
              Templates + Values
                     |
                     v
              Render Kubernetes YAML
                     |
                     v
               Kubernetes API
                     |
          +----------+----------+
          |          |          |
       Deployment  Service   ConfigMap


Important: Helm 3 architecture
Older Helm versions used a server-side component called Tiller.

Helm 3 removed Tiller.

With Helm 3, the Helm CLI communicates directly with the Kubernetes API server using your Kubernetes credentials and context.
===============================================================================================
3. What is a Helm Chart?
A Helm Chart is a directory containing templates, configuration and metadata required to deploy an application.

A typical chart structure looks like this:

contact-service/
│
├── Chart.yaml
│
├── values.yaml
│
├── charts/
│
└── templates/
    ├── deployment.yaml
    ├── service.yaml
    ├── configmap.yaml
    ├── ingress.yaml
    └── hpa.yaml

Let's understand each file.
File						Purpose
Chart.yaml					Chart name, version and metadata
values.yaml					Default configuration values
templates/					Kubernetes YAML templates
charts/						Optional dependency charts
templates/_helpers.tpl		Reusable template helpers
===============================================================================================
3.1 Chart.yaml
Example:

apiVersion: v2
name: contact-service
description: Helm chart for Contact Management Service
type: application
version: 0.1.0
appVersion: "1.0.0"

Important distinction:
- version: Version of the Helm chart.
- appVersion: Version of the application packaged by the chart.
They are not necessarily the same.

===============================================================================================
3.2 values.yaml
This file contains configurable values.

replicaCount: 2
image:
  repository: nginx
  tag: "1.27"
  pullPolicy: IfNotPresent
service:
  type: ClusterIP
  port: 80
resources:
  requests:
    cpu: 100m
    memory: 128Mi
  limits:
    cpu: 500m
    memory: 512Mi

Instead of hardcoding values in every Kubernetes YAML file, you define them here.
===============================================================================================
3.3 Deployment template
Inside templates/deployment.yaml:

apiVersion: apps/v1
kind: Deployment

metadata:
  name: {{ .Release.Name }}-contact

spec:
  replicas: {{ .Values.replicaCount }}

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
          image: "{{ .Values.image.repository }}:{{ .Values.image.tag }}"

          ports:
            - containerPort: 80

          resources:
            {{- toYaml .Values.resources | nindent 12 }}

Let's understand the template expressions.
Expression						Meaning
{{ .Release.Name }}				Name of the installed Helm release
{{ .Values.replicaCount }}		Reads replica count from values.yaml
{{ .Values.image.repository }}	Reads image repository
{{ .Values.image.tag }}			Reads image tag
toYaml							Converts an object into YAML
nindent 12						Adds a newline and indents by 12 spaces

For example, if replicaCount is 3, Helm generates:

spec:
  replicas: 3

This is the core concept of Helm: templates + values = Kubernetes manifests.
===============================================================================================
4. Install Helm on Windows
Since you're using Windows, Git Bash, Docker Desktop and Kind, let's install Helm locally.

First check whether Helm is already installed:
helm version

If it isn't installed, open PowerShell as Administrator:
winget install Helm.Helm

Close and reopen your terminal.

Verify:
helm version

Check your Kubernetes connection:
kubectl cluster-info
kubectl get nodes

Helm uses the Kubernetes context configured for kubectl.
===============================================================================================
5. Hands-on Lab 1 — Create your first Helm Chart
We'll create a Helm chart for an Nginx application.

Step 1: Create a chart
helm create nginx-demo

This creates a directory:
nginx-demo/
    Chart.yaml
    values.yaml
    charts/
    templates/

Helm creates several example templates automatically.
===============================================================================================
Helm Directory structure in detail:

helm create mychart
Crates the following directory structure. Let's look at with the important ones.

mychart/
│
├── Chart.yaml
├── values.yaml
├── charts/
├── templates/
│   ├── deployment.yaml
│   ├── service.yaml
│   ├── ingress.yaml
│   ├── hpa.yaml
│   ├── httproute.yaml
│   ├── serviceaccount.yaml
│   ├── _helpers.tpl
│   ├── NOTES.txt
│   ├── tests/
│   │   └── test-connection.yaml
│   └── ...
│
└── .helmignore


Let's classify these files based on their importance.

2. Files you MUST understand
High priority

File						Purpose														Importance
Chart.yaml					Chart name, version, application version and metadata		Must know
values.yaml					Default configuration values								Must know
templates/deployment.yaml	Defines Kubernetes Deployment								Must know
templates/service.yaml		Defines Kubernetes Service									Must know
templates/_helpers.tpl		Reusable template definitions								Must know
templates/ingress.yaml		External application access									Must know when using Ingress
templates/hpa.yaml			Horizontal Pod Autoscaler									Must know when using HPA

These files form the foundation of most application Helm charts.
===============================================================================================
3. Files you should understand later
Medium priority
File								Purpose
templates/serviceaccount.yaml		Creates a Kubernetes ServiceAccount
templates/NOTES.txt					Displays post-installation instructions
templates/tests/					Helm chart tests
charts/								Stores chart dependencies
.helmignore							Excludes files from packaged charts

You don't need to master these immediately.
===============================================================================================
4. Understand how these files work together
Let's take your Spring Boot application as an example.

Suppose you have a Contact Management application.

You want to deploy it in three environments:
- Development
- UAT
- Production
Without Helm, you might maintain three different Deployment YAML files.

With Helm, you maintain one template and three values files.

![alt text](helm-deployment-architecture.png)

For example, your values-prod.yaml might contain:
replicaCount: 3

image:
  repository: mycompany/contact-manager
  tag: "1.0.0"

resources:
  requests:
    cpu: 500m
    memory: 512Mi
  limits:
    cpu: "1"
    memory: 1Gi

Your Deployment template reads these values:
spec:
  replicas: {{ .Values.replicaCount }}

Helm replaces the template expression with the actual value during deployment.
===============================================================================================
6. My recommended learning order
Since you're learning Kubernetes in depth, I recommend the following order:

1. Helm fundamentals
   Understand Charts, Releases, Repositories and Values.
   Start here

2. Chart.yaml and values.yaml   
   Understand metadata, configuration and environment-specific values.

3. Helm templates   
   Learn .Values, if, range, with, include and required.

4. Deployment and Service templates   
   Deploy your Spring Boot application using Helm.

5. Production configurations   
   Resource requests/limits, probes, HPA, ConfigMaps, Secrets, affinity and tolerations.

6. Helm upgrades and rollbacks   
   Practice upgrades, failed deployments, rollback and release history.

7. CI/CD integration   
   Deploy different environments using Jenkins or GitHub Actions.

My suggestion: Don't spend time memorizing the generated files. Instead, build one production-grade Helm chart for your Spring Boot Contact Management application and understand how each template contributes to the final Kubernetes deployment.

That practical exercise will teach you considerably more than studying every generated file independently.
===============================================================================================
Step 2: Inspect the chart
ls
cd nginx-demo

Run:
ls
ls templates

Inspect the default configuration:
cat Chart.yaml
cat values.yaml
===============================================================================================
Step 3: Understand the default templates
Helm creates templates for resources such as:
- Deployment
- Service
- Ingress
- ServiceAccount
- HPA
You can remove templates that you don't need, or modify them.

For our exercise, let's simplify the chart.

Replace templates/deployment.yaml with:
apiVersion: apps/v1
kind: Deployment

metadata:
  name: {{ .Release.Name }}

spec:
  replicas: {{ .Values.replicaCount }}

  selector:
    matchLabels:
      app: {{ .Release.Name }}

  template:
    metadata:
      labels:
        app: {{ .Release.Name }}

    spec:
      containers:
        - name: nginx
          image: "{{ .Values.image.repository }}:{{ .Values.image.tag }}"
          ports:
            - containerPort: 80

Replace templates/service.yaml with:
apiVersion: v1
kind: Service

metadata:
  name: {{ .Release.Name }}

spec:
  type: {{ .Values.service.type }}

  selector:
    app: {{ .Release.Name }}

  ports:
    - port: {{ .Values.service.port }}
      targetPort: 80

Update the relevant parts of values.yaml:
replicaCount: 2

image:
  repository: nginx
  tag: "1.27"

service:
  type: ClusterIP
  port: 80

Step 4: Validate the chart
From the directory containing Chart.yaml, run:
helm lint .

This checks the chart for common issues.
===============================================================================================
Step 5: Render the templates
Before installing anything, you can see the Kubernetes YAML Helm will generate.

helm template nginx-release .

Notice how Helm replaces:
replicas: {{ .Values.replicaCount }}
with:
replicas: 2

This command is very useful when debugging Helm charts.
===============================================================================================
Step 6: Install the chart
helm install nginx-release .

Expected output will indicate that the release has been deployed.
NAME: nginx-release
LAST DEPLOYED: Thu Dec 17 09:43:33 2026
NAMESPACE: default
STATUS: deployed
REVISION: 1
DESCRIPTION: Install complete
NOTES:
1. Get the application URL by running these commands:
  export POD_NAME=$(kubectl get pods --namespace default -l "app.kubernetes.io/name=nginx-demo,app.kubernetes.io/instance=nginx-release" -o jsonpath="{.items[0].metadata.name}")
  export CONTAINER_PORT=$(kubectl get pod --namespace default $POD_NAME -o jsonpath="{.spec.containers[0].ports[0].containerPort}")
  echo "Visit http://127.0.0.1:8080 to use your application"
  kubectl --namespace default port-forward $POD_NAME 8080:$CONTAINER_PORT


Check the Kubernetes resources:
kubectl get deployments
kubectl get pods
kubectl get services


Check Helm releases:
helm list

Your release name is nginx-release.
===============================================================================================
6. Hands-on Lab 2 — Override values for different environments
This is one of Helm's biggest advantages.

Suppose you need different replica counts in development and production.
Development configuration

replicaCount: 1

image:
  repository: nginx
  tag: "1.27"

service:
  type: ClusterIP
  port: 80


Production configuration
replicaCount: 5

image:
  repository: nginx
  tag: "1.27"

service:
  type: ClusterIP
  port: 80


Install the development version:
helm install nginx-dev . -f values-dev.yaml

Install the production version:
helm install nginx-prod . -f values-prod.yaml

Now check:
helm list
kubectl get deployments


You should see two independent releases:
- nginx-dev with one replica.
- nginx-prod with five replicas.
Both use the same chart, but different configuration.

This is how teams avoid maintaining separate Kubernetes YAML files for every environment.
===============================================================================================
7. Helm upgrade and rollback
In production, application versions change frequently.

Helm provides commands to manage these changes.
===============================================================================================
7.1 Upgrade a release
Update values-prod.yaml:
replicaCount: 3

Run:
helm upgrade nginx-prod . -f values-prod.yaml

Check:
kubectl get deployments
helm list

The Deployment should now have three replicas.
===============================================================================================
7.2 Check release history

helm history nginx-prod

Helm maintains release revision history.

For example:
Revision	Change
1	Initial installation
2	Updated replica count
3	Updated image version
===============================================================================================
7.3 Rollback
Suppose the latest deployment has a problem.

Run:
helm rollback nginx-prod 1

This rolls the release back to revision 1.

Check:
kubectl get pods
kubectl get deployments

Important: Helm rollback restores the previous release configuration and Kubernetes resources. It does not automatically reverse database migrations, external side effects or application data changes.
===============================================================================================
8. Important Helm commands
Keep this command reference handy.

Command								Purpose
helm version						Check Helm version
helm create mychart					Create a chart
helm lint .							Validate chart
helm template myrelease .			Render YAML locally
helm install myrelease .			Install a chart
helm list							List releases
helm status myrelease				Inspect release
helm get values myrelease			View configured values
helm get manifest myrelease			View generated Kubernetes manifests
helm upgrade myrelease .			Upgrade release
helm history myrelease				View revisions
helm rollback myrelease 1			Rollback to version 1
helm uninstall myrelease			Remove release
===============================================================================================
9. How Helm works internally

Let's follow a production deployment.

Developer
    |
    | Updates chart / values
    v
Git Repository
    |
    v
CI/CD Pipeline
    |
    | helm lint
    | helm template
    | helm upgrade --install
    v
Helm CLI
    |
    | Render templates
    | Prepare Kubernetes manifests
    v
Kubernetes API Server
    |
    v
etcd
    |
    v
Kubernetes Controllers
    |
    +------ Deployment Controller
    |
    +------ ReplicaSet Controller
    |
    +------ Service Controller
    |
    v
Running Application

A useful distinction:
- Helm manages the application package and release lifecycle.
- Kubernetes controllers continuously reconcile the actual resources with their desired state.
Helm does not continuously monitor your application's health and automatically repair every problem. Kubernetes controllers handle the ongoing reconciliation of resources.
===============================================================================================
Where does Helm store release information?
Helm 3 commonly stores release information in Kubernetes Secrets in the release namespace.

Check:
kubectl get secrets

You may find Secrets with names similar to:
sh.helm.release.v1.nginx-release.v1
sh.helm.release.v1.nginx-release.v2

These store release metadata and revision information. Be careful not to delete them manually.
===============================================================================================
10. Production Helm practices
For your eventual EKS deployments, these practices are important:

1. Keep charts in Git: Version control your templates and values.
2. Separate environment configuration: Use dedicated values files or controlled overrides.
3. Pin chart and image versions: Avoid uncontrolled latest tags.
4. Validate before deployment: Run helm lint and helm template.
5. Use CI/CD: Deploy charts through your pipeline rather than manually from developer machines.
6. Protect secrets: Don't commit passwords or API keys in plain-text values files.
7. Use rollback carefully: Validate application and database compatibility before reverting.
8. Avoid unnecessary complexity: Don't create a Helm chart for every tiny resource if a simpler deployment mechanism is sufficient.
A typical production command might look like:


A typical production command might look like:

helm upgrade --install contact-service ./contact-service \
  --namespace production \
  --create-namespace \
  -f values-prod.yaml \
  --wait \
  --timeout 5m

This installs the release if it doesn't exist or upgrades it if it does.
--wait asks Helm to wait for supported resources to become ready before reporting success. It does not guarantee that the application is functionally correct.
===============================================================================================
11. Hands-on completion checklist
Lesson 13 progress
12/12

[x] Install Helm and verify helm version
[x] Create a chart using helm create nginx-demo
[x] Inspect Chart.yaml and values.yaml
[x] Modify the Deployment and Service templates
[x] Run helm lint
[x] Render YAML using helm template
[x] Install nginx-release
[x] Create development and production values files
[x] Install nginx-dev and nginx-prod
[x] Upgrade nginx-prod
[x] Inspect helm history
[x] Perform a rollback
===============================================================================================
12. Knowledge check
Lesson 13 quiz

1. What is Helm primarily used for?
Monitoring Kubernetes nodes
Packaging and managing Kubernetes applications
Managing Docker images
Replacing the Kubernetes API server

Correct
Helm packages, configures, installs and manages Kubernetes applications.


2. Which file contains the default configurable values of a chart?
Chart.yaml
deployment.yaml
values.yaml
helpers.tpl

Correct
values.yaml contains the chart's default configuration.


3. What does helm template do?
Installs the application
Deletes a release
Renders Kubernetes manifests without installing them
Restarts Pods

Correct
It renders chart templates into Kubernetes YAML locally.


4. What is a Helm release?
A Kubernetes node
An installed instance of a Helm chart
A Docker image
A ConfigMap

Correct
Each installation of a chart creates a release.


5. Which command rolls a release back to revision 1?
helm upgrade release 1
helm history release 1
helm uninstall release 1
helm rollback release 1

Correct
helm rollback restores a previous release revision.

5/5 correct
===============================================================================================
Next lesson: Lesson 14 — Kubernetes Security and RBAC.

We'll cover ServiceAccounts, Roles, ClusterRoles, RoleBindings, ClusterRoleBindings, least privilege, Pod security and practical security configurations for production EKS.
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