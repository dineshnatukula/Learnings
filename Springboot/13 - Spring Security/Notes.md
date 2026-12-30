===============================================================================================
Topic 13 – Spring Security
Java 17 · Spring Boot 4.1.x · Spring Security · REST APIs · Contact Management project
===============================================================================================
1. Why do we need Spring Security?
Imagine your Contact Management application exposes these APIs:
API	Operation	Who should access?
GET /api/contacts	View contacts	Authenticated users
GET /api/contacts/1	View contact details	Authenticated users
POST /api/contacts	Create contact	ADMIN
PUT /api/contacts/1	Update contact	ADMIN
DELETE /api/contacts/1	Delete contact	ADMIN
Without security, anyone who can reach your API might be able to access or modify your data.

We need two major capabilities:
1. Authentication: Who are you?
2. Authorization: What are you allowed to do?
Authentication
Are you really Dinesh?

The application verifies your identity using credentials, a token or another authentication mechanism.

Authorization
Are you allowed to delete a contact?

The application checks your roles, authorities and access rules.


Simple real-world example
Think about entering an office building.
- Showing your employee ID at the security desk = Authentication.
- Being allowed into the server room based on your access permission = Authorization.
Authentication happens first, followed by authorization.
===============================================================================================
2. What is Spring Security?
Spring Security is a framework that provides authentication, authorization and protection against common web security attacks.

Some of its major capabilities:
- Username/password authentication.
- Role-based access control.
- JWT-based authentication.
- OAuth2 and OpenID Connect integration.
- Password encoding.
- CSRF protection.
- Session management.
- Security filters.
- Method-level security.
===============================================================================================
3. Add Spring Security dependency
Add this dependency to your existing Contact Management project:

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

What happens when you add this dependency?

Spring Boot automatically configures basic security defaults.

For example, your previously accessible API may now require authentication.

Spring Boot may generate a default user and a temporary password in the application startup logs.

This is useful for demonstrating security, but it is not a production authentication configuration.
===============================================================================================
4. How does Spring Security work internally?
This is the most important part of the lesson.

Spring Security uses a chain of servlet filters to intercept incoming HTTP requests.

The main component is FilterChainProxy, which delegates requests to the appropriate SecurityFilterChain.
Spring Security request flow
Client / React UI

Sends HTTP request

Spring Security FilterChain
Security processing
- Authentication filters
- Exception translation
- Authorization filters

DispatcherServlet

Spring MVC request processing

Controller → Service → Repository

PostgreSQL


The important thing to understand is that Spring Security filters execute before the request reaches your controller.

For example, if an unauthenticated user attempts to call a protected endpoint, Spring Security can reject the request without invoking ContactController.


Important security components
Component				Responsibility
SecurityFilterChain		Defines security filters and HTTP security rules
FilterChainProxy		Coordinates the security filter chains
Authentication			Represents authentication information
AuthenticationManager	Coordinates authentication
AuthenticationProvider	Performs a particular authentication mechanism
UserDetailsService		Loads user details
PasswordEncoder			Encodes and verifies passwords
SecurityContextHolder	Holds the current security context
AuthorizationManager	Evaluates authorization decisions
===============================================================================================
5. Authentication – how does it work?
Let's understand username/password authentication.

Suppose the user submits:
{
  "username": "dinesh",
  "password": "mypassword"
}


What happens internally?
1. User submits credentials
   Username and password are received.

2. Authentication filter
   Extracts credentials and creates an authentication request.

3. AuthenticationManager
   Delegates authentication to a suitable AuthenticationProvider.

4. AuthenticationProvider
   Uses UserDetailsService to load the user and PasswordEncoder to verify the password.

5. Authentication success
   Returns an authenticated Authentication object.

6. SecurityContextHolder
   Stores the authenticated security context for the current request.

Let's examine the components in more detail.
===============================================================================================
5.1 AuthenticationManager
This is the main interface responsible for coordinating authentication.
public interface AuthenticationManager {

    Authentication authenticate(Authentication authentication);
}


It receives an authentication request and returns an authenticated result if successful.

A common implementation is ProviderManager, which delegates to one or more authentication providers.
===============================================================================================
5.2 AuthenticationProvider
An AuthenticationProvider knows how to authenticate a particular type of request.

For username/password authentication, Spring commonly uses DaoAuthenticationProvider.

Its job includes:
1. Retrieve the user through UserDetailsService.
2. Obtain the stored encoded password.
3. Verify the submitted password using PasswordEncoder.
4. Return authenticated user information if verification succeeds.
===============================================================================================
5.3 UserDetailsService
This interface loads user information.
public interface UserDetailsService {

