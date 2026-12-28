===============================================================================================
Spring Boot Training – Topic 1: IoC (Inversion of Control)
===============================================================================================
Let's restart from the first topic and build your Spring Boot knowledge systematically.

We'll use Java 17 + Spring Boot 4.1.x + IntelliJ IDEA and your existing Contact Management System throughout the training.

I won't rush through multiple topics. We'll understand each concept, see how it works internally, implement it, and then move forward.
===============================================================================================
1. What is IoC?
IoC stands for Inversion of Control.

In simple words:
Instead of a developer creating and managing objects, the Spring Framework takes responsibility for creating, managing and providing those objects.

Let's understand why we need this.
===============================================================================================
2. First, understand the problem without Spring
Imagine you are developing a Contact Management application.

You have three classes:
- ContactController
- ContactService
- ContactRepository

The dependency flow is:
	ContactController
	ContactService
	ContactRepository
Controller depends on Service; Service depends on Repository.
===============================================================================================
Without Spring, you would create objects manually.

ContactRepository.java

public class ContactRepository {
    public void save() {
        System.out.println("Saving contact to database");
    }
}

ContactService.java
public class ContactService {

    private ContactRepository repository;

    public ContactService() {
        this.repository = new ContactRepository();
    }

    public void createContact() {
        repository.save();
    }
}

ContactController.java
public class ContactController {

    private ContactService service;

    public ContactController() {
        this.service = new ContactService();
    }

    public void create() {
        service.createContact();
    }
}

Main.java
public class Main {

    public static void main(String[] args) {

        ContactController controller =
                new ContactController();

        controller.create();
    }
}

This works perfectly. But there is a problem.

3. What is the problem here?
Suppose your application grows.

Today, your ContactService uses ContactRepository.

Tomorrow, you want to use MongoContactRepository instead of ContactRepository.

You must modify the ContactService code.
this.repository = new MongoContactRepository();


Similarly, if you want to introduce logging, caching or a different implementation, your classes become tightly coupled.

This is called tight coupling.
Problems with manual object creation
1. Classes are tightly coupled.
2. Changing implementations requires code modifications.
3. Unit testing becomes difficult.
4. Object creation and business logic are mixed.
5. Managing object lifecycles becomes complicated.
This is where IoC comes into the picture.
===============================================================================================
4. How does Spring solve this problem?
Spring introduces an IoC Container.

The IoC container takes responsibility for:
- Creating objects.
- Managing objects.
- Connecting dependent objects.
- Providing objects whenever required.
Instead of writing new ContactService(), you ask Spring to provide the required dependency.

Let's implement this.
===============================================================================================
Step 1: Create a Repository interface
ContactRepository.java

public interface ContactRepository {

    void save();
}
===============================================================================================
Step 2: Create an implementation
PostgresContactRepository.java

@Repository
public class PostgresContactRepository
        implements ContactRepository {

    @Override
    public void save() {
        System.out.println("Saving contact in PostgreSQL");
    }
}

Notice that we have used @Repository.

This tells Spring that this class should be registered as a Spring-managed component.
===============================================================================================
Step 3: Create the Service
ContactService.java

@Service
public class ContactService {

    private final ContactRepository repository;

    public ContactService(ContactRepository repository) {
        this.repository = repository;
    }

    public void createContact() {

        System.out.println("ContactService executing");

        repository.save();
    }
}

Look carefully at this line:
public ContactService(ContactRepository repository)

We are not creating the repository using new.

We are asking Spring to provide an implementation of ContactRepository.

Spring finds PostgresContactRepository and injects it.
===============================================================================================
Step 4: Create the Controller
ContactController.java

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping("/create")
    public String createContact() {

        contactService.createContact();

        return "Contact created successfully";
    }
}

Again, notice:
public ContactController(ContactService contactService)

We are not creating the service manually.

Spring provides it.
===============================================================================================
Step 5: Start the Spring Boot application
Your main class:

@SpringBootApplication
public class ContactManagerApplication {

    public static void main(String[] args) {

        SpringApplication.run(
            ContactManagerApplication.class, args
        );
    }
}

When this application starts, Spring Boot creates the IoC container and discovers the components within its component-scan scope.

It creates the objects and connects their dependencies.
===============================================================================================
5. Understand what happens internally

![alt text](Spring-IoC-Container.png)

When you call:
GET http://localhost:8081/api/contacts/create

The execution flow is:
1. Spring MVC receives the HTTP request.
2. ContactController handles the request.
3. ContactController calls ContactService.
4. ContactService calls ContactRepository.
5. PostgresContactRepository executes the save operation.

Console output:
ContactService executing
Saving contact in PostgreSQL

The important point: None of these classes manually creates its dependencies using new. Spring manages the object creation and wiring.
===============================================================================================
6. What exactly is Inversion of Control?
Let's compare both approaches.
Without IoC
Developer controls object creation

ContactController

