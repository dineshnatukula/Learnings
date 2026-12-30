===============================================================================================
Java 17 Streams – Practical Examples from Basic to Advanced
Java Streams are one of the most important features introduced in Java 8. They allow us to process collections of data using a declarative programming approach.

Since you're working with Java 17 and Spring Boot, I'll use practical examples relevant to real-world backend development.

We'll cover the following topics.
===============================================================================================
1. Java Streams learning roadmap
#	Concept									Practical example
1.	filter()								Find employees with salary above ₹50,000
2.	map()									Extract employee names
3.	collect()								Convert Stream into List or Set
4.	sorted()								Sort employees by salary
5.	distinct()								Remove duplicate elements
6.	limit() and skip()						Pagination
7.	reduce()								Calculate total salary
8.	forEach()								Iterate over elements
9.	anyMatch(), allMatch(), noneMatch()		Validate records
10.	findFirst() and findAny()				Find matching records
11.	flatMap()								Flatten nested collections
12.	groupingBy()							Group employees by department
13.	partitioningBy()						Divide employees into two groups
14.	toMap()									Convert List into Map
15.	Optional with Streams					Handle missing values
16.	Parallel Streams						Parallel processing
17.	Complex Stream pipelines				Real-world business scenarios
18. mapToDouble								Convert to DoubleStream.
	- average()								Performs average on the numerical stream
	- sum()									Performs sum on the numerical stream
	- min()									Performs min on the numerical stream
	- max()									Performs max on the numerical stream
	- count()								Performs count on the numerical stream
19. mapToInt								Convert to IntStream
20. average()								Calculate average

Let's start with a common employee dataset.
===============================================================================================
2. Common dataset
We'll reuse this dataset across our examples.
import java.util.*;
import java.util.stream.*;

record Employee(
    int id,
    String name,
    String department,
    double salary,
    int age
) {}

public class StreamExamples {

    public static void main(String[] args) {

        List<Employee> employees = List.of(
            new Employee(1, "Dinesh", "IT", 90000, 35),
            new Employee(2, "Ravi", "HR", 45000, 29),
            new Employee(3, "Kiran", "IT", 75000, 32),
            new Employee(4, "Suresh", "Finance", 60000, 40),
            new Employee(5, "Arun", "HR", 50000, 27),
            new Employee(6, "Mahesh", "IT", 110000, 38)
        );
    }
}
===============================================================================================
3. filter() – Filtering records
Requirement: Find all employees whose salary is greater than ₹70,000.

Traditional Java:
List<Employee> result = new ArrayList<>();

for (Employee employee : employees) {
    if (employee.salary() > 70000) {
        result.add(employee);
    }
}


Using Streams:
List<Employee> result = employees.stream()
        .filter(e -> e.salary() > 70000)
        .toList();


Output:
Dinesh - 90000
Kiran  - 75000
Mahesh - 110000


Understanding the execution:
employees.stream()
Creates a Stream of Employee objects
filter(e → e.salary() > 70000)
Only matching employees pass through
toList()
Collects the matching employees into a List

Important points:
- stream() creates a sequential Stream.
- filter() is an intermediate operation.
- toList() is a terminal operation.
- Streams do not modify the original collection.
- A Stream cannot be reused after a terminal operation.
===============================================================================================
4. map() – Transforming records
Requirement: Extract only employee names.
List<String> names = employees.stream()
        .map(Employee::name)
        .toList();


Output:
[Dinesh, Ravi, Kiran, Suresh, Arun, Mahesh]


Here, we transformed:

Stream<Employee> → Stream<String>

Another example: Convert employee names to uppercase.
List<String> names = employees.stream()
        .map(e -> e.name().toUpperCase())
        .toList();


Output:
[DINESH, RAVI, KIRAN, SURESH, ARUN, MAHESH]


Real-world Spring Boot example:

Imagine your repository returns List<Contact> but your REST API expects List<ContactResponse>.
List<ContactResponse> responses = contacts.stream()
        .map(contact -> new ContactResponse(
                contact.getId(),
                contact.getFirstName(),
                contact.getLastName()
        ))
        .toList();


This is a very common use of map() in service-layer code.v 
===============================================================================================
5. sorted() – Sorting records

