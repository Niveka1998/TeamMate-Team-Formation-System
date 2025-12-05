import model.Participant;
import model.Team;
import logic.TeamBuilder;
import personalityClassify.PersonalityClassifier;
import personalityClassify.PersonalitySurvey;
import util.AppLogger;
import util.FileHandler;

import java.io.File;
import java.util.*;
import java.util.logging.Logger;

public class TeamMate {

    private static final Logger logger = AppLogger.getLogger(TeamMate.class);
    private static Scanner sc = new Scanner(System.in);
    private static List<Participant> participants = new ArrayList<>();
    private static List<Team> formedTeams = new ArrayList<>();

    public static void main(String[] args) {
        new File("logs").mkdirs();
        logger.info("=== TeamMate Application Started ===");

        System.out.println("WELCOME TO TEAMMATE :team formation system\n"); //1 - sequence diagram for Provide role, sport and skill information and upload survey data.
        boolean running = true;
        while (running){
            try{
                System.out.println("\n"+"=".repeat(15)+"MAIN MENU"+"=".repeat(15));
                System.out.println("  1. Manual Participant Registration");
                System.out.println("  2. Load Participants from CSV");
                System.out.println("  3. Form Teams");
                System.out.println("  4. View Statistics");
                System.out.println("  5. Save Data");
                System.out.println("  6. Exit");

                System.out.print("\nSelect an option: ");

                int choice = sc.nextInt();
                switch (choice){
                    case 1:
                        manualEntry(); //2 (Provide role, sport and skill information, submit survey data)
                        break;
                    case 2:
                        csvEntry(); //1 (upload and validate csv data)
                        break;
                    case 3:
                        formTeams();
                        break;
                    case 4:
                        viewStatistics();
                        break;
                    case 5:
                        saveData();
                        break;
                    case 6:
                        running =false;
                        System.out.println("Exiting. Good bye!\n");
                        logger.info("=== TeamMate Application Ended ===");
                        break;
                }
            }catch (InputMismatchException ex){
                System.out.println("Invalid input. Please enter a number.");
                logger.warning("Invalid menu input detected.");
                sc.nextLine();
            }
        }
    }

