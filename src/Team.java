import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class Team {
    private static int teamCounter = 0;

    private int teamID;
    private String name;
    private ArrayList<Participant> members;
    private int maxSize;

    public Team(String name) {
        this.teamID = ++teamCounter;
        this.name = name;
        this.members = new ArrayList<>();
        this.maxSize = Integer.MAX_VALUE;
    }
    public Team(int teamID, String name) {
        this.teamID = teamID;
        this.name = name;
        this.members = new ArrayList<>();
        this.maxSize = Integer.MAX_VALUE;

        if (teamID >= teamCounter) {
            teamCounter = teamID;
        }
    }

    public Team(String name, int maxSize) {
        this.teamID = ++teamCounter;
        this.name = name;
        this.members = new ArrayList<>();
        this.maxSize = maxSize;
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

    public int getMemberCount() {
        return members.size();
    }

    public int getMaxSize() {
        return maxSize;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    public boolean addMember(Participant p) {

        if (p == null) {
            System.out.println("Cannot add null participant");
            return false;
        }

        if (members.contains(p)) {
            System.out.println("Participant " + p.getName() + " is already in this team");
            return false;
        }

        if (members.size() >= maxSize) {
            System.out.println("Team is full (max size: " + maxSize + ")");
            return false;
        }

        members.add(p);
        System.out.println("✓ Added " + p.getName() + " to " + name);
        return true;
    }

    public boolean removeMember(Participant p) {
        if (members.remove(p)) {
            System.out.println("✓ Removed " + p.getName() + " from " + name);
            return true;
        }
        System.out.println("Participant not found in team");
        return false;
    }

    public boolean isFull() {
        return members.size() >= maxSize;
    }

    public boolean isEmpty() {
        return members.isEmpty();
    }


    public int countPersonality(String personality) {
        int count = 0;
        for (Participant p : members) {
            if (p.getPersonalityType().equalsIgnoreCase(personality)) {
                count++;
            }
        }
        return count;
    }


    public int countRole(String role) {
        int count = 0;
        for (Participant p : members) {
            if (p.getRole().equalsIgnoreCase(role)) {
                count++;
            }
        }
        return count;
    }


    public int countSport(String sport) {
        int count = 0;
        for (Participant p : members) {
            if (p.getSport().equalsIgnoreCase(sport)) {
                count++;
            }
        }
        return count;
    }


    public int getUniqueRoleCount() {
        HashSet<String> uniqueRoles = new HashSet<>();
        for (Participant p : members) {
            if (p.getRole() != null && !p.getRole().isEmpty()) {
                uniqueRoles.add(p.getRole());
            }
        }
        return uniqueRoles.size();
    }


    public int getUniqueSportCount() {
        HashSet<String> uniqueSports = new HashSet<>();
        for (Participant p : members) {
            if (p.getSport() != null && !p.getSport().isEmpty()) {
                uniqueSports.add(p.getSport());
            }
        }
        return uniqueSports.size();
    }


    public int getUniquePersonalityCount() {
        HashSet<String> uniquePersonalities = new HashSet<>();
        for (Participant p : members) {
            if (p.getPersonalityType() != null && !p.getPersonalityType().isEmpty()) {
                uniquePersonalities.add(p.getPersonalityType());
            }
        }
        return uniquePersonalities.size();
    }


    public HashMap<String, Integer> getSportDistribution() {
        HashMap<String, Integer> sportCount = new HashMap<>();
        for (Participant p : members) {
            String sport = p.getSport();
            if (sport != null && !sport.isEmpty()) {
                sportCount.put(sport, sportCount.getOrDefault(sport, 0) + 1);
            }
        }
        return sportCount;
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


    public HashMap<String, Integer> getPersonalityDistribution() {
        HashMap<String, Integer> personalityCount = new HashMap<>();
        for (Participant p : members) {
            String personality = p.getPersonalityType();
            if (personality != null && !personality.isEmpty()) {
                personalityCount.put(personality, personalityCount.getOrDefault(personality, 0) + 1);
            }
        }
        return personalityCount;
    }

    public double getAverageSkill() {
        if (members.isEmpty()) return 0.0;

        int total = 0;
        for (Participant p : members) {
            total += p.getSkill();
        }
        return (double) total / members.size();
    }


    public int getMinSkill() {
        if (members.isEmpty()) return 0;

        int min = Integer.MAX_VALUE;
        for (Participant p : members) {
            if (p.getSkill() < min) {
                min = p.getSkill();
            }
        }
        return min;
    }


    public int getMaxSkill() {
        if (members.isEmpty()) return 0;

        int max = Integer.MIN_VALUE;
        for (Participant p : members) {
            if (p.getSkill() > max) {
                max = p.getSkill();
            }
        }
        return max;
    }


    public boolean hasDiverseInterests(int minUniqueSports) {
        return getUniqueSportCount() >= minUniqueSports;
    }


    public boolean hasRoleVariety(int minUniqueRoles) {
        return getUniqueRoleCount() >= minUniqueRoles;
    }

    public boolean hasMixedPersonalities(int minUniquePersonalities) {
        return getUniquePersonalityCount() >= minUniquePersonalities;
    }


    public boolean isBalanced() {
        return hasRoleVariety(3) &&
                hasDiverseInterests(1) &&
                hasMixedPersonalities(1);
    }


    public double getBalanceScore() {
        if (members.isEmpty()) return 0.0;

        double roleScore = (getUniqueRoleCount() / 5.0) * 40; // Max 40 points
        double sportScore = (getUniqueSportCount() / 5.0) * 30; // Max 30 points
        double personalityScore = (getUniquePersonalityCount() / 3.0) * 30; // Max 30 points

        return Math.min(100, roleScore + sportScore + personalityScore);
    }

    @Override
    public String toString() {
        return String.format("Team[ID=%d, Name=%s, Members=%d/%d, AvgSkill=%.1f, Balance=%.1f%%]",
                teamID, name, members.size(), maxSize, getAverageSkill(), getBalanceScore());
    }


    public void displayTeamInfo() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("TEAM: " + name + " (ID: " + teamID + ")");
        System.out.println("=".repeat(60));
        System.out.println("Members: " + members.size() + "/" + maxSize);
        System.out.println("Average Skill: " + String.format("%.1f", getAverageSkill()));
        System.out.println("Balance Score: " + String.format("%.1f%%", getBalanceScore()));
        System.out.println();

        System.out.println("Sports Distribution:");
        HashMap<String, Integer> sports = getSportDistribution();
        for (Map.Entry<String, Integer> entry : sports.entrySet()) {
            System.out.println("  - " + entry.getKey() + ": " + entry.getValue());
        }
        System.out.println();

        System.out.println("Role Distribution:");
        HashMap<String, Integer> roles = getRoleDistribution();
        for (Map.Entry<String, Integer> entry : roles.entrySet()) {
            System.out.println("  - " + entry.getKey() + ": " + entry.getValue());
        }
        System.out.println();

        System.out.println("Personality Distribution:");
        HashMap<String, Integer> personalities = getPersonalityDistribution();
        for (Map.Entry<String, Integer> entry : personalities.entrySet()) {
            System.out.println("  - " + entry.getKey() + ": " + entry.getValue());
        }
        System.out.println();

        System.out.println("Team Members:");
        for (int i = 0; i < members.size(); i++) {
            Participant p = members.get(i);
            System.out.printf("  %d. %-15s | %-12s | %-12s | %-10s | Skill: %d%n",
                    i + 1, p.getName(), p.getSport(), p.getRole(),
                    p.getPersonalityType(), p.getSkill());
        }

        System.out.println("=".repeat(60) + "\n");
    }


    public void displaySummary() {
        System.out.printf("Team %d: %-20s | Members: %2d | Roles: %d | Sports: %d | Balance: %.0f%%%n",
                teamID, name, members.size(), getUniqueRoleCount(),
                getUniqueSportCount(), getBalanceScore());
    }

    public static void resetCounter() {
        teamCounter = 0;
    }
}