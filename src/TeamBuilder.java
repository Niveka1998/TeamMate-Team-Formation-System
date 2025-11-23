
//
//        // Form teams sequentially (safer than concurrent for this use case)
//        for (int i = 0; i < totalTeamsNeeded; i++) {
//            Team team = formSingleTeam(i + 1);
//            if (team != null && team.getMemberCount() == teamSize) {
//                formedTeams.add(team);
//                System.out.println("✓ Successfully formed: " + team.getName());
//            } else {
//                System.out.println("⚠️ Could not form Team " + (i + 1) + " - stopping formation");
//                break; // Stop if we can't form a team
//            }
//        }
//
//        System.out.println("\n✓ Team formation completed. Formed " + formedTeams.size() + " teams.\n");
//        return formedTeams;
//    }
//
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
//    private Team formSingleTeam(int teamNumber) {
//        Team team = new Team("Team " + teamNumber, teamSize);
//        List<Participant> selectedMembers = new ArrayList<>();
//
//        try {
//            Participant leader = selectByPersonality("Leader", selectedMembers);
//            if (leader == null) {
//                System.out.println("⚠️ Team " + teamNumber + ": No Leader available");
//                return null;
//            }
//            selectedMembers.add(leader);
//
//            int thinkersNeeded = (teamSize >= 5) ? 2 : 1;
//            int thinkersAdded = 0;
//
//            for (int i = 0; i < thinkersNeeded; i++) {
//                Participant thinker = selectBestMatch(selectedMembers, "Thinker");
//                if (thinker != null) {
//                    selectedMembers.add(thinker);
//                    thinkersAdded++;
//                } else {
//                    if (thinkersAdded == 0) {
//                        System.out.println("⚠️ Team " + teamNumber + ": No Thinker available");
//                        return null;
//                    }
//                    break;
//                }
//            }
//
//            // STEP 3: Fill remaining slots with Balanced personalities (or any available)
//            int remainingSlots = teamSize - selectedMembers.size();
//
//            for (int i = 0; i < remainingSlots; i++) {
//                Participant balanced = selectBestMatch(selectedMembers, "Balanced");
//
//                if (balanced == null) {
//                    // If no Balanced available, try any remaining participant
//                    balanced = selectBestMatch(selectedMembers, null);
//                }
//
//                if (balanced != null) {
//                    selectedMembers.add(balanced);
//                } else {
//                    System.out.println("⚠️ Team " + teamNumber + ": Cannot fill slot " + (selectedMembers.size() + 1));
//                    return null;
//                }
//            }
//
//            // STEP 4: Validate team meets all constraints
//            if (!validateTeam(selectedMembers, teamNumber)) {
//                System.out.println("⚠️ Team " + teamNumber + ": Failed validation");
//                return null;
//            }
//
//            // STEP 5: Commit the team (permanently remove members from pool)
//            availableParticipants.removeAll(selectedMembers);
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
//            e.printStackTrace();
//            return null;
//        }
//    }
//
//    /**
//     * Select a participant by personality type (not already selected)
//     */
//    private Participant selectByPersonality(String personalityType, List<Participant> alreadySelected) {
//        // Get candidates with the desired personality
//        List<Participant> candidates = availableParticipants.stream()
//                .filter(p -> p.getPersonalityType().equalsIgnoreCase(personalityType))
//                .filter(p -> !alreadySelected.contains(p)) // ✅ CRITICAL FIX
//                .collect(Collectors.toList());
//
//        if (candidates.isEmpty()) {
//            return null;
//        }
//
//        // Shuffle for randomization
//        Collections.shuffle(candidates);
//        return candidates.get(0);
//    }
//
//    /**
//     * Select the best matching participant considering all constraints
//     */
//    private Participant selectBestMatch(List<Participant> currentTeam, String preferredPersonality) {
//        // Get all available candidates
//        List<Participant> candidates = new ArrayList<>(availableParticipants);
//
//        // ✅ CRITICAL FIX: Remove participants already in current team
//        candidates.removeAll(currentTeam);
//
//        // Filter by personality if specified
//        if (preferredPersonality != null) {
//            candidates = candidates.stream()
//                    .filter(p -> p.getPersonalityType().equalsIgnoreCase(preferredPersonality))
//                    .collect(Collectors.toList());
//        }
//
//        if (candidates.isEmpty()) {
//            return null;
//        }
//
//        // Shuffle for randomization within constraints
//        Collections.shuffle(candidates);
//
//        // Find best candidate that satisfies constraints
//        for (Participant candidate : candidates) {
//            if (meetsConstraints(candidate, currentTeam)) {
//                return candidate;
//            }
//        }
//
//        return null;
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
//        // CONSTRAINT 2: Role Diversity - Encourage different roles
//        Set<String> currentRoles = currentTeam.stream()
//                .map(Participant::getRole)
//                .collect(Collectors.toSet());
//
//        int remainingSlots = teamSize - currentTeam.size() - 1;
//
//        // If we're filling the last few slots and don't have enough role variety yet
//        if (remainingSlots <= 2 && currentRoles.size() < 3) {
//            // Prefer candidates with new roles
//            if (currentRoles.contains(candidate.getRole()) && remainingSlots == 0) {
//                return false; // Last slot must be a new role if we don't have 3 yet
//            }
//        }
//
//        // CONSTRAINT 3: Skill Balance - Keep team average close to club average
//        if (currentTeam.size() >= 2) {
//            double currentAvg = currentTeam.stream()
//                    .mapToDouble(Participant::getSkill)
//                    .average()
//                    .orElse(clubAverageSkill);
//
//            double newAvg = (currentAvg * currentTeam.size() + candidate.getSkill()) / (currentTeam.size() + 1);
//
//            // Allow deviation of up to 2.5 skill points
//            if (Math.abs(newAvg - clubAverageSkill) > 2.5) {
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
//    private boolean validateTeam(List<Participant> team, int teamNumber) {
//        if (team.size() != teamSize) {
//            System.out.println("  ❌ Team size mismatch: expected " + teamSize + ", got " + team.size());
//            return false;
//        }
//
//        // Check for duplicates
//        Set<String> uniqueIds = team.stream()
//                .map(Participant::getParticipantId)
//                .collect(Collectors.toSet());
//        if (uniqueIds.size() != team.size()) {
//            System.out.println("  ❌ Duplicate participants detected in team!");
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
//        return true;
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
//        double avgTeamSkill = formedTeams.stream()
//                .mapToDouble(Team::getAverageSkill)
//                .average()
//                .orElse(0);
//
//        System.out.printf("Club Average Skill:          %.2f%n", clubAverageSkill);
//        System.out.printf("Average Team Skill:          %.2f%n", avgTeamSkill);
//        System.out.printf("Skill Balance (deviation):   %.2f%n", Math.abs(avgTeamSkill - clubAverageSkill));
//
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
import java.util.concurrent.*; //for ExecutorService, Callable, Future
import java.util.stream.Collectors; //for stream operations

