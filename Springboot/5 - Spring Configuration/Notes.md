===============================================================================================
Topic 5 – Spring Configuration.
===============================================================================================
We'll continue our established learning approach: fundamentals, internal working, Contact Management examples, real-world scenarios, interview questions, five-question quiz with inline feedback, and a coding exercise.
===============================================================================================
1. What is Spring Configuration?
Spring Configuration is the process of telling Spring:
- Which objects should be created as beans.
- How those objects should be configured.
- Which dependencies should be injected.
- Which packages Spring should scan.
- Which external properties should be loaded.
In simple terms:

Spring Configuration tells the Spring IoC container how to build and configure your application.

For example, in your Contact Management application, Spring needs to know how to create:

ContactController
       |
       v
ContactService
       |
       v
ContactRepository
       |
       v
PostgreSQL


Spring configuration helps establish this object graph.
===============================================================================================
2. What is @Configuration?
@Configuration marks a class as a source of bean definitions.

Example:

package com.example.contact.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

}

This tells Spring that this class contains configuration information.

However, simply adding @Configuration does not automatically create beans for every method. For explicit bean definitions, we generally use @Bean.
===============================================================================================
3. What is @Bean?
@Bean tells Spring to register the object returned by a method as a Spring Bean.

Example:

@Configuration
public class AppConfig {

    @Bean
    public ContactHelper contactHelper() {
        return new ContactHelper();
    }
}

Here:
1. Spring detects AppConfig.
2. Spring processes the @Bean method.
3. Spring invokes contactHelper().
4. The returned object is registered in the ApplicationContext.
5. Other Spring components can inject it.
Notice that we use new ContactHelper() here.

Is that wrong?

No! This is an important distinction:
- Creating dependencies manually inside a service is generally discouraged.
- Creating an object inside a @Bean factory method is a legitimate Spring configuration technique.
Spring manages the returned object after registration.
@Bean with dependency injection
Suppose ContactHelper depends on ContactRepository.

@Configuration
public class AppConfig {

    @Bean
    public ContactHelper contactHelper(
            ContactRepository repository) {

        return new ContactHelper(repository);
    }
}

Spring resolves the ContactRepository bean and passes it to the factory method.

You don't need @Autowired on this method parameter.
===============================================================================================
4. @Component vs @Bean vs @Configuration
This is a very common interview question.
Feature		@Component				@Bean									@Configuration
Applied to	Class					Method									Class
Purpose		Register component		Register returned object				Declare configuration class
Usage		Application classes		Third-party classes or explicit setup	Group bean definitions
Requires component scanning	Yes, normally	Configuration class must be processed	Must be registered or discovered
===============================================================================================
Example: @Component

@Component
public class ContactHelper {

}


Spring discovers the class through component scanning.

Example: @Bean

@Configuration
public class AppConfig {

    @Bean
    public ContactHelper contactHelper() {
        return new ContactHelper();
    }
}


Spring registers the object returned by the method.

When should you use which?
- Use @Component when you own the class and want Spring to discover it.
- Use @Bean when you want explicit control over object creation, particularly for third-party classes.
- Use @Configuration to organize explicit bean definitions.
===============================================================================================
5. What is @ComponentScan?
@ComponentScan tells Spring which packages to scan for component classes.

Example:
@Configuration
@ComponentScan(
    basePackages = "com.example.contact"
)
public class AppConfig {

}
===============================================================================================
Spring scans that package and its subpackages for supported stereotype annotations, such as:
- @Component
- @Service
- @Repository
- @Controller
- @RestController
How does Spring Boot handle this?
Consider your main application class:

@SpringBootApplication
public class ContactApplication {

    public static void main(String[] args) {
        SpringApplication.run(
            ContactApplication.class, args);
    }
}

@SpringBootApplication combines three important annotations:
@SpringBootApplication

1. @SpringBootConfiguration
Configuration source

2. @EnableAutoConfiguration
Automatic configuration

3. @ComponentScan
Component discovery

This means Spring Boot automatically scans the package containing your main application class and its subpackages by default.

Practical recommendation: Keep your main application class in the root package:

com.example.contact
    |
    |-- ContactApplication.java
    |
    |-- controller
    |-- service
    |-- repository
    |-- entity
    |-- dto
    |-- config
    |-- aspect

This avoids many component-scanning problems.
===============================================================================================
6. @Configuration – Full vs Lite mode
This is a useful senior-level concept.

Consider:

@Configuration
public class AppConfig {

    @Bean
    public ContactRepository contactRepository() {
        return new PostgresContactRepository();
    }

