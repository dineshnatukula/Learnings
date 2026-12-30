===============================================================================================
Topic 11 – Spring Data JPA and Hibernate
Roadmap: Persistence layer · Java 17 · Spring Boot · PostgreSQL · Contact Management project
===============================================================================================
1. Why do we need JPA and Hibernate?
Imagine your Contact Management application needs to save this contact:

Contact contact = new Contact();
contact.setFirstName("Dinesh");
contact.setLastName("Natukula");
contact.setEmail("dinesh@example.com");

Your Java application works with objects, but PostgreSQL stores data in tables.

Without ORM, you would typically write SQL and manually map the returned rows into Java objects.

For example:

INSERT INTO contact (first_name, last_name, email)
VALUES ('Dinesh', 'Natukula', 'dinesh@example.com');

And when retrieving data, you would need to map database columns to Java fields.

ORM (Object-Relational Mapping) reduces this manual work by mapping Java objects to relational database tables.

![alt text](ORM.png)

For example:
Java					PostgreSQL
Contact class			contact table
firstName field			first_name column
lastName field			last_name column
email field				email column
Contact object			Database row

The ORM framework handles much of the SQL generation and object mapping.
===============================================================================================
2. JPA vs Hibernate vs Spring Data JPA
This is a very important interview question.

JPA – Jakarta Persistence
Specification
Defines the standard APIs and rules for mapping Java objects to relational databases.

Hibernate
Implementation
Implements the JPA specification. It performs ORM operations and generates SQL.

Spring Data JPA
Spring abstraction
Simplifies database access through repository interfaces, derived queries and integration with JPA.

Think of it this way:
- JPA defines what the standard should provide.
- Hibernate provides the actual ORM implementation.
- Spring Data JPA makes using that implementation easier.

Interview answer: JPA is a specification, Hibernate is a JPA provider, and Spring Data JPA is an abstraction built on top of JPA that simplifies repository development.
===============================================================================================
3. How does Spring Data JPA work internally?
Let's understand the complete request flow.

1
ContactController
Receives the HTTP request

2
ContactService
Executes business logic

3
ContactRepository
Spring Data creates a repository proxy

4
EntityManager
Manages entity persistence operations

5
Hibernate
Generates and executes SQL through JDBC

6
PostgreSQL
Stores or retrieves the records

One important detail: ContactRepository is an interface. You don't normally implement all its CRUD methods yourself.

Spring Data JPA creates a proxy implementation at runtime.

For example:
public interface ContactRepository
    extends JpaRepository<Contact, Long> {
}

You immediately get methods such as:
save(contact);
findById(1L);
findAll();
deleteById(1L);
existsById(1L);
count();

No manual implementation is required for these standard operations.
===============================================================================================
4. Add the dependencies
Your existing Contact Management project already uses Spring Data JPA and PostgreSQL. The key dependencies are:

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>

Spring Boot manages compatible dependency versions through its dependency management.
===============================================================================================
5. What is an Entity?
An Entity is a Java class mapped to a database table.

Let's create our Contact entity.

package com.example.contactmanager.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "contact", schema = "contactmgr")
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "email", unique = true)
    private String email;

    @Column(name = "active")
    private boolean active;

    protected Contact() {
        // Required by JPA
    }

    public Contact(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.active = true;
    }

    // Getters and setters
}
===============================================================================================
Let's understand the annotations.

Annotation		Purpose
@Entity			Marks the class as a JPA entity
@Table			Specifies the database table
@Id				Defines the primary key
@GeneratedValue	Defines ID generation strategy
@Column			Maps a field to a database column
@Transient		Excludes a field from persistence
@Version		Supports optimistic locking

Why is the no-argument constructor required?

JPA providers such as Hibernate need a no-argument constructor to instantiate entities when loading them from the database. It can be protected or public.
Understanding ID generation
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

This means the database generates the ID, typically using an identity/auto-increment column.

Other strategies include:
- SEQUENCE – uses a database sequence.
- TABLE – uses a separate table to manage ID values.
- AUTO – lets the persistence provider choose a strategy.
For PostgreSQL, IDENTITY and SEQUENCE are both common choices, depending on the table design.
===============================================================================================
6. Entity vs DTO – why should we separate them?
This is important for clean architecture.

Entity: represents database structure.
DTO: represents data exchanged through your API.

For example:
public record ContactRequest(
    String firstName,
    String lastName,
    String email
) {}

public record ContactResponse(
    Long id,
    String firstName,
    String lastName,
    String email,
    boolean active
) {}

Your controller should return ContactResponse, not expose the JPA entity directly.