Requirement: Sort employees by salary in ascending order.
List<Employee> result = employees.stream()
        .sorted(Comparator.comparingDouble(Employee::salary))
        .toList();


Descending order:
List<Employee> result = employees.stream()
        .sorted(Comparator.comparingDouble(Employee::salary)
                .reversed())
        .toList();


Sort employees by name:
List<Employee> result = employees.stream()
        .sorted(Comparator.comparing(Employee::name))
        .toList();
===============================================================================================
6. distinct() – Removing duplicates
List<Integer> numbers = List.of(
        10, 20, 30, 10, 20, 40, 50
);

List<Integer> result = numbers.stream()
        .distinct()
        .toList();

System.out.println(result);

Output:
[10, 20, 30, 40, 50]

Note: For custom objects, distinct() uses equals() and hashCode() to identify duplicates.
===============================================================================================
7. limit() and skip() – Pagination
Imagine you have 100 employees and want to retrieve page 2 with 10 records per page.
int page = 2;
int size = 10;

List<Employee> result = employees.stream()
        .skip((long) (page - 1) * size)
        .limit(size)
        .toList();

For actual Spring Boot production applications, database-level pagination using Spring Data Pageable is generally preferable to loading all records and paginating in memory.
===============================================================================================
8. Your practice quiz
Try these five questions before moving to the advanced operations.
Java Streams – Quiz 1
5/5 answered

1. Which Stream operation is used to filter employees based on salary?
map()
filter()
collect()
reduce()

Correct
filter() selects elements that satisfy a given condition.

2. What is the output type after map(Employee::name)?
Stream<Employee>
List<Employee>
Stream<String>
String

Correct
map() transforms each Employee into a String, producing Stream<String>.

3. Which is a terminal operation?
filter()
map()
sorted()
toList()

Correct
toList() is terminal. It triggers Stream pipeline execution.

4. Which operation removes duplicate elements?
skip()
distinct()
limit()
sorted()

Correct
distinct() removes duplicates based on equality.

5. What does skip(5) do?
Returns first 5 records
Removes last 5 records
Skips first 5 records
Sorts 5 records

Correct
skip(5) ignores the first five elements in the Stream.

Score: 5/5
===============================================================================================
9. Practical exercise
Write Java Stream code for these requirements using the employee dataset above.
1. Find all employees working in the IT department.
		List<Employee> itDeptEmp = employees.stream()
					.filter(e -> e.department.equals("itdept"))
					.toList();
2. Find employees whose age is greater than 30.
		List<Employee> itDeptEmp = employees.stream()
					.filter(e -> e.getAge() > 30)
					.toList();
3. Extract employee names and sort them alphabetically.
		List<String> employeeNames = employees.stream()
			.map(Employee::getName)
			.sorted()
			.toList();
4. Find the employee with the highest salary.

5. Calculate the average salary of all employees.

My recommendation: Try writing the five solutions yourself. Share your code, and I'll review it with inline feedback, explain improvements, and show alternative approaches.

Next, we'll cover reduce(), anyMatch(), allMatch(), findFirst(), and Optional with practical backend scenarios.
===============================================================================================

===============================================================================================
Part 2: Remaining Stream Operations
===============================================================================================
Let's continue from where we stopped. We'll cover the remaining important Stream functions, including practical examples from real-world Spring Boot service-layer development.

First, your previous quiz answers were all correct.
5/5 – Excellent!
1. reduce() – Aggregating elements
reduce() combines multiple elements into a single result.

Scenario: Calculate the total salary of all employees.
double totalSalary = employees.stream()
        .map(Employee::salary)
        .reduce(0.0, Double::sum);

System.out.println(totalSalary);


Output:
430000.0


How does it work?
The reduce operation progressively combines values:
![alt text](progressively-combine-values.png)

Final result: 430000

Other reduce examples
Find the product of numbers:
int result = List.of(1, 2, 3, 4, 5)
        .stream()
        .reduce(1, (a, b) -> a * b);


Output: 120

Find the highest salary:
Optional<Double> highestSalary = employees.stream()
        .map(Employee::salary)
        .reduce(Double::max);


Notice that this version returns Optional<Double> because we haven't supplied an identity value.

Important: For simple numeric aggregation, prefer mapToDouble().sum(), average(), max() and min() where appropriate. They're more readable and avoid unnecessary boxing.
double total = employees.stream()
        .mapToDouble(Employee::salary)
        .sum();
