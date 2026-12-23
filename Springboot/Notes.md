===============================================================================================
Spring Framework & Spring Boot Annotations – Categorized Cheat Sheet
===============================================================================================
Below is a categorized reference of commonly used Spring Framework, Spring Boot, Spring MVC, Spring Data JPA, Spring Security, Spring Transaction, Spring Batch and testing annotations.
===============================================================================================
1. Core Spring / Dependency Injection

Annotation						One-line explanation
@Component						Marks a Java class as a Spring-managed bean.
@Service						Marks a class as a service/business logic component.
@Repository						Marks a class as a data access component and enables persistence exception translation.
@Controller						Marks a class as an MVC controller that returns views.
@RestController					Combines @Controller and @ResponseBody to expose REST APIs.
@Autowired						Automatically injects a matching Spring bean.
@Qualifier						Specifies which bean to inject when multiple beans of the same type exist.
@Primary						Gives a bean preference when multiple candidates exist.
@Bean							Declares a method whose return object is managed by Spring.
@Configuration					Declares a class containing Spring bean configuration methods.
@ComponentScan					Tells Spring which packages to scan for components.
@Import							Imports additional configuration classes into the Spring context.
@Lazy							Delays bean initialization until it is first requested.
@Scope							Defines the lifecycle scope of a Spring bean.
@Value							Injects values from properties files or other supported property sources.
@PropertySource					Loads an additional properties file into Spring's environment.
@DependsOn						Specifies that another bean must be initialized first.
===============================================================================================
2. Spring Boot Annotations

Annotation						One-line explanation
@SpringBootApplication			Combines @Configuration, @EnableAutoConfiguration and @ComponentScan.
@EnableAutoConfiguration		Automatically configures beans based on classpath dependencies and application settings.
@ConfigurationProperties		Binds a group of external configuration properties to a Java class.
@EnableConfigurationProperties	Enables registration of classes annotated with @ConfigurationProperties.
@ConditionalOnProperty			Creates a bean only when a specified configuration property matches a condition.
@ConditionalOnClass				Creates a bean only when a specified class exists in the classpath.
@ConditionalOnMissingBean		Creates a bean only when a matching bean does not already exist.
@ConditionalOnBean				Creates a bean only when a specified bean exists.
@Profile						Activates a bean or configuration only for specified environments.
@ImportAutoConfiguration		Imports selected Spring Boot auto-configurations.
===============================================================================================
3. Spring MVC / REST API Annotations

Annotation						One-line explanation
@RequestMapping					Maps HTTP requests to controller classes or methods.
@GetMapping						Maps HTTP GET requests to a method.
@PostMapping					Maps HTTP POST requests to a method.
@PutMapping						Maps HTTP PUT requests to a method.
@PatchMapping					Maps HTTP PATCH requests to a method.
@DeleteMapping					Maps HTTP DELETE requests to a method.
@PathVariable					Extracts a value from the URL path.
@RequestParam					Extracts query parameters from an HTTP request.
@RequestBody					Converts the HTTP request body into a Java object.
@ResponseBody					Converts a method's return value into the HTTP response body.
@ResponseStatus					Specifies the HTTP status code returned by a controller method or exception.
@RequestHeader					Extracts a value from an HTTP request header.
@CookieValue					Extracts a value from an HTTP cookie.
@ModelAttribute					Binds request parameters to a model object.
@CrossOrigin					Enables Cross-Origin Resource Sharing (CORS) for an endpoint or controller.
@ExceptionHandler				Handles specific exceptions within a controller.
@ControllerAdvice				Provides centralized exception handling and shared controller functionality.
@RestControllerAdvice			Combines @ControllerAdvice and @ResponseBody for global REST exception handling.
@InitBinder						Customizes request-data binding and property editors.
===============================================================================================
4. Spring Data JPA / Hibernate Annotations

Annotation						One-line explanation
@Entity							Marks a Java class as a database entity.
@Table							Specifies the database table mapped to an entity.
@Id								Marks the primary key of an entity.
@GeneratedValue					Configures automatic primary-key generation.
@Column							Configures the database column mapping.
@Transient						Excludes a field from JPA persistence.
@Enumerated						Defines how an enum is stored in the database.
@Temporal						Defines the mapping of legacy Java date/time types.
@OneToOne						Defines a one-to-one entity relationship.
@OneToMany						Defines a one-to-many entity relationship.
@ManyToOne						Defines a many-to-one entity relationship.
@ManyToMany						Defines a many-to-many entity relationship.
@JoinColumn						Specifies the foreign-key column used in a relationship.
@JoinTable						Specifies the intermediate table used for entity relationships.
@Embedded						Includes an embeddable object's fields in the owning entity's table.
@Embeddable						Marks a reusable value object whose fields are stored in another entity's table.
@Version						Enables optimistic locking using a version field.
@EntityListeners				Registers entity lifecycle listeners.
@PrePersist						Executes a callback before an entity is inserted.
@PostPersist					Executes a callback after an entity is inserted.
@PreUpdate						Executes a callback before an entity is updated.
@PostLoad						Executes a callback after an entity is loaded.
===============================================================================================
5. Spring Data Repository Annotations

