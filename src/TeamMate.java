//import java.util.ArrayList;
//import java.util.InputMismatchException;
//import java.util.List;
//import java.util.Scanner;
//
//public class TeamMate {
//
//    public static void main(String[] args) {
//        Scanner sc = new Scanner(System.in);
//        FileHandler fileHandler = new FileHandler();
//        List<Participant> participants = new ArrayList<>();
//
//        // Display welcome banner
//        displayWelcomeBanner();
//
//        try {
//            // ---------------------------------------------------
//            // 1. SELECT INPUT METHOD
//            // ---------------------------------------------------
//            int option = getInputMethod(sc);
//
//            // ---------------------------------------------------
//            // 2. LOAD OR ENTER PARTICIPANTS
//            // ---------------------------------------------------
//            if (option == 1) {
//                participants = loadFromCSV(sc, fileHandler);
//            } else if (option == 2) {
//                participants = enterManually(sc);
//            }
//
//            // Validate we have enough participants
//            if (participants.isEmpty()) {
//                System.out.println("\n❌ No participants available. Exiting program.");
//                return;
//            }
//
//            if (participants.size() < 3) {
//                System.out.println("\n❌ Need at least 3 participants to form a team (for role diversity).");
//                System.out.println("Current participants: " + participants.size());
//                return;
//            }
//
//            // Display loaded participants summary
//            displayParticipantsSummary(participants);
//
//            // ---------------------------------------------------
//            // 3. ENTER TEAM SIZE
//            // ---------------------------------------------------
//            int teamSize = getTeamSize(sc, participants.size());
//
//            // ---------------------------------------------------
//            // 4. TEAM FORMATION
//            // ---------------------------------------------------
//            System.out.println("\nStarting team formation...");
//            TeamBuilder builder = new TeamBuilder(participants, teamSize);
//            List<Team> teams = builder.buildTeamsConcurrently();
//
//            // ---------------------------------------------------
//            // 5. DISPLAY RESULTS
//            // ---------------------------------------------------
//            if (teams.isEmpty()) {
//                System.out.println("\n⚠️ No teams could be formed with the given constraints.");
//                System.out.println("Try:");
//                System.out.println("  - Adjusting team size");
//                System.out.println("  - Adding more participants with diverse roles/personalities");
//            } else {
//                builder.displayTeams();
//                builder.displayStatistics();
//
//                // ---------------------------------------------------
//                // 6. SAVE TEAMS TO CSV
//                // ---------------------------------------------------
//                if (!teams.isEmpty()) {
//                    if (askToSave(sc)) {
//                        String outputFile = getOutputFileName(sc);
//                        fileHandler.saveFormedTeams(outputFile, teams);
//
//                        // Optionally save detailed summary
//                        System.out.print("\nSave detailed summary report? (yes/no): ");
//                        String saveSummary = sc.nextLine().trim();
//                        if (saveSummary.equalsIgnoreCase("yes") || saveSummary.equalsIgnoreCase("y")) {
//                            String summaryFile = outputFile.replace(".csv", "_summary.txt");
//                            fileHandler.saveTeamSummary(summaryFile, teams);
//                        }
//                    }
//                } else {
//                    System.out.println("\n⚠️ No teams were formed to save.");
//                }
//            }
//
//        } catch (Exception e) {
//            System.err.println("\n❌ An unexpected error occurred: " + e.getMessage());
//            e.printStackTrace();
//        } finally {
//            sc.close();
//            System.out.println("\n" + "=".repeat(60));
//            System.out.println("Thank you for using TeamMate!");
//            System.out.println("=".repeat(60));
//        }
//    }
//
//    /**
//     * Display welcome banner
//     */
//    private static void displayWelcomeBanner() {
//        System.out.println("\n" + "=".repeat(60));
//        System.out.println("   TEAMMATE: INTELLIGENT TEAM FORMATION SYSTEM");
//        System.out.println("   University Gaming Club Edition");
//        System.out.println("=".repeat(60));
//    }
//
//    /**
//     * Get input method from user (CSV or Manual)
//     */
//    private static int getInputMethod(Scanner sc) {
//        int option = 0;
//
//        while (true) {
//            try {
//                System.out.println("\n=== SELECT INPUT METHOD ===");
//                System.out.println("1. Load participants from CSV file");
//                System.out.println("2. Enter participants manually");
//                System.out.print("\nEnter option (1 or 2): ");
//
//                option = sc.nextInt();
//                sc.nextLine(); // consume newline
//
//                if (option == 1 || option == 2) {
//                    return option;
//                } else {
//                    System.out.println("❌ Invalid option. Please enter 1 or 2.");
//                }
//            } catch (InputMismatchException ex) {
//                System.out.println("❌ Invalid input. Please enter 1 or 2.");
//                sc.nextLine(); // clear buffer
//            }
//        }
//    }
//
//    /**
//     * Load participants from CSV file
//     */
//    private static List<Participant> loadFromCSV(Scanner sc, FileHandler fileHandler) {
//        System.out.println("\n=== LOAD FROM CSV ===");
//        System.out.println("Note: CSV format should be:");
//        System.out.println("ParticipantID,Name,Email,Sport,Skill(1-10),Role,PersonalityScore,PersonalityType");
//
//        String filePath = "";
//        List<Participant> participants = new ArrayList<>();
//
//        while (true) {
//            System.out.print("\nEnter CSV file path (or 'quit' to exit): ");
//            filePath = sc.nextLine().trim();
//
//            if (filePath.equalsIgnoreCase("quit")) {
//                System.out.println("Exiting...");
//                System.exit(0);
//            }
//
//            if (filePath.isEmpty()) {
//                System.out.println("❌ File path cannot be empty.");
//                continue;
//            }
//
//            participants = fileHandler.loadParticipantsCsv(filePath);
//
//            if (participants.isEmpty()) {
//                System.out.println("❌ No valid participants found in the file.");
//                System.out.print("Try again? (yes/no): ");
//                String retry = sc.nextLine().trim();
//                if (!retry.equalsIgnoreCase("yes") && !retry.equalsIgnoreCase("y")) {
//                    System.out.println("Exiting...");
//                    System.exit(0);
//                }
//            } else {
//                System.out.println("✅ Successfully loaded " + participants.size() + " participants!");
//                return participants;
//            }
//        }
//    }
//
//    /**
//     * Enter participants manually
//     */
//    private static List<Participant> enterManually(Scanner sc) {
//        List<Participant> participants = new ArrayList<>();
//
//        System.out.println("\n=== MANUAL PARTICIPANT ENTRY ===");
//
//        // Get participant count
//        int count = 0;
//        while (true) {
//            try {
//                System.out.print("How many participants do you want to register? ");
//                count = sc.nextInt();
//                sc.nextLine(); // consume newline
//
//                if (count > 0 && count <= 100) {
//                    break;
//                } else if (count > 100) {
//                    System.out.println("❌ Maximum 100 participants at once. Please use CSV for larger datasets.");
//                } else {
//                    System.out.println("❌ Please enter a number greater than 0.");
//                }
//            } catch (InputMismatchException ex) {
//                System.out.println("❌ Invalid input. Please enter a number.");
//                sc.nextLine(); // clear buffer
//            }
//        }
//
//        // Register each participant
//        for (int i = 1; i <= count; i++) {
//            System.out.println("\n" + "-".repeat(50));
//            System.out.println("REGISTERING PARTICIPANT " + i + " OF " + count);
//            System.out.println("-".repeat(50));
//
//            try {
//                Participant p = registerParticipant(sc, i);
//                if (p != null) {
//                    participants.add(p);
//                    System.out.println("✅ Participant " + i + " registered successfully!");
//                } else {
//                    System.out.println("⚠️ Skipping participant " + i);
//                    i--; // Retry this participant
//                    count--; // Reduce total count
//                }
//            } catch (Exception e) {
//                System.out.println("❌ Error registering participant: " + e.getMessage());
//                System.out.print("Retry this participant? (yes/no): ");
//                String retry = sc.nextLine().trim();
//                if (retry.equalsIgnoreCase("yes") || retry.equalsIgnoreCase("y")) {
//                    i--; // Retry
//                }
//            }
//        }
//
//        return participants;
//    }
//
//    /**
//     * Register a single participant
//     */
//    private static Participant registerParticipant(Scanner sc, int number) {
//        // Step 1: Personality Survey
//        System.out.println("\nStep 1: Personality Assessment");
//        PersonalitySurvey survey = new PersonalitySurvey();
//        int personalityScore = survey.conductSurvey();
//
//        PersonalityClassifier classifier = new PersonalityClassifier();
//        String personalityType = classifier.classifyPersonality(personalityScore);
//
//        System.out.println("✓ Your personality type: " + personalityType);
//        classifier.displayPersonalityInfo(personalityScore, personalityType);
//
//        // Step 2: Basic Information
//        System.out.println("\nStep 2: Basic Information");
//
//        System.out.print("Enter participant ID (e.g., P" + String.format("%03d", number) + "): ");
//        String id = sc.nextLine().trim();
//        if (id.isEmpty()) {
//            id = "P" + String.format("%03d", number);
//            System.out.println("Using auto-generated ID: " + id);
//        }
//
//        System.out.print("Enter name: ");
//        String name = sc.nextLine().trim();
//        if (name.isEmpty()) {
//            System.out.println("❌ Name cannot be empty.");
//            return null;
//        }
//
//        System.out.print("Enter email: ");
//        String email = sc.nextLine().trim();
//        if (email.isEmpty()) {
//            System.out.println("❌ Email cannot be empty.");
//            return null;
//        }
//
//        // Step 3: Skill Level
//        System.out.println("\nStep 3: Skill Assessment");
//        int skill = 0;
//        while (true) {
//            try {
//                System.out.print("Enter skill level (1-10, where 10 is expert): ");
//                skill = sc.nextInt();
//                sc.nextLine(); // consume newline
//
//                if (skill >= 1 && skill <= 10) {
//                    break;
//                } else {
//                    System.out.println("❌ Skill must be between 1 and 10.");
//                }
//            } catch (InputMismatchException ex) {
//                System.out.println("❌ Invalid input. Please enter a number between 1 and 10.");
//                sc.nextLine(); // clear buffer
//            }
//        }
//
//        // Step 4: Sport/Game Selection
//        System.out.println("\nStep 4: Sport/Game Selection");
//        Participant temp = new Participant(id, name, email, skill, personalityScore, personalityType);
//        temp.chooseSport();
//        String sport = temp.getSport();
//
//        // Step 5: Role Selection
//        System.out.println("\nStep 5: Role Selection");
//        temp.chooseRole();
//        String role = temp.getRole();
//
//        // Create final participant
//        Participant participant = new Participant(id, name, email, sport, skill, role,
//                personalityScore, personalityType);
//
//        // Display summary
//        System.out.println("\n--- Participant Summary ---");
//        participant.displayInfo();
//
//        return participant;
//    }
//
//    /**
//     * Display summary of loaded participants
//     */
//    private static void displayParticipantsSummary(List<Participant> participants) {
//        System.out.println("\n" + "=".repeat(60));
//        System.out.println("PARTICIPANTS SUMMARY");
//        System.out.println("=".repeat(60));
//        System.out.println("Total Participants: " + participants.size());
//
//        // Count by personality
//        long leaders = participants.stream()
//                .filter(p -> p.getPersonalityType().equalsIgnoreCase("Leader"))
//                .count();
//        long balanced = participants.stream()
//                .filter(p -> p.getPersonalityType().equalsIgnoreCase("Balanced"))
//                .count();
//        long thinkers = participants.stream()
//                .filter(p -> p.getPersonalityType().equalsIgnoreCase("Thinker"))
//                .count();
//
//        System.out.println("\nPersonality Distribution:");
//        System.out.println("  Leaders:  " + leaders);
//        System.out.println("  Balanced: " + balanced);
//        System.out.println("  Thinkers: " + thinkers);
//
//        // Average skill
//        double avgSkill = participants.stream()
//                .mapToInt(Participant::getSkill)
//                .average()
//                .orElse(0);
//        System.out.println("\nAverage Skill Level: " + String.format("%.2f", avgSkill));
//
//        System.out.println("=".repeat(60) + "\n");
//    }
//
//    /**
//     * Get desired team size from user
//     */
//    private static int getTeamSize(Scanner sc, int totalParticipants) {
//        System.out.println("\n=== TEAM SIZE CONFIGURATION ===");
//        System.out.println("Total participants available: " + totalParticipants);
//        System.out.println("Minimum team size: 3 (for role diversity)");
//        System.out.println("Recommended team size: 5-7");
//
//        int teamSize = 0;
//        while (true) {
//            try {
//                System.out.print("\nEnter desired team size: ");
//                teamSize = sc.nextInt();
//                sc.nextLine(); // consume newline
//
//                if (teamSize < 3) {
//                    System.out.println("❌ Team size must be at least 3 to ensure role diversity.");
//                } else if (teamSize > totalParticipants) {
//                    System.out.println("❌ Team size cannot exceed total participants (" + totalParticipants + ").");
//                } else if (teamSize > 10) {
//                    System.out.print("⚠️ Large team size (" + teamSize + "). Continue? (yes/no): ");
//                    String confirm = sc.nextLine().trim();
//                    if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
//                        return teamSize;
//                    }
//                } else {
//                    int possibleTeams = totalParticipants / teamSize;
//                    System.out.println("✓ This will form approximately " + possibleTeams + " team(s).");
//                    return teamSize;
//                }
//            } catch (InputMismatchException ex) {
//                System.out.println("❌ Invalid input. Please enter a number.");
//                sc.nextLine(); // clear buffer
//            }
//        }
//    }
//
//    /**
//     * Ask user if they want to save results
//     */
//    private static boolean askToSave(Scanner sc) {
//        System.out.print("\n=== SAVE RESULTS ===");
//        System.out.print("\nDo you want to save the teams to a CSV file? (yes/no): ");
//        String response = sc.nextLine().trim();
//        return response.equalsIgnoreCase("yes") || response.equalsIgnoreCase("y");
//    }
//
//    /**
//     * Get output file name from user
//     */
//    private static String getOutputFileName(Scanner sc) {
//        System.out.print("Enter output file name (default: formed_teams.csv): ");
//        String fileName = sc.nextLine().trim();
//
//        if (fileName.isEmpty()) {
//            return "formed_teams.csv";
//        }
//
//        // Add .csv extension if not present
//        if (!fileName.toLowerCase().endsWith(".csv")) {
//            fileName += ".csv";
//        }
//
//        return fileName;
//    }
//}

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TeamMate {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        FileHandler fileHandler = new FileHandler();
        List<Participant> participants = new ArrayList<>();
        boolean fileLoaded = false;
        while(!fileLoaded){
            System.out.println("\n Enter CSV file path or 'quit' to exit: ");
            String filePath = sc.nextLine().trim();
            if(filePath.equalsIgnoreCase("quit")){
                System.out.println("Exiting...");
                System.exit(0);
            }
            if(filePath.isEmpty()){
                System.out.println("File path cannot be empty.");
                continue;
            }
            participants = fileHandler.loadCsv(filePath);
            if(participants.isEmpty()){
                System.out.println("No participants found. Try again ? (yes/no): " );
                String retry = sc.nextLine().trim();
                if(!retry.equalsIgnoreCase("yes") && !retry.equalsIgnoreCase("y")){
                    System.out.println("Exiting...");
                    System.exit(0);
                }
            }else {
                fileLoaded = true;
            }
        }
        System.out.println("Successfully loaded "+participants.size()+" participants!");
    }
}