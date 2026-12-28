===============================================================================================
Topic 10 – Spring Boot Exception Handling
===============================================================================================
Your previous Spring Validation quiz score is 5/5! Excellent


Now let's learn how to handle exceptions properly in a real-world Spring Boot application.

We'll continue using your Contact Management project.
===============================================================================================
1. What is exception handling?
An exception is an unexpected event that interrupts the normal execution of a program.

Imagine your API receives:
GET /api/contacts/999


But contact ID 999 doesn't exist in PostgreSQL.

What should your application do?

It should return a meaningful response such as:
{
  "status": 404,
  "error": "Not Found",
  "message": "Contact not found with id: 999"
}


Instead of returning a generic server error or exposing database details.

Exception handling is the mechanism used to detect, handle and communicate errors without exposing unnecessary internal implementation details.
===============================================================================================
2. Why do we need exception handling?
Consider these scenarios in your Contact Management application:
Scenario	Expected HTTP status
Contact doesn't exist	404
Invalid request data	400
Duplicate email	409
User not authenticated	401
User doesn't have permission	403
Unexpected application error	500
Without proper exception handling, different failures may produce inconsistent responses.

Our objective is to provide a consistent API error format.
===============================================================================================
3. Checked vs Unchecked Exceptions
Java has two major categories of exceptions.
A. Checked exceptions
Checked exceptions are checked by the compiler.

You must handle them using try-catch or declare them using throws.

Example:
public void readFile() throws IOException {
    FileReader reader = new FileReader("contacts.txt");
}


Examples:
- IOException
- SQLException
- ClassNotFoundException
B. Unchecked exceptions
Unchecked exceptions are not checked by the compiler.

They extend RuntimeException.

Example:
public ContactResponse getContact(Long id) {

    if (id == null) {
        throw new IllegalArgumentException(
            "Contact ID cannot be null"
        );
    }

    return null;
}


Examples:
- NullPointerException
- IllegalArgumentException
- IllegalStateException
- Custom business exceptions extending RuntimeException
Comparison
Feature	Checked	Unchecked
Compiler checks handling	Yes	No
Parent hierarchy	Exception (excluding RuntimeException)	RuntimeException
Must catch or declare	Yes	No
Example	IOException	IllegalArgumentException
Interview point: In Spring Boot applications, custom business exceptions commonly extend RuntimeException so they can propagate naturally to centralized exception handling.
===============================================================================================
4. What is the problem with try-catch everywhere?
Imagine your Contact Management application has 50 REST endpoints.

You could write:
@GetMapping("/{id}")
public ResponseEntity<ContactResponse> getContact(
        @PathVariable Long id) {

    try {
        return ResponseEntity.ok(
            contactService.getContactById(id)
        );

    } catch (Exception ex) {

        return ResponseEntity
                .internalServerError()
                .build();
    }
}


What's wrong with this?
1. Repeated code in every controller.
2. Difficult to maintain.
3. Different controllers may return different error formats.
4. Unexpected exceptions can be incorrectly converted into generic responses.
5. Business logic becomes mixed with error-handling logic.
Solution: Centralized exception handling.
===============================================================================================
5. What is @RestControllerAdvice?
This is one of the most important Spring Boot annotations.

@RestControllerAdvice allows you to handle exceptions centrally across multiple REST controllers.

Instead of writing try-catch blocks in every controller, you create one centralized exception-handling class.
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(
            Exception ex) {

        return ResponseEntity
                .internalServerError()
                .body("Something went wrong");
    }
}


Now exceptions thrown by controller request processing can be handled centrally.
Understand these two annotations

Annotation					Purpose
@ControllerAdvice			Centralized exception handling and other controller advice functionality
@RestControllerAdvice		Combines @ControllerAdvice and @ResponseBody

For REST APIs, @RestControllerAdvice is generally convenient because handler return values are written to the HTTP response body.
===============================================================================================
6. What is @ExceptionHandler?
@ExceptionHandler tells Spring which method should handle a particular exception type.

Example:
@ExceptionHandler(IllegalArgumentException.class)
public ResponseEntity<String> handleIllegalArgument(
        IllegalArgumentException ex) {

    return ResponseEntity
            .badRequest()
            .body(ex.getMessage());
}


When an IllegalArgumentException reaches this handler, Spring invokes the method.

