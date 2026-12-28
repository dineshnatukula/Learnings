===============================================================================================
Topic 6 – Spring Boot Auto-Configuration
===============================================================================================
1. What is Auto-Configuration?
Imagine you are developing your Contact Management application.

You use:
- Spring Web to expose REST APIs.
- Spring Data JPA to communicate with PostgreSQL.
- Jackson to convert Java objects into JSON.
- Embedded Tomcat to run your application.
Without Spring Boot auto-configuration, you would need to manually configure many of these components.

Spring Boot Auto-Configuration automatically configures your application based on the dependencies available, existing beans, and configuration properties.

For example, you add Spring Web to your project. Spring Boot detects it and configures the web application infrastructure.
Without Auto-Configuration
Your application
- Manually configure DispatcherServlet
- Configure JSON conversion
- Configure embedded server
- Configure MVC infrastructure

With Spring Boot Auto-Configuration
Add Spring Boot dependencies
Spring Boot detects dependencies and conditions
Automatically configured
DispatcherServlet, JSON converters, embedded server, MVC infrastructure
===============================================================================================
2. How does Spring Boot know what to configure?
The key is this annotation:
@EnableAutoConfiguration


You normally don't need to add it separately because it is included in:
@SpringBootApplication
public class ContactManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(
            ContactManagerApplication.class, args
        );
    }
}


Remember, @SpringBootApplication combines:
1. @SpringBootConfiguration
2. @EnableAutoConfiguration
3. @ComponentScan
The second annotation enables auto-configuration.
===============================================================================================
3. How does auto-configuration work?
Spring Boot evaluates conditions before creating its auto-configured beans.

Let's understand this through some important annotations.
Annotation						Meaning
@ConditionalOnClass				Configure only if a particular class exists on the classpath.
@ConditionalOnMissingBean		Configure only if a particular bean doesn't already exist.
@ConditionalOnBean				Configure only if a particular bean already exists.
@ConditionalOnProperty			Configure only if a property has a specified value or exists.
@ConditionalOnWebApplication	Configure only if the application is a web application.

These conditions are the foundation of Spring Boot auto-configuration.
===============================================================================================
Example 1: @ConditionalOnClass
Suppose Spring Boot wants to configure Jackson JSON support.

Conceptually:
@Configuration
@ConditionalOnClass(ObjectMapper.class)
public class JacksonConfiguration {

    // Jackson-related configuration
}


Meaning:
- If ObjectMapper is available on the classpath, this configuration can be activated.
- If Jackson isn't available, this configuration won't be activated.
===============================================================================================
Example 2: @ConditionalOnMissingBean
This is particularly important.

Suppose Spring Boot provides a default ObjectMapper.

Conceptually:
@Bean
@ConditionalOnMissingBean
public ObjectMapper objectMapper() {
    return new ObjectMapper();
}


What happens?

Scenario A: You haven't defined an ObjectMapper

Spring Boot creates its default ObjectMapper.

Scenario B: You define your own ObjectMapper

Spring Boot detects your bean and backs off from creating its default one.

This is how Spring Boot allows customization without requiring you to disable all auto-configuration.
===============================================================================================
4. Practical example – Contact Management System
Let's consider your existing project.

You have these dependencies:
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>


And your application.properties contains:
server.port=8081

spring.datasource.url=jdbc:postgresql://localhost:6543/contactmgr
spring.datasource.username=postgres
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=validate


What does Spring Boot do?
Component										What Spring Boot configures
Spring Web										Spring MVC infrastructure
Embedded Tomcat									Application web server
Jackson											JSON serialization/deserialization support
Spring Data JPA									Repository infrastructure
PostgreSQL driver + datasource properties		Database connection configuration
Hibernate										JPA provider integration
You don't manually create every infrastructure object.

Important: Auto-configuration still depends on the required classes, dependencies, properties, and other conditions being present. For example, adding the PostgreSQL driver alone doesn't guarantee a successful database connection.
===============================================================================================
5. Can we override auto-configuration?
Yes. This is one of the most important concepts.

Suppose Spring Boot creates a default bean, but you want your own implementation.

You can define a custom bean:
@Configuration
public class CustomConfiguration {

    @Bean
    public ObjectMapper customObjectMapper() {
        return new ObjectMapper()
                .findAndRegisterModules();
    }
}

When the relevant auto-configuration backs off if an ObjectMapper bean already exists, your custom bean can take its place.

The general principle:

Your explicitly configured bean can override a conditional default provided by Spring Boot.

This is called the back-off mechanism.
===============================================================================================
6. Can we disable auto-configuration?
Yes.

For example:
@SpringBootApplication(
    exclude = {
        DataSourceAutoConfiguration.class
    }
)
public class ContactManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(
            ContactManagerApplication.class, args
        );
    }
}

