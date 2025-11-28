import model.Participant;
import model.Team;
import logic.TeamBuilder;
import personalityClassify.PersonalityClassifier;
import personalityClassify.PersonalitySurvey;
import util.AppLogger;
import util.FileHandler;

import java.io.File;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

public class TeamMate {

    private static final Logger logger = AppLogger.getLogger(TeamMate.class);

    public static void main(String[] args) {

        new File("logs").mkdirs();
        logger.info("=== TeamMate Application Started ===");

        Scanner sc = new Scanner(System.in);
        System.out.println("=== WELCOME TO TEAMMATE :team formation system");
        System.out.println("Choose a way to get participants.");
        System.out.println("1. Enter participants manually");
        System.out.println("2. Load from a CSV file");
        System.out.print("Select an option: ");
        while (true) {

            try{
                int option = sc.nextInt();
                sc.nextLine();
                if (option == 1) {
                    logger.info("User selected: Manual participant entry");
                    simpleExample();
                    break;
                } else if (option == 2) {
                    logger.info("User selected: Load from CSV");
                    csvExample();
                    break;
                }else {
                    System.out.println("Invalid option. Please enter 1 or 2.");
                    System.out.print("Select an option: ");
                }
            }catch (InputMismatchException ex){
                logger.severe("Invalid input: Non-numeric value entered");
                System.out.println("Invalid input. Please enter a numeric value (1 or 2).");
                System.out.print("Select an option: ");
                sc.nextLine();
            }
        }

        logger.info("=== TeamMate Application Ended ===");
    }

