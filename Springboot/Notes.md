===============================================================================================
Spring Boot – Complete Concepts Guide (Beginner to Senior Software Engineer)
===============================================================================================
1. What is Spring Framework?
Spring is a Java framework that helps developers build enterprise applications without manually managing every object, dependency and infrastructure concern.

Imagine you are developing a Contact Management application.

You have these classes:

ContactController
       |
       v
ContactService
       |
       v
ContactRepository
       |
       v
PostgreSQL Database
===============================================================================================
In traditional Java, you would manually create objects and connect them.

ContactRepository repository = new ContactRepository();
ContactService service = new ContactService(repository);
ContactController controller = new ContactController(service);

As your application grows, managing these objects and their dependencies becomes difficult.
Spring solves this problem by managing objects and their dependencies for you.
===============================================================================================
2. What is Spring Boot?
Spring Boot is built on top of the Spring Framework.

It makes developing and running Spring applications easier by providing:
1. Auto-configuration.
2. Starter dependencies.
3. Embedded servers.
4. Production-ready features.
5. Simplified configuration.

Spring Framework vs Spring Boot
Spring Framework							Spring Boot
Provides core application infrastructure.	Simplifies application development using Spring.
More manual configuration may be required.	Provides auto-configuration.
Server configuration is often external.		Provides embedded server support.
Dependencies are selected individually.		Provides starter dependencies.
Requires more setup in many scenarios.		Reduces initial setup.

Example:
In a traditional Spring MVC application, you might configure and deploy an application to an external Tomcat server.
With Spring Boot, you can start the application directly:

mvn spring-boot:run

Spring Boot can start the embedded web server automatically.
===============================================================================================
3. Spring Boot Architecture

Before learning individual concepts, understand how all the components work together.

Client
Browser / Mobile App / Another Microservice

Spring MVC / DispatcherServlet
Receives and routes HTTP requests

Controller Layer
Handles API requests and responses

Service Layer
Business logic and transaction management

Repository Layer
Database operations using Spring Data JPA

Hibernate / JPA
Object-relational mapping

PostgreSQL
Persistent data storage

This is a typical layered architecture. We'll understand each layer in detail.
===============================================================================================
4. Core Spring Concepts
These are the most important concepts. Almost everything else in Spring Boot builds on top of them.

4.1 IoC – Inversion of Control
What is IoC?

IoC means transferring the responsibility of creating and managing objects from your application code to the Spring container.

Let's understand with an example.

Without Spring:
public class ContactService {
    private ContactRepository repository =
            new ContactRepository();
}

Here, ContactService is responsible for creating ContactRepository.

With Spring:

@Service
public class ContactService {

    private final ContactRepository repository;

    public ContactService(ContactRepository repository) {
        this.repository = repository;
    }
}


Now Spring creates the repository and provides it to the service.

The control of object creation has moved from your class to Spring.
That is Inversion of Control.
===============================================================================================
4.2 DI – Dependency Injection

DI is the mechanism Spring uses to implement IoC.

A dependency is simply an object that another class needs to work.

For example:

ContactService needs ContactRepository.
ContactRepository is a dependency of ContactService.
Spring injects that dependency instead of requiring the service to create it.

There are three common injection types:

Type					Explanation										Recommendation
Constructor Injection	Dependency is passed through the constructor.	Preferred
Setter Injection		Dependency is provided through a setter method.	Optional dependencies
Field Injection			Dependency is injected directly into a field.	Generally avoid

Constructor injection example:

@Service
public class ContactService {

    private final ContactRepository repository;

    public ContactService(ContactRepository repository) {
        this.repository = repository;
    }
}

Notice that @Autowired is not required because Spring automatically uses the constructor when there is only one constructor.
===============================================================================================
4.3 Spring Bean
A Bean is an object created and managed by the Spring IoC container.

For example:
@Service
public class ContactService {
}

Spring identifies this class and creates a managed object.
===============================================================================================
4.4 ApplicationContext
ApplicationContext is the central Spring IoC container interface.

It is responsible for managing Spring Beans, resolving dependencies, providing configuration and supporting application lifecycle events.