You can handle different exceptions separately.
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(
            IllegalArgumentException ex) {

        return ResponseEntity
                .badRequest()
                .body(ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneralException(
            Exception ex) {

        return ResponseEntity
                .internalServerError()
                .body("Internal server error");
    }
}


Important: More specific exception handlers should handle their respective exception types. The general Exception.class handler acts as a fallback.
===============================================================================================
7. Create custom exceptions
Let's implement a real-world scenario.

Suppose the user requests:
GET /api/contacts/999


Contact ID 999 doesn't exist.

We should not throw a generic RuntimeException.

Instead, create a meaningful custom exception.
Step 1: Create ContactNotFoundException
public class ContactNotFoundException
        extends RuntimeException {

    public ContactNotFoundException(Long id) {
        super("Contact not found with id: " + id);
    }
}


Why extend RuntimeException?

Because this is an application-level failure that should propagate to the centralized exception handler without forcing every calling method to declare or catch it.
===============================================================================================
Step 2: Throw the exception from ContactService
@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactResponse getContactById(Long id) {

        Contact contact = contactRepository
                .findById(id)
                .orElseThrow(() ->
                    new ContactNotFoundException(id)
                );

        return mapToResponse(contact);
    }
}


Here:
.orElseThrow(() -> new ContactNotFoundException(id))


means:
- If the contact exists, continue processing.
- If the contact doesn't exist, throw ContactNotFoundException.
Step 3: Handle the exception centrally
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ContactNotFoundException.class)
    public ResponseEntity<String> handleContactNotFound(
            ContactNotFoundException ex) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }
}


Now the response becomes:
HTTP 404 Not Found
Contact not found with id: 999


Notice the separation:
- Service identifies the problem and throws an exception.
- Global exception handler decides how to represent that failure in HTTP.
This separation is a good architectural practice.
===============================================================================================
8. Create a standard error response DTO
Returning only a string is not ideal for production APIs.

Let's create a reusable response structure.
Step 1: Create ApiErrorResponse
public class ApiErrorResponse {

    private int status;
    private String error;
    private String message;
    private LocalDateTime timestamp;
    private String path;

    // Constructor, getters and setters
}


Example response:
{
  "status": 404,
  "error": "Not Found",
  "message": "Contact not found with id: 999",
  "timestamp": "2026-12-28T15:30:00",
  "path": "/api/contacts/999"
}


Step 2: Update GlobalExceptionHandler
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ContactNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            ContactNotFoundException ex,
            HttpServletRequest request) {

        ApiErrorResponse error = new ApiErrorResponse();

        error.setStatus(404);
        error.setError("Not Found");
        error.setMessage(ex.getMessage());
        error.setTimestamp(LocalDateTime.now());
        error.setPath(request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }
}


Now all controllers can return a consistent error structure.
===============================================================================================
9. Handle validation exceptions
Remember our previous lesson?

We used:
@Valid @RequestBody ContactRequest request


When validation fails, Spring MVC commonly raises:
MethodArgumentNotValidException


Let's handle it centrally.
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<Map<String, String>> handleValidationErrors(
        MethodArgumentNotValidException ex) {

    Map<String, String> errors = new HashMap<>();

    ex.getBindingResult()
        .getFieldErrors()
        .forEach(error ->
            errors.put(
                error.getField(),
                error.getDefaultMessage()
            )
        );

    return ResponseEntity
            .badRequest()
            .body(errors);
}


Example response:
{
  "firstName": "First name is required",
  "email": "Please provide a valid email address",
  "category": "Category is required"
}


This is much more useful for the React frontend.

React can display the error message beside the corresponding field.

Note: This example uses a map, so repeated errors for the same field may overwrite one another. A list of field-error objects is a better choice if you want to preserve multiple validation messages.
===============================================================================================
10. What is @ResponseStatus vs ResponseEntity?
We discussed both in the Spring MVC lesson. Let's connect them to exception handling.
Option A: @ResponseStatus
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ContactNotFoundException
        extends RuntimeException {

    public ContactNotFoundException(Long id) {
        super("Contact not found: " + id);
    }
}


Spring can use this annotation to associate the exception with HTTP 404.

This is convenient for simple cases.
Option B: ResponseEntity
@ExceptionHandler(ContactNotFoundException.class)
public ResponseEntity<ApiErrorResponse> handleNotFound(
        ContactNotFoundException ex) {

    return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(errorResponse);
}


This gives you more control over:
- HTTP status.
- Headers.
- Response body.
For production APIs with standardized error structures, ResponseEntity inside a centralized handler is often a better choice.
===============================================================================================
11. How does exception handling work internally?
Let's understand the request flow.
React / Postman