    public static void simpleExample(){
        logger.info("Starting manual participant registration");
        System.out.println("=== Registering participants manually ===\n");
        Scanner sc = new Scanner(System.in);
        List<Participant> participants = new ArrayList<>();
        PersonalitySurvey personalitySurvey = new PersonalitySurvey();
        PersonalityClassifier classifier = new PersonalityClassifier();

        boolean addMore = true;
        int participantCount = 0;

        while (addMore) {
            try{
                participantCount++;
                System.out.println("\n--- Registering Participant #" + participantCount + " ---");

                //validation ID [duplicates check]
                String id;
                while (true){
                    System.out.print("Enter your ID: ");
                    id = sc.nextLine();
                    boolean isDuplicate = false;
                    for(Participant existing : participants){
                        if(existing.getParticipantId().equalsIgnoreCase(id)){
                            System.out.println("Participant with ID "+id+" already exists. Enter a different ID");
                            logger.warning("Duplicate ID attempted: " + id);
                            isDuplicate = true;
                            participantCount--;
                            break;
                        }
                    }
                    if(!isDuplicate){
                        break;
                    }
                }

                System.out.print("Enter your name: ");
                String name = sc.nextLine();

                //validating email
                String email;
                while (true){
                    System.out.print("Enter your email: ");
                    email = sc.nextLine();
                    boolean isValidEmail = email.matches("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}$");
                    if(!isValidEmail){
                        System.out.println("Invalid email. Enter again.");
                        logger.warning("Invalid email format: " + email);
                        continue;
                    }
                    break;
                }

                //validating skill
                int skill;
                while (true){
                    System.out.print("Enter your skill level (1-10): ");
                    if(!sc.hasNextInt()){
                        System.out.println("Invalid input. Enter a number between 1 and 10");
                        logger.warning("Non-numeric skill input");
                        sc.next();
                        continue;
                    }
                    skill = sc.nextInt();
                    if(skill<1 || skill>10){
                        System.out.println("Skill level must be between 1 and 10. Enter again");
                        logger.warning("Skill out of range: " + skill);
                        continue;
                    }
                    break;
                }
                sc.nextLine();

                int score = personalitySurvey.conductSurvey(sc);
                String type = classifier.classifyPersonality(score);
                System.out.println("Personality Type: "+type);

                Participant p = new Participant(id,name,email,skill,score,type);
                p.chooseRole();
                sc.nextLine();
                p.chooseSport();

                System.out.println("\n Participant Registered:");
                System.out.println("  ID: " + id);
                System.out.println("  Name: " + name);
                System.out.println("  Sport: " + p.getSport());
                System.out.println("  Role: " + p.getRole());
                System.out.println("  Skill: " + skill);
                System.out.println("  Personality: " + type + " (Score: " + score + ")");

                participants.add(p);
                logger.info("Participant registered: " + name + " (ID: " + id + ")");

                boolean validResponse = false;
                while (!validResponse){
                    System.out.print("\n Add another participant? (y/n) : ");
                    String response = sc.nextLine().trim().toLowerCase();

                    if(response.equals("y") || response.equals("yes")){
                        addMore = true;
                        validResponse = true;
                    } else if (response.equals("n")|| response.equals("no")) {
                        addMore = false;
                        validResponse = true;
                    } else {
                        System.out.println("Invalid input. Please enter [yes/no]: ");
                    }
                }
            }catch (Exception e){
                System.err.println("error during registration"+e.getMessage());
                logger.severe("Error during participant registration: " + e.getMessage());
                sc.nextLine();
                participantCount--;
            }
        }

        //save registered participants to a file
        boolean validChoice = false;
        while (!validChoice){
            System.out.println("Do you want to save registered participants in a file? (y/n): ");
            String participantChoice = sc.nextLine().trim().toLowerCase();
            if(participantChoice.equals("y") || participantChoice.equals("yes")){
                validChoice = true;
                System.out.println("Enter a file path to save registered participants: ");
                String filePath = sc.nextLine().trim();
                if(filePath.isEmpty()){
                    System.out.println("Didn't enter a file path.");
                    filePath = "participants_"+System.currentTimeMillis()+".csv";
                    System.out.println("Using default filename: "+filePath);
                }
                if(!filePath.endsWith(".csv")){
                    filePath += ".csv";
                }
                boolean success = FileHandler.saveParticipant(filePath,participants);
                if(!success){
                    System.out.println("Failed to save participants.");
                }
            } else if (participantChoice.equals("n") || participantChoice.equals("yes")) {
                validChoice = true;
                System.out.println("Skipping participant save");
            }else{
                System.out.println("Invalid input. Please enter 'y' or 'n'.");
            }
        }

        if(participants.isEmpty()){
            System.out.println("\n no participants registered. Exiting...");
            logger.warning("No participants registered");
            return;
        }

        logger.info("Total participants registered: " + participants.size());

        System.out.println("\n"+"=".repeat(60));
        System.out.println("Total participants created " + participants.size());
        int teamSize = 0;
        boolean validTeamSize = false;
        //validating team size
        while (!validTeamSize){
            System.out.println("\nEnter the team size (3-10): ");
            try{
                teamSize = sc.nextInt();
                sc.nextLine();
                if(teamSize>=3 && teamSize <=10){
                    validTeamSize = true;
                    logger.info("Team size set to: " + teamSize);
                }else {
                    System.out.println("Team size must be between 3 and 10!");
                    logger.warning("Invalid team size: " + teamSize);
                }
            }catch (InputMismatchException ex){
                System.out.println("Enter a valid number!");
                logger.warning("Non-numeric team size input");
                sc.nextLine();
            }
        }

        int possibleTeams = participants.size() / teamSize;
        int leftover = participants.size() % teamSize;

        System.out.println("Team formation analysis");
        System.out.println("=".repeat(60));
        System.out.println("Total participants: "+participants.size());
        System.out.println("Team size: "+teamSize);
        System.out.println("Teams possible: "+possibleTeams);
        if(leftover>0){
            System.out.println("Unassigned participants: "+leftover);
        }
        System.out.println("=".repeat(60));
        if(possibleTeams == 0){
            System.out.println("Not enough participants to form a team!");
            System.out.println("You have " + participants.size() + " participants but need at least " + teamSize);
            logger.warning("Not enough participants to form teams");
            return;
        }
        boolean isOKForTeamFormation = false;
        while (!isOKForTeamFormation){
            System.out.println("Proceed with team formation? (y/n): ");
            String choice = sc.nextLine().trim().toLowerCase();
            if(choice.equals("y") || choice.equals("yes")){
                isOKForTeamFormation = true;
            } else if (choice.equals("n") || choice.equals("no")) {
                System.out.println("Team formation cancelled.");
                logger.info("Team formation cancelled by user");
                return;
            }else {
                System.out.println("Invalid input. Please enter 'y' or 'n'.");
            }
        }
        System.out.println("\nStarting team formation process...\n");

        TeamBuilder teamBuilder = new TeamBuilder(participants, teamSize);
        List<Team> formedTeams = teamBuilder.buildTeams();

        //save teams to a file
        if (!formedTeams.isEmpty()) {
            System.out.println("\n Success! Formed " + formedTeams.size() + " team(s)\n");
            logger.info("Successfully formed " + formedTeams.size() + " teams");
            displayTeamDetails(formedTeams);

            boolean validTeamSaveChoice = false;
            while (!validTeamSaveChoice) {
                System.out.println("\nWould you like to save teams to a file? (y/n): ");
                String response = sc.nextLine().trim().toLowerCase();
                if (response.equals("y") || response.equals("yes")) {
                    validTeamSaveChoice = true;
                    System.out.println("Enter the file path to save: ");
                    String filePath = sc.nextLine().trim();

                    if (filePath.isEmpty()) {
                        System.out.println("Didn't recieve a file path.");
                        filePath = "teams_" + System.currentTimeMillis() + ".csv";
                        System.out.println("Using default filename: " + filePath);
                    }
                    if (!filePath.endsWith(".csv")) {
                        filePath += ".csv";
                    }
                    boolean success = FileHandler.saveFormedTeams(filePath, formedTeams);
                    if (!success) {
                        System.out.println("Failed to save teams.");
                    }
                } else if (response.equals("n") || response.equals("no")) {
                    validTeamSaveChoice = true;
                    System.out.println("Skipping team save.");
                } else {
                    System.out.println("Invalid input. Please enter 'y' or 'n'");
                }
            }
            //save team summary to a file
            boolean validSummaryChoice = false;
            while (!validSummaryChoice) {
                System.out.println("Do you want to save teams summary in to a file? (y/n): ");
                String response = sc.nextLine().trim().toLowerCase();
                if (response.equals("y") || response.equals("yes")) {
                    validSummaryChoice = true;
                    System.out.println("Enter a file path to save the teams summary: ");
                    String filePath = sc.nextLine();

                    if (filePath.isEmpty()) {
                        System.out.println("Didn't receive a filepath.");
                        filePath = "team_summary_" + System.currentTimeMillis() + ".txt";
                        System.out.println("Using default filename: " + filePath);
                    }
                    if (!filePath.endsWith(".txt")) {
                        filePath += ".txt";
                    }
                    boolean success = FileHandler.saveTeamSummary(filePath, formedTeams);
                    if (!success) {
                        System.out.println("Failed to save summary.");
                    }
                } else if (response.equals("n") || response.equals("no")) {
                    validSummaryChoice = true;
                    System.out.println("Skipping summary save.");
                } else {
                    System.out.println("Invalid input. Please enter 'y' or 'n' .");
                }
            }
        }else{
            System.out.println("\n No teams were formed.");
            logger.warning("No teams were formed - requirements not met");
            System.out.println("This could happen if:");
            System.out.println("  - Not enough Leaders available (need 1 per team)");
            System.out.println("  - Not enough Thinkers available (need 1-2 per team)");
            System.out.println("  - Cannot meet role diversity requirements (need 3+ different roles)");
            System.out.println("  - Cannot balance skills properly");
        }
        System.out.println("Process complete. Existing...");
    }

