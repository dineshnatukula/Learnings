===============================================================================================
Topic 2: Dependency Injection (DI)
===============================================================================================
1. What is Dependency Injection?
Dependency Injection is a design technique in which a class receives the objects it depends on from an external source instead of creating those objects itself.

Let's understand with your Contact Management application.

Without Dependency Injection:

public class ContactService {

    private ContactRepository repository =
            new PostgresContactRepository();

}
===============================================================================================
Problems:
- ContactService creates its own dependency.
- It is tightly coupled to PostgresContactRepository.
- Switching to MongoDB requires changing the service.
- Unit testing becomes harder.
With Dependency Injection:
===============================================================================================
@Service
public class ContactService {

    private final ContactRepository repository;

    public ContactService(ContactRepository repository) {
        this.repository = repository;
    }
}

Now Spring provides the required repository implementation.
===============================================================================================
2. Why do we need DI?
Without DI								With DI
Class creates dependencies				Dependencies are provided
Tight coupling							Loose coupling
Difficult to mock						Easy to mock
Harder to replace implementations		Easier to replace implementations
Manual object management				Spring manages beans
===============================================================================================
3. Types of Dependency Injection
Spring supports three commonly discussed forms:
1. Constructor Injection
2. Setter Injection
3. Field Injection
A. Constructor Injection (Recommended)
Dependencies are supplied through the class constructor.

@Service
public class ContactService {

    private final ContactRepository repository;

    public ContactService(ContactRepository repository) {
        this.repository = repository;
    }
}
===============================================================================================
How it works:
1. Spring scans and discovers ContactService.
2. Spring identifies its constructor.
3. Spring looks for a bean matching ContactRepository.
4. Spring creates or retrieves that bean.
5. Spring passes it into the constructor.

Advantages:
- Dependencies are mandatory.
- Supports final fields.
- Easy to write unit tests.
- Prevents partially initialized objects.
- Makes dependencies explicit.

Since Spring 4.3, if a class has only one constructor, @Autowired is not required.
===============================================================================================
B. Setter Injection
Dependencies are supplied through setter methods.

@Service
public class ContactService {

    private ContactRepository repository;

    @Autowired
    public void setRepository(ContactRepository repository) {
        this.repository = repository;
    }
}

Use when a dependency is optional or needs to be changed after object creation.

Disadvantage: The object can exist without its dependency being initialized.
===============================================================================================
C. Field Injection
Spring injects the dependency directly into a field.

@Service
public class ContactService {

    @Autowired
    private ContactRepository repository;
}

Although simple, this is generally discouraged in production code.

Why?
- Difficult to unit test without Spring.
- Cannot use final fields.
- Dependencies are less visible.
- Encourages hidden dependencies.
===============================================================================================
Constructor vs Setter vs Field
Feature						Constructor			Setter					Field
Recommended					Yes					Sometimes				No
Mandatory dependency		Excellent			Not enforced			Not enforced
Supports final				Yes					No						No
Easy unit testing			Yes					Yes						Difficult
Circular dependency issues	Detects at startup	Can sometimes resolve	Can sometimes resolve

My recommendation: Use constructor injection by default.
===============================================================================================
4. Internal working of Dependency Injection
Let's understand what Spring does internally.

Suppose you have these classes:

@Repository
public class PostgresContactRepository
        implements ContactRepository {

    public void save() {
        System.out.println("Saving contact in PostgreSQL");
    }
}

@Service
public class ContactService {

    private final ContactRepository repository;

    public ContactService(ContactRepository repository) {
        this.repository = repository;
    }

    public void createContact() {
        repository.save();
    }
}


Spring's simplified internal process:
1. Component Scanning

Finds @Repository and @Service classes

2. Bean Registration

Registers bean definitions in the ApplicationContext

3. Dependency Resolution

Finds a matching ContactRepository bean

4. Object Creation and Injection

Creates ContactService with its repository dependency

5. Bean Ready

ContactService is ready to use


An important distinction: Spring first registers bean definitions; actual bean instances are generally created during context initialization for singleton beans, although lazy initialization and other scopes can change the timing.

What happens if multiple implementations exist?
Imagine you have:

@Repository
public class PostgresContactRepository
        implements ContactRepository {
}

@Repository
public class MongoContactRepository
        implements ContactRepository {
}

Now Spring finds two beans of type ContactRepository.
It cannot automatically determine which one to inject.
You can resolve this using:

Option 1: @Primary

@Repository
@Primary
public class PostgresContactRepository
        implements ContactRepository {
}

Spring selects PostgreSQL by default when injecting this interface, unless a more specific selection is provided.

