BusyBox is a lightweight Linux utility that provides several basic command-line tools inside a container.

In our Kubernetes lesson, we are using BusyBox as a temporary client Pod to test communication between Kubernetes resources.
1. Why are we using BusyBox?
Consider our current Kubernetes setup:
nginx-service (ClusterIP)

Port 80

Nginx Pod 1


Nginx Pod 2


Nginx Pod 3




BusyBox (Test Client Pod)

Acts as an internal client

BusyBox sends an HTTP request to nginx-service.

We need a client inside the Kubernetes cluster to test whether the Service can communicate with the Nginx Pods.

Instead of deploying another full application, we use BusyBox because it is very small and lightweight.
2. What can BusyBox do?
BusyBox combines several Linux utilities into one executable.

Some examples:
Command	Purpose
sh	Open a shell
wget	Make HTTP requests
nslookup	Test DNS resolution (available in our image)
ping	Test network reachability
ls	List files
cat	Read files
sleep	Keep the container running

3. Understanding our command
kubectl run test-client \
  --image=busybox:1.36 \
  --restart=Never \
  --command -- sleep 3600


Let's understand each parameter:
- kubectl run test-client: Creates a Pod named test-client.
- --image=busybox:1.36: Uses the BusyBox container image.
- --restart=Never: Creates a standalone Pod instead of a Deployment.
- --command: Runs the specified command directly.
- sleep 3600: Keeps the container alive for one hour.
Why sleep 3600?

Without it, the container might exit immediately after completing its command. We want it running so that we can execute multiple diagnostic commands inside it.
4. How do we use it?
Enter the BusyBox container:
kubectl exec -it test-client -- sh


Now you are inside the container.

Try these commands:
# Check DNS resolution
nslookup nginx-service

# Test HTTP communication
wget -O- http://nginx-service

# Check network configuration
ip addr

# List files
ls


Exit:
exit


5. Is BusyBox used in production?
Yes! BusyBox is commonly used in:
- Lightweight containers.
- Embedded Linux systems.
- Container debugging.
- Kubernetes troubleshooting.
- Init containers for simple setup tasks.
However, it is not a replacement for a full Linux distribution.

Important: BusyBox is not a Kubernetes component. It is simply a container image that we use as a diagnostic tool.
6. Practical learning exercise
Try this:
kubectl exec -it test-client -- sh


Inside BusyBox, execute:
wget -O- http://nginx-service


You should receive the Nginx HTML page.

You have now tested:
1. Kubernetes DNS.
2. Service discovery.
3. Internal cluster networking.
4. HTTP communication between Pods.
This is a very useful troubleshooting technique that you will frequently use when debugging real Kubernetes environments.

============================================================================================================================

Can I use busybox to chekc if we are able to connect to teh client that has a websocket connection?
Yes! You can use BusyBox to test whether a Kubernetes Pod can connect to a WebSocket server. However, there is an important distinction:

BusyBox can help test TCP connectivity, DNS resolution and HTTP connectivity, but it does not provide a complete WebSocket client for testing WebSocket handshakes and message exchange.

Let's look at this in the context of your Kubernetes environment.

1. What can we test using BusyBox?
Test

BusyBox support

DNS resolution

Yes

TCP connectivity

Yes

HTTP connectivity

Yes

WebSocket handshake

Limited

Send/receive WebSocket messages

Not natively

WebSocket heartbeat

Not natively

2. Test TCP connectivity to your WebSocket server
Suppose your WebSocket server is:

ws://websocket-service:8080/ws
Enter BusyBox:

kubectl exec -it test-client -- sh

Check DNS:

nslookup websocket-service

Check TCP connectivity:

nc -zv websocket-service 8080

If successful, you should see something similar to:

websocket-service (10.96.x.x:8080) open
This confirms that a TCP connection can be established to the server.

It does NOT confirm that the WebSocket handshake succeeds.

3. Test the actual WebSocket connection
For this, I recommend using a dedicated WebSocket client such as websocat.

Example using a temporary diagnostic container

kubectl run websocket-client \
  --image=alpine:3.21 \
  --restart=Never \
  --command -- sleep 3600

Enter the container:

kubectl exec -it websocket-client -- sh

Install the required utilities:

apk add --no-cache websocat

Connect to your WebSocket endpoint:

websocat ws://websocket-service:8080/ws

If the handshake succeeds, you can send and receive WebSocket messages interactively.

For a secure WebSocket endpoint:

websocat wss://websocket-service:8080/ws

