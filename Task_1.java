import java.util.Scanner;
import java.util.Random;

public class Task_1{

    private static final int MIN_RANGE = 1;
    private static final int MAX_RANGE = 100;
    private static final int MAX_ATTEMPTS = 7;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();
        
        int totalRoundsWon = 0;
        int cumulativeScore = 0;

        System.out.println("--- Number Guessing Challenge ---");
        System.out.printf("Guess the secret number between %d and %d.\n", MIN_RANGE, MAX_RANGE);
        System.out.printf("You have %d attempts per round.\n\n", MAX_ATTEMPTS);

        boolean continuePlaying;
        do {
            int targetNumber = random.nextInt(MAX_RANGE - MIN_RANGE + 1) + MIN_RANGE;
            
            // Execute a single round and retrieve the attempts count
            int attemptsUsed = executeRound(scanner, targetNumber);

            if (attemptsUsed > 0) { 
                totalRoundsWon++;
                // Scoring logic: higher score for fewer attempts
                int roundScore = (MAX_ATTEMPTS - attemptsUsed + 1) * 10;
                cumulativeScore += roundScore;
                System.out.printf("Round Win! Attempts: %d. Score awarded: %d.\n", attemptsUsed, roundScore);
            }

            System.out.print("\nDo you wish to play another round? (yes/no): ");
            String input = scanner.next().trim().toLowerCase();
            continuePlaying = input.startsWith("y");

        } while (continuePlaying);

        System.out.println("\n--- Game Summary ---");
        System.out.printf("Total Rounds Won: %d\n", totalRoundsWon);
        System.out.printf("Final Cumulative Score: %d points\n", cumulativeScore);
        System.out.println("Application terminated.");
        scanner.close();
    }

    /**
     * Handles the logic for one complete guessing round.
     * @param scanner The Scanner object for user input.
     * @param targetNumber The secret number for the current round.
     * @return The number of attempts taken if the user wins, or 0 if the user loses.
     */
    private static int executeRound(Scanner scanner, int targetNumber) {
        int attemptCounter = 0;
        int userGuess;
        boolean correctGuess = false;

        System.out.println("--- Starting New Round ---");
        
        while (attemptCounter < MAX_ATTEMPTS) {
            attemptCounter++;
            
            System.out.printf("Attempt %d/%d: Enter your guess: ", attemptCounter, MAX_ATTEMPTS);
            
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input format. Please enter an integer value.");
                scanner.next(); // Clear the invalid token
                attemptCounter--; // Do not penalize for invalid input type
                continue;
            }
            
            userGuess = scanner.nextInt();

            if (userGuess == targetNumber) {
                System.out.printf("Correct! The number %d was guessed in %d attempts.\n", targetNumber, attemptCounter);
                correctGuess = true;
                break; 
            } else if (userGuess < targetNumber) {
                System.out.println("The guess is too low. Aim higher.");
            } else {
                System.out.println("The guess is too high. Aim lower.");
            }
        }

        if (!correctGuess) {
            System.out.printf("You have exhausted all attempts. The correct number was %d.\n", targetNumber);
            return 0;
        } else {
            return attemptCounter;
        }
    }
}