import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class NumberGuessingGame {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();
        List<String> roundHistory = new ArrayList<>();
        int round = 1;
        int wins = 0;

        System.out.println("=================================");
        System.out.println("      NUMBER GUESSING GAME       ");
        System.out.println("=================================");

        boolean keepPlaying = true;
        while (keepPlaying) {
            int[] settings = chooseDifficulty(scanner);
            int maxNumber = settings[0];
            int maxAttempts = settings[1];
            int secret = random.nextInt(maxNumber) + 1;

            System.out.println("\n--- Round " + round + " ---");
            System.out.println("I picked a number between 1 and " + maxNumber
                    + ". You have " + maxAttempts + " attempts.");

            int attemptsUsed = 0;
            boolean guessed = false;

            while (attemptsUsed < maxAttempts) {
                int remaining = maxAttempts - attemptsUsed;
                System.out.print("Attempt " + (attemptsUsed + 1) + "/" + maxAttempts
                        + " (" + remaining + " left) - Guess: ");

                int guess = readGuess(scanner, maxNumber);
                if (guess == -1) {
                    continue;
                }

                attemptsUsed++;

                if (guess < secret) {
                    System.out.println("  -> Too Low!");
                } else if (guess > secret) {
                    System.out.println("  -> Too High!");
                } else {
                    String word = attemptsUsed == 1 ? "attempt" : "attempts";
                    System.out.println("  -> Correct! You guessed it in " + attemptsUsed + " " + word + ".");
                    guessed = true;
                    wins++;
                    break;
                }
            }

            if (guessed) {
                String word = attemptsUsed == 1 ? "attempt" : "attempts";
                roundHistory.add("Round " + round + " — guessed in " + attemptsUsed + " " + word);
            } else {
                System.out.println("  -> You Lost! The number was " + secret + ".");
                roundHistory.add("Round " + round + " — lost (number was " + secret + ")");
            }

            System.out.println("\n---------------------------------");
            System.out.println("Score Summary (" + wins + "/" + round + " won):");
            for (String entry : roundHistory) {
                System.out.println("  " + entry);
            }
            System.out.println("---------------------------------");

            keepPlaying = askPlayAgain(scanner);
            round++;
        }

        System.out.println("\nThanks for playing!");
        scanner.close();
    }

    private static int[] chooseDifficulty(Scanner scanner) {
        while (true) {
            System.out.println("\nChoose difficulty:");
            System.out.println("  1. Easy   (1-50,  10 attempts)");
            System.out.println("  2. Medium (1-100,  7 attempts)");
            System.out.println("  3. Hard   (1-200,  5 attempts)");
            System.out.print("Selection (default 2): ");

            String choice = scanner.nextLine().trim();
            if (choice.isEmpty() || choice.equals("2")) {
                return new int[]{100, 7};
            } else if (choice.equals("1")) {
                return new int[]{50, 10};
            } else if (choice.equals("3")) {
                return new int[]{200, 5};
            }
            System.out.println("Please enter 1, 2, or 3.");
        }
    }

    private static int readGuess(Scanner scanner, int maxNumber) {
        String input = scanner.nextLine().trim();
        int value;
        try {
            value = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("  Please enter a valid whole number.");
            return -1;
        }

        if (value < 1 || value > maxNumber) {
            System.out.println("  Guess must be between 1 and " + maxNumber + ".");
            return -1;
        }
        return value;
    }

    private static boolean askPlayAgain(Scanner scanner) {
        while (true) {
            System.out.print("\nPlay again? (y/n): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("Please type y or n.");
        }
    }
}
