We haven't installed Kubernetes yet, but let's get familiar with the commands we'll use.
Command	                                    			Purpose
kubectl cluster-info									To get the luster information
kubectl get all											To get all the applied configs / pods / secrets / configmaps
kubectl get nodes -o wide								To get the system wide nodes
kubectl get namespaces									To get the namespaces
kubectl get nodes	                        			List cluster nodes
kubectl get pods -A										List all pods
kubectl get pods	                        			List Pods
kubectl get deployments	                    			List Deployments
kubectl get services	                   			 	List Services
kubectl describe node <node-name>	        			Inspect a Node
kubectl describe pod <pod-name>	            			Inspect a Pod
kubectl get events					        			View cluster events
kubectl cluster-info				        			Display cluster information
kubectl config use-context docker-desktop   			Switch to docker-desktop context
kubectl config view                         			To view the kube config
kubectl config get-contexts								List available contexts
kubectl config current-context							To check the current context
winget install -e --id Kubernetes.kubectl				If you get command-not-found error, install it using
kubectl version --client								Check whether kubectl is already installed
kubectl get pods -n kube-system -o wide					Identify the kube-proxy Pod
kubectl describe pod -n kube-system kube-proxy-6gfxw	Describe the failing Pod
kubectl logs -n kube-system kube-proxy-6gfxw			Check current logs
kubectl logs -n kube-system kube-proxy-6gfxw --previous	Check previous container logs
kubectl get events -n kube-system --sort-by=.metadata.creationTimestamp	Check recent Kubernetes events


kubectl apply -f nginx-pod.yaml                         Create the Pod
kubectl describe pod nginx-pod                          Get detailed information
kubectl exec -it nginx-pod -- /bin/sh					Execute a command inside the container
kubectl get pod nginx-pod -o yaml						View complete Pod specification
kubectl logs nginx-pod -c nginx							Read a specific container's logs
kubectl exec -it nginx-pod -- /bin/sh					Exec into the pod
kubectl exec nginx-pod -- env							Display container environment variables
kubectl exec nginx-pod -- ps aux						Inspect running processes
kubectl exec nginx-pod -- df -h							Check filesystem usage
kubectl top pod nginx-pod								View Pod resource usage (requires Metrics Server)
kubectl delete pod nginx-pod							Delete the Pod and its containers
kubectl get pods --show-labels                          Now inspect the ownership relationship.
kubectl get rs <pod-name> -o yaml                       To inspect its own ownerReferences
kubectl scale deployment nginx-deployment --replicas=2  To make only two pods running
kubectl get deployment nginx-deployment
kubectl get rs                                          To list resources like # of pods (Desired, Current, Ready)
kubectl rollout history deployment/nginx-deployment     To check the rollout history of the application.
kubectl rollout status deployment/nginx-deployment      To know the status of the rollout of the deployments.
kubectl set image deployment/nginx-deployment nginx=nginx:1.28 Sets the application's to a specific image and deploy it.
kubectl get pods -o jsonpath="{range .items[*]}{.metadata.name}{'  '}{.spec.containers[0].image}{'\n'}{end}" Check the deployment and its images being used.
kubectl rollout undo deployment/nginx-deployment		Rollback to previous version.
kubectl rollout history									View rollout revisions
kubectl rollout history --revision=2					Inspect a particular revision
kubectl rollout undo									Revert to the previous revision
kubectl rollout undo --to-revision=1					Revert to a specific revision
kubectl rollout status									Monitor rollout progress
kubectl rollout restart									Trigger a restart rollout
kubectl rollout pause									Pause rollout progression
kubectl rollout resume									Resume a paused rollout
kubectl get endpointslices								Represents modern scalable representation of Service endpoints.
kubectl get endpointslices -l kubernetes.io/service-name=backend-service The following command is same like as above.
Inspect their contents:
kubectl describe endpointslice <endpoint-slice-name>

kubectl get pods -n kube-system -o wide					Inspect kube-proxy in your cluster
kubectl get configmap kube-proxy -n kube-system -o yaml	Inspect the configuration
kubectl logs -n kube-system <kube-proxy-pod-name>		inspect the logs of kube-proxy

kubectl get configmaps									Fetch the config maps.
kubectl describe configmap contact-service-config		Inspect the desired config maps.
kubectl get configmap contact-service-config -o yaml	Outputs in yaml file.
kubectl apply -f configmap-pod.yaml						Apply configmap
kubectl exec configmap-demo -- env						List all the configmaps w.r.t configmap-demo
kubectl create secret generic contact-db-secret \		
  --from-literal=DB_USERNAME=contact_user \
  --from-literal=DB_PASSWORD=MyDemoPassword123			Creating the secrets using the command
