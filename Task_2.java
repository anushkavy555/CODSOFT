import java.util.InputMismatchException;
import java.util.Scanner;

public class Task_2 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("--- Student Grade Calculation System ---");
        
        int numSubjects = getValidSubjectCount(scanner);

        int[] marks = new int[numSubjects];
        int totalMarks = 0;

        // Input marks for each subject with validation
        for (int i = 0; i < numSubjects; i++) {
            marks[i] = getValidMarks(scanner, i + 1);
            totalMarks += marks[i];
        }
        
        // Calculate Average Percentage
        double averagePercentage = (double) totalMarks / numSubjects;

        // Grade Assignment
        String grade = assignGrade(averagePercentage);

        // Display Final Results
        System.out.println("\n--- Final Results Summary ---");
        System.out.printf("Total Subjects: %d\n", numSubjects);
        System.out.printf("Total Marks Obtained: %d (out of %d)\n", totalMarks, numSubjects * 100);
        System.out.printf("Average Percentage: %.2f%%\n", averagePercentage);
        System.out.printf("Assigned Grade: %s\n", grade);
        System.out.println("------------------------------------");
        
        scanner.close();
    }
    
    /**
     * Prompts the user for the number of subjects with input validation.
     */
    private static int getValidSubjectCount(Scanner scanner) {
        int count = 0;
        while (count <= 0) {
            System.out.print("Enter the total number of subjects: ");
            try {
                if (scanner.hasNextInt()) {
                    count = scanner.nextInt();
                    if (count <= 0) {
                        System.out.println("Error: Subject count must be a positive integer.");
                    }
                } else {
                    System.out.println("Error: Invalid input format. Please enter a number.");
                    scanner.next(); // Consume invalid input
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Invalid input format.");
                scanner.next();
            }
        }
        return count;
    }

    /**
     * Prompts the user for marks for a specific subject with validation (0-100).
     */
    private static int getValidMarks(Scanner scanner, int subjectIndex) {
        int marks = -1;
        while (marks < 0 || marks > 100) {
            System.out.printf("Enter marks for Subject %d (0-100): ", subjectIndex);
            try {
                if (scanner.hasNextInt()) {
                    marks = scanner.nextInt();
                    if (marks < 0 || marks > 100) {
                        System.out.println("Error: Marks must be between 0 and 100.");
                    }
                } else {
                    System.out.println("Error: Invalid input format. Please enter a number.");
                    scanner.next(); 
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Invalid input format.");
                scanner.next();
            }
        }
        return marks;
    }

    /**
     * Determines the final grade based on the average percentage.
     */
    private static String assignGrade(double percentage) {
        if (percentage >= 90) {
            return "A+";
        } else if (percentage >= 80) {
            return "A";
        } else if (percentage >= 70) {
            return "B";
        } else if (percentage >= 60) {
            return "C";
        } else if (percentage >= 50) {
            return "D (Pass)";
        } else {
            return "F (Fail)";
        }
    }
}