Annotation				One-line explanation
@EnableJpaRepositories	Enables scanning and registration of Spring Data JPA repositories.
@Query					Defines a custom JPQL or native SQL query for a repository method.
@Modifying				Marks a repository query as an UPDATE or DELETE operation.
@Param					Binds a method parameter to a named query parameter.
@Procedure				Maps a repository method to a database stored procedure.
@Lock					Specifies the lock mode for a repository query.
@EntityGraph			Specifies which entity relationships should be fetched.
@CreatedDate			Automatically records when an entity was created.
@LastModifiedDate		Automatically records when an entity was last modified.
@CreatedBy				Records the user who created an entity.
@LastModifiedBy			Records the user who last modified an entity.
@EnableJpaAuditing		Enables automatic auditing of entity creation and modification details.
===============================================================================================
6. Spring Transaction Management

Annotation						One-line explanation
@Transactional					Executes a method or class within a database transaction.
@EnableTransactionManagement	Enables annotation-driven transaction management.
Important 						@Transactional attributes:
Attribute						One-line explanation
propagation						Defines how a transaction behaves when another transaction already exists.
isolation						Defines the transaction isolation level.
readOnly						Marks a transaction as read-only where supported.
timeout							Defines the maximum transaction execution time.
rollbackFor						Specifies exception types that trigger transaction rollback.
noRollbackFor					Specifies exception types that should not trigger transaction rollback.
===============================================================================================
7. Spring Security Annotations

Annotation					One-line explanation
@EnableWebSecurity			Enables Spring Security's web security configuration.
@EnableMethodSecurity		Enables method-level security annotations.
@PreAuthorize				Checks authorization before executing a method.
@PostAuthorize				Checks authorization after a method executes.
@Secured					Restricts method access based on security roles.
@RolesAllowed				Restricts method access to specified roles.
@AuthenticationPrincipal	Injects the currently authenticated principal into a controller method.
@WithMockUser				Runs a security test with a simulated authenticated user.
@WithUserDetails			Runs a security test using a user loaded through UserDetailsService.
===============================================================================================
8. Spring Scheduling / Async Annotations

Annotation			One-line explanation
@EnableScheduling	Enables scheduled task execution.
@Scheduled			Executes a method periodically or according to a cron expression.
@EnableAsync		Enables asynchronous method execution.
@Async				Executes a method asynchronously using a Spring-managed executor.
===============================================================================================
9. Spring Cache Annotations

Annotation			One-line explanation
@EnableCaching		Enables Spring's annotation-driven caching mechanism.
@Cacheable			Retrieves a value from the cache or executes the method and caches its result.
@CachePut			Always executes the method and updates the cache with its result.
@CacheEvict			Removes entries from the cache.
@Caching			Groups multiple cache operations on a single method.
@CacheConfig		Defines common cache settings for a class.
===============================================================================================
10. Spring Batch Annotations

Annotation				One-line explanation
@EnableBatchProcessing	Enables Spring Batch infrastructure configuration.
@SpringBatchTest		Provides utilities for testing Spring Batch jobs and steps.
@BeforeJob				Executes a method before a batch job starts.
@AfterJob				Executes a method after a batch job finishes.
@BeforeStep				Executes a method before a batch step starts.
@AfterStep				Executes a method after a batch step finishes.
@StepScope				Creates a bean whose lifecycle is scoped to a running batch step.
@JobScope				Creates a bean whose lifecycle is scoped to a running batch job.
===============================================================================================
11. Spring Testing Annotations

Annotation				One-line explanation
@SpringBootTest			Loads the full Spring Boot application context for integration testing.
@WebMvcTest				Loads only the Spring MVC components required for controller testing.
@DataJpaTest			Loads JPA-related components for repository testing.
@MockBean				Replaces or creates a Spring bean with a Mockito mock (deprecated in newer Spring Boot versions).
@MockitoBean			Replaces or creates a Spring bean with a Mockito mock.
@AutoConfigureMockMvc	Configures MockMvc for testing HTTP endpoints without starting a real server.
@TestConfiguration		Defines additional configuration specifically for tests.
@ActiveProfiles			Activates specific Spring profiles during testing.
@DirtiesContext			Marks the application context as modified so Spring rebuilds it when required.
@Sql					Executes SQL scripts before or after a test.
===============================================================================================
12. Spring AOP Annotations