kubectl get secrets										List the secrets
kubectl describe secret contact-db-secret				Describe the secrets from contact-db-secret
kubectl rollout restart deployment contact-service		Restart the contact-service
kubectl get pods										To list all hte pods
kubectl get deployments									To list all the deployments
kubectl get services									To list all the services
kubectl get replicasets									To list all the replicasets
kubectl get statefulsets								To list all the statefulsets
kubectl get daemonsets									To list all the daemonsets
kubectl get jobs										To list all the jobs
kubectl get cronjobs									To list the cronjbs
kubectl get ingress										To list the ingress
kubectl get pvc											To list the persistant volumes claims
kubectl get pv											To list the persistant volumes
kubectl api-resources									To list the api-resources
kubectl describe pv postgres-pv
kubectl describe pvc postgres-pvc
kubectl get storageclass
kubectl get events --sort-by=.metadata.creationTimestamp


echo -n 'MyDemoPassword123' | base64					Encode the string to a base64
echo -n 'TXlEZW1vUGFzc3dvcmQxMjM=' | base64 --decode	Decode the string to a base64


Troubleshooting commands:
When a Service does not work, don't immediately assume that the Service YAML is wrong.
Investigate each layer separately.

|-----------------------------------------------------------|---------------------------------------------------------------------------|
| Command													| Purpose of check															|
|-----------------------------------------------------------|---------------------------------------------------------------------------|
| kubectl get svc											| Service exists															|
| kubectl describe svc nginx-service						| Service configuration														|
| kubectl get pods --show-labels							| Pod labels																|
| kubectl get endpointslices								| Service endpoints															|
| kubectl get pods											| Pod readiness																|
| kubectl get pods -n kube-system							| DNS Pods																	|
| kubectl get svc kube-dns -n kube-system					| DNS Service																|
| kubectl get pods -n kube-system -l k8s-app=kube-proxy		| kube-proxy status															|
| kubectl logs -n kube-system <pod-name>					| kube-proxy logs															|
| kubectl get apiservices									|
| kubectl top pods											| Get the pods that uses highest resources									|
| kubectl top nodes											| Get the nodes that uses highest resources									|
| kubectl get events --sort-by=.metadata.creationTimestamp	| Gets the events sorted in ascending order of creation timestamps			|
| kubectl get daemonsets									| Gets the available deamonsets across										|
| 
| 
| kubectl create `namespace development						| Creates a namespace named development										|
| kubectl auth whoami										| Displays the currently authenticated Kubernetes identity					|
| kubectl auth can-i get pods								| Checks permission to retrieve Pods										|
| kubectl auth can-i delete pods -n production				| Checks permission to delete production Pods								|
| kubectl auth can-i create deployments -n development		| Checks permission to create development Deployments						|
| kubectl get serviceaccounts -A							| Lists ServiceAccounts across all namespaces								|
| kubectl describe serviceaccount developer-sa -n development | Displays details of developer-sa ServiceAccount in development namespace|
| kubectl get roles -A										| Lists Roles across all namespaces											|
| kubectl auth can-i										| Checks permissions for specific Kubernetes operations						|
| kubectl get rolebindings -A								| Lists RoleBindings across all namespaces									|
| kubectl get clusterroles									| Lists all cluster-wide RBAC Roles											|
| kubectl get clusterrolebindings							| Lists ClusterRoleBindings across the cluster								|
| kubectl get pod secure-nginx -o yaml						| Displays the complete YAML configuration of secure-nginx Pod				|	
| kubectl describe pod secure-nginx							| Displays detailed information about the secure-nginx Pod					|
| kubectl get networkpolicies -A							| Lists NetworkPolicies across all namespaces								|
| kubectl describe networkpolicy allow-redis-access -n development | Displays details of allow-redis-access NetworkPolicy in development|
|-----------------------------------------------------------|---------------------------------------------------------------------------|



HELM Commands...
|-----------------------------------------------------------|---------------------------------------------------------------------------|
| Command													| Purpose																	|
|-----------------------------------------------------------|---------------------------------------------------------------------------|
| helm version												| Check Helm version														|
| helm create mychart										| Create a chart															|
| helm lint .												| Validate chart															|
| helm template myrelease .									| Render YAML locally														|
| helm install myrelease .									| Install a chart															|
| helm list													| List releases																|
| helm status myrelease										| Inspect release															|
| helm get values myrelease									| View configured values													|
| helm get manifest myrelease								| View generated Kubernetes manifests										|
| helm upgrade myrelease .									| Upgrade release															|
| helm history myrelease									| View revisions															|
| helm rollback myrelease 1									| Rollback to version 1														|
| helm uninstall myrelease									| Remove release															|
|
|
|
|
|-----------------------------------------------------------|---------------------------------------------------------------------------|


kubectl auth can-i list pods \
  --as=system:serviceaccount:development:developer-sa \
  -n development

kubectl auth can-i delete pods \
  --as=system:serviceaccount:development:developer-sa \
  -n development

kubectl auth can-i list pods \
  --as=system:serviceaccount:development:developer-sa \
  -n production

kubectl label namespace development pod-security.kubernetes.io/enforce=restricted
This applies the Restricted policy to new Pods in that namespace.

kubectl get namespace development --show-labels
A Pod that violates the enforced policy will be rejected when submitted.

rollback a Deployment
kubectl rollout undo deployment/contact-service

To check deployment history:
kubectl rollout history deployment/contact-service

To autoscale the deployment.
kubectl autoscale deployment contact-service \
  --cpu-percent=70 \
  --min=2 \
  --max=10