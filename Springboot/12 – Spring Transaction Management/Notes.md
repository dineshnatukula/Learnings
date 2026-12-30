===============================================================================================
Topic 12 – Spring Transaction Management
Java 17 · Spring Boot · Spring Data JPA · PostgreSQL · Contact Management project
===============================================================================================
1. What is a transaction?
A transaction is a group of database operations treated as one logical unit of work.

Let's take a real-world example.

Imagine your Contact Management application has two operations:
1. Create a new contact.
2. Create an audit record for that contact.
Both operations should succeed together.

What happens if the contact is created successfully, but the audit record insertion fails?

You might end up with a contact in the database without its corresponding audit record.

That may violate your business requirement.

We want both operations to succeed or both to fail.

This is where transactions come in.
Without a transaction
1. Contact INSERT
   Success
2. Audit INSERT
   Failure
3. Inconsistent data
   Contact exists, but audit record doesn't.
With a transaction
1. Contact INSERT succeeds.
2. Audit INSERT fails.
3. Rollback
   Both changes are undone.
===============================================================================================
2. ACID properties
Every database transaction is generally expected to follow four important properties.

A – Atomicity
All operations succeed together or fail together.
Example: Contact creation and audit insertion both succeed, or both roll back.

C – Consistency
A transaction moves the database from one valid state to another.
Example: Database constraints such as NOT NULL, UNIQUE and foreign keys remain satisfied.

I – Isolation
Concurrent transactions should not interfere in ways prohibited by the selected isolation level.
Example: Two users updating the same contact should not silently overwrite each other's changes.

D – Durability
Once committed, changes survive failures according to the database's durability guarantees.
Example: After a successful commit, restarting the application should not erase the committed contact.

These four properties are known as ACID.
===============================================================================================
3. What is @Transactional?
Spring provides the @Transactional annotation to manage transaction boundaries.

Instead of manually writing transaction begin, commit and rollback code, you can annotate a method.

Example:
@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepository contactRepository;
    private final ContactAuditRepository auditRepository;

    @Transactional
    public void createContact(Contact contact) {

        contactRepository.save(contact);

        ContactAudit audit = new ContactAudit(
            "CONTACT_CREATED",
            contact.getEmail()
        );

        auditRepository.save(audit);
    }
}

What happens internally?
1. The caller invokes createContact().
2. Spring's transaction infrastructure starts a transaction, if necessary.
3. The method executes.
4. Both repository operations participate in the transaction.
5. If the method completes successfully, Spring commits.
6. If an applicable exception escapes the method, Spring rolls back.
Important: By default, Spring rolls back for unchecked exceptions (RuntimeException and Error), but not for checked exceptions. We will examine this shortly.
===============================================================================================
4. How does @Transactional work internally?
This is especially important for senior-level interviews.

Remember our previous AOP lesson?

Spring commonly implements declarative transactions using proxies and an interceptor.

Transaction execution flow

Controller
	Calls ContactService

Spring Transaction Proxy
	Transaction interceptor
	Checks transaction attributes and starts or joins a transaction

ContactService target method
	Business logic and repository calls

Transaction Manager
	Commit or rollback

PostgreSQL
	Transaction changes become committed or are rolled back


The main components are:
Component						Responsibility
@Transactional					Declares transaction configuration
Transaction proxy				Intercepts method calls
TransactionInterceptor			Applies transaction behaviour
PlatformTransactionManager		Coordinates transaction operations
DataSourceTransactionManager	JDBC transaction management
JpaTransactionManager			JPA transaction management

For a Spring Data JPA application, Spring commonly uses JpaTransactionManager.
What happens when a transaction starts?
At a simplified level:
1. Spring checks whether a transaction already exists.
2. Based on propagation, it starts a new one or joins an existing one.
3. The transaction manager coordinates the database connection and transaction.
4. JPA/Hibernate participates using the associated EntityManager.
5. On success, changes are flushed and committed.
6. On rollback, database changes in that transaction are undone.
Hibernate may defer SQL execution until flush or commit. Therefore, calling save() does not necessarily mean the SQL has already been executed.
===============================================================================================
5. Where should we put @Transactional?
Consider this structure:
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


A good general practice is to put transaction boundaries in the Service layer.

