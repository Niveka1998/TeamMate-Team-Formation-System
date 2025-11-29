package personalityClassify;

import java.util.*;
import java.util.concurrent.*;
import java.util.logging.Logger;

import model.Participant;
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

    public static List<Participant> processSurveyDataConcurrently(List<Participant> participants){
        if(participants.isEmpty()){
            return participants;
        }

        System.out.println("\n=== Processing survey data with threads ===");
        System.out.println("Validating "+participants.size()+" participants.");

        int numOfThreads = Math.min(participants.size(), Runtime.getRuntime().availableProcessors());
        ExecutorService executorService = Executors.newFixedThreadPool(numOfThreads);

        //divide into batches
        int batchSize = (int) Math.ceil((double) participants.size()/numOfThreads);
        List<Future<List<Participant>>> futures = new ArrayList<>();

        for(int i =0; i<participants.size(); i+=batchSize){
            final int start= i;
            final int end = Math.min(i + batchSize, participants.size());
            final List<Participant> batch = participants.subList(start,end);

            Future<List<Participant>> future= executorService.submit(new Callable<List<Participant>>() {
                @Override
                public List<Participant> call() throws Exception {
                    List<Participant> validated = new ArrayList<>();
                    PersonalityClassifier classifier = new PersonalityClassifier();

                    for(Participant p: batch){
                        try{
                            //verify personality classification matches score
                            String expectedType = classifier.classifyPersonality(p.getPersonalityScore());
                            if (!expectedType.equalsIgnoreCase(p.getPersonalityType())) {
                                System.out.println("Thread " + Thread.currentThread().getName() +
                                        ": Correcting " + p.getName() + "'s type from " +
                                        p.getPersonalityType() + " to " + expectedType);
                            }

                            //check score range
                            if (p.getPersonalityScore() < 20 || p.getPersonalityScore() > 100) {
                                System.out.println("Thread " + Thread.currentThread().getName() +
                                        ": Invalid score for " + p.getName() + ": " + p.getPersonalityScore());
                                continue; // Skip invalid participant
                            }

                            //check skill range
                            if (p.getSkill() < 1 || p.getSkill() > 10) {
                                System.out.println("Thread " + Thread.currentThread().getName() +
                                        ": Invalid skill for " + p.getName() + ": " + p.getSkill());
                                continue;
                            }

                            validated.add(p);

                            Thread.sleep(5); //simulate processing time

                        }catch (Exception ex){
                            System.err.println("Error processing "+p.getName()+" : "+ ex.getMessage());
                        }
                    }
                    return validated;
                }
            });
            futures.add(future);
        }

        //collect validated participants
        List<Participant> allValidated = new ArrayList<>();
        for(Future<List<Participant>> future: futures){
            try{
                allValidated.addAll(future.get());
            }catch (InterruptedException | ExecutionException ex){
                System.err.println("Error: "+ex.getMessage());
            }
        }
        executorService.shutdown();
        try {
            executorService.awaitTermination(30, TimeUnit.SECONDS);
        }catch (InterruptedException ex){
            executorService.shutdownNow();
        }

        System.out.println("Validated "+allValidated.size()+" participants using "+numOfThreads+" threads.");
        System.out.println("=".repeat(60)+"\n");

        return allValidated;
    }

}