===============================================================================================
2. anyMatch() – Check whether any element matches
Scenario: Check whether at least one employee belongs to the Finance department.
boolean exists = employees.stream()
        .anyMatch(e -> e.department().equals("Finance"));

System.out.println(exists);


Output:
true


Real-world example:
boolean emailExists = contacts.stream()
        .anyMatch(c -> c.getEmail().equalsIgnoreCase(email));


Useful for checking duplicate emails before inserting a contact.
===============================================================================================
3. allMatch() – Check whether all elements match
Scenario: Check whether all employees earn more than ₹30,000.
boolean result = employees.stream()
        .allMatch(e -> e.salary() > 30000);


Output:
true


This returns true only if every element satisfies the condition.
===============================================================================================
4. noneMatch() – Check whether no elements match
Scenario: Verify that no employee belongs to the Legal department.
boolean result = employees.stream()
        .noneMatch(e -> e.department().equals("Legal"));


Output:
true
===============================================================================================
Interview point: All three are short-circuiting terminal operations. They can stop processing once the result is known.

Also, on an empty Stream, anyMatch() returns false, while allMatch() and noneMatch() return true.
===============================================================================================
5. findFirst() – Find the first matching element
Scenario: Find the first employee whose salary is greater than ₹70,000.
Optional<Employee> employee = employees.stream()
        .filter(e -> e.salary() > 70000)
        .findFirst();


Access the result:
employee.ifPresent(System.out::println);


Output:
Employee[id=1, name=Dinesh, ...]


You can also use:
Employee result = employees.stream()
        .filter(e -> e.salary() > 70000)
        .findFirst()
        .orElseThrow(() ->
                new RuntimeException("Employee not found"));


Why Optional?

Because there might not be any employee satisfying the condition.
===============================================================================================
6. findAny() – Find any matching element
Optional<Employee> employee = employees.stream()
        .filter(e -> e.department().equals("IT"))
        .findAny();


Difference:
- findFirst() returns the first matching element according to encounter order.
- findAny() can return any matching element.
For sequential streams, findAny() often behaves like findFirst(), but this isn't guaranteed by its contract.

For parallel streams, findAny() can be useful when you don't care which matching element is returned.
===============================================================================================
7. flatMap() – Flatten nested collections
This is one of the most important Stream operations for backend developers.

Scenario: Each employee has multiple skills. We want to get one combined list of all skills.

Consider this dataset:
record EmployeeSkill(
    String name,
    List<String> skills
) {}

List<EmployeeSkill> employeeSkills = List.of(
    new EmployeeSkill("Dinesh",
        List.of("Java", "Spring Boot", "Kafka")),

    new EmployeeSkill("Ravi",
        List.of("Python", "AWS")),

    new EmployeeSkill("Kiran",
        List.of("Java", "Docker", "Kubernetes"))
);


Using map()
List<List<String>> skills = employeeSkills.stream()
        .map(EmployeeSkill::skills)
        .toList();


Output:
[
  [Java, Spring Boot, Kafka],
  [Python, AWS],
  [Java, Docker, Kubernetes]
]


We get a nested List.
Using flatMap()
List<String> skills = employeeSkills.stream()
        .flatMap(e -> e.skills().stream())
        .toList();


Output:
[Java, Spring Boot, Kafka, Python, AWS,
 Java, Docker, Kubernetes]


Understanding map vs flatMap
map()
Employee 1 → [Java, Spring]

Employee 2 → [Python, AWS]

List of Lists

flatMap()
Java, Spring, Python, AWS

Single flattened List


Real-world Spring Boot example:

Imagine you have customers, and each customer has multiple orders.

You want to get all orders across all customers.
List<Order> allOrders = customers.stream()
        .flatMap(customer ->
                customer.getOrders().stream())
        .toList();

This is a very common use case for flatMap().
===============================================================================================
8. groupingBy() – Group elements based on a property

Scenario: Group employees by department.
Map<String, List<Employee>> result = employees.stream()
        .collect(Collectors.groupingBy(Employee::department));


Output:
{
  IT      = [Dinesh, Kiran, Mahesh],
  HR      = [Ravi, Arun],
  Finance = [Suresh]
}


