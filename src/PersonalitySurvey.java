//import java.util.InputMismatchException;
//import java.util.Scanner;
//
//public class PersonalitySurvey {
//    public int personalityQuestions(){
//        System.out.println("=== PERSONALITY SURVEY ===");
//        Scanner input = new Scanner(System.in);
//        int totalScore = 0;
//        System.out.println("Rate each statement from 1 (Strongly disagree) to 5 (Strongly agree).");
//        String[] qs = {
//            "Q1. I enjoy taking the lead and guiding others during group activities.",
//            "Q2. I prefer analyzing situations and coming up with strategic solutions.",
//            "Q3. I work well with others and enjoy collaborative teamwork.",
//            "Q4. I am calm under pressure and can help maintain team morale.",
//            "Q5. I like making quick decisions and adapting in dynamic situations."
//        };
//
//        for(int i=0; i<qs.length; i++){
//            int answer = 0;
//            boolean isValid = false;
//            while (!isValid){
//                System.out.println(qs[i]);
//                System.out.println("Enter your answer: ");
//
//                try{
//                    answer = input.nextInt();
//                    if(answer>=1 && answer<=5){
//                        isValid = true;
//                    }else{
//                        System.out.println("Invalid answer! Please enter a number between 1 and 5.");
//                    }
//                }catch (InputMismatchException ex){
//                    System.out.println("Invalid number! Please enter an integer number between 1 and 5.");
//                    input.next();
//                }
//            }
//            totalScore += answer;
//        }
//        int calculatedScore = totalScore * 4;
//        System.out.println("Your personality score: "+calculatedScore);
//        return calculatedScore;
//    }
//
//}
//

import java.util.InputMismatchException;
import java.util.Scanner;

public class PersonalitySurvey {

    private static final String[] QUESTIONS = {
            "Q1. I enjoy taking the lead and guiding others during group activities.",
            "Q2. I prefer analyzing situations and coming up with strategic solutions.",
            "Q3. I work well with others and enjoy collaborative teamwork.",
            "Q4. I am calm under pressure and can help maintain team morale.",
            "Q5. I like making quick decisions and adapting in dynamic situations."
    };

    /**
     * Conducts the personality survey and returns the calculated score (out of 100)
     * @return personality score (20-100)
     */
    public int conductSurvey() {
        System.out.println("\n========== PERSONALITY SURVEY ==========");
        System.out.println("Rate each statement from 1 (Strongly Disagree) to 5 (Strongly Agree).\n");

        Scanner input = new Scanner(System.in);
        int totalScore = 0;

        for (int i = 0; i < QUESTIONS.length; i++) {
            int answer = 0;
            boolean isValid = false;

            while (!isValid) {
                System.out.println(QUESTIONS[i]);
                System.out.print("Enter your answer (1-5): ");

                try {
                    answer = input.nextInt();

                    if (answer >= 1 && answer <= 5) {
                        isValid = true;
                        totalScore += answer;
                    } else {
                        System.out.println("Invalid answer! Please enter a number between 1 and 5.\n");
                    }
                } catch (InputMismatchException ex) {
                    System.out.println("Invalid input! Please enter an integer number between 1 and 5.\n");
                    input.next(); // Clear invalid input
                }
            }
            System.out.println(); // Blank line for readability
        }

        // Calculate final score (multiply by 4 to scale to 100)
        int calculatedScore = totalScore * 4;

        System.out.println("Raw Score: " + totalScore + "/25");
        System.out.println("Scaled Score: " + calculatedScore + "/100");
        System.out.println("========================================\n");

        // Don't close Scanner here if you're using System.in
        // as it will close System.in for the entire program

        return calculatedScore;
    }

    /**
     * Conducts survey with a provided Scanner (useful for testing or batch processing)
     * @param input Scanner to use for input
     * @return personality score (20-100)
     */
    public int conductSurvey(Scanner input) {
        System.out.println("\n========== PERSONALITY SURVEY ==========");
        System.out.println("Rate each statement from 1 (Strongly Disagree) to 5 (Strongly Agree).\n");

        int totalScore = 0;

        for (int i = 0; i < QUESTIONS.length; i++) {
            int answer = 0;
            boolean isValid = false;

            while (!isValid) {
                System.out.println(QUESTIONS[i]);
                System.out.print("Enter your answer (1-5): ");

                try {
                    answer = input.nextInt();

                    if (answer >= 1 && answer <= 5) {
                        isValid = true;
                        totalScore += answer;
                    } else {
                        System.out.println("Invalid answer! Please enter a number between 1 and 5.\n");
                    }
                } catch (InputMismatchException ex) {
                    System.out.println("Invalid input! Please enter an integer number between 1 and 5.\n");
                    input.next();
                }
            }
            System.out.println();
        }

        int calculatedScore = totalScore * 4;
        System.out.println("Raw Score: " + totalScore + "/25");
        System.out.println("Scaled Score: " + calculatedScore + "/100");
        System.out.println("========================================\n");

        return calculatedScore;
    }
}