===============================================================================================
Topic 8 – Spring MVC and REST APIs
===============================================================================================
Let's now learn one of the most important Spring Boot topics: how an HTTP request travels through your application.

We'll use your existing Contact Management project with Java 17, Spring Boot, React and PostgreSQL.
===============================================================================================
1. What is Spring MVC?
Spring MVC (Model-View-Controller) is a framework within Spring used to build web applications and REST APIs.

It follows the MVC architectural pattern:
- Model: Application data.
- View: The presentation returned to the client (or a JSON response in a REST API).
- Controller: Handles incoming requests and coordinates the response.
For your Contact Management application:
- React is the frontend.
- Spring Boot exposes REST APIs.
- PostgreSQL stores contact information.

For example:
GET http://localhost:8081/api/contacts

Spring MVC receives this request and routes it to the appropriate controller method.
===============================================================================================
2. Understand the complete request flow
This is particularly important for senior-level interviews.

React Frontend
GET /api/contacts

DispatcherServlet
Front Controller
Receives incoming HTTP request

HandlerMapping
Finds the matching controller method

ContactController
Handles HTTP request

ContactService
Business logic

ContactRepository
Database interaction

PostgreSQL
Response travels back to React

Repository → Service → Controller → HTTP response
===============================================================================================
What is DispatcherServlet?
DispatcherServlet is the central entry point of Spring MVC.

It is called the Front Controller.

Instead of every controller independently receiving HTTP requests, DispatcherServlet receives them and coordinates request processing.

Its responsibilities include:
1. Receiving HTTP requests.
2. Finding the appropriate handler.
3. Invoking the handler through the appropriate adapter.
4. Processing the returned result.
5. Producing the HTTP response.
Interview point: DispatcherServlet does not directly execute your business logic. It delegates request handling to the appropriate components.
===============================================================================================
3. Important Spring MVC annotations
Let's understand the annotations you'll use regularly.
Annotation				Purpose										Example
@Controller				Defines an MVC controller					Web page controller
@RestController			Defines a REST controller					REST API
@RequestMapping			Maps requests to a URL pattern				/api/contacts
@GetMapping				Handles HTTP GET							Fetch contacts
@PostMapping			Handles HTTP POST							Create contact
@PutMapping				Handles HTTP PUT							Update contact
@PatchMapping			Handles HTTP PATCH							Partially update contact
@DeleteMapping			Handles HTTP DELETE							Delete contact
@PathVariable			Reads a value from the URL path				/contacts/10
@RequestParam			Reads a query parameter						?category=IT
@RequestBody			Reads JSON request body						Create contact JSON
@ResponseBody			Writes return value to HTTP response		JSON response
@ResponseStatus			Sets an HTTP response status				201 CREATED
===============================================================================================
@Controller vs @RestController
@Controller

Traditionally used for MVC applications that return view names.
@Controller
public class HomeController {

    @GetMapping("/home")
    public String home() {
        return "home";
    }
}


Spring interprets "home" as a view name.

@RestController

Used for REST APIs. It combines @Controller and @ResponseBody.
@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    @GetMapping
    public String getContacts() {
        return "Contact list";
    }
}


Here, "Contact list" is written directly into the HTTP response body.

For your Contact Management REST API, @RestController is appropriate.
===============================================================================================
4. Understanding HTTP methods through CRUD
Let's map the HTTP methods to Contact Management operations.
Operation				HTTP method		Endpoint
Get all contacts		GET				/api/contacts
Get one contact			GET				/api/contacts/10
Create contact			POST			/api/contacts
Update entire contact	PUT				/api/contacts/10
Update selected fields	PATCH			/api/contacts/10
Delete contact			DELETE			/api/contacts/10

Remember:
- GET retrieves data.
- POST generally creates a resource.
- PUT replaces a resource representation.
- PATCH partially updates a resource.
- DELETE removes a resource.

HTTP method semantics matter when designing APIs.
===============================================================================================
5. Practical implementation – ContactController
Let's build a controller using your existing project structure.

com.contactmanager
    |
    |-- controller
    |     |-- ContactController.java
    |
    |-- service
    |     |-- ContactService.java
    |
    |-- repository
    |     |-- ContactRepository.java
    |
    |-- dto
          |-- ContactRequest.java
          |-- ContactResponse.java


A. GET – Retrieve all contacts
Your existing implementation is similar to this:

