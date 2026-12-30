import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.*;

public class Streams {
	public static void main(String[] args) {
		List<Employee> employees = StreamExamples.getEmployees();

		// Task 1: Filter employees with salary greater than 50000
		// Filter employees with salary greater than 60000
		List<Employee> highestPaidEmployees = employees.stream()
				.filter(employee -> employee.salary() > 50000)
				.toList();
		System.out.println("Highest Salary Employees:" + highestPaidEmployees);

		// Task 2: Fetch all names from the employee list.
		List<String> employeeNames = employees.stream()
				.map(Employee::name)
				.toList();
		System.out.println("Employee Names:" + employeeNames);

		// Task 3: Convert employee names to lowercase.
		List<String> lowercaseNames = employees.stream()
				.map(emp -> emp.name().toLowerCase())
				.toList();
		System.out.println("Lowercase Names:" + lowercaseNames);

		// Task 4: Sort the employess based on salary.
		List<Employee> sortedEmployees = employees.stream()
				.sorted(Comparator.comparingDouble(Employee::salary))
				.toList();
		System.out.println("Sorted Employees by Salary:" + sortedEmployees);

		// Task 5: Sorted employees based on salary in descending order.
		List<Employee> sortedEmployeeDescending = employees.stream()
				.sorted(Comparator.comparingDouble(Employee::salary)
						.reversed())
				.toList();
		System.out.println("Sorted Employees by Salary Descending:" + sortedEmployeeDescending);

		// Task 6: Sort employees based on name.
		List<Employee> sortedEmployesByName = employees.stream()
				.sorted(Comparator.comparing(Employee::name))
				.toList();
		System.out.println("Sorted Employees by Name:" + sortedEmployesByName);

		// Task 7: Remove duplicates names.
		List<String> distinctNames = employees.stream()
				.map(Employee::name)
				.distinct()
				.toList();
		System.out.println("Distinct Names:" + distinctNames);

		// Task 8: Pagination
		// Imagine you have 100 employees and want to retrieve page 2 with 10 records per page.
		int page = 2;
		int size = 10;
		List<Employee> result = employees.stream()
				.skip((long) (page - 1) * size)
				.limit(size)
				.toList();
		System.out.println("Paginated Results:" + result);

		// Task 9: Find the highest salary employee.
		Optional<Employee> highestPaidEmployee = employees.stream()
        		.max(Comparator.comparing(Employee::salary));
		

		// Alternatively, if you want to provide a default:
		Employee employee = employees.stream()
			.max(Comparator.comparing(Employee::salary))
			.orElse(null);

		System.out.println("Highest Paid Employee:" + employee);

		// 5. Calculate the average salary of all employees
		double average = employees.stream()
			.mapToDouble(Employee::salary)
			.average()
			.orElse(0.0);
		
		System.out.println("Average Salary:" + average);

		// Calculate the total salary of all employees.
		double totalSalary = employees.stream()
			.map(Employee::salary)
			.reduce(0.0, Double::sum);
		System.out.println("Total Salary:" + totalSalary);

		// Find the product of numbers:
		int res = List.of(1, 2, 3, 4, 5)
			.stream()
			.reduce(1, (a, b) -> a * b);
		System.out.println("Product of Numbers:" + res);

		// Find the highest salary:
		Optional<Double> highestSalary = employees.stream()
			.map(Employee::salary)
			.reduce(Double::max);
		System.out.println("Highest Salary:" + highestSalary.orElse(0.0));

		// Calculate the total salary of all employees using mapToDouble and sum
		double total = employees.stream()
			.mapToDouble(Employee::salary)
			.sum();
		System.out.println("Total Salary using mapToDouble and sum:" + total);


		// Check whether at least one employee belongs to the Finance department.
		boolean exists = employees.stream()
        	.anyMatch(e -> e.department().equals("Finance"));
		System.out.println(exists);

		// Check whether all employees have a salary greater than 30000.
		boolean allMatchRes = employees.stream()
        	.allMatch(e -> e.salary() > 30000);
		System.out.println(allMatchRes);

		// Check whether no employee belongs to the HR department.
		boolean noMatch = employees.stream()
        	.noneMatch(e -> e.department().equals("Legal"));
		System.out.println(noMatch);

		// Find the first employee with a salary greater than 70000.
		Optional<Employee> employeeSalGE70k = employees.stream()
			.filter(e -> e.salary() > 70000)
			.findFirst();
		System.out.println("Employee with salary greater than 70k:" + employeeSalGE70k.orElse(null));

		// Same as above.
		Employee empRes = employees.stream()
			.filter(e -> e.salary() > 70000)
			.findFirst()
			.orElseThrow(() ->
					new RuntimeException("Employee not found"));
		
		// Find any employee from the IT department.
		Optional<Employee> findAnyEmp = employees.stream()
			.filter(e -> e.department().equals("IT"))
			.findAny();

		// Scenario: Group employees by department.
		Map<String, List<Employee>> groupEmployees = employees.stream()
        	.collect(Collectors.groupingBy(Employee::department));

		System.out.println("Grouped Employees by Department:" + groupEmployees);

		// Output:
		// {
			// IT      = [Dinesh, Kiran, Mahesh],
			// HR      = [Ravi, Arun],
			// Finance = [Suresh]
		// }

		// Count employees in each department
		Map<String, Long> cntEmployeesByDept = employees.stream()
				.collect(Collectors.groupingBy(
						Employee::department,
						Collectors.counting()
				));
		System.out.println("Count of Employees by Department:" + cntEmployeesByDept);

		// Output:
		// {
			// IT=3,
			// HR=2,
			// Finance=1
		// }

		// Calculate average salary by department
		Map<String, Double> avgSalaryByDept = employees.stream()
        		.collect(Collectors.groupingBy(
                Employee::department,
                Collectors.averagingDouble(Employee::salary)
        ));
		System.out.println("Average Salary by Department:" + avgSalaryByDept);


		// Output:
		// {
			// IT=91666.67,
			// HR=47500.0,
			// Finance=60000.0
		// }

		// Find the highest-paid employee in each department
		Map<String, Optional<Employee>> deptWiseHighestPaid =
			employees.stream()
					.collect(Collectors.groupingBy(
							Employee::department,
							Collectors.maxBy(
									Comparator.comparingDouble(
											Employee::salary)
							)
					));
		System.out.println("Highest Paid Employee by Department:" + deptWiseHighestPaid);

		// Separate employees into high-salary and low-salary groups.
		Map<Boolean, List<Employee>> partitionRes =
        		employees.stream()
                .collect(Collectors.partitioningBy(
                        e -> e.salary() >= 70000
                ));
		System.out.println("Employees by Salary Group:" + partitionRes);

		// Convert employees into a Map where employee ID is the key and Employee is the value.
		Map<Integer, Employee> empMap = employees.stream()
				.collect(Collectors.toMap(
						Employee::id,
						Function.identity()
				));
		System.out.println("Employee Map by ID:" + empMap);

		// Convert employees into a Map where department is the key and employee names are the values.
		Map<String, String> mapDeptEmpMap = employees.stream()
        		.collect(Collectors.toMap(
                Employee::department,
                Employee::name,
                (existing, replacement) ->
                        existing + ", " + replacement
        ));
		System.out.println("Employee Map by Department:" + mapDeptEmpMap);

		// peek() lets you inspect elements as they pass through a Stream pipeline.
		List<String> peekResList = employees.stream()
			.filter(e -> e.salary() > 50000)
			.peek(e -> System.out.println("After filter: " + e.name()))
			.map(Employee::name)
			.peek(name -> System.out.println("After map: " + name))
			.toList();
		System.out.println("Final Result:" + peekResList);

	}

	public static void filterEvenNumbers() {
		// Create a stream of integers
		IntStream intStream = IntStream.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

		// Filter the stream to include only even numbers
		IntStream evenNumbers = intStream.filter(n -> n % 2 == 0);

		// Print the filtered even numbers
		evenNumbers.forEach(System.out::println);
	}
}