Option 2: @Qualifier
@Service
public class ContactService {

    private final ContactRepository repository;

    public ContactService(
            @Qualifier("mongoContactRepository")
            ContactRepository repository) {
        this.repository = repository;
    }
}

Here, Spring selects the Mongo implementation explicitly.
===============================================================================================
5. Real-world scenarios
Scenario												Suitable DI approach
ContactService always requires ContactRepository		Constructor
Notification service is optional						Setter
Different payment gateway implementations				Constructor + Qualifier
Unit testing ContactService								Constructor with mock dependency
Switch PostgreSQL to MongoDB							Interface-based constructor injection

Senior-level interview insight: DI works best when you depend on abstractions (interfaces) rather than concrete implementations. This follows the Dependency Inversion Principle (DIP) from SOLID.
===============================================================================================
6. Important DI annotations
Annotation				Purpose
@Autowired				Tells Spring to inject a dependency; often optional on a single constructor
@Qualifier				Selects a specific bean when multiple candidates exist
@Primary				Marks a preferred bean when multiple candidates exist
@Component				Registers a general-purpose Spring bean
@Service				Marks a service-layer bean
@Repository				Marks a persistence-layer bean
@Bean					Declares a bean through a configuration method

Remember: @Autowired does not create the dependency by itself. Spring resolves the dependency from its registered beans and injects it.
===============================================================================================
7. Important interview questions
Try answering these in your own words:
1. What is Dependency Injection, and how is it different from IoC?
2. Why is constructor injection preferred over field injection?
3. What happens if Spring finds two beans of the same interface?
4. What is the difference between @Primary and @Qualifier?
5. Can we perform dependency injection without @Autowired?
6. What is a circular dependency? How can constructor injection expose it?
Senior-level follow-up: If ContactService depends on ContactRepository, and ContactRepository also depends on ContactService, what happens during bean creation?
===============================================================================================
8. Practical coding exercise
Use your existing Contact Management project.

Objective: Implement dependency injection using constructor injection.

Create this structure:
contact
 ├── controller
 │    └── ContactController.java
 ├── service
 │    └── ContactService.java
 └── repository
      ├── ContactRepository.java
      └── PostgresContactRepository.java


Requirements:
1. Create ContactRepository interface with save() method.
2. Implement it in PostgresContactRepository.
3. Annotate the implementation with @Repository.
4. Create ContactService and inject the repository through its constructor.
5. Create ContactController and inject the service through its constructor.
6. Expose POST /api/contacts/create.
7. Do not use new for Spring-managed dependencies.
8. Return a suitable response from the endpoint.
Bonus:
- Add a MongoContactRepository.
- Use @Primary or @Qualifier to select the implementation.
- Explain what happens if neither annotation is used.
===============================================================================================



Dependency Injection – Quiz

1. A ContactService requires ContactRepository. Which approach is recommended for injecting this mandatory dependency?
   A. Manual object creation
   B. Static injection
   C. Field injection
   D. Constructor injection

2. Since Spring 4.3, @Autowired is optional when a Spring bean has exactly one constructor.
   True
   False

3. Two Spring beans implement ContactRepository. Which annotation marks one implementation as the default preferred candidate?
   A. @Primary
   B. @Repository
   C. @Component
   D. @Autowired

4. Which are valid advantages of constructor injection? Select all that apply.
   A. It makes unit testing with manually supplied mocks easier
   B. Dependencies are explicit in the constructor
   C. It automatically resolves every circular dependency
   D. Dependencies can be stored in final fields

5. @Qualifier can be used with constructor injection to specify which implementation of an interface Spring should inject.
   True
   False

Perfect score! You got all 5 questions right.

A ContactService requires ContactRepository. Which approach is recommended for injecting this mandatory dependency?

The constructor makes the dependency mandatory and supports final fields.





Since Spring 4.3, @Autowired is optional when a Spring bean has exactly one constructor.

Spring automatically uses the sole constructor to resolve and inject its dependencies.





Two Spring beans implement ContactRepository. Which annotation marks one implementation as the default preferred candidate?

@Primary gives that bean preference when multiple candidates match.





Which are valid advantages of constructor injection? Select all that apply.

It makes unit testing with manually supplied mocks easier, Dependencies are explicit in the constructor, Dependencies can be stored in final fields



@Qualifier can be used with constructor injection to specify which implementation of an interface Spring should inject.

@Qualifier identifies the intended bean among multiple matching candidates.
===============================================================================================
Our learning rule: We won't move to Topic 3 (AOP) until we've reviewed your DI quiz and practical exercise.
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