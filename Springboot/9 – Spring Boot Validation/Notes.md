===============================================================================================
Topic 9 – Spring Boot Validation
===============================================================================================
Topic 9 – Spring Boot Validation
Your previous Spring MVC quiz score is 5/5! Excellent

Now let's learn validation, one of the most important concepts in real-world REST API development.

We'll use your Contact Management project throughout this lesson.
===============================================================================================
1. What is validation?
Validation means checking whether the incoming data satisfies predefined rules before processing it.

Imagine React sends this request to create a contact:
{
  "firstName": "",
  "lastName": "Kumar",
  "email": "invalid-email",
  "age": -5
}


Should your application save this data?

Obviously not.

You should validate:
- First name must not be empty.
- Last name must not be empty.
- Email must have a valid format.
- Age must be positive.
Spring Boot Validation helps enforce these rules declaratively using annotations.
===============================================================================================
2. Why do we need validation?
Consider this request flow:
React frontend

Sends contact JSON

Controller

Receives request

Validation
Check input
Is the request valid?

Valid
Service → Repository → Database

Invalid
400 Bad Request

Why validate on the backend even when React already validates?

Because frontend validation can be bypassed. Anyone can call your API directly using Postman, curl or another application.

Backend validation is essential for data integrity and security.
===============================================================================================
3. Add the validation dependency
For a Spring Boot project, add the validation starter to your Maven dependencies.
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>


This brings in Jakarta Bean Validation support and its implementation.

Important: Spring Boot 3 and later use jakarta.validation.*, not the older javax.validation.* imports.
===============================================================================================
4. Common validation annotations
These are the annotations you'll use regularly.
Annotation		What it checks									Example
@NotNull		Value must not be null							@NotNull Long id
@NotEmpty		Must not be null or empty						@NotEmpty List<String>
@NotBlank		Must not be null, empty or whitespace-only		@NotBlank String name
@Size			Minimum/maximum size							@Size(min=2,max=50)
@Min			Minimum numeric value							@Min(18)
@Max			Maximum numeric value							@Max(100)
@Email			Email format									@Email String email
@Pattern		Must match regular expression					@Pattern(...)
@Positive		Must be greater than zero						@Positive Integer age
@Past			Date must be in the past						@Past LocalDate dob
@Future			Date must be in the future						@Future LocalDate date

Important interview question: Difference between @NotNull, @NotEmpty and @NotBlank
===============================================================================================
@NotNull

Only checks that the value is not null.
Value	Result
null	Invalid
""""""	Valid
""" """	Valid

@NotEmpty

Checks that the value is not null and not empty.
Value	Result
null	Invalid
""""""	Invalid
""" """	Valid

@NotBlank

Checks that a string contains at least one non-whitespace character.
Value	Result
null	Invalid
""""""	Invalid
""" """	Invalid
"""Dinesh"""	Valid
For contact names, @NotBlank is usually the best choice.
===============================================================================================
5. Implement validation in Contact Management
Let's implement validation in your existing ContactRequest DTO.
Step 1: Add validation annotations
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ContactRequest {

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50,
          message = "First name must be between 2 and 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50,
          message = "Last name must be between 2 and 50 characters")
    private String lastName;

    @Email(message = "Please provide a valid email address")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Category is required")
    private String category;

    // Getters and setters
}


What did we achieve?

We declared validation rules directly on the DTO fields.

But one important question remains:

Who triggers these validations?
===============================================================================================
Step 2: Use @Valid in your Controller
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public ContactResponse createContact(
        @Valid @RequestBody ContactRequest request) {

    return contactService.createContact(request);
}


The important annotation here is:
@Valid


It tells Spring MVC to validate the request object using its declared validation constraints.

Without @Valid, the annotations on the DTO aren't automatically triggered by this controller method's request-body binding.
===============================================================================================
Step 3: Test using Postman
Send this request:
POST http://localhost:8081/api/contacts
Content-Type: application/json


Invalid JSON:
{
  "firstName": "",
  "lastName": "Kumar",
  "email": "wrong-email",
  "category": ""
}


Spring detects the validation failures and, in the standard Spring MVC request-body validation flow, raises MethodArgumentNotValidException.

The default response is HTTP 400 Bad Request.
400 Bad Request
You might see a default error response similar to:
{
  "status": 400,
  "error": "Bad Request",
  "path": "/api/contacts"
}