public class TeamBuilder {
    //Attributes
    private List<Participant> participants;
    private List<Team> formedTeams;
    private int teamSize;
    private double avgSkill;

    //Thread safety obj [for synchronization]
    private final Object participantLock = new Object();

    //constructor - to accept the list of available participants and team size [from user]
    public TeamBuilder(List<Participant> allParticipants, int teamSize){
        this.participants = Collections.synchronizedList(new ArrayList<>(allParticipants)); //creating a new arraylist , bcz the original list shouldn't modify.
        this.teamSize = teamSize;
        this.formedTeams = Collections.synchronizedList(new ArrayList<>());
        this.avgSkill = 0.0;
    }

    //to build teams concurrently
    public List<Team> buildTeams(){
        if(participants.isEmpty()){
            System.out.println("There are no participants to build teams!");
            return formedTeams;
        }
        if(participants.size() < teamSize){
            System.out.println("Participants are not enough to make a team!");
        }
        findAverageSkill();
        int totalTeamsNeeded = participants.size()/teamSize;
        System.out.println("=".repeat(60)); // a line of ==
        System.out.println("Starting team formation process");
        System.out.println("Total participants: "+participants.size());
        System.out.println("Team size: "+teamSize);
        System.out.println("Total teams needed: "+totalTeamsNeeded);
        System.out.print("Average skill: ");
        findAverageSkill();
        System.out.println("=".repeat(60));

        //calculate number of threads
        int numOfThreads = Math.min(totalTeamsNeeded, Runtime.getRuntime().availableProcessors());
        //Runtime.getRuntime - gets info about this computer
        //.availableProcessors() - how many CPU cores
        //Math.min - takes the smaller of totalTeamsNeeded and CPU cores amount.
        //If I need to form 10 teams but have only 4 CPU cores, it's better to create 4 threads and let them take turns instead of creating 10 threads.

        System.out.println("Using "+numOfThreads+" threads for parallel processing");
        System.out.println("=".repeat(60));

        //create the thread pool
        ExecutorService executorService = Executors.newFixedThreadPool(numOfThreads);
        //instead of creating threads manually, one by one, create a pool of threads and give them tasks, they execute them.

        //create a list to store Future objects
        List<Future<Team>> futures = new ArrayList<>(); //placeholder for future teams. each thread will return a Team object when it finishes.
        //store these promises in a list to collect results later

        for(int i=0; i<totalTeamsNeeded; i++){ //each iteration submits one task to the thread pool.
            final int teamNumber = i+1; //final bcz variable's using inside an inner class. [Java requirement]
            Future<Team> future = executorService.submit(new Callable<Team>(){ //Callable<Team> - create an anonymous inner class
                @Override
                public Team call(){
                    System.out.println("Thread "+Thread.currentThread().getName()+" is forming team "+teamNumber);
                    return formSingleTeam(teamNumber);
                }
            });
            futures.add(future);
        }

        for(Future<Team> future : futures){
            try{
                Team team = future.get(); // waits for the thread to finish and returns the result [Team object].
                if(team != null && team.getMemberCount() == teamSize){
                    formedTeams.add(team);
                    System.out.println("Successfully created: "+team.getName()+" [by thread "+Thread.currentThread().getName()+"]");
                }
            }catch (InterruptedException ex){ //when a thread is waiting and gets interrupted by another thread
                System.err.println("Threads was interrupted: "+ex.getMessage());
                Thread.currentThread().interrupt();
            }catch (ExecutionException ex){ //when the thread's task threw an exception
                System.err.println("Error during team formation: "+ex.getMessage());
                ex.printStackTrace();
            }
        }

        //shutting down the thread pool
        executorService.shutdown(); //tells the executor : don't accept any new tasks [running tasks will continue and finish]
        try{
            if(!executorService.awaitTermination(60, TimeUnit.SECONDS)){ //waits for 60 seconds for all threads to finish. return true or false according to finish statement
                executorService.shutdownNow(); //forcefully stops all running threads [interrupt them]
                System.out.println("Forced shutdown of thread pool!");
            }
        }catch (InterruptedException ex){ //If awaitTermination() is interrupted while waiting
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println("\n Team formation completed. Formed "+formedTeams.size()+ " teams\n");
        return new ArrayList<>(formedTeams);
    }


    private void findAverageSkill(){
        if(participants.isEmpty()){
            avgSkill = 0.0;
            return;
        }
        double sum = 0.0;
        synchronized (participants){
            for(Participant p : participants){
                sum += p.getSkill();
            }
        }
        avgSkill = sum/participants.size();
    }

    private Team formSingleTeam(int teamNumber){
        Team team = new Team("Team: "+teamNumber, teamSize);
        List<Participant> selectedMembers = new ArrayList<>(); //to select participant one by one
        try{
            synchronized (participantLock){ //sync bcz multiple threads are forming teams at the same time
                if(participants.size()<teamSize){
                    System.out.println("Team " + teamNumber + ": Not enough participants remaining (" +
                            participants.size() + " left, need " + teamSize + ")");
                    return null;
                }
                Participant leader = selectByPersonality("Leader", selectedMembers);
                if(leader == null){
                    System.out.println("Team "+teamNumber+ ": No leader available.");
                    return null;
                }
                selectedMembers.add(leader);

                int thinkersNeeded = (teamSize >=5) ? 2 :1;
                int thinkersAdded = 0;
                for(int i=0; i<thinkersNeeded; i++){
                    Participant thinker = selectBestMatch(selectedMembers, "Thinker");
                    if(thinker != null){
                        selectedMembers.add(thinker);
                        thinkersAdded++;
                    }else{
                        if(thinkersNeeded ==0){
                            return null;
                        }
                        break;
                    }
                }

                int remainingSlots = teamSize - selectedMembers.size();
                for(int i=0; i<remainingSlots; i++){
                    Participant balanced = selectBestMatch(selectedMembers,"Balanced");
                    if(balanced ==null){
                        balanced = selectBestMatch(selectedMembers, null);
                    }
                    if(balanced != null){
                        selectedMembers.add(balanced);
                    }else {
                        System.out.println("Team " + teamNumber + ": Cannot fill slot " + (selectedMembers.size() + 1) + "/" + teamSize);
                        return null;
                    }
                }

                if(!validateTeam(selectedMembers, teamNumber)){
                    System.out.println("Team "+teamNumber+": Failed validation checks");
                    return null;
                }

                //if team is valid, remove selected members from available pool
                participants.removeAll(selectedMembers); // they can't be selected for other teams

            }
            for(Participant p: selectedMembers){
                team.addMember(p);
            }

            return team;

        }catch (Exception ex){
            System.err.println("An exception thrown while forming Team "+teamNumber+": "+ex.getMessage());
            ex.printStackTrace();
            return null;
        }
    }
    private Participant selectBestMatch(List<Participant> currentTeam, String preferredPersonality){
        List<Participant> members = new ArrayList<>(participants); //creating a copy of Participant list [don't want to modify the original list]
        members.removeAll(currentTeam); //can't select someone twice
        if(preferredPersonality != null){ //Check if a specific personality was requested
            members = members.stream()
                    .filter(p -> p.getPersonalityType().equalsIgnoreCase(preferredPersonality))
                    .collect(Collectors.toList());
        }
        if(members.isEmpty()){
            return null;
        }
        Collections.shuffle(members); //for randomness
        //find the first member that meets all requirements
        for(Participant member: members){
            if(meetRequirements(member, currentTeam)){
                return member;
            }

        }
        return null;
    }
    private boolean meetRequirements(Participant member, List<Participant> currentTeam){
        //check the same game count. [max = 2]
        long sameGameCount = currentTeam.stream()
                .filter(p -> p.getSport().equalsIgnoreCase(member.getSport()))
                .count();
        if(sameGameCount >=2){
            return false;
        }
        Set<String> currentRoles = currentTeam.stream()
                .map(Participant::getRole) //extracting just the roles -- short for `p -> p.getRole()`
                .collect(Collectors.toSet()); //collect to set : {"",""} automatically remove duplicates
        //calculating remaining slots
        int remainingSlots = teamSize - currentTeam.size()-1;

        if(remainingSlots <= 2 && currentRoles.size() <3){ // conditions : filling one of the last 2 or 3 slots, don't have 3 different roles
            if(currentRoles.contains(member.getRole()) && remainingSlots ==0){
                return false;
            }
        }
        if(currentTeam.size() >=2){ //Only check skill balance once we have at least 2 people
            double currentAvg = currentTeam.stream()
                    .mapToDouble(Participant::getSkill)//extract skill levels as doubles
                    .average()
                    .orElse(avgSkill);
            double newAvg = (currentAvg * currentTeam.size() + member.getSkill()) / (currentTeam.size() +1);
            if(Math.abs(newAvg - avgSkill) > 2.5){
                return false; //If difference is more than 2.5 skill points
            }
        }
        return true;
    }
    private Participant selectByPersonality(String personalityType, List<Participant> selected){
        //filter members
        List<Participant> members = participants.stream() //convert the list into a stream [sequence]
                .filter(p -> p.getPersonalityType().equalsIgnoreCase(personalityType))
                .filter(p -> !selected.contains(p))
                .collect(Collectors.toList()); //converts the stream back into a List

// Another way to do that
//        List<Participant> members = new ArrayList<>();
//        for(Participant p: participants){
//            if(p.getPersonalityType().equalsIgnoreCase(personalityType)){
//                if(!selected.contains(p)){
//                    members.add(p);
//                }
//            }
//        }

        if(members.isEmpty()){
            return null;
        }
        Collections.shuffle(members); //randomize the picking order [Without shuffling, we'd always pick the first person in the list]
        return members.get(0); //return the first element in the list
    }

    private boolean validateTeam(List<Participant> team, int teamNumber){
        if(team.size() != teamSize){
            System.out.println("Team size mismatch: expected "+teamSize+",got "+team.size());
            return false;
        }
        Set<String> uniqueIds = team.stream()
                .map(Participant::getParticipantId)
                .collect(Collectors.toSet());
        if(uniqueIds.size() != team.size()){
            System.out.println("Duplicate participants detected!");
            return false;
        }
        long leaders = team.stream()
                .filter(p -> p.getPersonalityType().equalsIgnoreCase("Leader"))
                .count();

        long thinkers = team.stream()
                .filter(p -> p.getPersonalityType().equalsIgnoreCase("Thinker"))
                .count();

        if(leaders != 1){
            System.out.println("Need exactly 1 leader (has "+leaders+")");
            return false;
        }

        if(thinkers <1 || thinkers>2){
            System.out.println("Need 1-2 thinkers (has "+thinkers+")");
            return false;
        }

        long uniqueRoles = team.stream()
                .map(Participant::getRole)
                .distinct()//remove duplicated
                .count();
        if(uniqueRoles <3){
            System.out.println("Need at least 3 different roles. (has "+uniqueRoles+")");
            return false;
        }

        Map<String, Long> sportCounts = team.stream()
                .collect(Collectors.groupingBy(Participant::getSport, Collectors.counting()));
        //groups items by a ker [sport]
        //counts how many in each group
        //returns a Map {Sport -> Count}

//        groupingBy creates: key-value pairs
//        {
//            "Valorant": 2,
//            "Dota": 1,
//            "FIFA": 1,
//            "Badminton": 1
//        }
        for(Map.Entry<String, Long> entry : sportCounts.entrySet()){ //
            if(entry.getValue()>2){
                System.out.println("Too many "+entry.getKey()+" players ("+entry.getValue()+")");
                return false;
            }
        }
        //Map.Entry = represents one key-value pair
        //getKey() = get the sport name (String) , getValue() = get the count (Long)

        return true;
    }

}