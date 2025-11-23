import java.util.*;
import java.util.concurrent.*;

// Custom Exceptions
class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String message) {
        super(message);
    }
}

class InvalidMarksException extends Exception {
    public InvalidMarksException(String message) {
        super(message);
    }
}

class EmptyFieldException extends Exception {
    public EmptyFieldException(String message) {
        super(message);
    }
}

// Student Class
class Student {
    private Integer id;
    private String name;
    private Double marks;
    private String grade;

    public Student(Integer id, String name, Double marks) throws InvalidMarksException, EmptyFieldException {
        validateInput(id, name, marks);
        this.id = id;
        this.name = name;
        this.marks = marks;
        this.grade = calculateGrade(marks);
    }

    private void validateInput(Integer id, String name, Double marks)
            throws EmptyFieldException, InvalidMarksException {

        // Check for empty fields using wrapper classes
        if (id == null || name == null || marks == null) {
            throw new EmptyFieldException("All fields must be filled");
        }

        if (name.trim().isEmpty()) {
            throw new EmptyFieldException("Student name cannot be empty");
        }

        // Validate marks range
        if (marks < 0 || marks > 100) {
            throw new InvalidMarksException("Marks must be between 0 and 100");
        }
    }

    private String calculateGrade(Double marks) {
        if (marks >= 90) return "A+";
        else if (marks >= 80) return "A";
        else if (marks >= 70) return "B";
        else if (marks >= 60) return "C";
        else if (marks >= 50) return "D";
        else return "F";
    }

    // Getters
    public Integer getId() { return id; }
    public String getName() { return name; }
    public Double getMarks() { return marks; }
    public String getGrade() { return grade; }

    @Override
    public String toString() {
        return String.format("ID: %d, Name: %s, Marks: %.2f, Grade: %s", id, name, marks, grade);
    }
}

// Loading Simulation with Multithreading
class LoadingSimulator {
    public static void simulateLoading(String operation) {
        Thread loadingThread = new Thread(() -> {
            System.out.print(operation + " in progress");
            for (int i = 0; i < 3; i++) {
                try {
                    Thread.sleep(500);
                    System.out.print(".");
                } catch (InterruptedException e) {
                    System.out.println("\nLoading interrupted!");
                    return;
                }
            }
            System.out.println(" Done!");
        });
        loadingThread.start();

        try {
            loadingThread.join(); // Wait for loading to complete
        } catch (InterruptedException e) {
            System.out.println("\nOperation interrupted!");
        }
    }
}

// Student Management System
class StudentManagementSystem {
    private Map<Integer, Student> students;
    private Scanner scanner;
    private ExecutorService executor;

    public StudentManagementSystem() {
        students = new ConcurrentHashMap<>();
        scanner = new Scanner(System.in);
        executor = Executors.newCachedThreadPool();
    }

    public void start() {
        System.out.println("=== Enhanced Student Management System ===");
        System.out.println("Features: Exception Handling, Multithreading, Wrapper Classes");

        while (true) {
            displayMenu();
            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1":
                        addStudent();
                        break;
                    case "2":
                        viewAllStudents();
                        break;
                    case "3":
                        findStudentById();
                        break;
                    case "4":
                        updateStudentMarks();
                        break;
                    case "5":
                        deleteStudent();
                        break;
                    case "6":
                        saveDataAsync();
                        break;
                    case "7":
                        shutdown();
                        return;
                    default:
                        System.out.println("Invalid choice! Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
    }

    private void displayMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Find Student by ID");
        System.out.println("4. Update Student Marks");
        System.out.println("5. Delete Student");
        System.out.println("6. Save Data (Async)");
        System.out.println("7. Exit");
        System.out.print("Enter your choice: ");
    }

    private void addStudent() {
        try {
            System.out.print("Enter Student ID: ");
            String idInput = scanner.nextLine();

            System.out.print("Enter Student Name: ");
            String name = scanner.nextLine();

            System.out.print("Enter Marks (0-100): ");
            String marksInput = scanner.nextLine();

            // Using wrapper classes for conversion with autoboxing
            Integer id = convertToInteger(idInput, "ID");
            Double marks = convertToDouble(marksInput, "Marks");

            // Simulate loading with multithreading
            LoadingSimulator.simulateLoading("Adding student");

            Student student = new Student(id, name, marks);
            students.put(id, student);

            System.out.println("Student added successfully!");

        } catch (EmptyFieldException | InvalidMarksException e) {
            System.out.println("Validation Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Input Error: Please enter valid numeric values for ID and Marks");
        } catch (Exception e) {
            System.out.println("Error adding student: " + e.getMessage());
        } finally {
            System.out.println("Add student operation completed.");
        }
    }

    private void viewAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students found in the system.");
            return;
        }

