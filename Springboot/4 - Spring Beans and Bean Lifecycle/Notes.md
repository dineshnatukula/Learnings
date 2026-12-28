===============================================================================================
Topic 4 – Spring Beans and Bean Lifecycle
===============================================================================================
Let's move ahead! We'll cover Spring Beans, how Spring creates and manages them, their lifecycle, scopes, and lifecycle callback annotations.

Your DI quiz was completed with 5/5. We'll keep the same learning format for this topic: concepts, internal working, practical Contact Management examples, interview questions, a five-question quiz with inline feedback after submission, and a coding exercise.
===============================================================================================
1. What is a Spring Bean?
A Spring Bean is an object that is created, managed, and maintained by the Spring IoC container.
===============================================================================================
Consider this class:

@Service
public class ContactService {

    public void createContact() {
        System.out.println("Creating contact");
    }
}

Because of @Service, Spring detects this class during component scanning and registers it as a bean.

Spring takes responsibility for:
- Creating the object.
- Injecting its dependencies.
- Managing its lifecycle.
- Destroying it when the application context shuts down, where applicable.

Compare this with ordinary Java object creation:
ContactService service = new ContactService();

This object is not automatically a Spring Bean. You created and manage it yourself.

Important distinction: Every Spring Bean is an object, but not every Java object is a Spring Bean.
===============================================================================================
2. How do we create Spring Beans?
There are three common approaches.

A. Using stereotype annotations
@Component
public class ContactHelper {
}

Other commonly used annotations:
Annotation				Typical purpose
@Component				General-purpose component
@Service				Business logic
@Repository				Persistence layer
@Controller				MVC controller
@RestController			REST API controller

These annotations are detected through component scanning.
===============================================================================================
B. Using @Bean
Sometimes you need to register a class as a bean without modifying its source code.

For example, a third-party Java library class:

@Configuration
public class AppConfig {

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}

Here:
- @Configuration marks the configuration class.
- @Bean tells Spring to register the returned object as a bean.
- The default bean name is the method name: objectMapper.
===============================================================================================
C. Using @Import
You can import another configuration class or certain component classes into your Spring configuration:

@Configuration
@Import(ExternalConfig.class)
public class AppConfig {
}

This is useful when configurations are organized into separate modules.
===============================================================================================
3. What is the Spring Bean Lifecycle?
This is one of the most important Spring interview topics.

The bean lifecycle describes the stages a bean goes through, from creation to destruction.

1. Bean Definition Registration
Spring discovers bean definitions

2. Bean Instantiation
Spring creates the object

3. Dependency Injection
Spring injects required dependencies

4. Bean Initialization
Aware callbacks, post-processors and initialization callbacks

5. Bean Ready for Use
Bean is available to the application

6. Bean Destruction
Cleanup when the application context shuts down
===============================================================================================
Let's understand each stage.
===============================================================================================
Stage 1: Bean definition registration
Spring discovers classes annotated with @Component, @Service, @Repository, and other supported annotations.

It registers their bean definitions, which describe how the beans should be created.

A bean definition is metadata, not the actual bean object.
===============================================================================================
Stage 2: Bean instantiation
Spring creates the actual object.

For example:

@Service
public class ContactService {

    public ContactService() {
        System.out.println("ContactService constructor called");
    }
}

When Spring creates this bean, the constructor executes.
===============================================================================================
Stage 3: Dependency injection
Spring resolves and injects the required dependencies.

@Service
public class ContactService {

    private final ContactRepository repository;

    public ContactService(ContactRepository repository) {
        this.repository = repository;
        System.out.println("Dependency injected");
    }
}
===============================================================================================
Stage 4: Initialization
Spring performs initialization callbacks and allows bean post-processors to process the bean.

We'll examine these mechanisms in detail below.
===============================================================================================
Stage 5: Bean ready for use
The initialized bean is ready for application use. In proxy-based configurations, the object exposed to other beans may be a proxy rather than the original target object.
===============================================================================================
Stage 6: Destruction
When the Spring ApplicationContext shuts down, Spring invokes applicable destruction callbacks for managed beans.

For example, a bean might close a connection or release resources.

Important: For the default singleton scope, Spring manages destruction callbacks. For prototype beans, Spring creates the objects but does not manage their complete destruction lifecycle.
===============================================================================================
4. Lifecycle callback annotations
Spring provides two very useful annotations:
- @PostConstruct – executes after dependency injection and before the bean is ready for normal use.
- @PreDestroy – executes before the bean is destroyed.
For Java 17, use the Jakarta annotations:

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

@Service
public class ContactService {

    public ContactService() {
        System.out.println("1. Constructor called");
    }

    @PostConstruct
    public void init() {
        System.out.println("2. PostConstruct called");
    }

    public void createContact() {
        System.out.println("Contact created");
    }

    @PreDestroy
    public void cleanup() {
        System.out.println("3. PreDestroy called");
    }
}