Why?
1. Database structure and API structure can evolve independently.
2. You avoid exposing internal persistence details.
3. You control which fields are returned.
4. You reduce problems involving lazy-loaded relationships and JSON serialization.
===============================================================================================
7. JpaRepository – the most important interface

Let's create our repository.

package com.example.contactmanager.repository;

import com.example.contactmanager.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository
        extends JpaRepository<Contact, Long> {

}

Here:
- Contact is the Entity type.
- Long is the primary-key type.

Spring Data JPA provides standard CRUD functionality.

Derived query methods

This is one of the most useful Spring Data JPA features.

You can create database queries simply by defining method names.

public interface ContactRepository
        extends JpaRepository<Contact, Long> {
    List<Contact> findByFirstName(String firstName);
    Optional<Contact> findByEmail(String email);
    List<Contact> findByCategory(String category);
    boolean existsByEmail(String email);
    List<Contact> findByFirstNameContainingIgnoreCase(String name);
}

Hibernate/Spring Data JPA derives the query from the method name.

For example:
findByEmail("dinesh@example.com");

Conceptually results in SQL similar to:

SELECT *
FROM contact
WHERE email = 'dinesh@example.com';

The actual generated SQL and parameter binding depend on the mapping and provider.
JPQL vs Native SQL

You can also write queries explicitly.

JPQL – Java Persistence Query Language

JPQL works with entity names and Java property names, not database table and column names.
@Query("""
    SELECT c
    FROM Contact c
    WHERE c.active = true
""")
List<Contact> findActiveContacts();

Native SQL

Native SQL works directly with database tables and columns.
@Query(
    value = """
        SELECT *
        FROM contact
        WHERE active = true
    """,
    nativeQuery = true
)
List<Contact> findActiveContactsNative();


Derived query			JPQL						Native SQL
Method-name based		Entity-based query			Database SQL
Simple queries			Complex entity queries		Database-specific queries
Less code				More control				Full SQL control
===============================================================================================
8. How does the Service layer use the repository?
@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactResponse getContact(Long id) {

        Contact contact = contactRepository.findById(id)
            .orElseThrow(() ->
                new ContactNotFoundException(
                    "Contact not found: " + id
                )
            );

        return new ContactResponse(
            contact.getId(),
            contact.getFirstName(),
            contact.getLastName(),
            contact.getEmail(),
            contact.isActive()
        );
    }
}

@RequiredArgsConstructor is from Lombok. It generates a constructor for the final field, allowing Spring to inject the repository through constructor injection.

Notice that we don't write SQL here. The repository and JPA provider handle persistence.
===============================================================================================
9. What is Persistence Context?
This is one of the most important Hibernate concepts for senior-level interviews.

A Persistence Context is an environment in which Hibernate tracks the state of entity objects.

Think of it as a tracking area maintained by the EntityManager.

An entity can be in one of four states:
1. Transient
New Java object
Contact c = new Contact();

Not associated with the persistence context and not stored in the database.

2. Managed
Tracked by Hibernate
Contact c = entityManager.find(Contact.class, 1L);

Hibernate tracks changes to this object.

3. Detached
No longer tracked
entityManager.detach(c);

Changes made to the object are not automatically synchronized with the database.

4. Removed
Scheduled for deletion
entityManager.remove(c);

The entity is marked for deletion, normally executed when changes are flushed.

What is Dirty Checking?
Suppose you want to update a contact's first name.
@Transactional
public void updateFirstName(Long id, String name) {

    Contact contact = contactRepository.findById(id)
        .orElseThrow();

    contact.setFirstName(name);
}

Notice something interesting.

We didn't call:
contactRepository.save(contact);

Why can this still work?

Because:
1. findById() retrieves the entity into the persistence context.
2. Hibernate tracks the managed entity.
3. You modify its first name.
4. At flush time, Hibernate detects the change.
5. Hibernate generates an UPDATE SQL statement.
6. The transaction commits.

This mechanism is called Dirty Checking.
Dirty Checking flow
1. Load Contact from PostgreSQL.
2. Hibernate keeps track of its original state.
3. Java code changes firstName.
4. Hibernate detects the changed property.
5. UPDATE SQL is generated during flush.

Important: Dirty checking applies to managed entities. It does not automatically persist changes to detached objects.

Also, save() is not always an INSERT. Spring Data JPA generally delegates to persist() for a new entity and merge() for an entity it considers existing. The actual determination depends on entity state detection and configuration.

Remember these three terms:
- Dirty checking = Detecting changes.
- Flush = Sending SQL to the database.
- Commit = Making the transaction permanent.
===============================================================================================
10. What is EntityManager?
EntityManager is a core JPA interface.

