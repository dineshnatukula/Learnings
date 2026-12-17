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

===============================================================================================