Example:
@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepository contactRepository;

    @Transactional
    public ContactResponse createContact(ContactRequest request) {
        // Business logic
        // Save contact
        // Return response
    }

    @Transactional(readOnly = true)
    public ContactResponse getContact(Long id) {
        // Read contact
    }
}


Why the Service layer?

Because a business operation can involve multiple repository calls.

For example:
Create Contact
   |
   |-- Insert Contact
   |
   |-- Insert Contact Address
   |
   |-- Insert Audit Record
   |
   |-- Update Contact Statistics


Ideally, all database operations belonging to this business transaction are coordinated together.

One important nuance: Spring Data repository methods already have transaction configurations for many CRUD operations. A service-level transaction is useful when you need multiple operations to share one transaction boundary.
===============================================================================================
6. Transaction Propagation
This is one of the most important Spring transaction concepts.

Imagine:
- ContactService calls ContactAuditService.
- Both methods have @Transactional.
Should the audit service use the existing transaction or create a new transaction?

Propagation determines the behaviour.

Spring provides several propagation types.
6.1 REQUIRED – Default propagation
@Transactional(propagation = Propagation.REQUIRED)
public void createContact() {
}


Behaviour:
- If a transaction already exists, join it.
- If no transaction exists, create one.
Example:
ContactService
  |
  |-- Transaction T1 starts
  |
  |-- ContactRepository
  |
  |-- ContactAuditService
         |
         |-- Joins T1


Both services participate in the same transaction.
Default propagation
6.2 REQUIRES_NEW
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void saveAudit() {
}


Behaviour:
- Suspends the existing transaction, if any.
- Starts an independent transaction.
- Commits or rolls back independently.
- Resumes the original transaction afterward.
Example:
ContactService
  |
  |-- Transaction T1 starts
  |
  |-- Insert Contact
  |
  |-- ContactAuditService
         |
         |-- Suspend T1
         |-- Start T2
         |-- Insert Audit
         |-- Commit T2
         |-- Resume T1
  |
  |-- T1 continues


Real-world scenario: You want an audit record to remain saved even if the main business transaction later fails.

However, be careful: an independently committed audit record may describe an operation that ultimately failed.
6.3 SUPPORTS
@Transactional(propagation = Propagation.SUPPORTS)
public void readContact() {
}


- Joins an existing transaction if available.
- Otherwise executes without a transaction.
6.4 MANDATORY
@Transactional(propagation = Propagation.MANDATORY)
public void updateContact() {
}


- Must have an existing transaction.
- Throws an exception if no transaction exists.
Useful when a method must only be called inside a larger transaction.
6.5 NOT_SUPPORTED
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public void generateReport() {
}


- Suspends an existing transaction.
- Executes without a transaction.
6.6 NEVER
@Transactional(propagation = Propagation.NEVER)
public void process() {
}


- Must not execute within an existing transaction.
- Throws an exception if one exists.
6.7 NESTED
@Transactional(propagation = Propagation.NESTED)
public void updateContactAddress() {
}


- Uses a nested transaction when supported.
- Typically implemented using database savepoints.
- Can roll back to a savepoint without necessarily rolling back the outer transaction.
Support depends on the transaction manager and configuration. Do not assume it works identically with every JPA setup.
===============================================================================================
Propagation summary
Propagation			Existing transaction			No existing transaction
REQUIRED			Join							Create
REQUIRES_NEW		Suspend and create new			Create
SUPPORTS			Join							No transaction
MANDATORY			Join							Exception
NOT_SUPPORTED		Suspend							No transaction
NEVER				Exception						No transaction
NESTED				Nested/savepoint if supported	Usually behaves like REQUIRED
===============================================================================================
Interview tip: Understand REQUIRED and REQUIRES_NEW particularly well. They are commonly used in real-world applications.
===============================================================================================
7. Transaction Isolation Levels

Now imagine two users accessing the same contact simultaneously.

User A reads a contact.
User B updates that contact and commits.
User A reads it again.

Should User A see the old value or the updated value?

That depends partly on the transaction isolation level and the database's concurrency behaviour.

Spring supports these isolation levels:
7.1 READ_UNCOMMITTED
Allows reading uncommitted changes in databases that support it.
Potential problem: Dirty reads.

7.2 READ_COMMITTED
Only committed data can be read.
A transaction may see different committed values when reading the same row multiple times.
PostgreSQL uses READ COMMITTED by default.

