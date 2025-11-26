import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class Team {
    private static int teamCounter = 0; //static - All objects share
    private static final Object counterLock = new Object(); // lock object

    private int teamID;
    private String name;
    private ArrayList<Participant> members;
    private int maxSize;

    public Team(String name) {
        synchronized (counterLock){
            this.teamID = ++teamCounter; //Increment first, then use value
        }
        this.name = name;
        this.members = new ArrayList<>();
        this.maxSize = Integer.MAX_VALUE;
    }
    public Team(int teamID, String name) {

        synchronized (counterLock){
            this.teamID = ++teamCounter; //Increment first, then use value
        }
        this.name = name;
        this.members = new ArrayList<>();
        this.maxSize = Integer.MAX_VALUE;

        if (teamID >= teamCounter) {// if i load a Team 5 from a file, current counter is 2. if i create a new team, it would be Team 3 (wrong). Team 3-4 might exist in file. update counter to 5, so next generated ID is 6.
            teamCounter = teamID;
        }
    }

    public Team(String name, int maxSize) {
        this.teamID = ++teamCounter;
        this.name = name;
        this.members = new ArrayList<>();
        this.maxSize = maxSize;
    }


    public int getMemberCount() {
        return members.size();
    }

    public int getTeamID() {
        return teamID;
    }

    public String getName() {
        return name;
    }

    public ArrayList<Participant> getMembers() {
        return members;
    }

    public int getMaxSize() {
        return maxSize;
    }

    public int getTeamCounter() {
        return members.size();
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    public boolean addMember(Participant p){
        if(p == null){
            System.out.println("Participant is null.Cannot add to the list");
            return false;
        }

        if(members.contains(p)){
            System.out.println("Participant "+p.getName()+" already exists.");
            return false;
        }

        if(members.size() >=maxSize){
            System.out.println("Team is full (max size: "+maxSize+")");
            return false;
        }
        members.add(p);
        System.out.println(p.getName()+" added successfully to "+name);
        return true;
    }

    //counting methods
    public int countPersonality(String personality){
        int count = 0;
        for(Participant p : members){
            if(p.getPersonalityType().equalsIgnoreCase(personality)){
                count++;
            }
        }
        return count;
    }

    public int countRole(String role){
        int count = 0;
        for(Participant p :members){
            if(p.getRole().equalsIgnoreCase(role)){
                count++;
            }
        }
        return count;
    }

    public int countSport(String sport){
        int count = 0;
        for(Participant p :members){
            if(p.getSport().equalsIgnoreCase(sport)){
                count++;
            }
        }
        return count;
    }

    //get unique feature counts
    public int getUniqueRoleCount(){
        HashSet<String> uniqueRoles = new HashSet<>(); //a collection that automatically removes duplicates.
        for(Participant p : members){
            if(p.getRole() != null && !p.getRole().isEmpty()){
                uniqueRoles.add(p.getRole());
            }
        }
        return uniqueRoles.size();
    }

    public int getUniqueSportCount(){
        HashSet<String> uniqueSports = new HashSet<>();
        for(Participant p : members){
            if(p.getSport() != null && !p.getSport().isEmpty()){
                uniqueSports.add(p.getSport());
            }
        }
        return uniqueSports.size();
    }

    public int getUniquePersonalityCount(){
        HashSet<String> uniquePersonalities = new HashSet<>();
        for(Participant p : members){
            if(p.getPersonalityType() !=null && !p.getPersonalityType().isEmpty()){
                uniquePersonalities.add(p.getPersonalityType());
            }
        }
        return uniquePersonalities.size();
    }

    //distribution methods
    public HashMap<String , Integer> getSportDistribution(){
        HashMap<String,Integer> sportCount = new HashMap<>(); //HashMap - stors key-value pairs. [Key-sport name, value - count]
        for(Participant p :members){
            String sport = p.getSport();
            if(sport != null && !sport.isEmpty()){
                sportCount.put(sport, sportCount.getOrDefault(sport, 0) +1);
                //sportCount.getOrDefault(sport,0) = get current count. if sport exists in map, return its count. id sport not in map , return 0.
                // ...+1 = add 1 to the count.
            }
        }
        return sportCount;
    }

    public HashMap<String, Integer> getPersonalityDistribution(){
        HashMap<String,Integer> personalityCount = new HashMap<>();
        for(Participant p :members){
            String personality = p.getPersonalityType();
            if(personality != null && !personality.isEmpty()){
                personalityCount.put(personality, personalityCount.getOrDefault(personality, 0)+1);

            }
        }
        return personalityCount;
    }

    public HashMap<String, Integer> getRoleDistribution() {
        HashMap<String, Integer> roleCount = new HashMap<>();
        for (Participant p : members) {
            String role = p.getRole();
            if (role != null && !role.isEmpty()) {
                roleCount.put(role, roleCount.getOrDefault(role, 0) + 1);
            }
        }
        return roleCount;
    }

    //statistics methods
    public double getAverageSkill(){
        if(members.isEmpty()){
            return 0.0;
        }
        int total=0;
        for(Participant p : members){
            total+= p.getSkill();
        }
        return (double) total/members.size();
    }

    public double getBalancedScore(){
        if(members.isEmpty()){
            return 0.0;
        }
        //total = 100 points. role - most important (40%). others 30%
        double roleScore = (getUniqueRoleCount() / 5.0) *40;
        double sportScore = (getUniqueSportCount() /5.0) *30;
        double personalityScore = (getUniquePersonalityCount() / 5.0)*30;

        return Math.min(100, roleScore +sportScore +personalityScore);
    }

    @Override
    public String toString() {
        return String.format("Team[ID=%d, Name=%s, Members=%d/%d, AvgSkill=%.1f, Balance=&.1f%%]", //%d - integer, %s -string, %.1f = decimal with 1 digit after point
                teamID, name, members.size(), maxSize, getAverageSkill(), getBalancedScore());
    }
}