Expected lifecycle output:

1. Constructor called
2. PostConstruct called
...
3. PreDestroy called

The @PreDestroy method runs when the application context closes, not after every method execution.
===============================================================================================
Where should we use these annotations?
Annotation					Real-world use
@PostConstruct				Load initial configuration
@PostConstruct				Validate required startup settings
@PostConstruct				Initialize an in-memory lookup cache
@PreDestroy					Close custom resources
@PreDestroy					Stop background tasks
@PreDestroy					Release connections owned by the bean

For database connection pools, prefer the framework's built-in lifecycle management rather than manually closing resources that Spring already manages.
===============================================================================================
5. Bean lifecycle interfaces
Spring also provides lifecycle interfaces.

A. InitializingBean
@Service
public class ContactService implements InitializingBean {

    @Override
    public void afterPropertiesSet() {
        System.out.println("InitializingBean callback executed");
    }
}

Spring calls afterPropertiesSet() after dependency injection.
===============================================================================================
B. DisposableBean

@Service
public class ContactService implements DisposableBean {

    @Override
    public void destroy() {
        System.out.println("DisposableBean destroy executed");
    }
}

Spring calls destroy() when the managed bean is being destroyed.
===============================================================================================
C. Custom init and destroy methods
You can also define lifecycle methods using @Bean:

@Configuration
public class AppConfig {

    @Bean(initMethod = "initialize", destroyMethod = "cleanup")
    public MyCustomService myCustomService() {
        return new MyCustomService();
    }
}

public class MyCustomService {

    public void initialize() {
        System.out.println("Custom initialization");
    }

    public void cleanup() {
        System.out.println("Custom cleanup");
    }
}
===============================================================================================
Which approach should you use?
Approach								Recommendation
@PostConstruct / @PreDestroy			Good default for simple lifecycle callbacks
InitializingBean / DisposableBean		Useful when implementing Spring-specific lifecycle interfaces
@Bean(initMethod, destroyMethod)		Useful for third-party classes or explicit configuration
===============================================================================================
6. What is BeanPostProcessor?
This is a particularly important topic for understanding Spring internally.

A BeanPostProcessor allows Spring to execute custom processing logic on beans before and after initialization.

It has two important methods:

public interface BeanPostProcessor {

    Object postProcessBeforeInitialization(
            Object bean, String beanName);

    Object postProcessAfterInitialization(
            Object bean, String beanName);
}

Let's understand the difference:
Method								Purpose
postProcessBeforeInitialization()	Processes a bean before its initialization callbacks
postProcessAfterInitialization()	Processes a bean after its initialization callbacks

A simplified example:

@Component
public class MyBeanPostProcessor implements BeanPostProcessor {

    @Override
    public Object postProcessBeforeInitialization(
            Object bean, String beanName) {

        System.out.println("Before initialization: " + beanName);
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(
            Object bean, String beanName) {

        System.out.println("After initialization: " + beanName);
        return bean;
    }
}


Why is this important?

Spring uses bean post-processors internally for several features, including:
- Processing annotations.
- Supporting dependency injection.
- Creating proxies for features such as AOP.

For example, Spring's auto-proxy infrastructure can wrap a bean with a proxy after initialization so that method calls can be intercepted.

Simplified lifecycle ordering

For a typical Spring-managed bean:
1. Constructor executes.
2. Dependencies are injected.
3. Aware callbacks execute where applicable.
4. postProcessBeforeInitialization() executes.
5. @PostConstruct executes.
6. afterPropertiesSet() executes.
7. Custom init method executes.
8. postProcessAfterInitialization() executes.
9. Bean is ready for use.
This is a simplified view; some framework callbacks and post-processors have additional ordering rules.
===============================================================================================
7. Bean scopes
Bean scope defines how many instances Spring creates and how long they are managed.

Spring supports several scopes.
Scope				Meaning
Singleton			One instance per Spring IoC container
Prototype			A new instance for each bean lookup/request from the container
Request				One instance per HTTP request
Session				One instance per HTTP session
Application			One instance per ServletContext
WebSocket			One instance per WebSocket session
===============================================================================================
A. Singleton scope
This is the default scope.

@Service
@Scope("singleton")
public class ContactService {
}

Even if multiple components inject ContactService, they normally receive the same singleton instance.

![alt text](Singleton.png)

Real-world example: ContactService is usually a singleton because multiple requests can share the same service object.

Important: Singleton does not mean one instance per JVM globally. It means one instance per bean definition within a Spring container.
===============================================================================================
B. Prototype scope

@Component
@Scope("prototype")
public class ContactReport {
}

Spring creates a new instance whenever the container is asked for that bean.

For example:
ContactReport report1 =
        applicationContext.getBean(ContactReport.class);

ContactReport report2 =
        applicationContext.getBean(ContactReport.class);

System.out.println(report1 == report2);

Output:
false

Real-world example: A report-generation object that holds request-specific temporary state.

One important detail: injecting a prototype bean directly into a singleton generally gives the singleton one prototype instance at creation time. It does not automatically obtain a new prototype every time a method executes. Use ObjectProvider, a provider, or another lookup mechanism when you need repeated fresh instances.
===============================================================================================
C. Request scope

@Component
@RequestScope
public class RequestContext {
}

A separate instance is created for each HTTP request.

Useful for request-specific information such as correlation IDs or request metadata.
===============================================================================================
D. Session scope

@Component
@SessionScope
public class UserSession {
}

A separate instance is maintained for each HTTP session.

Useful for session-specific state, though authentication and session management should normally use Spring Security rather than custom session beans.
===============================================================================================
8. Important singleton bean warning: Thread safety
Suppose your service has this field:

@Service
public class ContactService {

