package personalityClassify;

import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.logging.Logger;
import util.AppLogger;

public class PersonalitySurvey {
    private static final Logger logger = AppLogger.getLogger(PersonalitySurvey.class);

    private static final String[] questions = {
            "Q1. I enjoy taking the lead and guiding others during group activities.",
            "Q2. I prefer analyzing situations and coming up with strategic solutions.",
            "Q3. I work well with others and enjoy collaborative teamwork.",
            "Q4. I am calm under pressure and can help maintain team morale.",
            "Q5. I like making quick decisions and adapting in dynamic situations."
    };


    public int conductSurvey(Scanner input) {
        logger.info("Starting personality survey");
        System.out.println("\n========== PERSONALITY SURVEY ==========");
        System.out.println("Rate each statement from 1 (Strongly Disagree) to 5 (Strongly Agree).\n");

        int totalScore = 0;

        for (int i = 0; i < questions.length; i++) {
            int answer = 0;
            boolean isValid = false;

            while (!isValid) {
                System.out.println(questions[i]);
                System.out.print("Enter your answer (1-5): ");
                try {
                    answer = input.nextInt();
                    if (answer >= 1 && answer <= 5) {
                        isValid = true;
                        totalScore += answer;
                        logger.fine("Q" + (i+1) + " answered: " + answer);
                    } else {
                        logger.warning("Invalid answer attempted for Q" + (i+1) + ": " + answer);
                        System.out.println("Invalid answer! Please enter a number between 1 and 5.\n");
                    }
                } catch (InputMismatchException ex) {
                    logger.warning("Non-numeric input for Q" + (i+1));
                    System.out.println("Invalid input! Please enter an integer number between 1 and 5.\n");
                    input.next();
                }
            }
            System.out.println();
        }

        int calculatedScore = totalScore * 4;
        System.out.println("Raw Score: " + totalScore + "/25");
        System.out.println("Scaled Score: " + calculatedScore + "/100");

        logger.info("Survey completed - Raw: " + totalScore + "/25, Scaled: " + calculatedScore + "/100");

        return calculatedScore;
    }
}