    public static void csvExample(){
        logger.info("Starting CSV participant loading");
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Loading participants from a CSV file ===\n");
        System.out.print("Enter a file path to load participants: ");
        String filePath = sc.nextLine();
        FileHandler fileHandler = new FileHandler();
        List<Participant> participants = fileHandler.loadCsv(filePath);

        if (participants.isEmpty()) {
            System.out.println("No participants loaded from CSV!");
            logger.warning("No participants loaded from CSV file");
            return;
        }

        System.out.println("Loaded " + participants.size() + " participants from CSV\n");
        logger.info("Loaded " + participants.size() + " participants from CSV");

        int teamSize = 0;
        boolean validTeamSize = false;
        //validating team size
        while (!validTeamSize){
            System.out.println("\nEnter the team size (3-10): ");
            try{
                teamSize = sc.nextInt();
                sc.nextLine();
                if(teamSize>=3 && teamSize <=10){
                    validTeamSize = true;
                    logger.info("Team size set to: " + teamSize);
                }else {
                    System.out.println("Team size must be between 3 and 10!");
                    logger.warning("Invalid team size: " + teamSize);
                }
            }catch (InputMismatchException ex){
                System.out.println("Enter a valid number!");
                logger.warning("Non-numeric team size input");
                sc.nextLine();
            }
        }

        TeamBuilder teamBuilder = new TeamBuilder(participants, teamSize);
        List<Team> formedTeams = teamBuilder.buildTeams();

        //save teams to a file
        if (!formedTeams.isEmpty()) {
            System.out.println("\n Success! Formed " + formedTeams.size() + " team(s)\n");
            logger.info("Successfully formed " + formedTeams.size() + " teams");
            displayTeamDetails(formedTeams);
            System.out.println("\nWould you like to save teams to a file? (y/n): ");
            String response = sc.nextLine().trim().toLowerCase();
            if(response.equals("y") || response.equals("yes")){
                System.out.println("Enter the file path to save: ");
                String teamFilePath = sc.nextLine();
                FileHandler.saveFormedTeams(teamFilePath,formedTeams);
            }else {
                System.out.println("\n✗ No teams were formed.");
                logger.warning("No teams were formed - requirements not met");
                System.out.println("This could happen if:");
                System.out.println("  • Not enough Leaders available (need 1 per team)");
                System.out.println("  • Not enough Thinkers available (need 1-2 per team)");
                System.out.println("  • Cannot meet role diversity requirements (need 3+ different roles)");
                System.out.println("  • Cannot balance skills properly");
            }
        } else {
            System.out.println("\n No teams were formed. Check team formation requirements.");
        }
        //save team summary to a file
        System.out.println("Do you want to save teams summary in to a file? (y/n): ");
        String response = sc.nextLine().trim().toLowerCase();
        if(response.equals("y") || response.equals("yes")){
            System.out.println("Enter a file path to save the teams summary: ");
            String summaryFilePath = sc.nextLine();
            FileHandler.saveTeamSummary(summaryFilePath,formedTeams);
        }else {
            System.out.println("Existing...");
        }
    }

    private static void displayTeamDetails(List<Team> teams) {
        for (Team team : teams) {
            System.out.println("━".repeat(60));
            System.out.println(team.getName() + " (ID: " + team.getTeamID() + ")");
            System.out.println("━".repeat(60));
            System.out.println("Members: " + team.getMemberCount());
            System.out.println("Average Skill: " + String.format("%.2f", team.getAverageSkill()));
            System.out.println("Balance Score: " + String.format("%.1f%%", team.getBalancedScore()));
            System.out.println("\nSport Distribution: " + team.getSportDistribution());
            System.out.println("Role Distribution:  " + team.getRoleDistribution());
            System.out.println("Personality Mix:    " + team.getPersonalityDistribution());

            System.out.println("\nTeam Members:");
            for (Participant p : team.getMembers()) {
                System.out.printf("  • %-20s | %-10s | %-12s | %-15s | Skill: %d%n",
                        p.getName(),
                        p.getPersonalityType(),
                        p.getSport(),
                        p.getRole(),
                        p.getSkill());
            }
            System.out.println();
        }
    }
}


