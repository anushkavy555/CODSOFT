import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.InputMismatchException;

/**
 * Represents an individual student record. Implements Serializable for file storage.
 */
class Student implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private int rollNumber;
    private String grade;
    private String contact;

    public Student(String name, int rollNumber, String grade, String contact) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.grade = grade;
        this.contact = contact;
    }

    // Getters and Setters
    public int getRollNumber() { return rollNumber; }
    public String getName() { return name; }
    public String getGrade() { return grade; }
    public String getContact() { return contact; }
    public void setName(String name) { this.name = name; }
    public void setGrade(String grade) { this.grade = grade; }
    public void setContact(String contact) { this.contact = contact; }

    @Override
    public String toString() {
        return String.format("| RN: %-4d | Name: %-25s | Grade: %-5s | Contact: %-15s |",
                rollNumber, name, grade, contact);
    }
}

/**
 * Manages the collection of students and handles file persistence (saving/loading).
 */
class StudentDataHandler {
    private List<Student> students;
    private static final String FILE_NAME = "students.dat";

    public StudentDataHandler() {
        this.students = loadStudents();
    }

    // Loads student data from the file (Persistence)
    @SuppressWarnings("unchecked")
    private List<Student> loadStudents() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            System.out.println("Status: Existing student data loaded from file.");
            return (List<Student>) ois.readObject();
        } catch (FileNotFoundException e) {
            return new ArrayList<>(); 
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading student data: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Saves the current list of students to the file
    public void saveStudents() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(students);
            System.out.println("Status: All student data saved successfully.");
        } catch (IOException e) {
            System.err.println("Error saving student data: " + e.getMessage());
        }
    }
    
    // Checks if a roll number is already in use
    public boolean isRollNumberTaken(int rollNumber) {
        return students.stream().anyMatch(s -> s.getRollNumber() == rollNumber);
    }
    
    // Adds a new student
    public void addStudent(Student student) {
        if (isRollNumberTaken(student.getRollNumber())) {
            System.out.println("Error: Roll Number " + student.getRollNumber() + " is already registered.");
            return;
        }
        this.students.add(student);
        System.out.println("Success: Student " + student.getName() + " added.");
        saveStudents();
    }

    // Removes a student by roll number
    public void removeStudent(int rollNumber) {
        boolean removed = this.students.removeIf(s -> s.getRollNumber() == rollNumber);
        if (removed) {
            System.out.println("Success: Student with Roll Number " + rollNumber + " removed.");
            saveStudents();
        } else {
            System.out.println("Error: Student with Roll Number " + rollNumber + " not found.");
        }
    }

    // Searches for a student by roll number
    public Student searchStudent(int rollNumber) {
        return this.students.stream()
                           .filter(s -> s.getRollNumber() == rollNumber)
                           .findFirst()
                           .orElse(null);
    }
    
    // Displays all students, sorted by roll number
    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("System Status: No registered students found.");
            return;
        }
        
        System.out.println("\n--- Registered Students (" + students.size() + " total) ---");
        System.out.println("---------------------------------------------------------------------------------------");
        
        students.stream()
                .sorted((s1, s2) -> Integer.compare(s1.getRollNumber(), s2.getRollNumber()))
                .forEach(System.out::println);
        
        System.out.println("---------------------------------------------------------------------------------------");
    }

    // Edits a student's information
    public void editStudent(int rollNumber, Scanner sc) {
        Student student = searchStudent(rollNumber);
        if (student == null) {
            System.out.println("Error: Student with Roll Number " + rollNumber + " not found.");
            return;
        }

        System.out.println("--- Editing Student: " + student.getName() + " (RN: " + rollNumber + ") ---");
        System.out.println("Enter new value, or press Enter to keep the current value.");
        
        sc.nextLine(); 

        // Edit Name
        System.out.printf("New Name (Current: %s): ", student.getName());
        String newName = sc.nextLine().trim();
        if (!newName.isEmpty()) {
            student.setName(newName);
        }

        // Edit Grade
        System.out.printf("New Grade (Current: %s): ", student.getGrade());
        String newGrade = sc.nextLine().trim().toUpperCase();
        if (!newGrade.isEmpty()) {
            student.setGrade(newGrade);
        }

        // Edit Contact
        System.out.printf("New Contact (Current: %s): ", student.getContact());
        String newContact = sc.nextLine().trim();
        if (!newContact.isEmpty()) {
            student.setContact(newContact);
        }

        System.out.println("Success: Student information updated.");
        saveStudents();
    }
}

/**
 * Main application class handling the console UI and interaction.
 */