Think of it as a central object registry and management system.

For example:
ApplicationContext context =
        SpringApplication.run(Application.class, args);

ContactService service =
        context.getBean(ContactService.class);

Here, we retrieve a Spring-managed object from the container.

Normally, you don't need to retrieve beans manually because dependency injection handles this.
===============================================================================================
4.5 Bean Scope
Bean scope defines how many instances of a bean Spring creates and how long they are managed.
Scope			Explanation
Singleton		One instance per Spring container; default scope.
Prototype		A new instance whenever the bean is requested from the container.
Request			One instance per HTTP request.
Session			One instance per HTTP session.
Application		One instance per ServletContext.
WebSocket		One instance per WebSocket session.

Example:
@Component
@Scope("prototype")
public class ReportGenerator {

}

Important: Singleton does not mean one instance across all application servers. Each application instance/container has its own singleton.

Also, singleton beans are not automatically thread-safe.
===============================================================================================
4.6 Bean Lifecycle
Spring manages a bean through different stages.
1. Bean definition discovered

2. Bean instance created

3. Dependencies injected

4. Initialization callbacks executed

5. Bean ready for use

6. Application shutdown

7. Destruction callbacks executed


Example:
@Component
public class MyComponent {

    @PostConstruct
    public void init() {
        System.out.println("Bean initialized");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("Bean destroyed");
    }
}


These lifecycle annotations are from jakarta.annotation.
===============================================================================================
5. Spring Boot Application Startup
This is one of the most important topics for senior engineers.

When you start a Spring Boot application, what exactly happens internally?

Consider this class:
@SpringBootApplication
public class ContactApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                ContactApplication.class, args
        );
    }
}


Let's break down the startup process.
===============================================================================================
5.1 @SpringBootApplication
This annotation combines three important annotations:
@SpringBootApplication


Internally, it includes:
Annotation					Responsibility
@Configuration				Allows the class to declare bean definitions.
@EnableAutoConfiguration	Enables conditional automatic configuration.
@ComponentScan				Scans packages for Spring components.
===============================================================================================
5.2 What happens when SpringApplication.run() executes?

1. Application starts
JVM executes the main method.

2. SpringApplication initializes
Spring Boot prepares the application environment and startup infrastructure.

3. ApplicationContext is created
Spring creates the IoC container.

4. Component scanning
Spring discovers @Component, @Service, @Repository, @Controller and other components.

5. Auto-configuration
Spring Boot evaluates conditions and configures applicable infrastructure.

6. Bean creation and dependency injection
Spring creates required objects and connects dependencies.

7. Embedded server starts
For a web application, the configured embedded server starts.

8. Application ready
The application can receive requests.

This is a simplified sequence; some startup operations overlap or happen in a different internal order depending on configuration.
===============================================================================================
5.3 Auto-Configuration
This is one of the biggest features of Spring Boot.

Imagine you add Spring Web to your Maven dependencies.

Spring Boot detects the relevant libraries and configures the web application infrastructure automatically.

Similarly, if you add Spring Data JPA and a database driver, Spring Boot can configure:
- DataSource
- EntityManagerFactory
- TransactionManager
- Repository infrastructure
Example Maven dependency:
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>


Spring Boot uses conditional configuration to decide which beans should be created.

For example:
Annotation	Meaning
@ConditionalOnClass	Configure something if a particular class exists.
@ConditionalOnMissingBean	Configure something if a matching bean does not exist.
@ConditionalOnProperty	Configure something if a property matches.
@ConditionalOnBean	Configure something if another bean exists.
Important senior-level concept:

Auto-configuration does not mean Spring Boot blindly creates every bean.