For authenticated connections, you may also need to provide the required headers or authentication token.

4. Understand the different connectivity layers
DNS resolution

Can the client resolve the WebSocket server hostname?

TCP connectivity

Can the client establish a connection to the server port?

HTTP Upgrade / WebSocket handshake

Does the server accept the HTTP Upgrade request and return 101 Switching Protocols?

WebSocket communication

Can the client send and receive WebSocket messages?

Heartbeat

Does the connection remain alive with the expected ping/pong mechanism?

5. My recommendation for your Kubernetes troubleshooting
Since you work with separate publisher and subscriber services and have encountered WebSocket heartbeat timeouts, I would use this approach:

BusyBox: DNS and basic connectivity checks.

nc: TCP connection checks.

websocat: Actual WebSocket handshake and message testing.

Application logs: Heartbeat, ping/pong, disconnect and reconnect analysis.

One question: Is your WebSocket server running inside the same Kubernetes cluster (another Pod/Service), or are you connecting to an external WebSocket server?

That determines the exact diagnostic commands we should use.

===================================================================================================================================
I don't have any web socket service / server running on my machine or I don't have any websocket clients to connect as of now.
Ah, that explains why nc -zv websocket-service 8080 failed!

We were trying to connect to a WebSocket server that doesn't exist in your Kubernetes environment.

Let's build a small practical WebSocket environment so you can understand and test connectivity inside Kubernetes.

What we will build
We will create two components:

WebSocket Server

Python application
Pod: websocket-server

Port: 8080

WebSocket connection (ws://)

WebSocket Client

websocat
Pod: websocket-client

Both Pods communicate through a Kubernetes ClusterIP Service.

Step 1: Create a WebSocket server
We will use Python with the websockets library.

Create websocket-server.yaml:


apiVersion: apps/v1
kind: Deployment
metadata:
  name: websocket-server
spec:
  replicas: 1
  selector:
    matchLabels:
      app: websocket-server
  template:
    metadata:
      labels:
        app: websocket-server
    spec:
      containers:
        - name: websocket-server
          image: python:3.12-slim
          command: ["sh", "-c"]
          args:
            - |
              pip install websockets &&
              python -u -c '
              import asyncio
              from websockets.asyncio.server import serve

              async def handler(websocket):
                  async for message in websocket:
                      print("Received:", message)
                      await websocket.send("Echo: " + message)

              async def main():
                  async with serve(handler, "0.0.0.0", 8080):
                      print("WebSocket server listening on 8080")
                      await asyncio.Future()

              asyncio.run(main())
              '
          ports:
            - containerPort: 8080

Apply:

kubectl apply -f websocket-server.yaml

Check:

kubectl get pods

Wait until the Pod is Running and READY 1/1.

Step 2: Expose the WebSocket server using a Service
Create websocket-service.yaml:


apiVersion: v1
kind: Service
metadata:
  name: websocket-service
spec:
  type: ClusterIP
  selector:
    app: websocket-server
  ports:
    - protocol: TCP
      port: 8080
      targetPort: 8080

Apply:

kubectl apply -f websocket-service.yaml

Verify:

kubectl get svc websocket-service
kubectl get endpointslices -l kubernetes.io/service-name=websocket-service

Step 3: Test TCP connectivity
Use your existing BusyBox client:

kubectl exec -it test-client -- sh

Execute:

nc -zv websocket-service 8080

Expected: TCP connection succeeds.

Step 4: Test an actual WebSocket connection
Create a temporary WebSocket client:

kubectl run websocket-client \
  --image=alpine:3.21 \
  --restart=Never \
  --command -- sleep 3600

Install websocat:

kubectl exec websocket-client -- apk add --no-cache websocat

Connect:

kubectl exec -it websocket-client -- \
  websocat ws://websocket-service:8080

Send:

Hello Kubernetes!
Expected response:

Echo: Hello Kubernetes!
You have now successfully tested a real WebSocket handshake and message exchange between two Kubernetes Pods.

What you will learn from this exercise
How to deploy a WebSocket server.

How Kubernetes Services expose WebSocket applications.

How DNS resolves Service names.

How to test TCP connectivity.

How to establish a WebSocket handshake.

How to exchange messages between Pods.

My suggestion: Let's complete this exercise before moving further in our Kubernetes lessons. It will give you practical experience troubleshooting the same types of connectivity issues you encounter in distributed backend systems.

===================================================================================================================================

===================================================================================================================================

===================================================================================================================================

