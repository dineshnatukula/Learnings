===============================================================================================
Topic 7 – Spring Boot Starters
===============================================================================================
1. What are Spring Boot Starters?
Imagine you're building your Contact Management application.

You need:
- REST APIs
- PostgreSQL connectivity
- JPA and Hibernate
- Spring Security
- Testing support
Without Spring Boot Starters, you would need to identify and add several individual dependencies, including compatible versions.

Spring Boot Starters are dependency bundles that simplify adding the libraries required for a particular functionality.

For example:
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>


By adding this starter, you get the dependencies needed for typical Spring MVC web development.

Think of a starter as a pre-packaged dependency collection.
===============================================================================================
2. Why do we need Starters?
Consider building a REST API without starters.

You may need to identify and manage dependencies for:
- Spring Web MVC
- Spring Core
- Spring Context
- Jackson
- Embedded Tomcat
- Logging libraries
You would also need to ensure that their versions work together.

With a starter, Spring Boot simplifies this process.
Without Spring Boot Starters
Add individual dependencies

Spring MVC + Jackson + Tomcat + Logging + compatible versions

With Spring Boot Starters
Add one starter

spring-boot-starter-web

Starter brings in the required dependency set.
===============================================================================================
3. Important Spring Boot Starters
Here are commonly used starters and where you might use them.
Starter									Purpose
spring-boot-starter-web					REST APIs and web applications
spring-boot-starter-data-jpa			JPA and Hibernate database integration
spring-boot-starter-jdbc				JDBC database access
spring-boot-starter-security			Authentication and authorization
spring-boot-starter-validation			Bean validation
spring-boot-starter-test				Unit and integration testing
spring-boot-starter-cache				Caching abstraction
spring-boot-starter-aop					Aspect-oriented programming
spring-boot-starter-actuator			Application monitoring
spring-boot-starter-batch				Batch processing
spring-boot-starter-websocket			WebSocket communication

The exact artifact availability and dependency composition can vary between Spring Boot releases.
===============================================================================================
4. Practical example – Contact Management
Let's say your application needs REST APIs, PostgreSQL and JPA.

Your Maven dependencies might look like this:
<dependencies>

    <!-- REST API -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- JPA and Hibernate -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>

    <!-- PostgreSQL driver -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- Testing -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>

</dependencies>


Notice something important:

The PostgreSQL driver is a separate dependency. The JPA starter provides JPA/Hibernate integration, but it does not itself provide the PostgreSQL JDBC driver.
===============================================================================================
5. What happens internally when you add a Starter?
This is where starters and auto-configuration work together.

Let's say you add:
<artifactId>spring-boot-starter-data-jpa</artifactId>

The simplified flow is:
1. Maven resolves the starter
   Maven downloads the starter and its transitive dependencies.

2. Required libraries become available
   Spring Data JPA, Hibernate and supporting libraries are added to the classpath.

3. Spring Boot detects available classes
   Auto-configuration checks the classpath and other conditions.

4. Matching configurations are applied
   Spring configures the relevant JPA infrastructure if the conditions are satisfied.

5. Beans are created
   Spring creates and manages the required infrastructure beans.

Remember this distinction:
- Starter: brings dependencies into your project.
- Auto-Configuration: configures infrastructure based on those dependencies and other conditions.
They work together, but they are not the same thing.
===============================================================================================
6. What is Spring Boot's Dependency Management?
Suppose your application needs Spring Data JPA.

You might wonder:

Which version of Spring Data JPA should I use?

Spring Boot provides dependency management through its BOM (Bill of Materials).

For example, the Spring Boot parent POM:
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.1.x</version>
    <relativePath/>
</parent>


Here, 4.1.x is a version placeholder; use the exact Spring Boot version configured in your project.

This parent provides dependency management so compatible dependency versions can be selected without specifying a version for every dependency.

You can also import the Spring Boot BOM directly when not using the parent POM.
Why is this useful?
Imagine you manually choose:
- Spring Framework version A
- Spring Data version B
- Hibernate version C
These versions might not be compatible.