        System.out.println("\n--- All Students ---");
        students.values().forEach(System.out::println);
    }

    private void findStudentById() {
        try {
            System.out.print("Enter Student ID to search: ");
            String idInput = scanner.nextLine();

            Integer id = convertToInteger(idInput, "ID");

            // Using multithreading for search operation
            Future<Student> future = executor.submit(() -> {
                Student student = students.get(id);
                if (student == null) {
                    throw new StudentNotFoundException("Student with ID " + id + " not found");
                }
                return student;
            });

            System.out.println("Searching for student...");
            Student student = future.get(2, TimeUnit.SECONDS); // Timeout after 2 seconds
            System.out.println("Student found: " + student);

        } catch (NumberFormatException e) {
            System.out.println("Input Error: Please enter a valid numeric ID");
        } catch (TimeoutException e) {
            System.out.println("Search timeout: Operation took too long");
        } catch (Exception e) {
            System.out.println("Error finding student: " + e.getMessage());
        }
    }

    private void updateStudentMarks() {
        try {
            System.out.print("Enter Student ID to update: ");
            String idInput = scanner.nextLine();

            Integer id = convertToInteger(idInput, "ID");

            Student existingStudent = students.get(id);
            if (existingStudent == null) {
                throw new StudentNotFoundException("Student with ID " + id + " not found");
            }

            System.out.print("Enter new marks (0-100): ");
            String marksInput = scanner.nextLine();
            Double newMarks = convertToDouble(marksInput, "Marks");

            // Simulate loading
            LoadingSimulator.simulateLoading("Updating student marks");

            Student updatedStudent = new Student(id, existingStudent.getName(), newMarks);
            students.put(id, updatedStudent);

            System.out.println("Student marks updated successfully!");
            System.out.println("Updated: " + updatedStudent);

        } catch (StudentNotFoundException e) {
            System.out.println("Update Error: " + e.getMessage());
        } catch (EmptyFieldException | InvalidMarksException e) {
            System.out.println("Validation Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Input Error: Please enter valid numeric values");
        } catch (Exception e) {
            System.out.println("Error updating student: " + e.getMessage());
        } finally {
            System.out.println("Update operation completed.");
        }
    }

    private void deleteStudent() {
        try {
            System.out.print("Enter Student ID to delete: ");
            String idInput = scanner.nextLine();

            Integer id = convertToInteger(idInput, "ID");

            if (!students.containsKey(id)) {
                throw new StudentNotFoundException("Student with ID " + id + " not found");
            }

            // Simulate loading
            LoadingSimulator.simulateLoading("Deleting student record");

            Student removedStudent = students.remove(id);
            System.out.println("Student deleted successfully: " + removedStudent.getName());

        } catch (StudentNotFoundException e) {
            System.out.println("Delete Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Input Error: Please enter a valid numeric ID");
        } catch (Exception e) {
            System.out.println("Error deleting student: " + e.getMessage());
        } finally {
            System.out.println("Delete operation completed.");
        }
    }

    private void saveDataAsync() {
        System.out.println("Starting async data save operation...");

        // Using CompletableFuture for asynchronous operation
        CompletableFuture.runAsync(() -> {
            try {
                LoadingSimulator.simulateLoading("Saving data to database");

                // Simulate data processing
                Thread.sleep(1000);

                // Simulate file operations
                System.out.println("Data saved successfully! Total students: " + students.size());

            } catch (Exception e) {
                System.out.println("Error during async save: " + e.getMessage());
            }
        }, executor);

        System.out.println("Save operation started in background. You can continue using the system...");
    }

    // Helper methods using wrapper classes
    private Integer convertToInteger(String input, String fieldName) {
        try {
            return Integer.valueOf(input); // Using Integer wrapper class
        } catch (NumberFormatException e) {
            throw new NumberFormatException("Invalid " + fieldName + ": " + input + " is not a valid integer");
        }
    }

    private Double convertToDouble(String input, String fieldName) {
        try {
            return Double.valueOf(input); // Using Double wrapper class
        } catch (NumberFormatException e) {
            throw new NumberFormatException("Invalid " + fieldName + ": " + input + " is not a valid number");
        }
    }

    private void shutdown() {
        System.out.println("Shutting down system...");
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
        System.out.println("System shutdown complete. Goodbye!");
    }
}

// Main Class
public class EnhancedStudentManagementSystem {
    public static void main(String[] args) {
        StudentManagementSystem system = new StudentManagementSystem();
        system.start();
    }
}