GET /api/contacts/999

DispatcherServlet

ContactController

ContactService

Throws ContactNotFoundException

Exception propagation

Exception returns through the call stack

HandlerExceptionResolver

Spring MVC resolves the exception

GlobalExceptionHandler
404 Not Found
Builds standardized error response

React / Postman receives error JSON


Important internal components:
Component								Responsibility
DispatcherServlet						Coordinates request processing
HandlerExceptionResolver				Resolves exceptions during MVC request processing
ExceptionHandlerExceptionResolver		Supports @ExceptionHandler methods
@ControllerAdvice						Provides centralized controller exception handling
@ExceptionHandler						Defines methods for particular exception types
Spring MVC uses a chain of exception resolvers. The annotated exception handler is one of the mechanisms participating in this process.
===============================================================================================
12. What is Spring Boot's ProblemDetail?
Modern Spring Framework versions support the RFC 9457 Problem Details standard for HTTP API errors.

Spring provides:
org.springframework.http.ProblemDetail


Example:
@ExceptionHandler(ContactNotFoundException.class)
public ResponseEntity<ProblemDetail> handleNotFound(
        ContactNotFoundException ex) {

    ProblemDetail problem =
            ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
            );

    problem.setTitle("Contact Not Found");
    problem.setProperty("errorCode", "CONTACT_NOT_FOUND");

    return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(problem);
}


This produces a standardized problem response, with additional properties when needed.

For modern APIs, ProblemDetail is worth knowing. You can also use your own ApiErrorResponse DTO if your organization already has a standard error contract.
===============================================================================================
13. Production best practices
Practice					Recommendation
Custom exceptions			Create meaningful business exceptions
Centralized handling		Use @RestControllerAdvice
Error response				Maintain a consistent response structure
Logging						Log unexpected exceptions with stack traces
Security					Never expose passwords, tokens or SQL details
HTTP status					Return correct status codes
Validation					Handle validation errors separately

Database errors	Translate technical errors into meaningful application errors

An important senior-level point: Not every exception is handled by @RestControllerAdvice. For example, Spring Security authentication and authorization failures can occur in the security filter chain before the request reaches your controller. Those generally require security-specific handlers such as AuthenticationEntryPoint and AccessDeniedHandler.
===============================================================================================
14. Interview questions
Try explaining these in your own words:
1. What is the difference between checked and unchecked exceptions?
2. Why should we use @RestControllerAdvice?
3. What is the difference between @ControllerAdvice and @RestControllerAdvice?
4. How does @ExceptionHandler work internally?
5. What is HandlerExceptionResolver?
6. How do you create and handle custom exceptions?
7. How do you handle validation exceptions?
8. What is the difference between @ResponseStatus and ResponseEntity?
9. What is ProblemDetail?
10. Are exceptions thrown in Spring Security filters handled by @RestControllerAdvice?
===============================================================================================
Exception Handling Quiz
5/5 answered

Q1. Which annotation provides centralized exception handling for REST controllers?
@Component
@RestControllerAdvice
@Autowired
@Configuration

Correct

Correct answer: @RestControllerAdvice

@RestControllerAdvice combines @ControllerAdvice and @ResponseBody, allowing centralized REST exception handling.


Q2. Which annotation maps a specific exception to a handler method?
@ExceptionHandler
@RequestMapping
@PostMapping
@ResponseBody

Correct

Correct answer: @ExceptionHandler

@ExceptionHandler identifies the exception types a handler method should process.


Q3. Which exception is commonly raised for invalid @Valid @RequestBody data?
IOException
MethodArgumentNotValidException
NullPointerException
SQLException

Correct

Correct answer: MethodArgumentNotValidException

Spring MVC commonly raises MethodArgumentNotValidException for request-body validation failures.


Q4. Which component participates in resolving exceptions during Spring MVC request processing?
EntityManager
HandlerExceptionResolver
DispatcherType
JdbcTemplate

Correct

Correct answer: HandlerExceptionResolver

HandlerExceptionResolver is part of Spring MVC's exception-resolution infrastructure.


Q5. Where are Spring Security authentication failures in the filter chain generally handled?
Only in @RestControllerAdvice
AuthenticationEntryPoint
@Repository
@PostConstruct

Correct

Correct answer: AuthenticationEntryPoint

AuthenticationEntryPoint handles authentication failures in the security filter chain; AccessDeniedHandler handles access-denied failures.


5/5
Your quiz score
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