    public static void manualEntry(){
        sc.nextLine();

        logger.info("Starting manual participant registration");
        System.out.println("=== Registering participants manually ===\n");

        PersonalitySurvey personalitySurvey = new PersonalitySurvey();
        PersonalityClassifier classifier = new PersonalityClassifier();

        boolean addMore = true;
        int participantCount = participants.size();

        List<Participant> newParticipants = new ArrayList<>(); //to store new registrations separately.

        while (addMore) {
            try{
                participantCount++;
                System.out.println("\n--- Registering Participant #" + participantCount + " ---");

                //validation ID [duplicates check]
                String id;
                while (true){
                    System.out.print("Enter your ID: "); //2.1
                    id = sc.nextLine().trim(); //3
                    if(id.isEmpty()){ //3.1
                        System.out.println("ID cannot be empty.");// 3.2
                        continue;
                    }
                    boolean isDuplicate = false;
                    //check both existing and newly registered participants
                    for(Participant existing : participants){
                        if(existing.getParticipantId().equalsIgnoreCase(id)){ //3.3
                            System.out.println("Participant with ID "+id+" already exists. Enter a different ID"); //3.5
                            logger.warning("Duplicate ID attempted: " + id);
                            isDuplicate = true;
                            break;
                        }
                    }
                    if(!isDuplicate){
                        for(Participant newParticipant : newParticipants){
                            if(newParticipant.getParticipantId().equalsIgnoreCase(id)){ //3.5.1
                                System.out.println("ID "+id+" already used in this session. Enter a different one."); //3.5.1.1.1
                                isDuplicate = true;
                                break;
                            }
                        }
                    }
                    if(!isDuplicate){
                        break;
                    }
                }

                System.out.print("Enter your name: "); //3.5.1.2.1
                String name = sc.nextLine(); //4

                if(name.isEmpty()){ //4.1
                    System.out.println("Name cannot be empty. Using default."); //4.2
                    name = "Participant_"+id;
                }
                //validating email
                String email;
                while (true){
                    System.out.print("Enter your email: "); //4.3
                    email = sc.nextLine(); //4.4
                    boolean isValidEmail = email.matches("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}$");
                    if(!isValidEmail){ //4.4.1
                        System.out.println("Invalid email. Enter again."); //4.4.2
                        logger.warning("Invalid email format: " + email);
                        continue;
                    }
                    break;
                }

                //validating skill
                int skill;
                while (true){
                    System.out.print("Enter your skill level (1-10): "); //4.4.3
                    if(!sc.hasNextInt()){ //4.4.4.1
                        System.out.println("Invalid input. Enter a number between 1 and 10"); //4.4.4.2
                        logger.warning("Non-numeric skill input");
                        sc.next();
                        continue;
                    }
                    skill = sc.nextInt(); //4.4.4.3
                    if(skill<1 || skill>10){ //4.4.4.4
                        System.out.println("Skill level must be between 1 and 10. Enter again"); //4.4.4.5
                        logger.warning("Skill out of range: " + skill);
                        continue;
                    }
                    break;
                }

                Participant p = new Participant(id,name,email,skill);
                p.chooseRole(); //4.4.4.6
                sc.nextLine();
                p.chooseSport();//5.1

                int score = personalitySurvey.conductSurvey(sc); //6.1, 1-(submit survey data)
                p.setPersonalityScore(score);
                sc.nextLine();
                String type = classifier.classifyPersonality(score);
                System.out.println("Personality Type: "+type);



                System.out.println("\n Participant Registered:");
                System.out.println("  ID: " + id);
                System.out.println("  Name: " + name);
                System.out.println("  Sport: " + p.getSport());
                System.out.println("  Role: " + p.getRole());
                System.out.println("  Skill: " + skill);
                System.out.println("  Personality: " + type + " (Score: " + score + ")");

                newParticipants.add(p);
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
            }catch (Exception ex){
                System.err.println("error during registration"+ex.getMessage());
                logger.severe("Error during participant registration: " + ex.getMessage());
                sc.nextLine();
                participantCount--;
            }
        }
        if (newParticipants.isEmpty()) {
            System.out.println("\n no participants registered. Exiting.");
            logger.warning("No participants registered");
            return;
        }

        System.out.println("Registered: "+newParticipants.size()+" new participants.");
        logger.info("Total participants registered: "+newParticipants.size());

        //process concurrently
        System.out.println("\n Validating and processing survey data.");
        logger.info("Starting concurrent survey data processing.");
        List<Participant> validatedParticipants = PersonalitySurvey.processSurveyDataConcurrently(newParticipants);

        if(validatedParticipants.isEmpty()) {
            System.out.println("All participants failed validation!");
            logger.warning("All participants failed validation during concurrent processing");
            return;
        }else {
            participants.addAll(validatedParticipants); //add validated to main list
            System.out.println("Successfully validated " + validatedParticipants.size() + " participants");
            System.out.println("Total participants in system: " + participants.size());
            logger.info("Concurrent processing completed: " + validatedParticipants.size() + " valid participants");
        }
        //save registered participants to a file
        boolean validChoice = false;
        while (!validChoice){
            System.out.println("Do you want to save registered participants in a file? (y/n): ");
            String participantChoice = sc.nextLine().trim().toLowerCase();

            if(participantChoice.equals("y") || participantChoice.equals("yes")){
                validChoice = true;

                if(participants.isEmpty()){
                    System.out.println("No participants to save.");
                    continue;
                }
                System.out.println("Enter a file path to save registered participants: ");

                String filePath = sc.nextLine().trim();
                if(filePath.isEmpty()){
                    System.out.println("Didn't enter a file path.");
                    filePath = "C:\\Users\\User\\IdeaProjects\\OOD CWK\\src\\resources\\participants_"+System.currentTimeMillis()+".csv";
                    System.out.println("Using default filename: "+filePath);
                }
                if(!filePath.endsWith(".csv")){
                    filePath += ".csv";
                }
                boolean success = FileHandler.saveParticipant(filePath,participants);
                if(!success){
                    System.out.println("Failed to save participants.");
                } else {
                    System.out.println("Participants saved successfully to: " + filePath);
                }
            } else if (participantChoice.equals("n") || participantChoice.equals("no")) {
                validChoice = true;
                System.out.println("Skipping participant save");
            }else{
                System.out.println("Invalid input. Please enter 'y' or 'n'.");
            }
        }

    }