    private String currentContactName;

    public void createContact(String name) {
        this.currentContactName = name;
    }
}

Because ContactService is a singleton, multiple requests may access the same object concurrently.

One request can overwrite another request's value.

Best practice: Keep singleton services stateless wherever possible. Use method-local variables for request-specific data, and use appropriate synchronization or concurrency-safe structures only when shared state is genuinely required.

This is an important production-level consideration.
===============================================================================================
9. Important interview questions
Try answering these in your own words.
1. What is a Spring Bean?
2. What is the difference between @Component and @Bean?
3. Explain the Spring Bean lifecycle.
4. What is the difference between @PostConstruct and afterPropertiesSet()?
5. What is a BeanPostProcessor?
6. What is the difference between singleton and prototype scope?
7. Does Spring manage the destruction of prototype beans?
8. Why should singleton service classes generally be stateless?
9. What happens if you inject a prototype bean into a singleton bean?
10. How does Spring use BeanPostProcessor to support AOP?
===============================================================================================
10. Practical coding exercise
Let's implement the bean lifecycle in your Contact Management project.

Objective: Understand exactly when Spring creates, initializes, uses, and destroys a bean.

Create ContactLifecycleService.java:

@Service
public class ContactLifecycleService {

    public ContactLifecycleService() {
        System.out.println("1. Constructor executed");
    }

    @PostConstruct
    public void initialize() {
        System.out.println("2. PostConstruct executed");
    }

    public void execute() {
        System.out.println("3. Service method executed");
    }

    @PreDestroy
    public void cleanup() {
        System.out.println("4. PreDestroy executed");
    }
}

Create a controller:

@RestController
@RequestMapping("/api/lifecycle")
public class ContactLifecycleController {

    private final ContactLifecycleService service;

    public ContactLifecycleController(
            ContactLifecycleService service) {
        this.service = service;
    }

    @GetMapping("/test")
    public String test() {
        service.execute();
        return "Lifecycle tested";
    }
}

Your tasks:
1. Start the Spring Boot application.
2. Observe the constructor and @PostConstruct logs.
3. Call GET http://localhost:8081/api/lifecycle/test.
4. Observe the service method log.
5. Stop the application gracefully.
6. Observe the @PreDestroy log.

Bonus:
- Create a prototype-scoped bean.
- Retrieve it twice using ApplicationContext.
- Print whether both references are equal.
- Explain why Spring doesn't automatically call @PreDestroy for prototype beans.
===============================================================================================
11. Topic 4 quiz – Spring Beans and Lifecycle
Submit your answers below. After submission, you'll get inline feedback for every question, including the correct answer and an explanation.

Q1. What is a Spring Bean?
Any Java object created using new
An object managed by the Spring IoC container
A database table
A Java interface

Correct!
A Spring Bean is an object instantiated, configured and managed by the Spring IoC container.


Q2. Which annotation runs after dependency injection and before the bean is ready for normal use?
@PreDestroy
@PostConstruct
@Autowired
@Qualifier

Correct!
@PostConstruct runs during bean initialization, after dependency injection.


Q3. What is the default Spring bean scope?
Prototype
Request
Singleton
Session

Correct!
Singleton is the default: one bean instance per bean definition per Spring container.


Q4. Which statement about prototype-scoped beans is correct?
Spring creates only one instance
Spring creates a new instance for each container lookup
Spring always calls @PreDestroy on them
They cannot have dependencies

Correct!
A prototype lookup requests a new instance. Spring does not manage its complete destruction lifecycle.


Q5. What is the main purpose of BeanPostProcessor?
Execute SQL queries
Process beans before and after initialization callbacks
Create HTTP requests
Replace the IoC container

Correct!
BeanPostProcessor provides extension points to customize or wrap beans before and after initialization. Spring uses this infrastructure for features such as AOP proxies.


Your score: 5/5
===============================================================================================
Next topic: Topic 5 – Spring Configuration (@Configuration, @Bean, component scanning, and configuration management).

Send me your quiz result and coding exercise when you're ready. We'll review them before moving forward.
===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================