More practical grouping examples
Example 1: Count employees in each department
Map<String, Long> result = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.counting()
        ));


Output:
{
  IT=3,
  HR=2,
  Finance=1
}


Example 2: Calculate average salary by department
Map<String, Double> result = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.averagingDouble(Employee::salary)
        ));


Output:
{
  IT=91666.67,
  HR=47500.0,
  Finance=60000.0
}


Example 3: Find the highest-paid employee in each department
Map<String, Optional<Employee>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::department,
                        Collectors.maxBy(
                                Comparator.comparingDouble(
                                        Employee::salary)
                        )
                ));

This is a particularly useful pattern for reporting and analytics.
===============================================================================================
9. partitioningBy() – Divide records into two groups

partitioningBy() is similar to groupingBy(), but it always creates two groups based on a Boolean condition.

Scenario: Separate employees into high-salary and low-salary groups.
Map<Boolean, List<Employee>> result =
        employees.stream()
                .collect(Collectors.partitioningBy(
                        e -> e.salary() >= 70000
                ));


Output:
{
  true  = [Dinesh, Kiran, Mahesh],
  false = [Ravi, Suresh, Arun]
}


Here:
- true = salary greater than or equal to ₹70,000.
- false = salary below ₹70,000.
groupingBy vs partitioningBy
groupingBy	partitioningBy
Groups by a property	Splits based on a condition
Returns Map with property keys	Returns Map with Boolean keys
Can produce multiple groups	Produces two groups
===============================================================================================
10. toMap() – Convert List into Map
Scenario: Convert employees into a Map where employee ID is the key and Employee is the value.
Map<Integer, Employee> result = employees.stream()
        .collect(Collectors.toMap(
                Employee::id,
                Function.identity()
        ));


Output conceptually:
{
  1 = Dinesh,
  2 = Ravi,
  3 = Kiran,
  4 = Suresh,
  5 = Arun,
  6 = Mahesh
}


Function.identity() means return the current object without modifying it.
Handling duplicate keys
Suppose we want department as the key and employee name as the value.
Map<String, String> result = employees.stream()
        .collect(Collectors.toMap(
                Employee::department,
                Employee::name
        ));


This throws IllegalStateException because multiple employees belong to the same department.

Use a merge function:
Map<String, String> result = employees.stream()
        .collect(Collectors.toMap(
                Employee::department,
                Employee::name,
                (existing, replacement) ->
                        existing + ", " + replacement
        ));


Output:
{
  IT = Dinesh, Kiran, Mahesh,
  HR = Ravi, Arun,
  Finance = Suresh
}
===============================================================================================
11. peek() – Debugging Stream pipelines
peek() lets you inspect elements as they pass through a Stream pipeline.
List<String> result = employees.stream()
        .filter(e -> e.salary() > 50000)
        .peek(e -> System.out.println("After filter: " + e.name()))
        .map(Employee::name)
        .peek(name -> System.out.println("After map: " + name))
        .toList();


Useful for debugging intermediate operations.

Important: peek() is an intermediate operation and is lazy. Without a terminal operation, its action might never execute.

Avoid using peek() for business logic or modifying external state.
===============================================================================================
12. Primitive Stream operations
Java provides specialized Stream types:
- IntStream
- LongStream
- DoubleStream
These help avoid unnecessary boxing and unboxing.

Example: Calculate total salary
double total = employees.stream()
        .mapToDouble(Employee::salary)
        .sum();


Calculate average salary:
OptionalDouble average = employees.stream()
        .mapToDouble(Employee::salary)
        .average();


Find maximum salary:
OptionalDouble max = employees.stream()
        .mapToDouble(Employee::salary)
        .max();


Generate numbers:
IntStream.range(1, 6)
        .forEach(System.out::println);


Output:
1
2
3
4
5


range() excludes the upper bound.
IntStream.rangeClosed(1, 5)


Includes the upper bound.
===============================================================================================
13. takeWhile() and dropWhile()
Introduced in Java 9, these operations work with ordered streams.

Consider:
List<Integer> numbers =
        List.of(2, 4, 6, 8, 9, 10, 12);


takeWhile()

Takes elements while the condition is true, then stops.
List<Integer> result = numbers.stream()
        .takeWhile(n -> n % 2 == 0)
        .toList();