    public static void csvEntry(){
        sc.nextLine();
        logger.info("Starting CSV participant loading");
        System.out.println("=== Loading participants from a CSV file ===\n");

        boolean fileLoaded = false;
        while (!fileLoaded){
            System.out.print("Enter a file path to load participants: ");
            String filePath = sc.nextLine();

            if(filePath.isEmpty()){
                System.out.println("\nFile path cannot be empty. ");
                System.out.print(" Try again ? (y/n): ");
                String retry = sc.nextLine().trim().toLowerCase();
                if(retry.equals("n")|| retry.equals("no")){
                    System.out.println("Operation cancelled.");
                    logger.info("CSV loading cancelled.");
                    return;
                }
                continue;
            }

            FileHandler fileHandler = new FileHandler();
            List<Participant> loadedParticipants = fileHandler.loadCsv(filePath);

            if (loadedParticipants.isEmpty()) {
                System.out.println("No participants loaded from CSV!");
                logger.warning("No participants loaded from CSV file");

                System.out.println("Would you like to try another file? (y/n): ");
                String retry= sc.nextLine().trim().toLowerCase();
                if(retry.equals("y")||retry.equals("yes")){
                    continue;
                }else {
                    System.out.println("Exiting...");
                    return;
                }
            }

            if(!participants.isEmpty()){
                System.out.println("\nWarning: You have " + participants.size() + " existing participants.");
                System.out.println("Loading from CSV will:");
                System.out.println("  1. Replace all existing participants");
                System.out.println("  2. Add to existing participants");
                System.out.println("  3. Cancel");

                int choice = 0;
                boolean validChoice = false;
                while (!validChoice){
                    System.out.println("Choose an option (1-3): ");
                    try{
                        choice = sc.nextInt();
                        sc.nextLine();
                        if(choice >=1 && choice<=3){
                            validChoice = true;
                        }else{
                            System.out.println("Please enter 1,2, or 3");
                        }
                    }catch (InputMismatchException ex){
                        System.out.println("Invalid input. Please enter a number.");
                        sc.nextLine();
                    }
                }
                if(choice ==3){
                    System.out.println("Loading CSV cancelled.");
                    return;
                } else if (choice ==1) {
                    participants.clear();
                    participants.addAll(loadedParticipants);
                    System.out.println("Replaced all participants with "+loadedParticipants);
                    logger.info("Replaced existing participants with "+loadedParticipants);
                } else if (choice == 2) {
                    int duplicates = 0;
                    int added = 0;

                    for (Participant loaded : loadedParticipants) {
                        boolean isDuplicate = false;
                        for (Participant existing : participants) {
                            if (existing.getParticipantId().equalsIgnoreCase(loaded.getParticipantId())) {
                                isDuplicate = true;
                                duplicates++;
                                logger.warning("Skipped duplicate ID: " + loaded.getParticipantId());
                                break;
                            }
                        }
                        if (!isDuplicate) {
                            participants.add(loaded);
                            added++;
                        }
                    }
                    System.out.println("Added " + added + " new participants.");
                    if (duplicates > 0) {
                        System.out.println("Skipped " + duplicates + " duplicate(S)");
                    }
                    logger.info("Added " + added + " participants, skipped " + duplicates + " duplicates");
                }
            }else {
                participants.addAll(loadedParticipants);
                System.out.println("Loaded "+loadedParticipants.size()+" participants from CSV.");
                logger.info("Loaded " + loadedParticipants.size() + " participants from CSV");
            }
            fileLoaded = true;
            System.out.println("Total participants in system: " + participants.size());
            logger.info("Total participants in system: " + participants.size());

            //process concurrently
            System.out.println("\nValidating and processing survey data.");
            logger.info("Starting concurrent survey data processing.");

            List<Participant> validatedParticipants = PersonalitySurvey.processSurveyDataConcurrently(participants);

            if (validatedParticipants.isEmpty()) {
                System.out.println("All participants failed validation.");
                logger.warning("All participants failed validation during concurrent processing");
                participants.clear();
                fileLoaded=false;
//                System.out.println("Would you like to try another file? (y/n): ");
//                String retry= sc.nextLine().trim().toLowerCase();
//                if(retry.equals("y")||retry.equals("yes")){
//                    continue;
//                }else {
//                    System.out.println("Exiting...");
//                    return;
//                }
            }else {
                participants= validatedParticipants;
                logger.info("Concurrent processing completed: "+participants.size()+" valid participants");
            }
        }
    }