7.3 REPEATABLE_READ
Repeated reads of the same rows within a transaction are protected from non-repeatable reads.
PostgreSQL's implementation also prevents phantom reads under its REPEATABLE READ isolation, using snapshot isolation.

7.4 SERIALIZABLE
Provides the strongest isolation level.
Concurrent transactions behave as if they were executed in a serial order, although some transactions may fail with serialization errors and need retry handling.

Isolation comparison
Isolation			Dirty reads						Non-repeatable reads	Phantom reads
READ_UNCOMMITTED	Possible in supporting DBs		Possible				Possible
READ_COMMITTED		Prevented						Possible				Possible
REPEATABLE_READ		Prevented						Prevented				DB-dependent
SERIALIZABLE		Prevented						Prevented				Prevented

PostgreSQL does not permit dirty reads even when READ UNCOMMITTED is requested; it treats that level as READ COMMITTED.

How to configure isolation
@Transactional(isolation = Isolation.REPEATABLE_READ)
public void processContacts() {
    // Business logic
}


Important: Isolation settings generally matter when a new transaction is created. If a method joins an existing transaction, the existing transaction's isolation level is normally retained.
===============================================================================================
8. Rollback behaviour – Checked vs Unchecked exceptions
This is a very common interview question.

Consider:
@Transactional
public void createContact() {

    contactRepository.save(contact);

    throw new RuntimeException("Something failed");
}


What happens?
Rollback by default
Spring rolls back by default for:
- RuntimeException
- Subclasses of RuntimeException
- Error
But consider this:
@Transactional
public void createContact() throws Exception {

    contactRepository.save(contact);

    throw new Exception("Something failed");
}


A checked exception does not cause rollback by default.
Commit by default, if no other rollback-only condition exists
This surprises many developers.
How to roll back for checked exceptions?
Use rollbackFor.
@Transactional(rollbackFor = Exception.class)
public void createContact() throws Exception {

    contactRepository.save(contact);

    throw new Exception("Something failed");
}


You can also configure exceptions that should not trigger rollback:
@Transactional(
    rollbackFor = Exception.class,
    noRollbackFor = ContactAlreadyExistsException.class
)
public void createContact() throws Exception {
}


The exact exception matching and rollback rules matter when multiple rules apply.
===============================================================================================
9. Important: Self-invocation problem
Remember our AOP lesson?

Spring commonly uses proxies to implement @Transactional.

Consider:
@Service
public class ContactService {

    public void processContact() {
        saveContact();
    }

    @Transactional
    public void saveContact() {
        // Database operations
    }
}


You might expect saveContact() to start a transaction.

But there is a problem.

processContact() calls saveContact() directly on the same object.

It does not go through the Spring proxy.

Therefore, the transactional advice is not applied through the usual proxy mechanism.
What happens?
External caller
Spring proxy
processContact()

Direct internal method call – bypasses proxy

saveContact()

Transactional advice not applied by this call


Recommended solution
Move the transactional method into a separate Spring-managed service.
@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactPersistenceService persistenceService;

    public void processContact() {
        persistenceService.saveContact();
    }
}


@Service
public class ContactPersistenceService {

    @Transactional
    public void saveContact() {
        // Database operations
    }
}


Now the call goes through the other service's Spring proxy.
===============================================================================================
10. readOnly = true – What does it mean?
For read-only methods:

@Transactional(readOnly = true)
public List<Contact> getAllContacts() {
    return contactRepository.findAll();
}


It indicates that the transaction is intended for reading.

Potential benefits include:
- Optimizations by the persistence provider.
- Reduced unnecessary dirty checking in some configurations.
- A read-only hint to the database or transaction infrastructure.

Important: readOnly = true is not a universal guarantee that writes are impossible. Treat it as an optimization and transaction hint, not a security mechanism.
===============================================================================================
11. Real-world scenario: Kafka + Database transaction
Let's connect this to a backend architecture.

Suppose your application:
1. Consumes a Kafka event.
2. Saves the contact in PostgreSQL.
3. Publishes an event to another Kafka topic.
What happens if PostgreSQL commits successfully but publishing the second Kafka event fails?

Your database is updated, but the downstream service never receives the event.

A normal database transaction does not automatically make a Kafka publish atomic with a PostgreSQL commit.