@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @GetMapping
    public List<ContactResponse> getAllContacts() {
        return contactService.getAllContacts();
    }
}


Here, Lombok's @RequiredArgsConstructor generates a constructor for the final field.

Spring injects ContactService through that constructor.
===============================================================================================
B. GET – Retrieve contact by ID
@GetMapping("/{id}")
public ContactResponse getContactById(
        @PathVariable Long id) {

    return contactService.getContactById(id);
}


Request:
GET /api/contacts/10


Spring extracts 10 from the URL and assigns it to the id parameter.
C. GET – Filter contacts using RequestParam
Suppose you want to retrieve only IT contacts.
@GetMapping("/search")
public List<ContactResponse> searchContacts(
        @RequestParam String category) {

    return contactService.searchContacts(category);
}


Request:
GET /api/contacts/search?category=IT


Spring extracts the query parameter category.

You can also provide default values:
@GetMapping("/search")
public List<ContactResponse> searchContacts(
        @RequestParam(defaultValue = "IT")
        String category) {

    return contactService.searchContacts(category);
}


Now, if the client doesn't provide category, Spring uses IT.
D. POST – Create a contact
Suppose React sends this JSON:
{
  "firstName": "Ravi",
  "lastName": "Kumar",
  "company": "ABC",
  "designation": "Developer",
  "category": "IT"
}


Controller:
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public ContactResponse createContact(
        @RequestBody ContactRequest request) {

    return contactService.createContact(request);
}


Here:
- @PostMapping maps the POST request.
- @RequestBody converts incoming JSON into a Java object.
- @ResponseStatus(HttpStatus.CREATED) returns HTTP 201.
E. PUT – Update a contact
@PutMapping("/{id}")
public ContactResponse updateContact(
        @PathVariable Long id,
        @RequestBody ContactRequest request) {

    return contactService.updateContact(id, request);
}


Request:
PUT /api/contacts/10


The complete contact representation is supplied in the request body.
F. DELETE – Delete a contact
@DeleteMapping("/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void deleteContact(@PathVariable Long id) {
    contactService.deleteContact(id);
}


A successful deletion returns HTTP 204 with no response body.
6. Understanding @RequestBody, @PathVariable and @RequestParam
This is a common interview question.
1. @PathVariable
GET /api/contacts/10

Extracts 10 from the URL path.

2. @RequestParam
GET /api/contacts?category=IT

Extracts IT from the query string.

3. @RequestBody
POST /api/contacts
{"firstName":"Ravi","category":"IT"}



Converts the JSON request body into a Java object.
===============================================================================================
7. How does JSON become a Java object?
This is an important internal concept.

Consider:
@PostMapping
public ContactResponse createContact(
        @RequestBody ContactRequest request) {
    // ...
}


Who converts JSON into ContactRequest?

The answer is HttpMessageConverter.

Spring MVC uses HTTP message converters to read request bodies and write response bodies.

For JSON, Spring Boot commonly configures Jackson-based converters when the required dependencies are available.
Incoming request
JSON
{"firstName":"Ravi","category":"IT"}

Jackson HttpMessageConverter

Deserializes JSON into Java object
ContactRequest Java object
new ContactRequest("Ravi", "IT");

The reverse also happens when your controller returns a Java object.

Spring serializes that object into JSON before sending the response.
- Deserialization: JSON → Java object.
- Serialization: Java object → JSON.
===============================================================================================
8. What is ResponseEntity?
So far, we have returned Java objects directly.

But sometimes you need more control over the HTTP response:
- HTTP status code.
- Response headers.
- Response body.
That's where ResponseEntity helps.

Example:
@PostMapping
public ResponseEntity<ContactResponse> createContact(
        @RequestBody ContactRequest request) {

    ContactResponse response =
            contactService.createContact(request);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
}


You can also return:
return ResponseEntity.ok(response);


Or:
return ResponseEntity.notFound().build();


When should you use which?
Approach	When to use
Return object directly	Simple responses with default HTTP status
@ResponseStatus	Fixed HTTP status for a handler
ResponseEntity	Dynamic status, headers and response body
===============================================================================================
9. Internal request processing – deeper understanding
Let's look at the actual Spring MVC request-processing components.
1. DispatcherServlet receives the request.
2. HandlerMapping identifies the matching handler method.
3. HandlerAdapter invokes the selected handler.
4. HttpMessageConverter reads JSON input or writes JSON output.
5. Controller invokes the service layer.
6. The response is returned through DispatcherServlet to the client.
For example:
GET /api/contacts/10
        |
        v