public class Task_5 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        StudentDataHandler sms = new StudentDataHandler(); 
        int choice;

        System.out.println("=================================================");
        System.out.println("      Student Record Management Console (SRMC)     ");
        System.out.println("=================================================");

        // Main application loop
        do {
            System.out.println("\n--- System Menu ---");
            System.out.println("1. Add New Student");
            System.out.println("2. Display All Students");
            System.out.println("3. Search Student by Roll Number");
            System.out.println("4. Edit Student Information");
            System.out.println("5. Remove Student");
            System.out.println("6. Exit and Save");
            System.out.print("Enter choice: ");
            
            try {
                if (scanner.hasNextInt()) {
                    choice = scanner.nextInt();
                    
                    switch (choice) {
                        case 1: addStudentProcedure(sms, scanner); break;
                        case 2: sms.displayAllStudents(); break;
                        case 3: searchStudentProcedure(sms, scanner); break;
                        case 4: editStudentProcedure(sms, scanner); break;
                        case 5: removeStudentProcedure(sms, scanner); break;
                        case 6: 
                            sms.saveStudents();
                            System.out.println("\nApplication Terminated. Data saved.");
                            break;
                        default:
                            System.out.println("Input Error: Choice must be between 1 and 6.");
                    }
                } else {
                    System.out.println("Input Error: Invalid input type. Please enter a number.");
                    scanner.next(); 
                    choice = 0;
                }
            } catch (Exception e) {
                System.err.println("An unhandled system error occurred: " + e.getMessage());
                choice = 0;
            }
            
        } while (choice != 6);
        
        scanner.close();
    }

    // --- Helper Methods for Input Validation and Procedures ---

    // Input validation for non-empty string fields
    private static String getValidatedString(Scanner sc, String prompt) {
        String input = "";
        while (input.isEmpty()) {
            System.out.print(prompt);
            input = sc.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Error: This field cannot be left empty.");
            }
        }
        return input;
    }

    private static void addStudentProcedure(StudentDataHandler sms, Scanner sc) {
        System.out.println("\n--- Add New Student ---");
        sc.nextLine(); // Consume newline
        
        String name = getValidatedString(sc, "Enter Name: ");
        
        int rollNumber = -1;
        while (rollNumber < 1 || sms.isRollNumberTaken(rollNumber)) {
            try {
                System.out.print("Enter Roll Number (e.g., 101): ");
                rollNumber = sc.nextInt();
                if (rollNumber < 1) {
                     System.out.println("Error: Roll number must be positive.");
                } else if (sms.isRollNumberTaken(rollNumber)) {
                    System.out.println("Error: Roll Number " + rollNumber + " is already in use.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Input Error: Please enter a valid integer for Roll Number.");
                sc.next();
            }
        }
        sc.nextLine(); // Consume newline

        String grade = getValidatedString(sc, "Enter Grade (e.g., A, B): ");
        String contact = getValidatedString(sc, "Enter Contact Info: ");
        
        Student newStudent = new Student(name, rollNumber, grade, contact);
        sms.addStudent(newStudent);
    }
    
    private static void searchStudentProcedure(StudentDataHandler sms, Scanner sc) {
        System.out.println("\n--- Search Student ---");
        System.out.print("Enter Roll Number to search: ");
        if (sc.hasNextInt()) {
            int rollNumber = sc.nextInt();
            Student foundStudent = sms.searchStudent(rollNumber);
            if (foundStudent != null) {
                System.out.println("\nStudent Found:");
                System.out.println(foundStudent);
            } else {
                System.out.println("Error: Student with Roll Number " + rollNumber + " not found.");
            }
        } else {
            System.out.println("Input Error: Please enter a number.");
            sc.next();
        }
    }
    
    private static void editStudentProcedure(StudentDataHandler sms, Scanner sc) {
        System.out.println("\n--- Edit Student Information ---");
        System.out.print("Enter Roll Number of student to edit: ");
        if (sc.hasNextInt()) {
            int rollNumber = sc.nextInt();
            sms.editStudent(rollNumber, sc);
        } else {
            System.out.println("Input Error: Please enter a number.");
            sc.next();
        }
    }

    private static void removeStudentProcedure(StudentDataHandler sms, Scanner sc) {
        System.out.println("\n--- Remove Student ---");
        System.out.print("Enter Roll Number to remove: ");
        if (sc.hasNextInt()) {
            int rollNumber = sc.nextInt();
            sms.removeStudent(rollNumber);
        } else {
            System.out.println("Input Error: Please enter a number.");
            sc.next();
        }
    }
}