    @Bean
    public ContactService contactService() {
        return new ContactService(contactRepository());
    }
}


Notice that contactService() calls contactRepository().

What happens?

With the default @Configuration(proxyBeanMethods = true), Spring enhances the configuration class using a proxy. The call to contactRepository() is intercepted so Spring returns the managed singleton bean instead of creating another instance.

You can also write:

@Bean
public ContactService contactService(
        ContactRepository repository) {

    return new ContactService(repository);
}

This method-parameter approach is generally clearer and avoids relying on inter-bean method interception.

What is Lite mode?
@Configuration(proxyBeanMethods = false)
public class AppConfig {
}


In Lite mode, Spring does not intercept direct calls between @Bean methods.

For example:
@Configuration(proxyBeanMethods = false)
public class AppConfig {

    @Bean
    public ContactRepository contactRepository() {
        return new PostgresContactRepository();
    }

    @Bean
    public ContactService contactService() {
        return new ContactService(contactRepository());
    }
}


Here, the direct method call can create another repository instance instead of retrieving the managed singleton.
===============================================================================================
Remember:
Mode					proxyBeanMethods		Direct @Bean method call
Full configuration		true (default)			Intercepted to return managed bean
Lite configuration		false					Normal Java method call

For dependency wiring, prefer method parameters in both modes.
===============================================================================================
7. @Import – Import another configuration
When an application grows, keeping every bean definition in one configuration class becomes difficult.

You can split configuration into multiple classes.
@Configuration
public class DatabaseConfig {

    @Bean
    public ContactRepository contactRepository() {
        return new PostgresContactRepository();
    }
}


@Configuration
@Import(DatabaseConfig.class)
public class AppConfig {

}


Now AppConfig imports DatabaseConfig.

This is useful for modular applications where different modules own their configuration.
===============================================================================================
8. External configuration – application.properties
You should avoid hardcoding environment-specific values in Java classes.

For example, don't write:
String databaseUrl =
    "jdbc:postgresql://localhost:6543/contactmgr";

Instead, put configuration in application.properties:
server.port=8081

spring.datasource.url=jdbc:postgresql://localhost:6543/contactmgr
spring.datasource.username=postgres
spring.datasource.password=your_password

app.contact.max-records=100
app.contact.default-category=IT


Then inject custom properties using @Value.
@Component
public class ContactConfig {

    @Value("${app.contact.max-records}")
    private int maxRecords;

    @Value("${app.contact.default-category}")
    private String defaultCategory;

    public void printConfig() {
        System.out.println(maxRecords);
        System.out.println(defaultCategory);
    }
}

For larger applications, prefer @ConfigurationProperties because it provides structured, type-safe configuration.
Using @ConfigurationProperties

@ConfigurationProperties(prefix = "app.contact")
public class ContactProperties {

    private int maxRecords;
    private String defaultCategory;

    public int getMaxRecords() {
        return maxRecords;
    }

    public void setMaxRecords(int maxRecords) {
        this.maxRecords = maxRecords;
    }

    public String getDefaultCategory() {
        return defaultCategory;
    }

    public void setDefaultCategory(String defaultCategory) {
        this.defaultCategory = defaultCategory;
    }
}

Register it using:
@Configuration
@EnableConfigurationProperties(ContactProperties.class)
public class ContactConfig {
}

Now inject ContactProperties into your service through its constructor.

@Service
public class ContactService {

    private final ContactProperties properties;

    public ContactService(ContactProperties properties) {
        this.properties = properties;
    }

    public void printLimit() {
        System.out.println(properties.getMaxRecords());
    }
}

Why is this better than @Value?
- Groups related properties.
- Provides type safety.
- Supports validation.
- Easier to maintain.
- Easier to test.
===============================================================================================
9. Internal working of Spring Configuration
Let's understand the simplified startup sequence.
SpringApplication.run()

Create ApplicationContext
			|
			v
Process Configuration Classes
			|
			v
@Configuration, @ComponentScan, @Import
			|
			v
Register Bean Definitions
			|
			v
Component classes and @Bean methods
			|
			v
Resolve Dependencies and Create Beans
			|
			v
Application Ready
===============================================================================================
Behind the scenes, Spring uses components such as:
- ConfigurationClassPostProcessor – processes configuration classes and discovers bean definitions.
- BeanDefinitionRegistry – stores bean definitions.
- BeanFactory – creates and manages beans.
- ApplicationContext – provides the overall application container and additional services.
A particularly important detail: ConfigurationClassPostProcessor is a BeanFactoryPostProcessor. It processes configuration metadata before ordinary application beans are instantiated.
===============================================================================================
10. Real-world scenarios
Scenario										Recommended approach
Register ContactService							@Service
Register third-party ObjectMapper				@Bean
Organize database configuration					@Configuration
Scan application packages						@ComponentScan
Split configuration into modules				@Import
Configure database URL							application.properties
Configure multiple related custom properties	@ConfigurationProperties