This tells Spring Boot not to apply DataSourceAutoConfiguration.

You can also exclude auto-configurations using the spring.autoconfigure.exclude property.

Use exclusions carefully: disabling an auto-configuration may also disable infrastructure that other parts of your application depend on.
===============================================================================================
7. Internal working – What happens during startup?
This is important for senior-level interviews.

1. SpringApplication.run()   
   Application startup begins.

2. ApplicationContext creation   
   Spring creates the application context.

3. Configuration processing   
   Spring processes @SpringBootApplication and its imported configuration.

4. Auto-configuration discovery   
   Spring Boot discovers auto-configuration candidates using its metadata, including AutoConfiguration.imports.

5. Condition evaluation   
   Spring evaluates classpath, bean, property, and application-type conditions.

6. Bean registration and creation   
   Matching configuration contributes bean definitions. Spring then creates and wires the beans.

7. Application ready   
   Your Contact Management API is ready to serve requests.

A key internal class to know is:
AutoConfigurationImportSelector

It participates in importing auto-configuration candidates.

Spring Boot doesn't blindly create every possible bean. It selects configurations and evaluates their conditions.
===============================================================================================
8. How do you debug auto-configuration?
Sometimes your application doesn't create a bean you expected.

You can enable the condition evaluation report:
debug=true


When you restart the application, Spring Boot prints an auto-configuration condition report in the logs.

You can inspect:
- Positive matches – configurations whose conditions matched.
- Negative matches – configurations whose conditions didn't match.
- Exclusions – auto-configurations explicitly excluded.
With Spring Boot Actuator, you can also use the conditions endpoint:
management.endpoints.web.exposure.include=health,conditions


Then, if the endpoint is enabled and accessible:
GET http://localhost:8081/actuator/conditions


This is useful when debugging real-world applications.
===============================================================================================
9. Important interview questions
Try to explain these in your own words:
1. What is the difference between @Configuration and @EnableAutoConfiguration?
2. How does Spring Boot decide which auto-configuration to apply?
3. What is the purpose of @ConditionalOnMissingBean?
4. How can a developer override Spring Boot's default configuration?
5. What is AutoConfigurationImportSelector?
6. How can you debug why a particular auto-configuration didn't apply?
===============================================================================================
10. Five-question quiz
Answer these questions. After you submit, I'll provide inline feedback for each answer, including why it is correct or incorrect.

Auto-Configuration Quiz
5/5 answered

Q1. What is the primary purpose of Spring Boot Auto-Configuration?
To eliminate the need for Java classes
To automatically configure components based on dependencies, beans and properties
To replace the Spring IoC container
To automatically write business logic

Correct
Correct answer: To automatically configure components based on dependencies, beans and properties
Auto-configuration reduces manual infrastructure setup using conditions.


Q2. Which annotation makes an auto-configuration conditional on a class being available?
@ConditionalOnBean
@ConditionalOnProperty
@ConditionalOnClass
@ConditionalOnMissingBean

Incorrect
Correct answer: @ConditionalOnClass
@ConditionalOnClass checks whether a specified class is available on the classpath.


Q3. Spring Boot has a default bean guarded by @ConditionalOnMissingBean. You define a matching bean yourself. What normally happens?
Both beans are always created
Your bean is ignored
Spring Boot's default bean backs off
The application always fails

Incorrect
Correct answer: Spring Boot's default bean backs off
The condition no longer matches, so the default bean isn't contributed.


Q4. Which annotation enables Spring Boot auto-configuration?
@ComponentScan
@EnableAutoConfiguration
@Autowired
@Bean

Correct
Correct answer: @EnableAutoConfiguration
@EnableAutoConfiguration is included in @SpringBootApplication.


Q5. Which class participates in importing auto-configuration candidates?
DispatcherServlet
ApplicationRunner
AutoConfigurationImportSelector
BeanWrapper

Correct
Correct answer: AutoConfigurationImportSelector
AutoConfigurationImportSelector participates in selecting and importing auto-configuration candidates.


3/5
Your quiz score
===============================================================================================
11. Practical coding exercise
Let's apply this to your Contact Management project.

Objective: Create a custom bean that Spring Boot can use instead of a default implementation.
1. Create a class called ContactAuditService.
2. Register it using a @Bean method inside ContactConfig.
3. Make the bean conditional using @ConditionalOnMissingBean(ContactAuditService.class).
4. Inject it into ContactService using constructor injection.
5. Add a method called logContactCreation(String contactName) that prints a message.
6. Call it when a new contact is created.
Bonus challenge: Try defining your own ContactAuditService bean separately. Observe whether the conditional bean from ContactConfig is created.

When you're ready, submit your five quiz answers and your exercise code. I'll review them with inline feedback before we move to Topic 7 – Spring Boot Starters.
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