The exact default response structure can vary with Spring Boot configuration and version.

We will make this response more useful using custom exception handling in Topic 10.
===============================================================================================
6. How does validation work internally?
This is important for interviews.

When Spring MVC receives a request containing @Valid @RequestBody, the simplified flow is:
1. HTTP request received
   
   DispatcherServlet receives the request.
2. JSON conversion
   
   Jackson converts JSON into ContactRequest.
3. Validation triggered
   
   Spring MVC invokes Bean Validation through its validation infrastructure.
4. Constraints checked
   
   The validation provider checks @NotBlank, @Email, @Size, etc.
5. Validation result
   
   If errors exist, Spring MVC raises a validation exception instead of invoking your controller method normally.
6. HTTP response
   
   Spring handles the exception and returns HTTP 400 by default for this request-body validation failure.

What is Hibernate Validator?
You may hear this term in interviews.
- Jakarta Bean Validation defines the validation API and constraint annotations.
- Hibernate Validator is a common implementation of that API.
- Spring integrates validation into its MVC request-processing flow.
Think of it this way:
Component	Responsibility
Jakarta Bean Validation	Defines validation standards and APIs
Hibernate Validator	Implements validation rules
Spring MVC	Triggers validation during request processing
===============================================================================================
7. What is @Validated?
This is another important annotation.

You have already seen:
@Valid


Now consider:
@Validated


Both are related to validation, but they have different capabilities.
Feature	@Valid	@Validated
Triggers Bean Validation	Yes	Yes
Supports nested validation	Yes	Yes
Supports validation groups	Not directly	Yes
Common usage	Request DTO validation	Validation groups and method validation
For example, you can put @Validated on a service class to enable method-level validation.
@Service
@Validated
public class ContactService {

    public void deleteContact(
            @Positive Long contactId) {

        // Delete contact
    }
}


Now, when Spring invokes this method through its method-validation infrastructure, a non-positive contactId fails validation.

Important: Method validation relies on Spring's method-validation support and proxy-based interception. Self-invocation can bypass that interception.
===============================================================================================
8. What are validation groups?
Imagine your Contact Management application.

When creating a contact:
- First name is mandatory.
- Email is mandatory.
When updating a contact:
- First name is mandatory.
- Email may be optional.
You might want different validation rules for create and update operations.

Validation groups help achieve this.
Step 1: Create group interfaces
public interface CreateGroup {
}

public interface UpdateGroup {
}


Step 2: Define constraints
public class ContactRequest {

    @NotBlank(
        message = "First name is required",
        groups = {CreateGroup.class, UpdateGroup.class}
    )
    private String firstName;

    @NotBlank(
        message = "Email is required",
        groups = CreateGroup.class
    )
    @Email(message = "Invalid email format")
    private String email;

    // Getters and setters
}


Step 3: Apply groups in Controller
@PostMapping
public ContactResponse createContact(
        @Validated(CreateGroup.class)
        @RequestBody ContactRequest request) {

    return contactService.createContact(request);
}


@PutMapping("/{id}")
public ContactResponse updateContact(
        @PathVariable Long id,
        @Validated(UpdateGroup.class)
        @RequestBody ContactRequest request) {

    return contactService.updateContact(id, request);
}


Now different validation rules are activated for different operations.

One subtle point: when you explicitly select a validation group, the default group is not automatically included. If you want default-group constraints to apply too, include Default.class.
===============================================================================================
9. What is custom validation?
Sometimes built-in annotations aren't sufficient.

Imagine your application only allows these contact categories:
- IT
- Finance
- HR
- Sales
You could use @Pattern, but a custom annotation can make the rule reusable and clearer.
Step 1: Create the annotation
@Documented
@Constraint(validatedBy = ContactCategoryValidator.class)
@Target({
    ElementType.FIELD,
    ElementType.PARAMETER
})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidContactCategory {

    String message() default "Invalid contact category";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}


Step 2: Create the validator
public class ContactCategoryValidator
        implements ConstraintValidator<ValidContactCategory, String> {

    private static final Set<String> CATEGORIES =
            Set.of("IT", "FINANCE", "HR", "SALES");

    @Override
    public boolean isValid(
            String value,
            ConstraintValidatorContext context) {

        return value != null &&
                CATEGORIES.contains(value.toUpperCase());
    }
}


