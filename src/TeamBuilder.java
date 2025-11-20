////import java.util.*;
////import java.util.concurrent.*;
////import java.util.stream.Collectors;
////
/////**
//// * Manages the entire team formation process, applying all constraints
//// * (Personality, Role, Game Variety, Skill Balance) and concurrency.
//// * Assumes a fixed team size of N=5.
//// */
////public class TeamBuilder {
////
////    private final List<Participant> availableParticipants;
////    private final List<Team> formedTeams;
////    private final int teamSize = 5; // Default team size
////    private double clubAverageSkill = 0.0;
////
////    public TeamBuilder(List<Participant> allParticipants, int teamSize) {
////        // Create a modifiable copy for team formation
////        this.availableParticipants = new ArrayList<>(allParticipants);
////        this.formedTeams = new ArrayList<>();
////    }
////
////    /**
////     * Main method to calculate overall skill, determine team count, and run the
////     * formation process using threads.
////     * @return List of formed Team objects.
////     */
////    public List<Team> buildTeamsConcurrently() {
////        if (availableParticipants.size() < teamSize) {
////            System.out.println("Not enough members to form a full team.");
////            return formedTeams;
////        }
////
////        // 1. Pre-Calculation: Determine target skill and team count
////        calculateClubAverageSkill();
////        int totalTeamsNeeded = availableParticipants.size() / teamSize;
////        System.out.printf("Club Avg Skill: %.2f. Attempting to form %d teams of size %d.%n",
////                clubAverageSkill, totalTeamsNeeded, teamSize);
////
////        // 2. Concurrency Setup (Feature 6b: Forming teams in parallel)
////        ExecutorService executor = Executors.newFixedThreadPool(
////                Math.min(totalTeamsNeeded, Runtime.getRuntime().availableProcessors()));
////
////        List<Future<Team>> futures = new ArrayList<>();
////
////        // 3. Iteratively submit tasks to form teams
////        // This loop ensures we try to form as many teams as possible
////        for (int i = 0; i < totalTeamsNeeded; i++) {
////            // Use a synchronized block to ensure only one thread modifies the
////            // availableParticipants list at the critical selection moment.
////            int finalI = i;
////            futures.add(executor.submit(() -> formSingleTeam("Team " + (finalI + 1))));
////        }
////
////        // 4. Collect results and update formedTeams list
////        for (Future<Team> future : futures) {
////            try {
////                Team team = future.get();
////                if (team != null && team.getMemberCount() == teamSize) {
////                    formedTeams.add(team);
////                    // Critical: Remove members from the global pool after team is finalized
////                    // (This happens inside formSingleTeam, but is confirmed here)
////                } else {
////                    System.out.println("Could not form a complete, balanced team for one slot.");
////                }
////            } catch (InterruptedException | ExecutionException e) {
////                System.err.println("Concurrency error during team formation: " + e.getMessage());
////                Thread.currentThread().interrupt(); // Restore interrupted status
////            }
////        }
////
////        executor.shutdown();
////        return formedTeams;
////    }
////
////    private void calculateClubAverageSkill() {
////        this.clubAverageSkill = availableParticipants.stream()
////                .mapToInt(Participant::getSkill)
////                .average()
////                .orElse(0.0);
////    }
////
////    /**
////     * Core matching algorithm to form a single team based on all constraints.
////     * This method is called concurrently.
////     * @param teamName The name of the team to form.
////     * @return A completed Team object or null if failed.
////     */
////    private Team formSingleTeam(String teamName) {
////        Team team = new Team(teamName);
////        List<Participant> candidates = new ArrayList<>();
////
////        // 1. Take participants from the available pool only if we have enough
////        synchronized (availableParticipants) {
////            if (availableParticipants.size() < teamSize) return null;
////            candidates.addAll(availableParticipants);
////        }
////
////        // 2. Sort candidates for priority selection: Leader > Thinker > Balanced
////        candidates.sort(Comparator.comparing(Participant::getPersonalityType, (p1, p2) -> {
////            if (p1.equals("Leader")) return -1;
////            if (p1.equals("Thinker") && p2.equals("Balanced")) return -1;
////            return 0;
////        }));
////
////        List<Participant> selectedMembers = new ArrayList<>();
////        List<Participant> membersToRemove = new ArrayList<>();
////
////        // --- Core Iterative Selection ---
////        for (int i = 0; i < teamSize; i++) {
////            Participant chosen = findBestCandidate(selectedMembers, candidates, teamSize - i);
////
////            if (chosen != null) {
////                selectedMembers.add(chosen);
////                candidates.remove(chosen); // Remove from current candidates pool
////                membersToRemove.add(chosen);
////            } else {
////                // If we fail to find a balanced member, stop and abandon this team
////                System.out.printf("Abandoning %s: Could not find a suitable member for slot %d.%n", teamName, i + 1);
////                return null;
////            }
////        }
////
////        // 3. Final Constraint Check: Ensure the final team is perfectly balanced
////        if (isTeamBalanced(selectedMembers)) {
////            // Critical: Only remove members from the shared pool if the team is valid
////            synchronized (availableParticipants) {
////                availableParticipants.removeAll(membersToRemove);
////            }
////            // Populate the Team object and return
////            selectedMembers.forEach(team::addMember);
////            return team;
////        } else {
////            System.out.printf("Abandoning %s: Final balance check failed.%n", teamName);
////            return null;
////        }
////    }
////
////    /**
////     * Finds a candidate that satisfies all constraints for the current slot.
////     */
////    private Participant findBestCandidate(List<Participant> currentTeam, List<Participant> candidates, int slotsLeft) {
////        // Target required roles and personalities
////        int currentLeaders = (int) currentTeam.stream().filter(p -> p.getPersonalityType().equals("Leader")).count();
////        int currentThinkers = (int) currentTeam.stream().filter(p -> p.getPersonalityType().equals("Thinker")).count();
////        int currentRoles = new HashSet<>(currentTeam.stream().map(Participant::getRole).collect(Collectors.toList())).size();
////
////        double teamAvgSkill = currentTeam.stream().mapToDouble(Participant::getSkill).average().orElse(0.0);
////
////        // Iterate through candidates based on sorted priority (Leader > Thinker...)
////        for (Participant candidate : candidates) {
////            // P1 & P3: Personality Mix (1 Leader, 1-2 Thinkers)
////            if (currentLeaders == 0 && !candidate.getPersonalityType().equals("Leader")) continue;
////            if (currentLeaders == 1 && currentThinkers >= 2 && candidate.getPersonalityType().equals("Thinker")) continue;
////
////            // P2: Role Diversity (Min 3 roles)
////            if (slotsLeft == 1 && currentRoles < 2) {
////                // If last slot and we need another role
////                if (currentTeam.stream().anyMatch(p -> p.getRole().equals(candidate.getRole()))) continue;
////            }
////
////            // P4: Game Variety (Max 2 per game)
////            String candSport = candidate.getSport();
////            long sportCount = currentTeam.stream().filter(p -> p.getSport().equals(candSport)).count();
////            if (sportCount >= 2) continue; // Max 2 from the same game
////
////            // P5: Skill Balance (Check the potential impact on average)
////            if (slotsLeft < teamSize) { // Check skill impact once the team has a few members
////                double newAvg = (teamAvgSkill * currentTeam.size() + candidate.getSkill()) / (currentTeam.size() + 1);
////                // Simple Check: avoid huge swings, e.g., if new average is 2.0 points off the club average
////                if (Math.abs(newAvg - clubAverageSkill) > 2.0 && currentTeam.size() > 2) continue;
////            }
////
////            // If all checks pass, this is the best candidate for this slot
////            return candidate;
////        }
////
////        // P6: Randomization is implicitly handled by iterating through a pre-sorted list and taking the first valid one.
////        return null;
////    }
////
////    // Final check for the formed team
////    private boolean isTeamBalanced(List<Participant> team) {
////        long leaders = team.stream().filter(p -> p.getPersonalityType().equals("Leader")).count();
////        long thinkers = team.stream().filter(p -> p.getPersonalityType().equals("Thinker")).count();
////        int uniqueRoles = (int) team.stream().map(Participant::getRole).distinct().count();
////
////        // Personality Check
////        if (leaders != 1 || thinkers < 1 || thinkers > 2) return false;
////
////        // Role Check
////        if (uniqueRoles < 3) return false;
////
////        // Game Variety Check (redundant but good final check)
////        Map<String, Long> sportCounts = team.stream()
////                .collect(Collectors.groupingBy(Participant::getSport, Collectors.counting()));
////        if (sportCounts.values().stream().anyMatch(count -> count > 2)) return false;
////
////        return true;
////    }
////
////    /**
////     * Feature 5: Implement exception handling logic for survey processing (simulated here)
////     * This method would typically be in the CSV loading part.
////     */
////    public void processSurveyData(List<String> rawDataLines) {
////        // Example of handling invalid/missing input during data parsing
////        for (String line : rawDataLines) {
////            try {
////                String[] parts = line.split(",");
////                // Assuming parts[4] is the skill and parts[6] is the personality score
////                int skill = Integer.parseInt(parts[4].trim());
////                int score = Integer.parseInt(parts[6].trim());
////
////                // Example of logic validation (Feature 5b)
////                if (skill < 1 || skill > 10) {
////                    throw new IllegalArgumentException("Skill value out of range (1-10) for line: " + line);
////                }
////
////                // If parsing fails, NumberFormatException is caught.
////                // If validation fails, the custom exception is caught.
////            } catch (NumberFormatException e) {
////                System.err.println("Exception: Invalid numeric input (Skill/Score) in line: " + line);
////            } catch (IllegalArgumentException e) {
////                System.err.println("Validation Error: " + e.getMessage());
////            }
////        }
////    }
////
////    public void displayTeams() {
////        System.out.println("\n=== FORMED TEAMS SUMMARY ===");
////        if (formedTeams.isEmpty()) {
////            System.out.println("No complete teams were formed.");
////            return;
////        }
////
////        for (Team team : formedTeams) {
////            System.out.printf("--- %s (Avg Skill: %.2f) ---\n", team.getName(), team.avgSkill());
////            for (Participant p : team.getMembers()) {
////                // Shorten role for display clarity
////                String roleShort = p.getRole().split(" - ")[0];
////                System.out.printf("  - %s | %s (%d) | %s | %s\n",
////                        p.getName(), p.getPersonalityType(), p.getPersonalityScore(), p.getSport(), roleShort);
////            }
////        }
////
////        if (!availableParticipants.isEmpty()) {
////            System.out.printf("\n%d participants remaining and could not form a full team.", availableParticipants.size());
////        }
////    }
////}
//
//
//import java.util.*;
//import java.util.concurrent.*;
//import java.util.stream.Collectors;
//
///**
// * Manages team formation with proper constraint handling:
// * - Game variety (max 2 per game)
// * - Role diversity (min 3 different roles)
// * - Personality mix (1 Leader, 1-2 Thinkers, rest Balanced)
// * - Skill balance (similar average across teams)
// * - Randomization for fairness
// */
//public class TeamBuilder {
//
//    private List<Participant> availableParticipants;
//    private List<Team> formedTeams;
//    private int teamSize;
//    private double clubAverageSkill;
//
//    public TeamBuilder(List<Participant> allParticipants, int teamSize) {
//        this.availableParticipants = new ArrayList<>(allParticipants);
//        this.formedTeams = new ArrayList<>();
//        this.teamSize = teamSize;
//        this.clubAverageSkill = 0.0;
//    }
//
//    /**
//     * Main method to build teams concurrently
//     */
//    public List<Team> buildTeamsConcurrently() {
//        if (availableParticipants.isEmpty()) {
//            System.out.println("❌ No participants available.");
//            return formedTeams;
//        }
//
//        if (availableParticipants.size() < teamSize) {
//            System.out.println("⚠️ Not enough members to form a full team of size " + teamSize);
//            return formedTeams;
//        }
//
//        // Calculate club average skill
//        calculateClubAverageSkill();
//
//        int totalTeamsNeeded = availableParticipants.size() / teamSize;
//        System.out.println("\n" + "=".repeat(60));
//        System.out.printf("Starting Team Formation Process%n");
//        System.out.printf("Total Participants: %d%n", availableParticipants.size());
//        System.out.printf("Team Size: %d%n", teamSize);
//        System.out.printf("Teams to Form: %d%n", totalTeamsNeeded);
//        System.out.printf("Club Average Skill: %.2f%n", clubAverageSkill);
//        System.out.println("=".repeat(60) + "\n");
//
//        // Use thread pool for concurrent team formation
//        int numThreads = Math.min(totalTeamsNeeded, Runtime.getRuntime().availableProcessors());
//        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
//        List<Future<Team>> futures = new ArrayList<>();
//
//        // Submit team formation tasks
//        for (int i = 0; i < totalTeamsNeeded; i++) {
//            final int teamNumber = i + 1;
//            futures.add(executor.submit(() -> formSingleTeam(teamNumber)));
//        }
//
//        // Collect results
//        for (Future<Team> future : futures) {
//            try {
//                Team team = future.get();
//                if (team != null && team.getMemberCount() == teamSize) {
//                    formedTeams.add(team);
//                    System.out.println("✓ Successfully formed: " + team.getName());
//                }
//            } catch (InterruptedException | ExecutionException e) {
//                System.err.println("❌ Error during team formation: " + e.getMessage());
//                Thread.currentThread().interrupt();
//            }
//        }
//
//        executor.shutdown();
//        try {
//            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
//                executor.shutdownNow();
//            }
//        } catch (InterruptedException e) {
//            executor.shutdownNow();
//            Thread.currentThread().interrupt();
//        }
//
//        System.out.println("\n✓ Team formation completed. Formed " + formedTeams.size() + " teams.\n");
//        return formedTeams;
//    }
//
//    /**
//     * Calculate the average skill level across all participants
//     */
//    private void calculateClubAverageSkill() {
//        if (availableParticipants.isEmpty()) {
//            clubAverageSkill = 0.0;
//            return;
//        }
//
//        double sum = 0;
//        for (Participant p : availableParticipants) {
//            sum += p.getSkill();
//        }
//        clubAverageSkill = sum / availableParticipants.size();
//    }
//
//    /**
//     * Forms a single team following all constraints
//     * This method is thread-safe using synchronized blocks
//     */
//    private Team formSingleTeam(int teamNumber) {
//        Team team = new Team("Team " + teamNumber, teamSize);
//        List<Participant> selectedMembers = new ArrayList<>();
//
//        try {
//            // STEP 1: Select 1 Leader (mandatory)
//            Participant leader = selectByPersonality("Leader");
//            if (leader == null) {
//                System.out.println("⚠️ Team " + teamNumber + ": No Leader available");
//                return null;
//            }
//            selectedMembers.add(leader);
//
//            // STEP 2: Select 1-2 Thinkers
//            int thinkersNeeded = (teamSize >= 5) ? 2 : 1;
//            for (int i = 0; i < thinkersNeeded; i++) {
//                Participant thinker = selectBestMatch(selectedMembers, "Thinker");
//                if (thinker != null) {
//                    selectedMembers.add(thinker);
//                } else {
//                    // If we can't get 2 thinkers, 1 is acceptable
//                    if (i == 0) {
//                        System.out.println("⚠️ Team " + teamNumber + ": No Thinker available");
//                        releaseMembers(selectedMembers);
//                        return null;
//                    }
//                    break;
//                }
//            }
//
//            // STEP 3: Fill remaining slots with Balanced personalities
//            int remainingSlots = teamSize - selectedMembers.size();
//            for (int i = 0; i < remainingSlots; i++) {
//                Participant balanced = selectBestMatch(selectedMembers, "Balanced");
//                if (balanced == null) {
//                    // If no Balanced available, try any remaining participant
//                    balanced = selectBestMatch(selectedMembers, null);
//                }
//
//                if (balanced != null) {
//                    selectedMembers.add(balanced);
//                } else {
//                    System.out.println("⚠️ Team " + teamNumber + ": Cannot fill all slots");
//                    releaseMembers(selectedMembers);
//                    return null;
//                }
//            }
//
//            // STEP 4: Validate team meets all constraints
//            if (!validateTeam(selectedMembers)) {
//                System.out.println("⚠️ Team " + teamNumber + ": Failed validation");
//                releaseMembers(selectedMembers);
//                return null;
//            }
//
//            // STEP 5: Commit the team (permanently remove members from pool)
//            synchronized (availableParticipants) {
//                availableParticipants.removeAll(selectedMembers);
//            }
//
//            // Add members to team object
//            for (Participant p : selectedMembers) {
//                team.addMember(p);
//            }
//
//            return team;
//
//        } catch (Exception e) {
//            System.err.println("❌ Exception forming Team " + teamNumber + ": " + e.getMessage());
//            releaseMembers(selectedMembers);
//            return null;
//        }
//    }
//
//    /**
//     * Select a participant by personality type
//     */
//    private Participant selectByPersonality(String personalityType) {
//        synchronized (availableParticipants) {
//            // Randomize to ensure fairness
//            List<Participant> candidates = availableParticipants.stream()
//                    .filter(p -> p.getPersonalityType().equalsIgnoreCase(personalityType))
//                    .collect(Collectors.toList());
//
//            if (candidates.isEmpty()) {
//                return null;
//            }
//
//            // Shuffle for randomization
//            Collections.shuffle(candidates);
//            return candidates.get(0);
//        }
//    }
//
//    /**
//     * Select the best matching participant considering all constraints
//     */
//    private Participant selectBestMatch(List<Participant> currentTeam, String preferredPersonality) {
//        synchronized (availableParticipants) {
//            List<Participant> candidates = new ArrayList<>(availableParticipants);
//
//            // Filter by personality if specified
//            if (preferredPersonality != null) {
//                candidates = candidates.stream()
//                        .filter(p -> p.getPersonalityType().equalsIgnoreCase(preferredPersonality))
//                        .collect(Collectors.toList());
//            }
//
//            if (candidates.isEmpty()) {
//                return null;
//            }
//
//            // Shuffle for randomization within constraints
//            Collections.shuffle(candidates);
//
//            // Find best candidate that satisfies constraints
//            for (Participant candidate : candidates) {
//                if (meetsConstraints(candidate, currentTeam)) {
//                    return candidate;
//                }
//            }
//
//            return null;
//        }
//    }
//
//    /**
//     * Check if adding this candidate meets all team constraints
//     */
//    private boolean meetsConstraints(Participant candidate, List<Participant> currentTeam) {
//        // CONSTRAINT 1: Game Variety - Max 2 from same game
//        long sameGameCount = currentTeam.stream()
//                .filter(p -> p.getSport().equalsIgnoreCase(candidate.getSport()))
//                .count();
//        if (sameGameCount >= 2) {
//            return false;
//        }
//
//        // CONSTRAINT 2: Role Diversity - Ensure we're moving toward 3+ unique roles
//        Set<String> currentRoles = currentTeam.stream()
//                .map(Participant::getRole)
//                .collect(Collectors.toSet());
//
//        int remainingSlots = teamSize - currentTeam.size() - 1; // -1 for current candidate
//
//        // If this is one of the last slots, ensure we have room for role diversity
//        if (remainingSlots <= 1 && currentRoles.size() < 2 && currentRoles.contains(candidate.getRole())) {
//            return false; // Need different role
//        }
//
//        // CONSTRAINT 3: Skill Balance - Keep team average close to club average
//        if (currentTeam.size() >= 2) { // Only check after we have a few members
//            double currentAvg = currentTeam.stream()
//                    .mapToDouble(Participant::getSkill)
//                    .average()
//                    .orElse(clubAverageSkill);
//
//            double newAvg = (currentAvg * currentTeam.size() + candidate.getSkill()) / (currentTeam.size() + 1);
//
//            // Allow deviation of up to 1.5 skill points
//            if (Math.abs(newAvg - clubAverageSkill) > 1.5) {
//                return false;
//            }
//        }
//
//        return true;
//    }
//
//    /**
//     * Validate that the complete team meets all requirements
//     */
//    private boolean validateTeam(List<Participant> team) {
//        if (team.size() != teamSize) {
//            return false;
//        }
//
//        // Check personality distribution
//        long leaders = team.stream()
//                .filter(p -> p.getPersonalityType().equalsIgnoreCase("Leader"))
//                .count();
//        long thinkers = team.stream()
//                .filter(p -> p.getPersonalityType().equalsIgnoreCase("Thinker"))
//                .count();
//
//        if (leaders != 1) {
//            System.out.println("  ❌ Validation failed: Need exactly 1 Leader (has " + leaders + ")");
//            return false;
//        }
//        if (thinkers < 1 || thinkers > 2) {
//            System.out.println("  ❌ Validation failed: Need 1-2 Thinkers (has " + thinkers + ")");
//            return false;
//        }
//
//        // Check role diversity (min 3 different roles)
//        long uniqueRoles = team.stream()
//                .map(Participant::getRole)
//                .distinct()
//                .count();
//
//        if (uniqueRoles < 3) {
//            System.out.println("  ❌ Validation failed: Need at least 3 different roles (has " + uniqueRoles + ")");
//            return false;
//        }
//
//        // Check game variety (max 2 per game)
//        Map<String, Long> sportCounts = team.stream()
//                .collect(Collectors.groupingBy(Participant::getSport, Collectors.counting()));
//
//        for (Map.Entry<String, Long> entry : sportCounts.entrySet()) {
//            if (entry.getValue() > 2) {
//                System.out.println("  ❌ Validation failed: Too many " + entry.getKey() + " players (" + entry.getValue() + ")");
//                return false;
//            }
//        }
//
//        // Check skill balance
//        double teamAvg = team.stream()
//                .mapToDouble(Participant::getSkill)
//                .average()
//                .orElse(0);
//
//        if (Math.abs(teamAvg - clubAverageSkill) > 2.0) {
//            System.out.println("  ⚠️ Warning: Team skill average (" + String.format("%.2f", teamAvg) +
//                    ") differs from club average (" + String.format("%.2f", clubAverageSkill) + ")");
//            // Don't fail, just warn
//        }
//
//        return true;
//    }
//
//    /**
//     * Release members back to the pool (used when team formation fails)
//     */
//    private void releaseMembers(List<Participant> members) {
//        // Members are still in availableParticipants, so nothing to do
//        // This method exists for clarity and future modifications
//    }
//
//    /**
//     * Display all formed teams
//     */
//    public void displayTeams() {
//        System.out.println("\n" + "=".repeat(70));
//        System.out.println("                    FORMED TEAMS SUMMARY");
//        System.out.println("=".repeat(70));
//
//        if (formedTeams.isEmpty()) {
//            System.out.println("No teams were formed.");
//            System.out.println("=".repeat(70) + "\n");
//            return;
//        }
//
//        for (int i = 0; i < formedTeams.size(); i++) {
//            Team team = formedTeams.get(i);
//            System.out.println("\n--- " + team.getName() + " ---");
//            System.out.printf("Members: %d | Avg Skill: %.2f | Balance Score: %.1f%%%n",
//                    team.getMemberCount(), team.getAverageSkill(), team.getBalanceScore());
//
//            // Role distribution
//            Map<String, Long> roles = team.getMembers().stream()
//                    .collect(Collectors.groupingBy(Participant::getRole, Collectors.counting()));
//            System.out.println("Roles: " + roles);
//
//            // Sport distribution
//            Map<String, Long> sports = team.getMembers().stream()
//                    .collect(Collectors.groupingBy(Participant::getSport, Collectors.counting()));
//            System.out.println("Sports: " + sports);
//
//            // Personality distribution
//            Map<String, Long> personalities = team.getMembers().stream()
//                    .collect(Collectors.groupingBy(Participant::getPersonalityType, Collectors.counting()));
//            System.out.println("Personalities: " + personalities);
//
//            System.out.println("\nMembers:");
//            for (Participant p : team.getMembers()) {
//                System.out.printf("  %-20s | %-10s | %-12s | %-15s | Skill: %d%n",
//                        p.getName(), p.getPersonalityType(), p.getSport(), p.getRole(), p.getSkill());
//            }
//        }
//
//        System.out.println("\n" + "=".repeat(70));
//        System.out.printf("Total Teams Formed: %d%n", formedTeams.size());
//        System.out.printf("Participants Used: %d%n", formedTeams.size() * teamSize);
//
//        if (!availableParticipants.isEmpty()) {
//            System.out.printf("Remaining Participants: %d (not enough for another team)%n",
//                    availableParticipants.size());
//        }
//        System.out.println("=".repeat(70) + "\n");
//    }
//
//    /**
//     * Get list of formed teams
//     */
//    public List<Team> getFormedTeams() {
//        return new ArrayList<>(formedTeams);
//    }
//
//    /**
//     * Get remaining participants
//     */
//    public List<Participant> getRemainingParticipants() {
//        return new ArrayList<>(availableParticipants);
//    }
//
//    /**
//     * Display statistics about team formation
//     */
//    public void displayStatistics() {
//        if (formedTeams.isEmpty()) {
//            System.out.println("No statistics available - no teams formed.");
//            return;
//        }
//
//        System.out.println("\n" + "=".repeat(60));
//        System.out.println("                  TEAM FORMATION STATISTICS");
//        System.out.println("=".repeat(60));
//
//        // Overall statistics
//        double avgTeamSkill = formedTeams.stream()
//                .mapToDouble(Team::getAverageSkill)
//                .average()
//                .orElse(0);
//
//        System.out.printf("Club Average Skill:          %.2f%n", clubAverageSkill);
//        System.out.printf("Average Team Skill:          %.2f%n", avgTeamSkill);
//        System.out.printf("Skill Balance (deviation):   %.2f%n", Math.abs(avgTeamSkill - clubAverageSkill));
//
//        // Team balance scores
//        double avgBalance = formedTeams.stream()
//                .mapToDouble(Team::getBalanceScore)
//                .average()
//                .orElse(0);
//        System.out.printf("Average Team Balance Score:  %.1f%%%n", avgBalance);
//
//        System.out.println("=".repeat(60) + "\n");
//    }
//}