It evaluates conditions based on:
- Classpath dependencies.
- Existing application beans.
- Configuration properties.
- Application type.
- Other environment conditions.
You can inspect why configurations were applied or skipped by enabling the debug report:
debug=true
===============================================================================================
5.4 Starter Dependencies
Starters are dependency bundles that simplify Maven configuration.
Starter	Purpose
spring-boot-starter-web	Web and REST API development.
spring-boot-starter-data-jpa	JPA and database integration.
spring-boot-starter-validation	Bean validation.
spring-boot-starter-security	Authentication and authorization.
spring-boot-starter-test	Testing libraries and Spring test support.
spring-boot-starter-actuator	Application monitoring and management.
spring-boot-starter-cache	Caching abstraction.
spring-boot-starter-batch	Batch processing.
A starter generally brings together compatible dependencies; Spring Boot's dependency management helps manage their versions.
===============================================================================================
6. Spring Boot Configuration Management
Applications need configuration values such as:
- Database URL.
- Username and password.
- Server port.
- Redis host.
- Kafka bootstrap servers.
- External API URLs.
Spring Boot supports several configuration mechanisms.
===============================================================================================
6.1 application.properties
This is the configuration file we will use in our project.

Example:
server.port=8081

spring.application.name=contact-management

spring.datasource.url=jdbc:postgresql://localhost:6543/contactmgr

spring.datasource.username=postgres
spring.datasource.password=password

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true


Spring Boot reads these values during application startup.6.2 @Value
Used to inject individual configuration values.
@Component
public class ApplicationInfo {

    @Value("${spring.application.name}")
    private String applicationName;
}
===============================================================================================
6.2 @Value
Used to inject individual configuration values.
@Component
public class ApplicationInfo {

    @Value("${spring.application.name}")
    private String applicationName;
}
===============================================================================================
6.3 @ConfigurationProperties
Used to group related configuration properties into a Java class.

application.properties:
app.notification.enabled=true
app.notification.timeout=5000
app.notification.retry-count=3


Java class:
@ConfigurationProperties(prefix = "app.notification")
public class NotificationProperties {

    private boolean enabled;
    private int timeout;
    private int retryCount;

    // Getters and setters
}


Register it using @ConfigurationPropertiesScan or @EnableConfigurationProperties.

When should you use which?
Annotation						Use case
@Value							Inject one or a few individual values.
@ConfigurationProperties		Group related configuration settings.
For larger applications, prefer @ConfigurationProperties for structured configuration.
===============================================================================================
6.4 Spring Profiles
Different environments need different configurations.

For example:
- Local
- Development
- UAT
- Production
Create:
application.properties
application-local.properties
application-uat.properties
application-prod.properties


Activate a profile:
spring.profiles.active=local


Or pass it through the command line:
java -jar contact-management.jar --spring.profiles.active=prod


You can also activate profile-specific beans:
@Configuration
@Profile("prod")
public class ProductionConfig {
}
===============================================================================================
7. Spring MVC – How REST APIs Work
This is another very important concept.

Suppose you send this HTTP request:
GET /contacts/100


What happens internally?
===============================================================================================
7.1 DispatcherServlet
DispatcherServlet is the central front controller in Spring MVC.

It receives incoming HTTP requests and coordinates request processing.

It does not implement your business logic. Instead, it delegates work to the appropriate MVC components.
Request processing flow
HTTP Request

GET /contacts/100

DispatcherServlet

HandlerMapping

Finds the matching controller method

Controller

ContactController.getContact(100)

Service

Executes business logic

Repository

Fetches contact from database

HTTP Response

JSON response returned to client
===============================================================================================
7.2 Controller Layer
Responsible for accepting HTTP requests and returning HTTP responses.
@RestController
@RequestMapping("/contacts")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping("/{id}")
    public Contact getContact(@PathVariable Long id) {

        return contactService.getContact(id);
    }
}


Important annotations:
Annotation	Purpose
@RestController	Defines a REST controller.
@RequestMapping	Defines a common URL mapping.
@GetMapping	Handles GET requests.
@PostMapping	Handles POST requests.
@PutMapping	Handles PUT requests.
@PatchMapping	Handles PATCH requests.
@DeleteMapping	Handles DELETE requests.
@PathVariable	Reads values from URL paths.
@RequestParam	Reads query parameters.
@RequestBody	Reads JSON request bodies.
===============================================================================================
7.3 Service Layer
Responsible for business logic.
@Service
public class ContactService {