    UserDetails loadUserByUsername(String username);
}


You can implement this interface to retrieve users from PostgreSQL.

Example:
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService
        implements UserDetailsService {

    private final AppUserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {

        AppUser user = userRepository.findByUsername(username)
            .orElseThrow(() ->
                new UsernameNotFoundException(
                    "User not found"
                )
            );

        return User.withUsername(user.getUsername())
            .password(user.getPassword())
            .authorities(user.getRole())
            .build();
    }
}


Here, AppUserRepository retrieves your application user from the database.

The database should contain an encoded password, not the original password.
===============================================================================================
6. PasswordEncoder – why do we need it?
Never store passwords in plain text.

For example, don't store:
username: dinesh
password: mypassword123


Instead, store a password hash.

Spring Security provides PasswordEncoder.

A common choice is BCrypt.
Configure BCrypt
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}


When a user registers:
String encodedPassword =
    passwordEncoder.encode(request.password());


Store encodedPassword in PostgreSQL.

When the user logs in:
passwordEncoder.matches(
    submittedPassword,
    storedEncodedPassword
);


Notice that we don't decode the stored password.

BCrypt is a one-way password hashing algorithm. It also uses a salt, so the same password can produce different encoded values.

Interview point: Password hashing and encryption are not the same. Passwords should generally be stored using a suitable adaptive password hashing algorithm such as BCrypt or Argon2, not reversible encryption.
===============================================================================================
7. Configure SecurityFilterChain
In modern Spring Security applications, we commonly configure HTTP security through a SecurityFilterChain bean.