import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * Manages team formation with proper constraint handling
 */
public class TeamBuilder {

    private List<Participant> availableParticipants;
    private List<Team> formedTeams;
    private int teamSize;
    private double clubAverageSkill;

    public TeamBuilder(List<Participant> allParticipants, int teamSize) {
        this.availableParticipants = new ArrayList<>(allParticipants);
        this.formedTeams = new ArrayList<>();
        this.teamSize = teamSize;
        this.clubAverageSkill = 0.0;
    }

    /**
     * Main method to build teams concurrently
     */
    public List<Team> buildTeamsConcurrently() {
        if (availableParticipants.isEmpty()) {
            System.out.println("❌ No participants available.");
            return formedTeams;
        }

        if (availableParticipants.size() < teamSize) {
            System.out.println("⚠️ Not enough members to form a full team of size " + teamSize);
            return formedTeams;
        }

        // Calculate club average skill
        calculateClubAverageSkill();

        int totalTeamsNeeded = availableParticipants.size() / teamSize;
        System.out.println("\n" + "=".repeat(60));
        System.out.printf("Starting Team Formation Process%n");
        System.out.printf("Total Participants: %d%n", availableParticipants.size());
        System.out.printf("Team Size: %d%n", teamSize);
        System.out.printf("Teams to Form: %d%n", totalTeamsNeeded);
        System.out.printf("Club Average Skill: %.2f%n", clubAverageSkill);
        System.out.println("=".repeat(60) + "\n");

        // Form teams sequentially (safer than concurrent for this use case)
        for (int i = 0; i < totalTeamsNeeded; i++) {
            Team team = formSingleTeam(i + 1);
            if (team != null && team.getMemberCount() == teamSize) {
                formedTeams.add(team);
                System.out.println("✓ Successfully formed: " + team.getName());
            } else {
                System.out.println("⚠️ Could not form Team " + (i + 1) + " - stopping formation");
                break; // Stop if we can't form a team
            }
        }

        System.out.println("\n✓ Team formation completed. Formed " + formedTeams.size() + " teams.\n");
        return formedTeams;
    }