    private final ContactRepository repository;

    public ContactService(ContactRepository repository) {
        this.repository = repository;
    }

    public Contact getContact(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Contact not found"));
    }
}


Examples of business logic:
- Check whether a contact already exists.
- Validate business rules.
- Calculate prices.
- Apply discounts.
- Process payments.
- Coordinate multiple repositories.
===============================================================================================
7.4 Repository Layer
Responsible for database communication.
@Repository
public interface ContactRepository
        extends JpaRepository<Contact, Long> {
}


You get several database operations without writing their implementation manually.
Method	Purpose
save()	Insert or update an entity.
findById()	Find an entity using primary key.
findAll()	Fetch all entities.
deleteById()	Delete an entity by ID.
existsById()	Check whether an entity exists.
count()	Count entities.
Spring Data JPA creates the repository implementation at runtime.
===============================================================================================
8. Spring Data JPA and Hibernate
These three terms are often confused.
Technology	Responsibility
JPA	Java specification for ORM and persistence.
Hibernate	ORM implementation of JPA.
Spring Data JPA	Spring abstraction that simplifies repository development.
What is ORM?
ORM means Object Relational Mapping.

It maps Java objects to relational database tables.

For example:

Java:
@Entity
@Table(name = "contacts")
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String email;
}


Database:
CREATE TABLE contacts (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(150)
);


Hibernate maps the Java entity to the database table.
8.1 Entity Lifecycle
An entity can be in different persistence states:
State	Meaning
Transient	Newly created object not managed by the persistence context.
Managed	Object is associated with the persistence context.
Detached	Previously managed object no longer associated with the persistence context.
Removed	Object is marked for deletion.
8.2 Lazy vs Eager Loading
Suppose you have:
Customer
   |
   | One-to-Many
   |
Orders


Lazy Loading	Eager Loading
Related data is loaded when accessed.	Related data is fetched eagerly as part of the loading operation.
Can reduce unnecessary fetching.	Can retrieve unnecessary data.
May cause N+1 problems if poorly designed.	Can cause large queries or excessive data retrieval.
Example:
@OneToMany(fetch = FetchType.LAZY)
private List<Order> orders;


For production applications, understand fetch joins, entity graphs and pagination to avoid N+1 query problems.
9. Transaction Management
A transaction is a group of database operations that should behave as one logical unit.

Example: transferring money.
Account A: ₹10,000
Account B: ₹5,000

Transfer ₹2,000

Step 1: Deduct ₹2,000 from A.
Step 2: Add ₹2,000 to B.


What if step 1 succeeds but step 2 fails?

You don't want money to disappear.

This is where transactions come in.
@Service
public class PaymentService {

    @Transactional
    public void transferMoney() {

        debitAccount();

        creditAccount();
    }
}


Spring manages the transaction boundary.

If a qualifying exception occurs, the transaction can roll back.
ACID Properties
Property	Meaning
Atomicity	All operations succeed or the transaction rolls back.
Consistency	Database constraints and invariants remain valid.
Isolation	Concurrent transactions are isolated according to the isolation level.
Durability	Committed changes survive failures according to database guarantees.
Important concepts to understand:
- Transaction propagation.
- Transaction isolation.
- Rollback rules.
- Read-only transactions.
- Transaction boundaries.
- Self-invocation and Spring proxy limitations.
Senior-level point: @Transactional typically works through Spring proxies. Calling a transactional method from another method in the same object does not normally pass through the proxy, so the annotation may not take effect for that internal call.
===============================================================================================
10. Validation and Exception Handling
10.1 Validation
You should validate incoming API requests before processing them.

Example:
public class ContactRequest {

    @NotBlank
    private String name;

    @Email
    private String email;

    @NotNull
    private Long phoneNumber;
}


Controller:
@PostMapping
public ResponseEntity<String> createContact(
        @Valid @RequestBody ContactRequest request) {

    return ResponseEntity.ok("Contact created");
}