Annotation					One-line explanation
@Aspect						Marks a class as an Aspect-Oriented Programming aspect.
@Before						Executes advice before a matched method executes.
@After						Executes advice after a matched method completes, whether successfully or exceptionally.
@AfterReturning				Executes advice after a matched method returns successfully.
@AfterThrowing				Executes advice when a matched method throws an exception.
@Around						Wraps method execution and controls when or whether the original method executes.
@Pointcut					Defines a reusable expression identifying methods to intercept.
@EnableAspectJAutoProxy		Enables Spring's annotation-driven AOP proxy support.
===============================================================================================
13. Spring WebSocket / Messaging Annotations

Annotation						One-line explanation
@EnableWebSocket				Enables raw WebSocket support in Spring MVC.
@EnableWebSocketMessageBroker	Enables WebSocket messaging with a message broker.
@MessageMapping					Maps incoming WebSocket messages to handler methods.
@SendTo							Sends a handler's return value to a specified messaging destination.
@SendToUser						Sends a message to a destination associated with the current user.
@Payload						Binds the message payload to a method parameter.
@Header							Extracts a specific message header.
@Headers						Injects all message headers into a method parameter.
===============================================================================================
14. Spring Cloud / Microservices Annotations

Annotation				One-line explanation
@EnableDiscoveryClient	Enables service discovery integration when supported by the discovery implementation.
@LoadBalanced			Configures a RestClient or RestTemplate builder/client for service-name-based load balancing.
@FeignClient			Declares a declarative HTTP client for communicating with another service.
@EnableFeignClients		Enables scanning and registration of Feign clients.
@CircuitBreaker			Applies circuit-breaker behavior to a method using a supported implementation.
@Retry					Applies retry behavior using supported Spring resilience infrastructure.
@RefreshScope			Allows supported beans to be recreated when refreshed configuration changes.
@EnableConfigServer		Enables Spring Cloud Config Server functionality.
@EnableEurekaClient		Legacy Eureka client annotation; generally unnecessary in modern Spring Cloud setups.
===============================================================================================
15. Quick revision – Most important annotations for a Senior Java Engineer

These are the annotations I recommend knowing particularly well for Spring Boot development and senior-level interviews.

Category				Must-know annotations
Dependency Injection	@Component, @Service, @Repository, @Autowired, @Qualifier, @Bean
Spring Boot				@SpringBootApplication, @Configuration, @ConfigurationProperties, @Profile
REST API				@RestController, @GetMapping, @PostMapping, @PathVariable, @RequestBody
JPA						@Entity, @Id, @OneToMany, @ManyToOne, @JoinColumn, @Version
Transactions			@Transactional
Security				@PreAuthorize, @EnableMethodSecurity
Caching					@Cacheable, @CachePut, @CacheEvict
Scheduling				@Scheduled, @Async
Exception Handling		@RestControllerAdvice, @ExceptionHandler
Testing					@SpringBootTest, @WebMvcTest, @DataJpaTest, @MockitoBean
AOP						@Aspect, @Around, @Before
Microservices			@FeignClient, @EnableFeignClients, @LoadBalanced
===============================================================================================
Important: These annotations come from different packages and modules: Spring Framework, Spring Boot, Spring Data, Jakarta Persistence, Spring Security and Spring Cloud. Some are version-specific or legacy; not all are required in every Spring Boot application.

For your Spring Boot 4.1.x + Java 17 learning path, I can next explain these annotations with actual code examples, including how Spring internally processes them.
===============================================================================================

===============================================================================================
6. Real-world example: Contact Management System

For your Spring Boot application, I would organize the classes like this:

Class				Annotation								Reason
ContactController	@RestController							Exposes REST endpoints
ContactService		@Service								Implements contact business logic
ContactRepository	@Repository or Spring Data interface	Database operations
ContactValidator	@Component								Reusable validation component
ApplicationConfig	@Configuration							Application configuration
ObjectMapper		@Bean									Explicit Jackson configuration
RedisTemplate		@Bean									Explicit Redis configuration
RestClient			@Bean									Configure external HTTP client
===============================================================================================
7. Senior-level interview question
Can I replace @Service with @Component?

Yes!
@Component
public class ContactService {
}

This works perfectly fine. Spring registers it as a Bean.

However, prefer @Service because it communicates the architectural responsibility of the class.

Similarly, @Service itself is a specialization of @Component.

Remember this simple rule:
Situation												Choose
My own business logic class								@Service
My own generic reusable class							@Component
I need to explicitly construct/configure an object		@Bean

One important point: Don't use @Bean and @Component together to register the same class unnecessarily. That can create duplicate beans and injection ambiguity.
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