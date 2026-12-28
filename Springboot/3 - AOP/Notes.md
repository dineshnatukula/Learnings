===============================================================================================
Topic 3 – AOP (Aspect-Oriented Programming).
===============================================================================================
AOP is particularly important in enterprise Spring Boot applications because it helps manage cross-cutting concerns such as logging, security, auditing, performance monitoring and transaction management.
===============================================================================================
Topic 3: AOP – Aspect-Oriented Programming
1. What is AOP?
AOP is a programming approach that separates common functionality from the actual business logic.

For example, consider your Contact Management application.

You have:
- ContactController
- ContactService
- ContactRepository
Suppose you want to log every service method execution.

Without AOP, you might write logging code inside every service method.
===============================================================================================
@Service
public class ContactService {

    public void createContact() {
        System.out.println("Method started");

        // Business logic
        System.out.println("Creating contact");

        System.out.println("Method completed");
    }

    public void deleteContact() {
        System.out.println("Method started");

        // Business logic
        System.out.println("Deleting contact");

        System.out.println("Method completed");
    }
}
===============================================================================================
Problem: Logging code gets repeated across multiple methods.

What if you need to add:
- Execution time tracking?
- Audit logging?
- Exception logging?
- Authorization checks?
You would end up modifying multiple business classes.

AOP solves this problem by separating these common concerns into a different class called an Aspect.
Previous topic: DI quiz result
5/5

You scored 5 out of 5 on the saved DI quiz. Excellent work!
===============================================================================================
2. Why do we need AOP?
AOP is useful when the same functionality is required across multiple classes.

These are called cross-cutting concerns.
Cross-cutting concern	Real-world example
Logging	Log every service method execution
Security	Check whether a user is authorized
Auditing	Record who modified a contact
Performance monitoring	Measure method execution time
Transaction management	Commit or roll back database operations
Exception monitoring	Capture and log application errors
Without AOP, these concerns become mixed with business logic.

With AOP, business logic stays focused on its actual responsibility.
3. Important AOP terminology
Understand these six terms before looking at the code.
Term	Meaning	Contact Management example
Aspect	Class containing cross-cutting logic	LoggingAspect
Advice	Action executed at a particular point	Log before a method
Join Point	A point during program execution	A method execution
Pointcut	Expression selecting join points	All methods in service package
Target	Original object being advised	ContactService
Weaving	Applying aspects to the target	Spring creates a proxy
Types of Advice
Spring AOP supports five commonly used advice types.
Advice	When it executes
@Before	Before the target method
@After	After the method, whether it succeeds or throws
@AfterReturning	Only when the method returns successfully
@AfterThrowing	When the method throws an exception
@Around	Wraps the method execution; can run before and after
===============================================================================================
4. Practical implementation in your Contact Management project
Let's implement a logging aspect.
Step 1: Add AOP dependency
For your Spring Boot project, add this to pom.xml:

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
===============================================================================================
Step 2: Create a service

@Service
@Slf4j
public class ContactService {

    public String createContact() {
        log.info("Creating contact business logic");
        return "Contact created successfully";
    }

    public String deleteContact() {
        log.info("Deleting contact business logic");
        return "Contact deleted successfully";
    }
}

@Slf4j is from Lombok and provides a logger.
===============================================================================================
Step 3: Create LoggingAspect

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Before("execution(* com.example.contact.service.*.*(..))")
    public void logBefore(JoinPoint joinPoint) {

        log.info(
            "Executing method: {}",
            joinPoint.getSignature().getName()
        );
    }

    @After("execution(* com.example.contact.service.*.*(..))")
    public void logAfter(JoinPoint joinPoint) {

        log.info(
            "Completed method: {}",
            joinPoint.getSignature().getName()
        );
    }
}

Replace com.example.contact with your actual base package.
===============================================================================================
Step 4: Understand the pointcut expression
execution(* com.example.contact.service.*.*(..))

Let's break it down:
Part	Meaning
execution	Match method execution
First *	Any return type
com.example.contact.service	Target package
First *	Any class in that package
Second *	Any method
(..)	Any number and type of arguments
For example, this expression matches:
- createContact()
- deleteContact()
- updateContact(Long id)
- getContact(String name)
===============================================================================================
Step 5: Create an Around advice
This is especially useful for performance monitoring.

@Around("execution(* com.example.contact.service.*.*(..))")
public Object measureExecutionTime(ProceedingJoinPoint joinPoint)
        throws Throwable {

    long start = System.currentTimeMillis();

    try {
        return joinPoint.proceed();
    } finally {
        long end = System.currentTimeMillis();

        log.info(
            "Method {} execution time: {} ms",
            joinPoint.getSignature().getName(),
            end - start
        );
    }
}

Important:
- proceed() executes the actual target method.
- Code before proceed() executes before the target method.
- Code after proceed() executes after it returns.
- finally ensures timing is logged even if the target method throws an exception.
You can use this for measuring service-layer performance.
===============================================================================================
5. How does Spring AOP work internally?
This is one of the most important interview topics.