new ContactService()

ContactService

new ContactRepository()

With IoC
Spring controls object creation

Spring IoC Container

Creates and connects dependencies

ContactController → ContactService → ContactRepository

The control of object creation and dependency management has moved from your application code to the Spring Framework.

That's why it is called Inversion of Control.
===============================================================================================
7. IoC vs DI – What is the difference?
This is a very important interview question.

IoC														DI
Inversion of Control									Dependency Injection
A design principle										A technique/pattern
Transfers control to the framework/container			Supplies required dependencies to objects
Spring IoC container implements this principle			Spring uses DI to connect objects

Here:
1. IoC: Spring takes control of creating and managing ContactService.
2. DI: Spring injects the required ContactRepository into its constructor.

Think of it this way:
- IoC: Spring takes control of object management.
- DI: Spring injects the required objects into other objects.
DI is one of the ways Spring implements IoC.
===============================================================================================
8. Important annotations used in IoC
Annotation					Purpose
@Component					Registers a class as a Spring bean
@Service					Registers a service-layer bean
@Repository					Registers a repository-layer bean
@Controller					Registers an MVC controller
@RestController				Registers a REST controller
@Autowired					Requests dependency injection
@SpringBootApplication		Enables Boot configuration and component scanning

Senior-level note: Constructor injection is generally preferred over field injection. If a class has only one constructor, Spring does not require @Autowired on that constructor.
===============================================================================================
9. When do we use IoC in real-world applications?
Imagine tomorrow you want to replace PostgreSQL with MongoDB.

You can create another implementation:

@Repository
public class MongoContactRepository
        implements ContactRepository {

    @Override
    public void save() {
        System.out.println("Saving contact in MongoDB");
    }
}
===============================================================================================
Your ContactService doesn't need to change.

However, if both implementations are registered simultaneously, Spring needs help deciding which one to inject. You can use @Primary, @Qualifier, or conditional configuration.

This is one of the major benefits of programming against interfaces rather than concrete implementations.
===============================================================================================
10. What you should remember from Topic 1
1. IoC means transferring control of object management to Spring.
2. ApplicationContext is the commonly used Spring IoC container.
3. Spring creates and manages beans.
4. Spring injects dependencies automatically.
5. Constructor injection is generally preferred.
6. IoC helps achieve loose coupling and easier testing.
7. DI is a technique used to implement IoC.
===============================================================================================
Next: Topic 2 – Dependency Injection (DI)
We'll go deeper into:
- Constructor Injection
- Setter Injection
- Field Injection
- @Autowired
- @Qualifier
- @Primary
- What happens when multiple implementations exist?
- How Spring resolves dependencies internally.
One important distinction: We have understood why Spring manages objects. In Topic 2, we'll understand exactly how Spring supplies one object to another, and which injection approach to use in production applications.
===============================================================================================
Great! Let's continue with Topic 1 – IoC (Inversion of Control).

We’ll complete the quiz and practical exercise first. Once you've understood IoC, we'll move to Topic 2 – Dependency Injection (DI).
Part 1: IoC quiz
Answer these five questions. Try without looking at the previous explanation.
Your IoC knowledge check
5/5 answered

Q1. What is the primary responsibility of Spring's ApplicationContext?
Execute SQL queries
Create and manage Spring Beans and their dependencies
Handle HTTP requests only
Compile Java classes

Correct

Q2. What is the main benefit of IoC?
Reduced coupling between classes
Faster SQL queries
Automatic database creation
Elimination of interfaces

Correct

Q3. Can Spring detect a class annotated with @Service during component scanning?
True
False

Correct

Q4. Which responsibilities belong to the IoC container? Select all that apply.

Select all correct answers.
[x] Create and manage beans
[x] Inject dependencies
[x] Coordinate bean lifecycle callbacks
[ ] Execute SQL queries directly
Correct

Q5. With Spring IoC, developers must manually create every dependency using new.
True
False

Correct

Submit answersReset
Score: 5/5
===============================================================================================
Part 2: Practical coding exercise
Build this small flow in your Contact Management project:
ContactController
       |
       v
ContactService
       |
       v
ContactRepository (interface)
       |
       v
PostgresContactRepository


Requirements:
1. Create ContactRepository interface with a save() method.
2. Create PostgresContactRepository implementing that interface and annotate it with @Repository.
3. Create ContactService annotated with @Service. Inject ContactRepository through its constructor.
4. Create ContactController annotated with @RestController. Inject ContactService.
5. Expose GET /api/contacts/create.
6. Do not use new to create Spring-managed dependencies.
Expected console output:
ContactService executing
Saving contact in PostgreSQL


Bonus challenge: Add MongoContactRepository as another implementation. Make Spring select one implementation using @Primary or @Qualifier, without changing ContactService.

Send me your five quiz answers and your Java code (or your attempt). I'll review it, explain any mistakes, and then we'll proceed to Dependency Injection.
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