    /**
     * Calculate the average skill level across all participants
     */
    private void calculateClubAverageSkill() {
        if (availableParticipants.isEmpty()) {
            clubAverageSkill = 0.0;
            return;
        }

        double sum = 0;
        for (Participant p : availableParticipants) {
            sum += p.getSkill();
        }
        clubAverageSkill = sum / availableParticipants.size();
    }

    /**
     * Forms a single team following all constraints
     */
    private Team formSingleTeam(int teamNumber) {
        Team team = new Team("Team " + teamNumber, teamSize);
        List<Participant> selectedMembers = new ArrayList<>();

        try {
            // STEP 1: Select 1 Leader (mandatory)
            Participant leader = selectByPersonality("Leader", selectedMembers);
            if (leader == null) {
                System.out.println("⚠️ Team " + teamNumber + ": No Leader available");
                return null;
            }
            selectedMembers.add(leader);

            // STEP 2: Select 1-2 Thinkers
            int thinkersNeeded = (teamSize >= 5) ? 2 : 1;
            int thinkersAdded = 0;

            for (int i = 0; i < thinkersNeeded; i++) {
                Participant thinker = selectBestMatch(selectedMembers, "Thinker");
                if (thinker != null) {
                    selectedMembers.add(thinker);
                    thinkersAdded++;
                } else {
                    // If we can't get desired number, at least 1 is required
                    if (thinkersAdded == 0) {
                        System.out.println("⚠️ Team " + teamNumber + ": No Thinker available");
                        return null;
                    }
                    break; // Can't find more thinkers, continue with what we have
                }
            }

            // STEP 3: Fill remaining slots with Balanced personalities (or any available)
            int remainingSlots = teamSize - selectedMembers.size();

            for (int i = 0; i < remainingSlots; i++) {
                Participant balanced = selectBestMatch(selectedMembers, "Balanced");

                if (balanced == null) {
                    // If no Balanced available, try any remaining participant
                    balanced = selectBestMatch(selectedMembers, null);
                }

                if (balanced != null) {
                    selectedMembers.add(balanced);
                } else {
                    System.out.println("⚠️ Team " + teamNumber + ": Cannot fill slot " + (selectedMembers.size() + 1));
                    return null;
                }
            }

            // STEP 4: Validate team meets all constraints
            if (!validateTeam(selectedMembers, teamNumber)) {
                System.out.println("⚠️ Team " + teamNumber + ": Failed validation");
                return null;
            }

            // STEP 5: Commit the team (permanently remove members from pool)
            availableParticipants.removeAll(selectedMembers);

            // Add members to team object
            for (Participant p : selectedMembers) {
                team.addMember(p);
            }

            return team;

        } catch (Exception e) {
            System.err.println("❌ Exception forming Team " + teamNumber + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Select a participant by personality type (not already selected)
     */
    private Participant selectByPersonality(String personalityType, List<Participant> alreadySelected) {
        // Get candidates with the desired personality
        List<Participant> candidates = availableParticipants.stream()
                .filter(p -> p.getPersonalityType().equalsIgnoreCase(personalityType))
                .filter(p -> !alreadySelected.contains(p)) // ✅ CRITICAL FIX
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            return null;
        }

        // Shuffle for randomization
        Collections.shuffle(candidates);
        return candidates.get(0);
    }

    /**
     * Select the best matching participant considering all constraints
     */
    private Participant selectBestMatch(List<Participant> currentTeam, String preferredPersonality) {
        // Get all available candidates
        List<Participant> candidates = new ArrayList<>(availableParticipants);

        // ✅ CRITICAL FIX: Remove participants already in current team
        candidates.removeAll(currentTeam);

        // Filter by personality if specified
        if (preferredPersonality != null) {
            candidates = candidates.stream()
                    .filter(p -> p.getPersonalityType().equalsIgnoreCase(preferredPersonality))
                    .collect(Collectors.toList());
        }

        if (candidates.isEmpty()) {
            return null;
        }

        // Shuffle for randomization within constraints
        Collections.shuffle(candidates);

        // Find best candidate that satisfies constraints
        for (Participant candidate : candidates) {
            if (meetsConstraints(candidate, currentTeam)) {
                return candidate;
            }
        }

        return null;
    }

    /**
     * Check if adding this candidate meets all team constraints
     */
    private boolean meetsConstraints(Participant candidate, List<Participant> currentTeam) {
        // CONSTRAINT 1: Game Variety - Max 2 from same game
        long sameGameCount = currentTeam.stream()
                .filter(p -> p.getSport().equalsIgnoreCase(candidate.getSport()))
                .count();
        if (sameGameCount >= 2) {
            return false;
        }

        // CONSTRAINT 2: Role Diversity - Encourage different roles
        Set<String> currentRoles = currentTeam.stream()
                .map(Participant::getRole)
                .collect(Collectors.toSet());

        int remainingSlots = teamSize - currentTeam.size() - 1;

        // If we're filling the last few slots and don't have enough role variety yet
        if (remainingSlots <= 2 && currentRoles.size() < 3) {
            // Prefer candidates with new roles
            if (currentRoles.contains(candidate.getRole()) && remainingSlots == 0) {
                return false; // Last slot must be a new role if we don't have 3 yet
            }
        }

        // CONSTRAINT 3: Skill Balance - Keep team average close to club average
        if (currentTeam.size() >= 2) {
            double currentAvg = currentTeam.stream()
                    .mapToDouble(Participant::getSkill)
                    .average()
                    .orElse(clubAverageSkill);

            double newAvg = (currentAvg * currentTeam.size() + candidate.getSkill()) / (currentTeam.size() + 1);

            // Allow deviation of up to 2.5 skill points
            if (Math.abs(newAvg - clubAverageSkill) > 2.5) {
                return false;
            }
        }

        return true;
    }

    /**
     * Validate that the complete team meets all requirements
     */
    private boolean validateTeam(List<Participant> team, int teamNumber) {
        if (team.size() != teamSize) {
            System.out.println("  ❌ Team size mismatch: expected " + teamSize + ", got " + team.size());
            return false;
        }

        // Check for duplicates
        Set<String> uniqueIds = team.stream()
                .map(Participant::getParticipantId)
                .collect(Collectors.toSet());
        if (uniqueIds.size() != team.size()) {
            System.out.println("  ❌ Duplicate participants detected in team!");
            return false;
        }

        // Check personality distribution
        long leaders = team.stream()
                .filter(p -> p.getPersonalityType().equalsIgnoreCase("Leader"))
                .count();
        long thinkers = team.stream()
                .filter(p -> p.getPersonalityType().equalsIgnoreCase("Thinker"))
                .count();

        if (leaders != 1) {
            System.out.println("  ❌ Validation failed: Need exactly 1 Leader (has " + leaders + ")");
            return false;
        }
        if (thinkers < 1 || thinkers > 2) {
            System.out.println("  ❌ Validation failed: Need 1-2 Thinkers (has " + thinkers + ")");
            return false;
        }

        // Check role diversity (min 3 different roles)
        long uniqueRoles = team.stream()
                .map(Participant::getRole)
                .distinct()
                .count();

        if (uniqueRoles < 3) {
            System.out.println("  ❌ Validation failed: Need at least 3 different roles (has " + uniqueRoles + ")");
            return false;
        }

        // Check game variety (max 2 per game)
        Map<String, Long> sportCounts = team.stream()
                .collect(Collectors.groupingBy(Participant::getSport, Collectors.counting()));

        for (Map.Entry<String, Long> entry : sportCounts.entrySet()) {
            if (entry.getValue() > 2) {
                System.out.println("  ❌ Validation failed: Too many " + entry.getKey() + " players (" + entry.getValue() + ")");
                return false;
            }
        }

        return true;
    }

    /**
     * Display all formed teams
     */
    public void displayTeams() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("                    FORMED TEAMS SUMMARY");
        System.out.println("=".repeat(70));

        if (formedTeams.isEmpty()) {
            System.out.println("No teams were formed.");
            System.out.println("=".repeat(70) + "\n");
            return;
        }

        for (int i = 0; i < formedTeams.size(); i++) {
            Team team = formedTeams.get(i);
            System.out.println("\n--- " + team.getName() + " ---");
            System.out.printf("Members: %d | Avg Skill: %.2f | Balance Score: %.1f%%%n",
                    team.getMemberCount(), team.getAverageSkill(), team.getBalanceScore());

            // Role distribution
            Map<String, Long> roles = team.getMembers().stream()
                    .collect(Collectors.groupingBy(Participant::getRole, Collectors.counting()));
            System.out.println("Roles: " + roles);

            // Sport distribution
            Map<String, Long> sports = team.getMembers().stream()
                    .collect(Collectors.groupingBy(Participant::getSport, Collectors.counting()));
            System.out.println("Sports: " + sports);

            // Personality distribution
            Map<String, Long> personalities = team.getMembers().stream()
                    .collect(Collectors.groupingBy(Participant::getPersonalityType, Collectors.counting()));
            System.out.println("Personalities: " + personalities);

            System.out.println("\nMembers:");
            for (Participant p : team.getMembers()) {
                System.out.printf("  %-20s | %-10s | %-12s | %-15s | Skill: %d%n",
                        p.getName(), p.getPersonalityType(), p.getSport(), p.getRole(), p.getSkill());
            }
        }

        System.out.println("\n" + "=".repeat(70));
        System.out.printf("Total Teams Formed: %d%n", formedTeams.size());
        System.out.printf("Participants Used: %d%n", formedTeams.size() * teamSize);

        if (!availableParticipants.isEmpty()) {
            System.out.printf("Remaining Participants: %d (not enough for another team)%n",
                    availableParticipants.size());
        }
        System.out.println("=".repeat(70) + "\n");
    }

    /**
     * Get list of formed teams
     */
    public List<Team> getFormedTeams() {
        return new ArrayList<>(formedTeams);
    }

    /**
     * Get remaining participants
     */
    public List<Participant> getRemainingParticipants() {
        return new ArrayList<>(availableParticipants);
    }

    /**
     * Display statistics about team formation
     */
    public void displayStatistics() {
        if (formedTeams.isEmpty()) {
            System.out.println("No statistics available - no teams formed.");
            return;
        }

        System.out.println("\n" + "=".repeat(60));
        System.out.println("                  TEAM FORMATION STATISTICS");
        System.out.println("=".repeat(60));

        double avgTeamSkill = formedTeams.stream()
                .mapToDouble(Team::getAverageSkill)
                .average()
                .orElse(0);

        System.out.printf("Club Average Skill:          %.2f%n", clubAverageSkill);
        System.out.printf("Average Team Skill:          %.2f%n", avgTeamSkill);
        System.out.printf("Skill Balance (deviation):   %.2f%n", Math.abs(avgTeamSkill - clubAverageSkill));

        double avgBalance = formedTeams.stream()
                .mapToDouble(Team::getBalanceScore)
                .average()
                .orElse(0);
        System.out.printf("Average Team Balance Score:  %.1f%%%n", avgBalance);

        System.out.println("=".repeat(60) + "\n");
    }
}