Spring AOP generally uses proxy objects to apply aspects.

Consider this flow:

![alt text](AOP.png)

The simplified execution flow is:
1. Spring discovers the @Aspect class.
2. Spring identifies the applicable pointcuts and advice.
3. Spring creates a proxy for the advised bean.
4. Another Spring bean calls the proxy.
5. The proxy executes the applicable advice.
6. The actual target method executes.
7. Control returns through the proxy.
JDK Dynamic Proxy vs CGLIB Proxy
Spring can use two main proxy mechanisms.
Feature	JDK Dynamic Proxy	CGLIB Proxy
Works through	Interfaces	Class subclassing
Requires interface	Yes	No
Creates	Proxy implementing interface	Subclass of target class
Final class support	Can proxy its interface	Cannot subclass final class
Final method support	Interface calls can be intercepted	Cannot override final methods
In Spring Boot applications, class-based proxies are commonly used by default for Spring AOP.

Important: Spring AOP is proxy-based and primarily intercepts method executions. It is not the same as full AspectJ weaving, which can intercept additional join points.
Important limitation: Self-invocation
Consider:
@Service
public class ContactService {

    public void createContact() {
        updateContact();
    }

    public void updateContact() {
        System.out.println("Updating contact");
    }
}


Suppose your aspect is configured to intercept updateContact().

Will it execute when createContact() calls updateContact() internally?

No, not with ordinary Spring proxy-based AOP.

Why?

The internal call uses this.updateContact() on the target object. It bypasses the Spring proxy.

A call from another Spring-managed bean through the proxy can be intercepted.

Interview point: Self-invocation is a common reason why an AOP advice or @Transactional annotation does not behave as expected.

6. Useful pointcut expressions
You should become comfortable reading these expressions.
Pointcut	Meaning
execution(* com.example.service.*.*(..))	All methods in classes directly inside service package
execution(public * com.example.service.*.*(..))	All public methods in those classes
execution(* com.example.service.ContactService.*(..))	All methods in ContactService
within(com.example.service..*)	Types within service package and its subpackages
@annotation(org.springframework.transaction.annotation.Transactional)	Methods annotated with @Transactional
@within(org.springframework.stereotype.Service)	Types annotated with @Service
Capture method arguments
Suppose you want to log the contact ID passed to a service method.
@Before(
    "execution(* com.example.contact.service.*.*(..))"
)
public void logArguments(JoinPoint joinPoint) {

    Object[] arguments = joinPoint.getArgs();

    log.info(
        "Method: {}, Arguments: {}",
        joinPoint.getSignature().getName(),
        Arrays.toString(arguments)
    );
}


Be careful not to log passwords, tokens, or sensitive personal information.
Get the actual target class name
You previously explored logging the service class name rather than the aspect class name.

Use:
String className =
        joinPoint.getTarget().getClass().getSimpleName();

log.info("Target class: {}", className);


You can also use:
joinPoint.getSignature().getDeclaringTypeName()


The first identifies the actual target object's runtime class; the second identifies the type declaring the method.
===============================================================================================
7. Real-world use cases
Use case	AOP implementation
Log all service calls	@Before
Measure execution time	@Around
Audit successful updates	@AfterReturning
Log service exceptions	@AfterThrowing
Release resources after execution	@After
Transaction management	Spring's transaction interceptor
One important distinction: Spring's @Transactional is implemented using proxy/interceptor infrastructure, although its internal implementation is more specialized than a simple custom logging aspect.
===============================================================================================
8. Important AOP interview questions
Try to understand these at senior-engineer level.
1. What is AOP, and why do we need it in Spring Boot?
2. What is the difference between Aspect, Advice, Pointcut and JoinPoint?
3. What is the difference between @Before, @After and @AfterReturning?
4. How does Spring AOP work internally?
5. What is the difference between JDK Dynamic Proxy and CGLIB?
6. What is self-invocation, and why does it bypass Spring AOP?
7. What is the difference between Spring AOP and AspectJ?
8. How do you capture method arguments and return values in an aspect?
9. How would you implement execution-time monitoring for all service methods?
10. How would you control the execution order of multiple aspects?
===============================================================================================
9. Practical coding exercise
Hands-on assignment
Implement a reusable logging and performance-monitoring aspect in your Contact Management project.

Requirements:
1. Create ContactLoggingAspect.
2. Log before every method in your service package.
3. Log successful method execution using @AfterReturning.
4. Log exceptions using @AfterThrowing.
5. Measure execution time using @Around.
6. Capture method name and arguments.
7. Keep logging logic outside ContactService.
Bonus challenges:
- Create an aspect that intercepts only methods annotated with a custom annotation such as @TrackExecutionTime.
- Create two aspects and control their order using @Order.
- Explain why an internal method call within the same service might not trigger your aspect.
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