One common solution is the Transactional Outbox Pattern.
Transactional Outbox
One PostgreSQL transaction

Both changes are committed together
1. Save Contact
2. Save Outbox Event

Outbox Publisher

Reads pending outbox records

Kafka Topic

Publishes events for downstream consumers


If the application crashes after the database transaction commits, the outbox event remains in PostgreSQL.

The publisher can retry later.

You should also design for duplicate delivery using idempotent consumers or event identifiers.

This is a very useful design pattern in microservices.
===============================================================================================
12. Important interview questions
Try to answer these in your own words.
1. What is @Transactional, and how does Spring implement it internally?
2. What is the difference between REQUIRED and REQUIRES_NEW?
3. What happens if a RuntimeException occurs inside a transactional method?
4. Why does Spring not roll back for checked exceptions by default?
5. What is the difference between READ_COMMITTED and REPEATABLE_READ?
6. What is the self-invocation problem in Spring transactions?
7. What is the purpose of readOnly = true?
8. What happens if an inner REQUIRED transaction throws an exception?
9. What is the difference between JpaTransactionManager and DataSourceTransactionManager?
10. How would you maintain consistency between PostgreSQL and Kafka?
===============================================================================================
13. Five-question quiz
Topic 12 quiz
5/5 answered

Q1. What is the default transaction propagation in Spring?
REQUIRES_NEW
REQUIRED
MANDATORY
NESTED

Correct
REQUIRED joins an existing transaction or creates one if none exists.


Q2. Which exception causes rollback by default?
IOException
SQLException
RuntimeException
Exception

Correct
Spring rolls back by default for RuntimeException and Error, not checked exceptions.


Q3. What does REQUIRES_NEW do?
Always joins the existing transaction
Suspends an existing transaction and starts an independent one
Disables transaction management
Commits the outer transaction immediately

Correct
REQUIRES_NEW suspends the existing transaction and executes independently.


Q4. Why might @Transactional not work during self-invocation?
Hibernate is disabled
PostgreSQL does not support transactions
The internal call bypasses the Spring proxy
The method must always be static

Correct
In proxy-based transaction management, an internal call on the same object bypasses the proxy interceptor.


Q5. What is the main purpose of the Transactional Outbox Pattern?
To replace PostgreSQL
To make database changes and event records atomic in one database transaction
To eliminate Kafka
To avoid database indexes

Correct
The business data and outbox event are committed together; a publisher later sends the event to Kafka.


5/5
Your quiz score
===============================================================================================
14. Practical coding exercise
Let's implement transaction management in your Contact Management project.

Scenario: When a contact is created, you must save:
1. Contact details.
2. Contact audit information.
Both operations must succeed or fail together.
Task 1 – Create an audit entity
Create ContactAudit with:
- id
- contactId
- action
- createdAt
Task 2 – Create the audit repository
public interface ContactAuditRepository
        extends JpaRepository<ContactAudit, Long> {
}


Task 3 – Implement the transaction
@Transactional
public ContactResponse createContact(ContactRequest request) {

    Contact contact = new Contact();

    contact.setFirstName(request.firstName());
    contact.setLastName(request.lastName());
    contact.setEmail(request.email());

    Contact savedContact = contactRepository.save(contact);

    ContactAudit audit = new ContactAudit();
    audit.setContactId(savedContact.getId());
    audit.setAction("CONTACT_CREATED");

    auditRepository.save(audit);

    return mapToResponse(savedContact);
}


Task 4 – Test rollback
Temporarily add this line after saving the audit:
throw new RuntimeException("Simulated failure");


Call the API.

Check PostgreSQL:
- Was the contact inserted?
- Was the audit inserted?
Both should be rolled back if both repositories participate in the same transaction and no independent transaction boundary is involved.

Remove the exception after testing.
Task 5 – Senior-level thinking
Explain what would happen in these scenarios:
1. Contact insertion succeeds, but audit insertion fails.
2. Audit service uses REQUIRES_NEW, and the outer transaction fails.
3. A checked exception occurs after both inserts.
4. @Transactional is applied to a private method.
5. The application crashes immediately after the database commits but before a Kafka event is published.
Next lesson – Topic 13: Spring Security

We'll learn authentication, authorization, SecurityFilterChain, JWT, password encoding, roles, permissions, OAuth2 fundamentals and how to secure the Contact Management REST APIs.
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