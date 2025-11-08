import java.util.Scanner;

public class PersonalitySurvey {
    public static int survey(String name){
        Scanner input = new Scanner(System.in);
        int total = 0;
        System.out.println("\n PERSONALITY SURVEY FOR "+name+" : ");
        System.out.println("Rate each statement from 1 (Strongly Disagree) to 5 (Strongly Agree)");

        String[] questions ={
                "Q1. I enjoy taking the lead and guiding others during group activities.",
                "Q2. I prefer analyzing situations and coming up with strategic solutions.",
                "Q3. I work well with others and enjoy collaborative teamwork.",
                "Q4. I am calm under pressure and can help maintain team morale.",
                "Q5. I like making quick decisions and adapting in dynamic situations."
        };

        for(String q : questions){
            int ans = 0;
            while (true){
                try{
                    System.out.println(q +"(1-5): ");
                    ans = Integer.parseInt(input.nextLine().trim());
                    if(ans<0 || ans>5){
                        System.out.println("Enter a number between 1 and 5");
                        continue;
                    }
                    break;
                }catch (NumberFormatException ex){
                    System.out.println("Invalid input. Please enter an integer number");
                }
            }
            total+= ans;
        }
        System.out.println("Total personality score for "+name+" : ");
        return total;
    }
}