Configure separate environments	Profiles (covered in Topic 14)
===============================================================================================
11. Important interview questions
Try answering these in your own words.
1. What is the purpose of @Configuration?
2. What is the difference between @Component and @Bean?
3. What are the three annotations combined inside @SpringBootApplication?
4. What is the purpose of @ComponentScan?
5. What is the difference between @Value and @ConfigurationProperties?
6. What is the difference between Full and Lite configuration?
7. What does ConfigurationClassPostProcessor do?
8. Why should we avoid hardcoding database configurations in Java classes?
9. How does @Import work?
10. What happens if your main Spring Boot application class is in the wrong package?
===============================================================================================
12. Practical coding exercise
Let's implement Spring Configuration in your Contact Management project.

Objective: Register a custom configuration bean and inject external properties into your service.
Task 1: Create ContactProperties
Create this configuration in application.properties:
app.contact.max-records=100
app.contact.default-category=IT
app.contact.enable-audit=true

Create a ContactProperties class using @ConfigurationProperties.

Requirements:
- Prefix should be app.contact.
- Fields: maxRecords, defaultCategory, enableAudit.
- Register it using @EnableConfigurationProperties.
===============================================================================================
Task 2: Create ContactHelper
Create a class named ContactHelper without using @Component.

Register it as a bean using @Bean inside ContactConfig.

@Configuration
public class ContactConfig {

    @Bean
    public ContactHelper contactHelper() {
        return new ContactHelper();
    }
}
===============================================================================================
Task 3: Inject into ContactService
Use constructor injection to inject:
- ContactHelper
- ContactProperties
Create a method:
public void printContactConfiguration() {
    // Print maxRecords
    // Print defaultCategory
    // Print enableAudit
}
===============================================================================================
Task 4: Create an endpoint
Expose:
GET http://localhost:8081/api/contacts/config


Expected output:
{
  "maxRecords": 100,
  "defaultCategory": "IT",
  "enableAudit": true
}


Bonus challenge
1. Create a separate DatabaseConfig.
2. Import it using @Import.
3. Add two @Bean methods where one depends on the other.
4. Experiment with proxyBeanMethods = true and false.
5. Explain the difference in object creation.
===============================================================================================
13. Topic 5 quiz – Spring Configuration
Submit your answers below. Once submitted, you'll receive inline feedback for each question, including why your answer is correct or incorrect.

Spring Configuration quiz
5/5 answered

Q1. Which annotation is used to define a Spring configuration class?
@Service
@Configuration
@Autowired
@Repository

Correct!
@Configuration marks a class as a source of bean definitions.


Q2. You want to register a third-party ObjectMapper as a Spring Bean. Which approach is most appropriate?
Annotate the third-party class with @Component
Define a @Bean method inside a configuration class
Use @Autowired on the class
Use @Service on the third-party class

Correct!
You generally cannot or should not modify third-party classes. A @Bean factory method lets you register their instances.


Q3. Which three annotations are combined by @SpringBootApplication?
@Configuration, @Autowired, @Bean
@SpringBootConfiguration, @EnableAutoConfiguration, @ComponentScan
@Component, @Service, @Repository
@Controller, @RestController, @RequestMapping

Correct!
These are the three core annotations composing @SpringBootApplication.


Q4. What is the purpose of @ConfigurationProperties?
Execute database queries
Bind related external properties to a type-safe Java object
Create REST endpoints
Enable AOP

Correct!
It binds a group of external configuration properties to a Java object, making configuration easier to maintain and validate.


Q5. With @Configuration(proxyBeanMethods = false), what happens when one @Bean method directly calls another @Bean method?
Spring always intercepts the call and returns the managed singleton
It behaves as a normal Java method call and may create another object
The application always fails to start
Spring automatically changes it to @Primary

Incorrect – Correct answer: It behaves as a normal Java method call and may create another object
Lite configuration does not intercept direct @Bean method calls. Prefer method-parameter injection to obtain the managed dependency.

Your score: 4/5
===============================================================================================
Next topic: Topic 6 – Spring Boot Auto-Configuration.

This is where we'll understand how Spring Boot automatically configures DataSource, DispatcherServlet, Jackson, embedded Tomcat and other components without manually defining everything.

Send me your quiz answers and coding exercise. I'll review them like a senior Java engineer before we move ahead.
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