Spring Boot's dependency management helps keep the dependency ecosystem aligned.
===============================================================================================
7. Can we create our own Starter?
Yes! This is an important advanced concept.

Suppose your organization has several microservices, and every service needs:
- Common logging configuration
- Standard exception handling
- Request correlation IDs
- Common security configuration
Instead of copying this code into every microservice, you can create a reusable custom starter.

For example:
company-common-starter
    |
    |-- CommonLogging
    |-- GlobalExceptionHandler
    |-- CorrelationIdFilter
    |-- SecurityConfiguration

Then another application simply adds the dependency:
<dependency>
    <groupId>com.company</groupId>
    <artifactId>company-common-starter</artifactId>
    <version>1.0.0</version>
</dependency>

The consuming application gets the shared functionality.

A production-quality custom starter commonly separates:
- An auto-configuration module containing the configuration.
- A starter module that brings together the required dependencies.

This is useful in microservice architectures.
===============================================================================================
8. Important interview questions
1. What is a Spring Boot Starter?
2. What is the difference between a starter and auto-configuration?
3. What is transitive dependency management?
4. What is the purpose of the Spring Boot BOM?
5. Can we create our own Spring Boot Starter?
6. What is the difference between spring-boot-starter-web and spring-boot-starter-data-jpa?
===============================================================================================
9. Five-question quiz
Spring Boot Starters Quiz

Q1. What is the primary purpose of a Spring Boot Starter?
To create Java objects automatically
To bundle related dependencies for a particular functionality
To replace Maven
To execute SQL queries

Correct
Correct answer: To bundle related dependencies for a particular functionality
A starter simplifies dependency management by grouping related dependencies.


Q2. What is the main difference between a Starter and Auto-Configuration?
Both do exactly the same thing
Starter configures beans; Auto-Configuration downloads dependencies
Starter brings dependencies; Auto-Configuration configures infrastructure
Auto-Configuration replaces the JVM

Correct
Correct answer: Starter brings dependencies; Auto-Configuration configures infrastructure
Starters provide dependencies. Auto-configuration uses available dependencies and conditions to configure beans.


Q3. Which starter is commonly used for Spring Data JPA and Hibernate integration?
spring-boot-starter-web
spring-boot-starter-data-jpa
spring-boot-starter-security
spring-boot-starter-test

Correct
Correct answer: spring-boot-starter-data-jpa
The Data JPA starter brings in Spring Data JPA and its persistence integration dependencies.


Q4. What is the purpose of Spring Boot's BOM?
To manage compatible dependency versions
To create database tables
To configure REST endpoints
To replace application.properties

Correct
Correct answer: To manage compatible dependency versions
The BOM provides centralized dependency version management.


Q5. Can an organization create a custom Spring Boot Starter for common functionality across microservices?
No, only Spring can create starters
Yes, by packaging reusable dependencies and auto-configuration
Only if all services use the same database
Only for testing

Correct
Correct answer: Yes, by packaging reusable dependencies and auto-configuration
Custom starters help standardize and reuse configuration and libraries across applications.


5/5
Your quiz score
===============================================================================================
10. Practical coding exercise
In your Contact Management project:

Task: Add Spring Security to your application using the appropriate starter.
1. Add spring-boot-starter-security to pom.xml.
2. Reload Maven dependencies.
3. Restart the application.
4. Try accessing GET /api/contacts.
5. Observe what happens when you access the endpoint without authentication.
6. Find the generated development password in the application logs.

Questions to investigate:
- Why did the endpoint become protected without writing a security configuration?
- Which dependency introduced this behavior?
- How does Spring Boot auto-configuration participate?
Don't worry about implementing custom authentication yet. That will be covered in our Spring Security lesson.

Next lesson: Topic 8 – Spring MVC and REST APIs, where we'll understand how an HTTP request travels through DispatcherServlet, Controller, Service and Repository.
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