Output:
[2, 4, 6, 8]


It stops when it reaches 9.

dropWhile()

Drops elements while the condition is true, then returns the remaining elements.
List<Integer> result = numbers.stream()
        .dropWhile(n -> n % 2 == 0)
        .toList();


Output:
[9, 10, 12]


Important difference:
- takeWhile() takes the matching prefix.
- dropWhile() skips the matching prefix.
- Neither operation means filter all matching or nonmatching elements.
===============================================================================================
14. mapMulti() – Another way to flatten data
Java 16 introduced mapMulti().

It can perform one-to-many transformations and can be an alternative to flatMap().

Example:
List<String> result = employees.stream()
        .<String>mapMulti((employee, consumer) -> {
            consumer.accept(employee.name());
            consumer.accept(employee.department());
        })
        .toList();


Output:
[Dinesh, IT, Ravi, HR, Kiran, IT, ...]


Think of it as emitting zero or more output elements for each input element.

For ordinary nested collections, flatMap() is generally more readable.
===============================================================================================
15. Parallel Streams
Parallel Streams allow processing elements using multiple threads.
employees.parallelStream()
        .filter(e -> e.salary() > 70000)
        .forEach(System.out::println);


Difference:
employees.stream();          // Sequential
employees.parallelStream();  // Parallel


Important considerations:
1. Parallel Streams use the common ForkJoinPool by default.
2. Execution order is not guaranteed with forEach().
3. Avoid shared mutable state.
4. Parallel processing is not automatically faster.
5. Be careful when using them inside Spring Boot applications with high concurrent traffic.
For most database-backed service operations, start with sequential Streams unless profiling demonstrates a benefit from parallel processing.
===============================================================================================
16. Other useful Stream methods
Here are a few additional methods worth knowing.
Method					Purpose								Example
Stream.of()				Create Stream from values			"Stream.of(""A"",""B"")"
Stream.concat()			Combine two Streams					Stream.concat(s1,s2)
Stream.generate()		Generate values						Stream.generate(Math::random)
Stream.iterate()		Generate sequence					Stream.iterate(1,n->n+1)
count()					Count elements						employees.stream().count()
min()					Find minimum						.min(Comparator.naturalOrder())
max()					Find maximum						.max(Comparator.naturalOrder())
toArray()				Convert into array					.toArray()
summaryStatistics()		Get numeric statistics				IntStream.summaryStatistics()
sequential()			Switch to sequential mode			.sequential()
unordered()				Remove encounter-order constraint	.unordered()
===============================================================================================
Example of summaryStatistics():
DoubleSummaryStatistics stats = employees.stream()
        .mapToDouble(Employee::salary)
        .summaryStatistics();

System.out.println(stats.getCount());
System.out.println(stats.getSum());
System.out.println(stats.getAverage());
System.out.println(stats.getMax());
System.out.println(stats.getMin());


This is particularly useful when generating reports.
===============================================================================================
17. Real-world interview practice
Let's combine multiple Stream operations into realistic backend scenarios.
Scenario 1: Employee salary report
Requirements:
1. Consider only IT employees.
2. Sort them by salary descending.
3. Extract employee names.
4. Return the result as a List.
Expected output:
[Mahesh, Dinesh, Kiran]


Scenario 2: Department-wise employee count
Expected output:
IT      = 3
HR      = 2
Finance = 1


Scenario 3: Find the second-highest salary
Expected output:
90000


Hint: mapToDouble(), distinct(), boxed(), sorted(), skip() and findFirst().
Scenario 4: Find employees earning above the average salary
Expected output:
Dinesh
Mahesh


Hint: Calculate average first, then use filter().
Scenario 5: Convert employee List into department-wise names
Expected output:
IT      = [Dinesh, Kiran, Mahesh]
HR      = [Ravi, Arun]
Finance = [Suresh]


Hint: groupingBy() combined with mapping().
===============================================================================================
18. Quiz – Advanced Java Streams
Advanced Streams Quiz
5/5 answered

1. What is the primary difference between map() and flatMap()?
map sorts, flatMap filters
map transforms one element, flatMap can produce multiple flattened elements
They are identical
flatMap only works with numbers

Correct

map transforms each element into one result. flatMap maps each element to a Stream and flattens the results.

