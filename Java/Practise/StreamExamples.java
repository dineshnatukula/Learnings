import java.util.*;

record Employee(
    int id,
    String name,
    String department,
    double salary,
    int age
) {}

public class StreamExamples {

    public static List<Employee> getEmployees() {

        List<Employee> employees = List.of(
            new Employee(1, "Dinesh", "IT", 90000, 35),
            new Employee(2, "Ravi", "HR", 45000, 29),
            new Employee(3, "Kiran", "IT", 75000, 32),
            new Employee(4, "Suresh", "Finance", 60000, 40),
            new Employee(5, "Arun", "HR", 50000, 27),
            new Employee(6, "Mahesh", "IT", 110000, 38),
			new Employee(7, "Mahesh", "IT", 110000, 38)
        );
		return employees;
    }
}