Common validation annotations:
Annotation	Purpose
@NotNull	Value cannot be null.
@NotBlank	String cannot be null, empty or whitespace-only.
@NotEmpty	String or collection cannot be null or empty.
@Size	Defines minimum and maximum size.
@Email	Validates email format.
@Min	Defines minimum numeric value.
@Max	Defines maximum numeric value.
@Pattern	Validates against a regular expression.
10.2 Exception Handling
Instead of handling exceptions separately in every controller, use centralized exception handling.
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleException(
            RuntimeException exception) {

        return ResponseEntity
                .badRequest()
                .body(exception.getMessage());
    }
}


This provides consistent error responses across APIs.

For production applications, use custom exception types and structured error response DTOs rather than returning arbitrary exception messages.
===============================================================================================
11. Spring Security
Spring Security handles authentication and authorization.

These are two different concepts.
Concept	Meaning	Example
Authentication	Who are you?	Username and password verification.
Authorization	What are you allowed to do?	Only ADMIN can delete users.
Example:
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        return http
                .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/public/**").permitAll()
                    .requestMatchers("/admin/**").hasRole("ADMIN")
                    .anyRequest().authenticated()
                )
                .build();
    }
}


Important concepts:
- SecurityFilterChain.
- AuthenticationManager.
- AuthenticationProvider.
- UserDetailsService.
- PasswordEncoder.
- JWT authentication.
- OAuth2.
- CSRF.
- CORS.
- Role-based access control.
Understand the difference between JWT authentication and session-based authentication when building stateless microservices.
===============================================================================================
12. Spring Caching
Caching stores frequently accessed data so you don't have to repeatedly fetch it from the database or another expensive source.

Example:
@Service
public class ContactService {

    @Cacheable(value = "contacts", key = "#id")
    public Contact getContact(Long id) {

        return repository.findById(id)
                .orElseThrow();
    }
}


First request:
GET /contacts/100
       |
       v
Cache MISS
       |
       v
Database query
       |
       v
Store result in cache


Second request:
GET /contacts/100
       |
       v
Cache HIT
       |
       v
Return cached result


Important annotations:
Annotation	Purpose
@EnableCaching	Enables caching.
@Cacheable	Reads from cache or executes and caches the method result.
@CachePut	Executes the method and updates cache.
@CacheEvict	Removes cached data.
Spring Cache is an abstraction. You can use different cache providers, including ConcurrentMap, Caffeine and Redis.
===============================================================================================
13. Scheduling and Asynchronous Processing
13.1 Spring Scheduler
Used to execute tasks automatically at fixed intervals or scheduled times.

Example:
@Configuration
@EnableScheduling
public class SchedulerConfig {
}


@Component
public class ReportScheduler {

    @Scheduled(cron = "0 0 9 * * *")
    public void generateReport() {

        System.out.println("Generating daily report");
    }
}


This executes every day at 9 AM according to the application's configured time zone.
13.2 Async Processing
Sometimes you don't want a method to block the calling thread.

Example: Sending an email after creating a contact.
@Configuration
@EnableAsync
public class AsyncConfig {
}


@Service
public class EmailService {

    @Async
    public void sendEmail() {

        System.out.println("Sending email");
    }
}


The caller can continue without waiting for the asynchronous method to finish.

Important: @Async uses Spring proxy-based interception by default, so internal self-invocation has similar limitations to @Transactional.

Also, configure an appropriate thread pool for production instead of relying blindly on defaults.
===============================================================================================
14. Spring AOP – Aspect-Oriented Programming
AOP allows you to implement common functionality separately from your main business logic.

Suppose you want to log every service method execution.

Without AOP, you may repeat logging code in 100 methods.

With AOP, you can define logging centrally.

Example:
@Aspect
@Component
public class LoggingAspect {

    @Before("execution(* com.example.service.*.*(..))")
    public void logBeforeMethod() {

        System.out.println("Service method started");
    }
}


Now the logging advice executes before matching service methods.

Common AOP concepts:

Concept				Meaning
Aspect				Class containing cross-cutting functionality.
Advice				Code executed at a particular interception point.
Join Point			A point during execution where advice can apply.
Pointcut			Expression selecting execution points.
Weaving				Connecting aspects to target code.
Proxy				Object that intercepts method calls and applies advice.

Annotation			When does it execute?			Purpose
@Aspect				Class level						Identifies an AOP class
@Component			Class level						Registers aspect as Spring bean
@Before				Before method					Logging, validation
@After				After method					Cleanup
@AfterReturning		After successful execution		Log return values
@AfterThrowing		When exception occurs			Exception logging
@Around				Before and after method			Execution time, performance monitoring
@Pointcut			Defines reusable expression		Avoid repeating expressions

Common applications:
- Logging.
- Transaction management.
- Security.
- Performance monitoring.
- Auditing.
===============================================================================================
15. Spring Boot Testing
Testing is essential in production applications.

Spring Boot supports multiple testing levels.
Testing type	Annotation	What it tests
Unit testing	@Test	Individual methods or classes.
Full integration testing	@SpringBootTest	Application context and integrated components.
Controller testing	@WebMvcTest	MVC controller functionality.
Repository testing	@DataJpaTest	JPA repository functionality.
Security testing	@WithMockUser	Security behavior using a simulated user.
Example unit test:
@ExtendWith(MockitoExtension.class)
class ContactServiceTest {

    @Mock
    private ContactRepository repository;

    @InjectMocks
    private ContactService service;

    @Test
    void shouldReturnContact() {

        // Arrange
        // Act
        // Assert
    }
}


Important testing concepts:
- JUnit 5.
- Mockito.
- Mock vs Spy.
- @Mock vs @MockitoBean.
- Unit vs integration testing.
- Testcontainers.
- MockMvc.
- Test data management.
===============================================================================================
16. Spring Boot Actuator and Monitoring
Actuator provides endpoints for monitoring and managing a Spring Boot application.

Add the dependency:
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>


Configuration:
management.endpoints.web.exposure.include=health,info,metrics


Common endpoints:
Endpoint	Purpose
/actuator/health	Checks application health.
/actuator/info	Displays application information.
/actuator/metrics	Displays application metrics.
/actuator/prometheus	Exposes metrics in Prometheus format when the registry dependency is configured.
/actuator/env	Displays environment properties, subject to security and sanitization.
/actuator/beans	Displays Spring-managed beans.
For production, integrate monitoring with Prometheus and Grafana, and protect sensitive management endpoints.
===============================================================================================
17. Spring Boot and Microservices
Spring Boot is commonly used to develop microservices.

Imagine an e-commerce platform:
API Gateway

User Service

User management


Order Service

Order processing


Payment Service

Payments


Notification Service

Email and SMS



Infrastructure

Kafka · Redis · PostgreSQL · Observability


Important Spring ecosystem concepts:
Concept	Purpose
Spring Cloud Gateway	API gateway.
OpenFeign	Declarative HTTP communication between services.
Eureka	Service discovery.
Spring Cloud Config	Centralized configuration.
Resilience4j	Circuit breaker, retry, rate limiting and bulkhead.
Spring Cloud Stream	Messaging abstraction.
Spring Cloud Kubernetes	Kubernetes integration.
You should also understand distributed-system concepts such as:
- Service discovery.
- Load balancing.
- Circuit breakers.
- Retries and timeouts.
- Distributed tracing.
- Event-driven architecture.
- Saga pattern.
- Outbox pattern.
- Idempotency.
18. Deployment and Production Concepts
A Spring Boot application can be packaged as an executable JAR.

Build:
mvn clean package


Run:
java -jar target/contact-management.jar


Or package it into a Docker container.
Spring Boot Application

Java 17 executable JAR

Docker Image

Kubernetes Deployment

Pods · Services · ConfigMaps · Secrets

Production Infrastructure

Ingress · Load Balancer · Database · Redis


Other production concepts you should understand:
- JVM memory management.
- Connection pooling (HikariCP).
- Thread pools.
- Graceful shutdown.
- Liveness and readiness probes.
- Externalized configuration.
- Logging and distributed tracing.
- Database migrations using Flyway or Liquibase.
- API versioning.
- Rate limiting.
===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================