2. Which Collector is used to group employees by department?
partitioningBy()
toMap()
groupingBy()
joining()

Correct

groupingBy() creates a Map containing groups based on a classification function.

3. What happens if toMap() encounters duplicate keys without a merge function?
It keeps the first value
It keeps the last value
It throws IllegalStateException
It returns null

Correct

Duplicate keys cause IllegalStateException unless a merge function is supplied.

4. What does takeWhile(n -> n < 5) do on [1, 2, 3, 6, 4]?
[1, 2, 3]
[1, 2, 3, 4]
[6, 4]
[4]

Correct

takeWhile() takes the matching prefix and stops at the first element that fails the condition.

5. Which statement about parallelStream() is correct?
It always executes faster
It always preserves forEach order
It uses multiple threads and may not preserve encounter order with forEach
It creates a new thread for every element

Correct

Parallel streams can process elements concurrently. forEach() does not guarantee encounter order; forEachOrdered() preserves it.

5/5
===============================================================================================
19. Practical assignment
I recommend writing the following five programs without referring to the examples above.
===============================================================================================
1. Find the second-highest-paid employee.
		Optional<Employee> secondHighest = employees.stream()
        .sorted(Comparator.comparingDouble(Employee::salary)
                .reversed())
        .skip(1)
        .findFirst();

		The above solution finds the second employee in salary order, not the second-highest distinct salary.

The correct solution for the second-highest distinct salary is:
Optional<Employee> secondHighest = employees.stream()
        .sorted(Comparator.comparingDouble(Employee::salary)
                .reversed())
        .collect(Collectors.collectingAndThen(
                Collectors.toMap(
                        Employee::salary,
                        Function.identity(),
                        (existing, replacement) -> existing
                ),
                map -> map.values().stream()
                        .skip(1)
                        .findFirst()
        ));

		A simpler and more readable approach is:
Optional<Double> secondHighestSalary = employees.stream()
        .map(Employee::salary)
        .distinct()
        .sorted(Comparator.reverseOrder())
        .skip(1)
        .findFirst();

Optional<Employee> secondHighestEmployee =
        secondHighestSalary.flatMap(salary ->
                employees.stream()
                        .filter(e -> e.salary() == salary)
                        .findFirst()
        );


Output:
Dinesh - 90000


Interview tip: Always clarify whether the interviewer wants the second-highest salary or the second employee in descending salary order.
===============================================================================================
2. Group employees by department and calculate total salary per department.
	Map<String, Double> result = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.summingDouble(Employee::salary)
        ));

or

		Map<String, List<Double>> result = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.mapping(
                        Employee::salary,
                        Collectors.toList()
                )
        ));
===============================================================================================
3. Find employees whose salary is greater than the company's average salary.
	double averageSalary = employees.stream()
			.mapToDouble(Employee::salary)
			.average()
			.orElse(0.0);

	List<Employee> result = employees.stream()
        .filter(e -> e.salary() > averageSalary)
        .toList();
===============================================================================================
4. Find the department having the highest average salary.
	Map<String, Double> departmentAverage = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.averagingDouble(Employee::salary)
        ));

	Optional<Map.Entry<String, Double>> result =
			departmentAverage.entrySet()
					.stream()
					.max(Map.Entry.comparingByValue());

	result.ifPresent(System.out::println);

Alternative: Combine everything into one pipeline
	Optional<Map.Entry<String, Double>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::department,
                        Collectors.averagingDouble(Employee::salary)
                ))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue());
===============================================================================================
5. Convert employees into Map<String, List<String>>, where department is the key and employee names are the values.

	Map<String, List<String>> result = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.mapping(
                        Employee::name,
                        Collectors.toList()
                )
        ));
===============================================================================================
One important interview concept to remember:

Java Stream operations are broadly divided into:

Category			Operations
Intermediate		filter, map, flatMap, sorted, distinct, peek, limit, skip, takeWhile, dropWhile
Terminal			collect, toList, reduce, forEach, count, min, max, findFirst, findAny, anyMatch, allMatch, noneMatch

Intermediate operations are lazy. Terminal operations trigger pipeline execution.

My suggestion: Complete the five assignments and share your Java code. I'll review each solution, provide inline feedback, explain alternative implementations, and highlight interview-level improvements before we move to the next Java topic.
===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================