Step 3: Use the annotation
public class ContactRequest {

    @ValidContactCategory
    private String category;

}


Now the category validation can be reused across multiple DTOs.

Note: This example rejects null and blank values too. If you want optional categories, adjust the validator to allow null and use @NotBlank separately when the field is mandatory.
===============================================================================================
10. Nested object validation
Suppose each contact has an address.
public class ContactRequest {

    @NotBlank
    private String firstName;

    @Valid
    private AddressRequest address;

}


Address DTO:
public class AddressRequest {

    @NotBlank
    private String city;

    @NotBlank
    private String state;

    @NotBlank
    private String country;

}


The @Valid on address triggers validation of the nested object too.

Without cascading validation, constraints inside AddressRequest might not be evaluated when validating ContactRequest.
===============================================================================================
11. Important real-world considerations
- Validate incoming DTOs, not just database entities.
- Don't rely on frontend validation alone.
- Use @NotBlank for mandatory text fields.
- Use @Email for email format, but remember it doesn't verify that an email address actually exists.
- Use custom validators for reusable business-specific rules.
- Use service-level validation when method inputs need constraints.
- Keep validation separate from business rules. For example, checking whether an email already exists in the database is usually a service-level business rule, not simply an @Email constraint.
===============================================================================================
12. Interview questions
Make sure you can answer these:
1. What is the difference between @Valid and @Validated?
2. What is the difference between @NotNull, @NotEmpty and @NotBlank?
3. How does Spring Boot trigger validation internally?
4. What is Hibernate Validator?
5. What are validation groups?
6. How do you implement custom validation?
7. What happens when @Valid detects invalid request data?
8. How do you validate nested DTOs?
===============================================================================================
Spring Validation Quiz
5/5 answered

Q1. Which annotation triggers validation of a request DTO in a Spring MVC controller?
@Autowired
@Valid
@Component
@Bean

Correct

Correct answer: @Valid

@Valid triggers Bean Validation on the request object when used with @RequestBody.


Q2. Which annotation rejects null, empty and whitespace-only strings?
@NotNull
@NotEmpty
@NotBlank
@Size

Correct

Correct answer: @NotBlank

@NotBlank ensures that a string contains at least one non-whitespace character.


Q3. What is the common exception raised for invalid @Valid @RequestBody data?
NullPointerException
MethodArgumentNotValidException
SQLException
BeanCreationException

Correct

Correct answer: MethodArgumentNotValidException

Spring MVC normally raises MethodArgumentNotValidException for request-body validation failures.


Q4. Which annotation supports specifying validation groups directly?
@Validated
@Autowired
@ResponseBody
@Repository

Correct

Correct answer: @Validated

@Validated supports validation groups and is also used for Spring method validation.


Q5. How do you trigger validation of a nested DTO?
@Autowired
@Primary
@Valid on the nested field
@Bean

Correct

Correct answer: @Valid on the nested field

Cascaded validation uses @Valid on the nested object field.


5/5
Your quiz score
===============================================================================================
14. Practical coding exercise
Hands-on exercise
Implement validation in your Contact Management project.

Task 1 – ContactRequest

Add these fields and validation rules:
Field	Validation
firstName	Required, 2–50 characters
lastName	Required, 2–50 characters
email	Required, valid email
company	Optional, maximum 100 characters
designation	Required
category	IT, Finance, HR or Sales
Task 2 – Controller

Use @Valid in your POST and PUT endpoints.

Task 3 – Custom validation

Create @ValidContactCategory to allow only the four categories.

Task 4 – Test

Test these scenarios using Postman:
1. Valid contact.
2. Empty first name.
3. Invalid email.
4. Invalid category.
5. First name exceeding 50 characters.
Bonus: Return a structured validation error response containing the field name and error message. We'll implement this properly in the next topic.
Next lesson – Topic 10: Exception Handling
We'll cover:
- Checked vs unchecked exceptions.
- try-catch vs centralized exception handling.
- @ControllerAdvice and @RestControllerAdvice.
- @ExceptionHandler.
- Custom exceptions.
- ResponseEntity.
- Standardized API error responses.
- Production-grade exception-handling architecture.
Submit your quiz answers when ready, and I'll give inline feedback for every question before we proceed.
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