It manages entities and their persistence context.

Some important methods:
Method			Purpose
persist()		Makes a new entity managed
find()			Retrieves an entity by primary key
merge()			Copies detached entity state into a managed entity
remove()		Marks a managed entity for deletion
detach()		Removes an entity from tracking
flush()			Synchronizes pending changes with the database
clear()			Detaches all managed entities

Example:
@PersistenceContext
private EntityManager entityManager;

Spring Data JPA repositories use JPA infrastructure and an EntityManager behind the scenes.
===============================================================================================
11. Entity Relationships
Real-world applications have relationships between tables.

For example, a Contact can have multiple addresses.

![alt text](JPA-Hibernate-ER.png)

Common relationship annotations:
Relationship		Meaning							Example
@OneToOne			One record to one record		User and Profile
@OneToMany			One record to many records		Contact and Addresses
@ManyToOne			Many records to one record		Addresses and Contact
@ManyToMany			Many records to many records	Students and Courses
===============================================================================================
Example: Contact and Address

Contact entity

@Entity
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;

    @OneToMany(
        mappedBy = "contact",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<Address> addresses = new ArrayList<>();

    protected Contact() {
    }
}


Address entity
@Entity
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String city;

    private String state;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_id")
    private Contact contact;

    protected Address() {
    }
}


What does mappedBy = "contact" mean?

It means the Address entity owns the relationship through its contact field.

The foreign key contact_id is stored in the address table.

Important interview concept: Owning side
- Owning side controls the relationship's foreign-key mapping.
- In this example, Address is the owning side.
- Contact is the inverse side.
- mappedBy identifies the field on the owning side.

When adding an address, keep both Java sides consistent:
public void addAddress(Address address) {
    addresses.add(address);
    address.setContact(this);
}


What is Cascade?
Cascade determines whether certain operations on one entity propagate to associated entities.

For example:
cascade = CascadeType.ALL


Includes:
- PERSIST
- MERGE
- REMOVE
- REFRESH
- DETACH

Use cascade carefully. Deleting a contact with CascadeType.REMOVE may also delete its associated addresses.

orphanRemoval = true means removing a child from the relationship can cause that child to be deleted when the persistence context is flushed.
===============================================================================================
12. LAZY vs EAGER Fetching
This is a frequently asked interview question.

Suppose a Contact has 100 associated addresses.

When you retrieve a Contact, should Hibernate immediately retrieve all addresses?

Not necessarily.

EAGER: fetch the association as part of the entity-loading requirement.

LAZY: defer loading the association until it is accessed.
Relationship	Default fetching
@OneToOne		EAGER
@ManyToOne		EAGER
@OneToMany		LAZY
@ManyToMany		LAZY

Example:
@OneToMany(fetch = FetchType.LAZY)
private List<Address> addresses;

The addresses are not necessarily loaded when the Contact is retrieved. They may be fetched when the collection is accessed.

My recommendation: Prefer LAZY associations and explicitly fetch what the use case needs.

Why?
- Avoid retrieving unnecessary records.
- Reduce database traffic.
- Reduce memory consumption.
- Improve performance for larger applications.
One caution: accessing a lazy association after its persistence context has closed can cause LazyInitializationException.
===============================================================================================
13. What is the N+1 Query Problem?
This is particularly important for senior-level interviews.

Imagine you retrieve 100 contacts, and each contact has addresses.

Your code:
List<Contact> contacts = contactRepository.findAll();

for (Contact contact : contacts) {
    System.out.println(contact.getAddresses().size());
}


What could happen?
- Query 1: Retrieve all 100 contacts.
- Query 2: Retrieve addresses for contact 1.
- Query 3: Retrieve addresses for contact 2.
- ...
- Query 101: Retrieve addresses for contact 100.
N+1 problem
One query retrieves the parent records, and another query is executed for each parent.
How can we solve it?
Option 1: JPQL JOIN FETCH
@Query("""
    SELECT DISTINCT c
    FROM Contact c
    LEFT JOIN FETCH c.addresses
""")
List<Contact> findAllWithAddresses();

This fetches the contacts and their addresses together in a query.

Option 2: EntityGraph
@EntityGraph(attributePaths = {"addresses"})
List<Contact> findAll();

This tells Spring Data JPA to fetch the specified association for this repository method.

Option 3: DTO projection

Retrieve only the fields required by the API instead of loading complete entity graphs.

Option 4: Batch fetching

Hibernate can load collections in batches instead of issuing one query per parent.