DispatcherServlet
        |
        v
HandlerMapping
        |
        v
ContactController.getContactById(10)
        |
        v
ContactService
        |
        v
ContactRepository
        |
        v
PostgreSQL


One more important detail: Spring MVC supports interceptors, argument resolvers, return-value handlers, exception resolvers and other components around this flow. We'll study validation and exception handling separately.
===============================================================================================
10. Common mistakes and best practices
Mistake	Recommended approach
Putting business logic inside Controller	Keep business logic in Service
Returning JPA entities directly	Prefer DTOs such as ContactResponse
Using POST for every operation	Use appropriate HTTP methods
Returning HTTP 200 for every operation	Use meaningful HTTP status codes
Accepting unvalidated input	Add Bean Validation (next lesson)
Exposing database exception details	Use centralized exception handling
Important HTTP status codes
Status	Meaning	Example
200	OK	Successful GET
201	Created	Successful POST
204	No Content	Successful DELETE
400	Bad Request	Invalid request
401	Unauthorized	Authentication required
403	Forbidden	Insufficient permissions
404	Not Found	Contact doesn't exist
500	Internal Server Error	Unexpected server failure
===============================================================================================
11. Interview questions
Try explaining these without looking at the lesson.
1. What is Spring MVC?
2. What is DispatcherServlet? Why is it called Front Controller?
3. Explain the difference between @Controller and @RestController.
4. What is the difference between @RequestParam and @PathVariable?
5. How does JSON get converted into a Java object?
6. What is the difference between @ResponseStatus and ResponseEntity?
7. Explain HandlerMapping and HandlerAdapter.
8. What happens internally when a REST API receives an HTTP request?
===============================================================================================
Spring MVC Quiz
5/5 answered

Q1. Which component acts as the Front Controller in Spring MVC?
ContactController
DispatcherServlet
ContactService
HandlerAdapter

Correct

Correct answer: DispatcherServlet

DispatcherServlet is the central entry point that coordinates request processing.


Q2. Which annotation extracts the ID from /api/contacts/10?
@RequestParam
@RequestBody
@PathVariable
@ResponseBody

Correct

Correct answer: @PathVariable

@PathVariable extracts values from the URL path.


Q3. Which component commonly converts incoming JSON into a Java object?
HandlerMapping
HttpMessageConverter
DispatcherServlet alone
BeanFactory

Correct

Correct answer: HttpMessageConverter

Jackson-based HttpMessageConverters deserialize JSON into Java objects.


Q4. What is the primary difference between @Controller and @RestController?
There is no difference
@RestController combines @Controller and @ResponseBody
@Controller is only for databases
@RestController cannot return Java objects

Correct

Correct answer: @RestController combines @Controller and @ResponseBody

@RestController writes return values directly to the HTTP response body by default.


Q5. Which response is appropriate after successfully creating a resource?
200 OK always
201 Created
204 No Content always
500 Internal Server Error

Correct

Correct answer: 201 Created

201 Created indicates successful creation of a resource.


5/5
Your quiz score
===============================================================================================
13. Practical coding exercise
Hands-on exercise
Build a complete CRUD REST API for your existing Contact Management project.

Requirements
1. GET /api/contacts – Retrieve all contacts.
2. GET /api/contacts/{id} – Retrieve one contact.
3. GET /api/contacts/search?category=IT – Filter contacts by category.
4. POST /api/contacts – Create a contact.
5. PUT /api/contacts/{id} – Update a contact.
6. DELETE /api/contacts/{id} – Delete a contact.
Additional requirements
- Use ContactRequest and ContactResponse DTOs.
- Use constructor injection.
- Keep business logic inside ContactService.
- Return appropriate HTTP status codes.
- Use ResponseEntity for at least two endpoints.
- Test all endpoints using Postman.
Bonus challenge: Explain the complete internal flow when React calls POST /api/contacts with a JSON request.
Next lesson
Topic 9 – Spring Boot Validation

We'll cover:
- @Valid and @Validated
- @NotNull, @NotBlank, @Size, @Email
- Custom validation annotations
- Validation groups
- How Spring handles validation errors
- Practical validation in your Contact Management API
Submit your quiz answers and exercise when ready. I'll review each quiz answer with inline feedback before we proceed.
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