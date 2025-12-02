package logic;//package logic;
//
//import model.Participant;
//import model.Team;
//import util.AppLogger;
//
//import java.util.*;
//import java.util.concurrent.*; //for ExecutorService, Callable, Future
//import java.util.stream.Collectors; //for stream operations
//import java.util.logging.*;
//public class TeamBuilder {
//    //Attributes
//    private static final Logger logger = AppLogger.getLogger(TeamBuilder.class);
//    private List<Participant> participants;
//    private List<Team> formedTeams;
//    private int teamSize;
//    private double avgSkill;
//
//    //Thread safety obj [for synchronization]
//    private final Object participantLock = new Object();
//
//    //constructor - to accept the list of available participants and team size [from user]
//    public TeamBuilder(List<Participant> allParticipants, int teamSize){
//        this.participants = Collections.synchronizedList(new ArrayList<>(allParticipants)); //creating a new arraylist , bcz the original list shouldn't modify.
//        this.teamSize = teamSize;
//        this.formedTeams = Collections.synchronizedList(new ArrayList<>());
//        this.avgSkill = 0.0;
//    }
//
//    //to build teams concurrently
//    public List<Team> buildTeams(){
//        logger.info("Starting team formation process");
//        if(participants.isEmpty()){
//            logger.warning("No participants available to build teams");
//            System.out.println("There are no participants to build teams!");
//            return formedTeams;
//        }
//        if(participants.size() < teamSize){
//            logger.warning("Not enough participants to form a team. Need: " + teamSize + ", Have: " + participants.size());
//            System.out.println("Participants are not enough to make a team!");
//        }
//        int totalTeamsNeeded = participants.size()/teamSize;
//        System.out.println("=".repeat(60)); // a line of ==
//        System.out.println("Starting team formation process");
//        System.out.println("Total participants: "+participants.size());
//        System.out.println("Team size: "+teamSize);
//        System.out.println("Total teams needed: "+totalTeamsNeeded);
//        System.out.print("Average skill: ");
//        findAverageSkill();
//        System.out.println("=".repeat(60));
//
//        //calculate number of threads
//        int numOfThreads = Math.min(totalTeamsNeeded, Runtime.getRuntime().availableProcessors());
//        logger.info("Using " + numOfThreads + " threads for parallel processing");
//        //Runtime.getRuntime - gets info about this computer
//        //.availableProcessors() - how many CPU cores
//        //Math.min - takes the smaller of totalTeamsNeeded and CPU cores amount.
//        //If I need to form 10 teams but have only 4 CPU cores, it's better to create 4 threads and let them take turns instead of creating 10 threads.
//
//        System.out.println("Using "+numOfThreads+" threads for parallel processing");
//        System.out.println("=".repeat(60));
//
//        //create the thread pool
//        ExecutorService executorService = Executors.newFixedThreadPool(numOfThreads);
//        //instead of creating threads manually, one by one, create a pool of threads and give them tasks, they execute them.
//
//        //create a list to store Future objects
//        List<Future<Team>> futures = new ArrayList<>(); //placeholder for future teams. each thread will return a Team object when it finishes.
//        //store these promises in a list to collect results later
//
//        for(int i=0; i<totalTeamsNeeded; i++){ //each iteration submits one task to the thread pool.
//            final int teamNumber = i+1; //final bcz variable's using inside an inner class. [Java requirement]
//            Future<Team> future = executorService.submit(new Callable<Team>(){ //Callable<Team> - create an anonymous inner class
//                @Override
//                public Team call(){
//                    logger.fine("Thread " + Thread.currentThread().getName() + " is forming Team " + teamNumber);
//                    System.out.println("Thread "+Thread.currentThread().getName()+" is forming team "+teamNumber);
//                    return formSingleTeam(teamNumber);
//                }
//            });
//            futures.add(future);
//        }
//
//        for(Future<Team> future : futures){
//            try{
//                Team team = future.get(); // waits for the thread to finish and returns the result [Team object].
////                if(team != null && team.getMemberCount() == teamSize){
////                    formedTeams.add(team);
////                    logger.info("Successfully created: " + team.getName() + " with " + team.getMemberCount() + " members");
////                    System.out.println("Successfully created: "+team.getName()+" [by thread "+Thread.currentThread().getName()+"]");
////                }
//                if(team != null){
//                    int memberCount = team.getMemberCount();
//                    System.out.println("DEBUG: Team " + team.getName() + " returned with " +
//                            memberCount + " members (expected: " + teamSize + ")");
//
//                    if(memberCount == teamSize){
//                        formedTeams.add(team);
//                        logger.info("Successfully created: " + team.getName() + " with " +
//                                team.getMemberCount() + " members");
//                        System.out.println("Successfully created: "+team.getName()+
//                                " [by thread "+Thread.currentThread().getName()+"]");
//                    } else if(memberCount > 0) {
//                        System.out.println("WARNING: Team " + team.getName() +
//                                " incomplete with " + memberCount + " members");
//                    }
//                }
//            }catch (InterruptedException ex){ //when a thread is waiting and gets interrupted by another thread
//                logger.severe("Thread was interrupted: " + ex.getMessage());
//                System.err.println("Threads was interrupted: "+ex.getMessage());
//                Thread.currentThread().interrupt();
//            }catch (ExecutionException ex){ //when the thread's task threw an exception
//                logger.severe("Error during team formation: " + ex.getCause().getMessage());
//                System.err.println("Error during team formation: "+ex.getMessage());
//                ex.printStackTrace();
//            }
//        }
//
//        //shutting down the thread pool
//        executorService.shutdown(); //tells the executor : don't accept any new tasks [running tasks will continue and finish]
//        try{
//            if(!executorService.awaitTermination(60, TimeUnit.SECONDS)){ //waits for 60 seconds for all threads to finish. return true or false according to finish statement
//                executorService.shutdownNow(); //forcefully stops all running threads [interrupt them]
//                System.out.println("Forced shutdown of thread pool!");
//                logger.warning("Forced shutdown of thread pool after timeout");
//            }else {
//                logger.fine("Thread pool shutdown successfully !");
//            }
//        }catch (InterruptedException ex){ //If awaitTermination() is interrupted while waiting
//            executorService.shutdownNow();
//            logger.severe("Thread pool shutdown interrupted");
//            Thread.currentThread().interrupt();
//        }
//
//        logger.info("Team formation completed. Formed " + formedTeams.size() + " teams");
//        System.out.println("\n Team formation completed. Formed "+formedTeams.size()+ " teams\n");
//        return new ArrayList<>(formedTeams);
//    }
//
//    private void findAverageSkill(){
//        if(participants.isEmpty()){
//            avgSkill = 0.0;
//            return;
//        }
//        double sum = 0.0;
//        synchronized (participants){
//            for(Participant p : participants){
//                sum += p.getSkill();
//            }
//        }
//        avgSkill = sum/participants.size();
//        System.out.println(avgSkill);
//    }
//
//    private Team formSingleTeam(int teamNumber){
//        List<Participant> selectedMembers = new ArrayList<>();
//        Team team = null;
//
//        try{
//            synchronized (participantLock){
//                if(participants.size() < teamSize){
//                    System.out.println("Team " + teamNumber + ": Not enough participants remaining (" +
//                            participants.size() + " left, need " + teamSize + ")");
//                    return null;
//                }
//
//                // Select leader
//                Participant leader = selectByPersonality("Leader", selectedMembers);
//                if(leader == null){
//                    System.out.println("Team "+teamNumber+ ": No leader available.");
//                    return null;
//                }
//                selectedMembers.add(leader);
//
//                // Select thinkers
//                int thinkersNeeded = (teamSize >= 5) ? 2 : 1;
//                int thinkersAdded = 0;
//                for(int i = 0; i < thinkersNeeded; i++){
//                    Participant thinker = selectBestMatch(selectedMembers, "Thinker");
//                    if(thinker != null){
//                        selectedMembers.add(thinker);
//                        thinkersAdded++;
//                    }else{
//                        if(i == 0){ // Must have at least 1 thinker
//                            System.out.println("Team "+teamNumber+ ": Not enough thinkers available.");
//                            return null;
//                        }
//                        break;
//                    }
//                }
//
//                // Fill remaining slots
//                int remainingSlots = teamSize - selectedMembers.size();
//                for(int i = 0; i < remainingSlots; i++){
//                    Participant balanced = selectBestMatch(selectedMembers, "Balanced");
//                    if(balanced == null){
//                        balanced = selectBestMatch(selectedMembers, null);
//                    }
//                    if(balanced != null){
//                        selectedMembers.add(balanced);
//                    }else{
//                        System.out.println("Team " + teamNumber + ": Cannot fill slot " +
//                                (selectedMembers.size() + 1) + "/" + teamSize);
//                        return null;
//                    }
//                }
//
//                // Validate team composition
//                if(!validateTeam(selectedMembers, teamNumber)){
//                    System.out.println("Team "+teamNumber+": Failed validation checks");
//                    return null;
//                }
//
//                // Create team and add members - ALL INSIDE THE LOCK
//                team = new Team("Team: " + teamNumber, teamSize);
//
//                List<Participant> membersCopy = new ArrayList<>(selectedMembers);
//
//                for(Participant p : membersCopy) {
//                    boolean added = team.addMember(p);
//                    if(!added) {
//                        logger.severe("Failed to add " + p.getName() + " to team " + teamNumber);
//                        System.err.println("Error. could not add participant to the team!");
//                        return null; // Don't remove participants if team building fails
//                    }
//                }
//
//                int actualCount = team.getMemberCount();
//                System.out.println("VERIFY: Team " + teamNumber + " has " + actualCount + " members after adding");
//                if(actualCount != teamSize){
//                    logger.severe("Team " + teamNumber + " count mismatch! Expected " + teamSize + ", got " + actualCount);
//                    System.err.println("ERROR: Team member count is " + actualCount + " but expected " + teamSize);
//
//                    System.out.println("Team members:");
//                    for(Participant p : team.getMembers()) {
//                        System.out.println("  - " + p.getName());
//                    }
//                    return null;
//                }
//
//                // Verify team is complete
////                if(team.getMemberCount() != teamSize){
////                    logger.severe("Team " + teamNumber + " incomplete! Has " +
////                            team.getMemberCount() + "/" + teamSize + " members");
////                    return null;
////                }
//
//                // SUCCESS! Now remove from pool so other threads can't select them
//                participants.removeAll(membersCopy);
//
//                logger.info("Team " + teamNumber + " formed successfully with " +
//                        team.getMemberCount() + " members");
//
//            } // Release lock only after everything is done
//
//            // Right after releasing the lock, BEFORE returning team
//            if(team != null) {
//                System.out.println("IMMEDIATE CHECK: Team " + teamNumber + " has " +
//                        team.getMemberCount() + " members");
//                System.out.println("Members are:");
//                for(Participant p : team.getMembers()) {
//                    System.out.println("  - " + p.getName() + " (" + p.getParticipantId() + ")");
//                }
//            }
//            return team;
//
//        }catch (Exception ex){
//            System.err.println("An exception thrown while forming Team "+teamNumber+": "+ex.getMessage());
//            ex.printStackTrace();
//            return null;
//        }
//    }
//
////    private Team formSingleTeam(int teamNumber){
////        Team team = new Team("Team: "+teamNumber, teamSize);
////        List<Participant> selectedMembers = new ArrayList<>(); //to select participant one by one
////        try{
////            synchronized (participantLock){ //sync bcz multiple threads are forming teams at the same time
////                if(participants.size()<teamSize){
////                    System.out.println("Team " + teamNumber + ": Not enough participants remaining (" +
////                            participants.size() + " left, need " + teamSize + ")");
////                    return null;
////                }
////                Participant leader = selectByPersonality("Leader", selectedMembers);
////                if(leader == null){
////                    System.out.println("Team "+teamNumber+ ": No leader available.");
////                    return null;
////                }
////                selectedMembers.add(leader);
////
////                int thinkersNeeded = (teamSize >=5) ? 2 :1;
////                int thinkersAdded = 0;
////                for(int i=0; i<thinkersNeeded; i++){
////                    Participant thinker = selectBestMatch(selectedMembers, "Thinker");
////                    if(thinker != null){
////                        selectedMembers.add(thinker);
////                        thinkersAdded++;
////                    }else{
////                        if(thinkersAdded == 0){
////                            return null;
////                        }
////                        break;
////                    }
////                }
////
////                int remainingSlots = teamSize - selectedMembers.size();
////                for(int i=0; i<remainingSlots; i++){
////                    Participant balanced = selectBestMatch(selectedMembers,"Balanced");
////                    if(balanced ==null){
////                        balanced = selectBestMatch(selectedMembers, null);
////                    }
////                    if(balanced != null){
////                        selectedMembers.add(balanced);
////                    }else {
////                        System.out.println("Team " + teamNumber + ": Cannot fill slot " + (selectedMembers.size() + 1) + "/" + teamSize);
////                        return null;
////                    }
////                }
////
////                if(!validateTeam(selectedMembers, teamNumber)){
////                    System.out.println("Team "+teamNumber+": Failed validation checks");
////                    return null;
////                }
////                for(Participant p: selectedMembers) {
////                    boolean added = team.addMember(p);
////                    if (!added) {
////                        logger.severe("Failed to add " + p.getName() + " to team " + teamNumber);
////                        return null;
////                    }
////                }
////
////                if(team.getMemberCount() != teamSize){
////                    logger.severe("Team " + teamNumber + " incomplete! Has " +
////                            team.getMemberCount() + "/" + teamSize + " members");
////                    return null;
////                }
////
////                //if team is valid, remove selected members from available pool
////                participants.removeAll(selectedMembers); // they can't be selected for other teams
////            }
////
////            logger.info("Team " + teamNumber + " formed successfully with " +
////                    team.getMemberCount() + " members");
////            return team;
////
////        }catch (Exception ex){
////            System.err.println("An exception thrown while forming Team "+teamNumber+": "+ex.getMessage());
////            ex.printStackTrace();
////            return null;
////        }
////    }
////
////    private Team formSingleTeam(int teamNumber){
////        Team team = new Team("Team: "+teamNumber, teamSize);
////        List<Participant> selectedMembers = new ArrayList<>();
////
////        try{
////            synchronized (participantLock){ // ← ONE BIG LOCK for the entire selection process
////                if(participants.size()<teamSize){
////                    System.out.println("Team " + teamNumber + ": Not enough participants remaining (" +
////                            participants.size() + " left, need " + teamSize + ")");
////                    return null;
////                }
////
////                // Select leader
////                Participant leader = selectByPersonality("Leader", selectedMembers);
////                if(leader == null){
////                    System.out.println("Team "+teamNumber+ ": No leader available.");
////                    return null;
////                }
////                selectedMembers.add(leader);
////
////                // Select thinkers
////                int thinkersNeeded = (teamSize >=5) ? 2 : 1;
////                int thinkersAdded = 0;
////                for(int i=0; i<thinkersNeeded; i++){
////                    Participant thinker = selectBestMatch(selectedMembers, "Thinker");
////                    if(thinker != null){
////                        selectedMembers.add(thinker);
////                        thinkersAdded++;
////                    }else{
////                        if(i == 0){ // Must have at least 1 thinker
////                            System.out.println("Team "+teamNumber+ ": Not enough thinkers available.");
////                            return null;
////                        }
////                        break;
////                    }
////                }
////
////                // Fill remaining slots
////                int remainingSlots = teamSize - selectedMembers.size();
////                for(int i=0; i<remainingSlots; i++){
////                    Participant balanced = selectBestMatch(selectedMembers,"Balanced");
////                    if(balanced == null){
////                        balanced = selectBestMatch(selectedMembers, null);
////                    }
////                    if(balanced != null){
////                        selectedMembers.add(balanced);
////                    }else {
////                        System.out.println("Team " + teamNumber + ": Cannot fill slot " +
////                                (selectedMembers.size() + 1) + "/" + teamSize);
////                        return null;
////                    }
////                }
////
////                // Validate team
////                if(!validateTeam(selectedMembers, teamNumber)){
////                    System.out.println("Team "+teamNumber+": Failed validation checks");
////                    return null;
////                }
////
////                // Remove from available pool FIRST (so other threads can't select them)
////                participants.removeAll(selectedMembers);
////
////            } // ← Lock released AFTER removal from pool
////
////            // Now add to team object (this is safe to do outside the lock)
////            for(Participant p: selectedMembers) {
////                boolean added = team.addMember(p);
////                if (!added) {
////                    logger.severe("Failed to add " + p.getName() + " to team " + teamNumber);
////                    // TODO: Should add them back to participants pool here!
////                    synchronized(participantLock) {
////                        participants.addAll(selectedMembers);
////                    }
////                    return null;
////                }
////            }
////
////            if(team.getMemberCount() != teamSize){
////                logger.severe("Team " + teamNumber + " incomplete! Has " +
////                        team.getMemberCount() + "/" + teamSize + " members");
////                // Add back to pool
////                synchronized(participantLock) {
////                    participants.addAll(selectedMembers);
////                }
////                return null;
////            }
////
////            logger.info("Team " + teamNumber + " formed successfully with " +
////                    team.getMemberCount() + " members");
////            return team;
////
////        }catch (Exception ex){
////            System.err.println("An exception thrown while forming Team "+teamNumber+": "+ex.getMessage());
////            ex.printStackTrace();
////            return null;
////        }
////    }
//
//    private Participant selectBestMatch(List<Participant> currentTeam, String preferredPersonality){
//        List<Participant> members = new ArrayList<>(participants); //creating a copy of Participant list [don't want to modify the original list]
//        members.removeAll(currentTeam); //can't select someone twice
//        if(preferredPersonality != null){ //Check if a specific personality was requested
//            members = members.stream()
//                    .filter(p -> p.getPersonalityType().equalsIgnoreCase(preferredPersonality))
//                    .collect(Collectors.toList());
//        }
//        if(members.isEmpty()){
//            return null;
//        }
//        Collections.shuffle(members); //for randomness
//        //find the first member that meets all requirements
//        for(Participant member: members){
//            if(meetRequirements(member, currentTeam)){
//                return member;
//            }
//
//        }
//        return null;
//    }
//
//    private boolean meetRequirements(Participant member, List<Participant> currentTeam){
//        //check the same game count. [max = 2]
//        long sameGameCount = currentTeam.stream()
//                .filter(p -> p.getSport().equalsIgnoreCase(member.getSport()))
//                .count();
//        if(sameGameCount >=2){
//            return false;
//        }
//        Set<String> currentRoles = currentTeam.stream()
//                .map(Participant::getRole) //extracting just the roles -- short for `p -> p.getRole()`
//                .collect(Collectors.toSet()); //collect to set : {"",""} automatically remove duplicates
//        //calculating remaining slots
//        int remainingSlots = teamSize - currentTeam.size()-1;
//
//        if(remainingSlots <= 2 && currentRoles.size() <3){ // conditions : filling one of the last 2 or 3 slots, don't have 3 different roles
//            if(currentRoles.contains(member.getRole()) && remainingSlots ==0){
//                return false;
//            }
//        }
//        if(currentTeam.size() >=2){ //Only check skill balance once we have at least 2 people
//            double currentAvg = currentTeam.stream()
//                    .mapToDouble(Participant::getSkill)//extract skill levels as doubles
//                    .average()
//                    .orElse(avgSkill);
//            double newAvg = (currentAvg * currentTeam.size() + member.getSkill()) / (currentTeam.size() +1);
//            if(Math.abs(newAvg - avgSkill) > 2.5){
//                return false; //If difference is more than 2.5 skill points
//            }
//        }
//        return true;
//    }
//
//    private Participant selectByPersonality(String personalityType, List<Participant> selected){
//        //filter members
//        List<Participant> members = participants.stream() //convert the list into a stream [sequence]
//                .filter(p -> p.getPersonalityType().equalsIgnoreCase(personalityType))
//                .filter(p -> !selected.contains(p))
//                .collect(Collectors.toList()); //converts the stream back into a List
//
//// Another way to do that
////        List<Participant> members = new ArrayList<>();
////        for(Participant p: participants){
////            if(p.getPersonalityType().equalsIgnoreCase(personalityType)){
////                if(!selected.contains(p)){
////                    members.add(p);
////                }
////            }
////        }
//
//        if(members.isEmpty()){
//            return null;
//        }
//        Collections.shuffle(members); //randomize the picking order [Without shuffling, we'd always pick the first person in the list]
//        return members.get(0); //return the first element in the list
//    }
//
//    private boolean validateTeam(List<Participant> team, int teamNumber){
//        if(team.size() != teamSize){
//            System.out.println("Team size mismatch: expected "+teamSize+",got "+team.size());
//            logger.warning("Team " + teamNumber + " size mismatch: expected " +
//                    teamSize + ", got " + team.size());
//            return false;
//        }
//        Set<String> uniqueIds = team.stream()
//                .map(Participant::getParticipantId)
//                .collect(Collectors.toSet());
//        if(uniqueIds.size() != team.size()){
//            System.out.println("Duplicate participants detected!");
//            return false;
//        }
//        long leaders = team.stream()
//                .filter(p -> p.getPersonalityType().equalsIgnoreCase("Leader"))
//                .count();
//
//        long thinkers = team.stream()
//                .filter(p -> p.getPersonalityType().equalsIgnoreCase("Thinker"))
//                .count();
//
//        if(leaders != 1){
//            logger.warning("Team " + teamNumber + ": Need exactly 1 leader (has " + leaders + ")");
//            System.out.println("Need exactly 1 leader (has "+leaders+")");
//            return false;
//        }
//
//        if(thinkers <1 || thinkers>2){
//            logger.warning("Team " + teamNumber + ": Need 1-2 thinkers (has " + thinkers + ")");
//            System.out.println("Need 1-2 thinkers (has "+thinkers+")");
//            return false;
//        }
//
//        long uniqueRoles = team.stream()
//                .map(Participant::getRole)
//                .distinct()//remove duplicated
//                .count();
//        if(uniqueRoles <3){
//            logger.warning("Team " + teamNumber + ": Need at least 3 different roles (has " + uniqueRoles + ")");
//            System.out.println("Need at least 3 different roles. (has "+uniqueRoles+")");
//            return false;
//        }
//
//        Map<String, Long> sportCounts = team.stream()
//                .collect(Collectors.groupingBy(Participant::getSport, Collectors.counting()));
//        //groups items by a ker [sport]
//        //counts how many in each group
//        //returns a Map {Sport -> Count}
//
////        groupingBy creates: key-value pairs
////        {
////            "Valorant": 2,
////            "Dota": 1,
////            "FIFA": 1,
////            "Badminton": 1
////        }
//        for(Map.Entry<String, Long> entry : sportCounts.entrySet()){ //
//            if(entry.getValue()>2){
//                logger.warning("Team " + teamNumber + ": Too many " + entry.getKey() +
//                        " players (" + entry.getValue() + ")");
//                System.out.println("Too many "+entry.getKey()+" players ("+entry.getValue()+")");
//                return false;
//            }
//        }
//        //Map.Entry = represents one key-value pair
//        //getKey() = get the sport name (String) , getValue() = get the count (Long)
//
//        return true;
//    }
//
//    // util - file handing, model
//
//}
//


import model.Participant;
import model.Team;
import util.AppLogger;

import java.util.*;
import java.util.concurrent.*; //for ExecutorService, Callable, Future
import java.util.logging.Logger;
import java.util.stream.Collectors; //for stream operations

public class TeamBuilder {
    private static final Logger logger = AppLogger.getLogger(Participant.class);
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
                        if(thinkersAdded ==0){
                            System.out.println("No thinkers available");
                            logger.warning("Team " + teamNumber + ": No thinkers available");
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
                .map(Participant::getRole) //extracting just the roles -- short for p -> p.getRole()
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