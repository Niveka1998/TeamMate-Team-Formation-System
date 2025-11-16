import java.util.InputMismatchException;
import java.util.Scanner;

public class PersonalitySurvey {
    public int personalityQuestions(){
        System.out.println("=== PERSONALITY SURVEY ===");
        Scanner input = new Scanner(System.in);
        int totalScore = 0;
        System.out.println("Rate each statement from 1 (Strongly disagree) to 5 (Strongly agree).");
        String[] qs = {
            "Q1. I enjoy taking the lead and guiding others during group activities.",
            "Q2. I prefer analyzing situations and coming up with strategic solutions.",
            "Q3. I work well with others and enjoy collaborative teamwork.",
            "Q4. I am calm under pressure and can help maintain team morale.",
            "Q5. I like making quick decisions and adapting in dynamic situations."
        };

        for(int i=0; i<qs.length; i++){
            int answer = 0;
            boolean isValid = false;
            while (!isValid){
                System.out.println(qs[i]);
                System.out.println("Enter your answer: ");

                try{
                    answer = input.nextInt();
                    if(answer>=1 && answer<=5){
                        isValid = true;
                    }else{
                        System.out.println("Invalid answer! Please enter a number between 1 and 5.");
                    }
                }catch (InputMismatchException ex){
                    System.out.println("Invalid number! Please enter an integer number between 1 and 5.");
                    input.next();
                }
            }
            totalScore += answer;
        }
        int calculatedScore = totalScore * 4;
        System.out.println("Your personality score: "+calculatedScore);
        return calculatedScore;
    }
    
    public String classifyPersonality(int calculatedScore){
        if(calculatedScore >=90 && calculatedScore<=100){
            return "Leader";
        } else if (calculatedScore>=70 && calculatedScore<=89) {
            return "Balanced";
        } else if (calculatedScore>= 50 && calculatedScore<= 69) {
            return "Thinker";
        }else {
            return "The bscore is invalid.";
        }
    }
}