Let's start with a basic configuration.
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/auth/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/contacts/**"
                ).authenticated()

                .requestMatchers(
                    "/api/contacts/**"
                ).hasRole("ADMIN")

                .anyRequest().authenticated()
            );

        return http.build();
    }
}


Let's understand each rule.
Configuration	Meaning
permitAll()	Anyone can access
authenticated()	User must be authenticated
"hasRole(""ADMIN"")"	User must have ADMIN role
"hasAuthority(""CONTACT_DELETE"")"	User must have exact authority
denyAll()	Nobody can access
anyRequest()	Matches remaining requests
Important: hasRole vs hasAuthority
This is a frequently asked interview question.
.hasRole("ADMIN")


Spring Security normally checks for:
ROLE_ADMIN


But:
.hasAuthority("ROLE_ADMIN")


Checks for that exact authority.

For example:
Method	Required authority
"hasRole(""ADMIN"")"	ROLE_ADMIN
"hasAuthority(""ROLE_ADMIN"")"	ROLE_ADMIN
"hasAuthority(""CONTACT_DELETE"")"	CONTACT_DELETE
By convention, roles are authorities prefixed with ROLE_.
===============================================================================================
8. CSRF – what is it?
CSRF stands for Cross-Site Request Forgery.

Imagine:
1. You log in to a banking website.
2. Your browser stores an authentication cookie.
3. You visit a malicious website.
4. That website tries to submit a request to your banking website.
5. Your browser may automatically attach the banking cookie.
The attacker may exploit your authenticated browser session.

CSRF protection helps prevent this.
Should we disable CSRF?
You might see examples like:
http.csrf(csrf -> csrf.disable());


But don't disable it blindly.

The decision depends on your authentication mechanism.
Application authentication	CSRF consideration
Session/cookie authentication	Generally keep CSRF protection
Stateless API using bearer JWT in Authorization header	Often CSRF can be disabled, provided tokens aren't automatically attached by the browser
JWT stored in a cookie	CSRF protection may still be required
For a production application, understand the browser credential behaviour before changing CSRF settings.
===============================================================================================
9. Session-based authentication vs JWT
These are two important authentication approaches.
9.1 Session-based authentication
Typical flow:
1. User logs in.
2. Server validates credentials.
3. Server creates an HTTP session.
4. Server sends a session ID in a cookie.
5. Browser sends that cookie with subsequent requests.
6. Server uses the session to identify the user.

![alt text](session-based-auth.png)

Advantages:
- Server controls session lifecycle.
- Easy session invalidation.
- Convenient for traditional web applications.
Disadvantages:
- Server-side session storage is required.
- Distributed applications need session sharing or a strategy such as sticky sessions.
9.2 JWT authentication
JWT stands for JSON Web Token.

Typical flow:
1. User logs in.
2. Server validates credentials.
3. Server generates a signed JWT.
4. Client receives the token.
5. Client sends it in the Authorization header.
6. Server validates the token and authenticates the request.

![alt text](typical-flow.png)

Example request:
GET /api/contacts HTTP/1.1
Host: localhost:8081
Authorization: Bearer eyJhbGciOi...


A JWT commonly has three parts:
HEADER.PAYLOAD.SIGNATURE


Header: Contains token metadata and signing algorithm information.

Payload: Contains claims such as subject, expiration and roles.

Signature: Protects the token's integrity.

Important: A signed JWT is not automatically encrypted. Don't put passwords or sensitive secrets in its payload.
Session vs JWT comparison
Feature	Session	JWT
State	Server-side session	Token carries claims
Client sends	Session cookie	Usually bearer token
Server lookup	Session storage	Verify token
Revocation	Usually straightforward	Requires additional strategy
Distributed deployment	Shared session or affinity	Can simplify stateless authentication
Expiration	Session policy	Token expiry claim
JWT is not automatically better than sessions. Choose based on the application's architecture and security requirements.
===============================================================================================
10. What is a JWT access token?
A JWT access token typically contains claims such as:
{
  "sub": "dinesh",
  "roles": ["ADMIN"],
  "iat": 1798630000,
  "exp": 1798633600
}


These are illustrative values.
- sub: Subject, often username or user ID.
- roles: Application-specific claim.
- iat: Issued-at time.
- exp: Expiration time.
The server verifies the signature and validates relevant claims such as expiry and issuer.

Security best practices:
- Use a strong signing key or appropriate asymmetric key pair.
- Keep access tokens short-lived.
- Validate issuer, audience and expiration where applicable.
- Use HTTPS.
- Don't log complete access tokens.
- Design a refresh-token and revocation strategy.
- Protect tokens from browser-based theft.
===============================================================================================
11. Role-based access control (RBAC)
Let's implement access control for the Contact Management project.

Suppose we have these roles:
Role	Permissions
ADMIN	Create, read, update and delete
USER	Read contacts
MANAGER	Read and update contacts
We can enforce role-based access in the HTTP security configuration.
.requestMatchers(HttpMethod.GET, "/api/contacts/**")
    .hasAnyRole("ADMIN", "USER", "MANAGER")

.requestMatchers(HttpMethod.POST, "/api/contacts/**")
    .hasRole("ADMIN")

.requestMatchers(HttpMethod.PUT, "/api/contacts/**")
    .hasAnyRole("ADMIN", "MANAGER")

.requestMatchers(HttpMethod.DELETE, "/api/contacts/**")
    .hasRole("ADMIN")


Be careful with the order of request matchers. Spring applies the first matching authorization rule.
Method-level security
Sometimes you want security directly on a service method.

Enable method security:
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
}


Then:
@Service
public class ContactService {

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteContact(Long id) {
        // Delete contact
    }
}


Another example:
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public void updateContact(Long id) {
    // Update contact
}


Method-level security is particularly useful when the same service method can be reached through multiple entry points.
===============================================================================================
12. Authentication failures vs authorization failures
Another common interview question.
HTTP status	Meaning	Example
401 Unauthorized	Authentication is missing or invalid	User has no valid token
403 Forbidden	User is authenticated but lacks permission	USER attempts ADMIN operation
Spring Security has two important components:

AuthenticationEntryPoint

Handles authentication failures, commonly resulting in HTTP 401.

AccessDeniedHandler

Handles authorization failures, commonly resulting in HTTP 403.

Remember our previous exception-handling lesson? These security failures may happen inside the security filter chain, before your controller is invoked. That is why a normal @RestControllerAdvice handler may not handle them.
===============================================================================================
13. JWT security architecture – how everything fits together
Let's connect all the pieces.
Login
React sends username/password
AuthenticationManager
UserDetailsService + PasswordEncoder
Login success
JWT access token generated

Subsequent API requests
React sends Bearer JWT
JWT authentication filter
Validate token and set SecurityContext
Authorization checks
ContactController

A custom JWT filter is often implemented using OncePerRequestFilter.

However, for production, consider Spring Security's OAuth2 Resource Server support rather than automatically writing your own token-validation framework. It already provides standardized bearer-token processing.
===============================================================================================
14. Common security mistakes in real projects
Mistake	Why it is a problem
Plain-text passwords	Password exposure in a database breach
Disabling CSRF without understanding why	May expose cookie-authenticated operations
Long-lived JWT tokens	Greater exposure if stolen
Trusting roles sent by the frontend	Client input is not an authorization source
Exposing sensitive exception details	Can reveal internal application information
Logging passwords or tokens	Creates credential leakage
Securing only controllers	Other service entry points may bypass those checks
Hardcoding signing secrets	Secret exposure and rotation difficulties
===============================================================================================
15. Interview questions
Try to answer these in your own words.
1. What is the difference between authentication and authorization?
2. Explain the Spring Security filter chain.
3. What is the responsibility of AuthenticationManager?
4. What is the difference between AuthenticationProvider and UserDetailsService?
5. Why do we use PasswordEncoder?
6. What is the difference between hasRole() and hasAuthority()?
7. What is CSRF, and when can CSRF protection be disabled?
8. Explain session-based authentication vs JWT.
9. What is the difference between 401 and 403?
10. What is the purpose of SecurityContextHolder?
11. What is OncePerRequestFilter?
12. Why should JWT access tokens have an expiration time?
===============================================================================================
16. Five-question quiz
Answer all five questions. After submission, you'll receive inline feedback for every answer, just like our previous lessons.
Topic 13 quiz
5/5 answered

Q1. What is authentication?
Checking what operations a user can perform
Verifying the identity of a user
Encrypting a database
Creating a database session

Correct

Authentication verifies identity. Authorization determines which resources and operations that identity can access.


Q2. Which component coordinates authentication in Spring Security?
DispatcherServlet
AuthenticationManager
ContactRepository
EntityManager

Incorrect – correct answer: AuthenticationManager

AuthenticationManager coordinates authentication by delegating to suitable AuthenticationProvider implementations.


Q3. What does hasRole('ADMIN') normally check?
ADMIN
ROLE_ADMIN
ROLE_USER
AUTH_ADMIN

Incorrect – correct answer: ROLE_ADMIN

hasRole('ADMIN') conventionally checks for the authority ROLE_ADMIN.


Q4. What is the difference between HTTP 401 and 403?
401 means forbidden; 403 means not found
Both always mean invalid password
401 means authentication failure; 403 means access denied
401 means server error; 403 means success

Incorrect – correct answer: 401 means authentication failure; 403 means access denied

401 means the request lacks valid authentication. 403 means the authenticated identity lacks permission.


Q5. Why should passwords be stored using BCrypt or another suitable password-hashing algorithm?
To decrypt them during login
To make database queries faster
To store passwords in reversible form
To verify passwords without storing the original password

Incorrect – correct answer: To verify passwords without storing the original password

Password hashing is one-way. During login, the submitted password is checked against the stored hash using the encoder's matching function.


1/5
Your quiz score
===============================================================================================
17. Practical coding exercise
Hands-on exercise
Let's secure your existing Contact Management application.
Task 1 – Create an AppUser entity
Create an entity with:
Field	Type
id	Long
username	String
password	String
role	String
enabled	boolean
Use PostgreSQL to persist users.
Task 2 – Implement UserDetailsService
Implement:
UserDetailsService


Load the user from your AppUserRepository.

Return the username, encoded password and authorities.
Task 3 – Configure PasswordEncoder
Create a BCrypt PasswordEncoder bean.

Encode passwords before saving users.
Task 4 – Configure endpoint authorization
Implement the following access rules:
Endpoint	Access
/api/auth/register	Public
/api/auth/login	Public
GET /api/contacts/**	ADMIN or USER
POST /api/contacts/**	ADMIN
PUT /api/contacts/**	ADMIN or MANAGER
DELETE /api/contacts/**	ADMIN
Task 5 – Test security
Test these scenarios using Postman:
1. Call contacts API without authentication.
2. Authenticate as USER and retrieve contacts.
3. Authenticate as USER and attempt to delete a contact.
4. Authenticate as ADMIN and delete a contact.
5. Submit an incorrect password.
Record the HTTP status codes and responses.
Task 6 – Senior-level design question
Suppose you deploy your application across five Spring Boot instances behind a load balancer.

Would you prefer session-based authentication or JWT-based authentication?

Explain the advantages, disadvantages, token revocation strategy and security implications of your choice.
What comes next?
Topic 14 – Spring Profiles and External Configuration

We'll cover:
- application.properties
- application-dev.properties
- application-uat.properties
- application-prod.properties
- @Profile
- Profile-specific beans
- Environment variables
- Configuration precedence
- Secrets management
- Externalized configuration in Kubernetes
We'll use your existing Contact Management project and configure separate development, UAT and production environments.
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