    private static void formTeams(){
        logger.info("User selected: Form teams");
        System.out.println("=== Team Formation ===");
        if(participants.isEmpty()){
            System.out.println("No participants available!");
            System.out.println("Please add participants first (Select option 1 or 2 from menu).");
            return;
        }
        System.out.println("Total participants available: " + participants.size());
        int leaders = 0, thinkers = 0, balanced = 0;
        for(Participant p : participants) {
            String type = p.getPersonalityType();
            if(type.equalsIgnoreCase("Leader")) leaders++;
            else if(type.equalsIgnoreCase("Thinker")) thinkers++;
            else if(type.equalsIgnoreCase("Balanced")) balanced++;
        }

        System.out.println("\n"+"=".repeat(60));
        System.out.println("PERSONALITY DISTRIBUTION CHECK");
        System.out.println("Leaders:  " + leaders);
        System.out.println("Thinkers: " + thinkers);
        System.out.println("Balanced: " + balanced);
        System.out.println("=".repeat(60));

        int teamSize = 0;
        boolean validTeamSize = false;
        //validating team size
        while (!validTeamSize){
            System.out.print("\nEnter the team size (3-10): ");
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
            System.out.print("Proceed with team formation? (y/n): ");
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

        int originalParticipantCount = participants.size();

        TeamBuilder teamBuilder = new TeamBuilder(participants, teamSize);
        formedTeams = teamBuilder.concurrentTeamBuilder();

        if(!formedTeams.isEmpty()){
            System.out.println("\n Successfully formed "+formedTeams.size()+"teams!\n");
            logger.info("Successfully formed "+formedTeams.size()+" teams");

            Set<String> assignedIds = new HashSet<>();
            for(Team team : formedTeams) {
                for(Participant p : team.getMembers()) {
                    assignedIds.add(p.getParticipantId());
                }
            }

            participants.removeIf(p-> assignedIds.contains(p.getParticipantId()));
            int unassignedCount = participants.size();
            displayTeamDetails(formedTeams);
            if(unassignedCount >0){
                System.out.println(unassignedCount+" participants remaining unassigned.");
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

    private static void saveData(){
        logger.info("User selected: Save data");
        System.out.println("=== Save data ===");
        System.out.println("  1. Save Teams to CSV");
        System.out.println("  2. Save Team Summary Report");
        System.out.println("  3. Save All");
        System.out.println("  4. Back to Main Menu");
        System.out.println("Select an option: ");

        try{
            int choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1:
                    saveTeamsToCSV();
                    break;
                case 2:
                    saveTeamSummaryToTXT();
                    break;
                case 3:
                    saveTeamsToCSV();
                    saveTeamSummaryToTXT();
                    break;
                case 4:
                    return;
            }
        }catch (InputMismatchException ex){
            System.out.println("Invalid input! Please enter a number.");
            sc.nextLine();
        }
    }

    private static void saveTeamsToCSV() {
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
                        filePath = "C:\\Users\\User\\IdeaProjects\\OOD CWK\\src\\resources\\teams_" + System.currentTimeMillis() + ".csv";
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
        }
    }

    private static void saveTeamSummaryToTXT(){
        boolean validSummaryChoice = false;
        while (!validSummaryChoice) {
            System.out.print("Do you want to save teams summary in to a file? (y/n): ");
            String response = sc.nextLine().trim().toLowerCase();
            if (response.equals("y") || response.equals("yes")) {
                validSummaryChoice = true;
                System.out.print("Enter a file path to save the teams summary: ");
                String filePath = sc.nextLine();

                if (filePath.isEmpty()) {
                    System.out.println("Didn't receive a filepath.");
                    filePath = "C:\\Users\\User\\IdeaProjects\\OOD CWK\\src\\resources\\team_summary_" + System.currentTimeMillis() + ".txt";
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
    }

    private static void viewStatistics(){
        logger.info("User selected: View statistics");
        System.out.println("=== System statistics ===");
        //participant statistics
        System.out.println("\n PARTICIPANT STATISTICS");
        System.out.println("=".repeat(60));
        System.out.println("Total participants: "+participants.size());
        if(!participants.isEmpty()){
            int leaders = 0, thinkers =0, balanced = 0;
            double totalSkill = 0;

            for(Participant p: participants){
                totalSkill += p.getSkill();
                String type = p.getPersonalityType();
                if(type.equalsIgnoreCase("Leader")) leaders++;
                else if (type.equalsIgnoreCase("Thinker")) thinkers++;
                else if(type.equalsIgnoreCase("Balanced")) balanced++;
            }
            System.out.println("Average skill: "+String.format("%.2f", totalSkill / participants.size()));
            System.out.println("\nPersonality Distribution:");
            System.out.println("  - Leaders: " + leaders);
            System.out.println("  - Thinkers: " + thinkers);
            System.out.println("  - Balanced: " + balanced);

            //team statistics
            System.out.println("\n TEAM STATISTICS");
            System.out.println("=".repeat(60));
            System.out.println("Total teams formed: "+formedTeams.size());

            if(!formedTeams.isEmpty()){
                double totalBalance = 0;
                double totalAvgSkill = 0;

                for (Team team : formedTeams) {
                    totalBalance += team.getBalancedScore();
                    totalAvgSkill += team.getAverageSkill();
                }

                System.out.println("Average Team Balance: " + String.format("%.2f%%", totalBalance / formedTeams.size()));
                System.out.println("Average Team Skill: " + String.format("%.2f", totalAvgSkill / formedTeams.size()));
            }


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