Note: Fetch joins involving multiple collections can produce duplicate rows or large result sets. Choose the fetching strategy based on the actual use case.
===============================================================================================
14. First-Level Cache vs Second-Level Cache
Hibernate supports caching at different levels.
Feature			First-level cache				Second-level cache
Scope			Persistence context				Shared across persistence contexts
Default			Enabled							Not enabled by default
Lifetime		Persistence-context lifetime	Provider/configuration dependent
Managed by		EntityManager					Hibernate cache provider

First-level cache example
Contact c1 = entityManager.find(Contact.class, 1L);
Contact c2 = entityManager.find(Contact.class, 1L);

Within the same persistence context, Hibernate can return the same managed entity without issuing another SELECT.


Second-level cache
Can share cached entity data between different persistence contexts when configured with a supported cache provider.

Don't confuse Hibernate's second-level cache with Spring's @Cacheable. They are separate caching mechanisms.
===============================================================================================
15. Real-world Contact Management scenarios
Scenario								Suitable JPA feature
Create a contact						save()
Retrieve by ID							findById()
Search by email							findByEmail()
Check duplicate email					existsByEmail()
Update a managed contact				Dirty checking
Delete a contact						deleteById()
Load contact with addresses				Fetch join / EntityGraph
Prevent concurrent update conflicts		@Version

Bonus: Optimistic locking
Suppose two users open the same contact.

Both read the current data. User A updates it, and then User B attempts to save an outdated version.

Optimistic locking helps detect this conflict.
@Version
private Long version;

Hibernate uses the version field when updating the row. If another transaction has already changed the version, the stale update fails with an optimistic-locking exception.

We'll explore transaction boundaries, propagation and isolation in the next lesson.
===============================================================================================
16. Interview questions
Try answering these without looking at the lesson.
1. What is the difference between JPA, Hibernate and Spring Data JPA?
2. What is the Persistence Context?
3. What is Dirty Checking? Does it require calling save()?
4. What is the difference between persist() and merge()?
5. What is the difference between LAZY and EAGER fetching?
6. Explain the N+1 query problem and two ways to solve it.
7. What is the difference between first-level and second-level cache?
8. What is the owning side of an entity relationship?
9. What does mappedBy do?
10. How does @Version prevent lost updates?
===============================================================================================
17. Five-question quiz
Select your answers and submit them. I'll provide feedback for each question, including the correct answer and explanation.
Topic 11 quiz
5/5 answered

Q1. What is Hibernate?
A database
A JPA implementation
A Spring MVC controller
A JDBC driver

Correct
Hibernate is an ORM framework and a common implementation of the JPA specification.


Q2. What is the Persistence Context?
A database schema
An HTTP session
An environment that tracks managed entities
A connection pool

Correct
The persistence context tracks managed entities and their changes.


Q3. What is Dirty Checking?
Automatically detecting changes to managed entities
Deleting duplicate database rows
Validating DTO fields
Checking database connectivity

Correct
Hibernate detects modifications to managed entities and synchronizes them during flush.


Q4. What is the N+1 query problem?
One query for every database table
A query that always fails
One query plus additional queries for each parent record
A database connection timeout

Correct
It occurs when loading parent records triggers additional queries for each associated record.


Q5. What does mappedBy indicate?
The primary key column
The inverse side of a relationship
The database username
The fetch size

Correct
mappedBy identifies the relationship field on the owning side.


5/5
Your quiz score
===============================================================================================
18. Practical coding exercise
Hands-on exercise
Implement the following in your existing Contact Management project.

Task 1 – Entity

Create a Contact entity with:
- id
- firstName
- lastName
- email
- category
- active
- version
Use the appropriate JPA annotations.

Task 2 – Repository

Create ContactRepository extending JpaRepository.

Implement these derived query methods:
Optional<Contact> findByEmail(String email);

boolean existsByEmail(String email);

List<Contact> findByCategory(String category);

List<Contact> findByFirstNameContainingIgnoreCase(String name);


Task 3 – Service

Implement:
- Create contact.
- Find contact by ID.
- Find contact by email.
- Update contact's first name.
- Delete contact.
Use orElseThrow() when a contact is not found.

Task 4 – Understand Hibernate

Enable SQL logging in application.properties:
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true


Observe the SQL generated when you create, retrieve and update a contact.

Task 5 – Think like a senior engineer

Answer these:
1. Why might save() not be required after modifying a managed entity?
2. What happens if you access a LAZY collection after the transaction has ended?
3. How would you investigate an N+1 query problem in production?
===============================================================================================
Next lesson: Topic 12 – Spring Transaction Management

We'll cover @Transactional, ACID, transaction propagation, isolation levels, rollback rules, rollback-only behaviour, proxy internals and real-world transaction failures.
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