import java.util.ArrayList;

public class Team {
    private String name;
    private int teamID;
    private ArrayList<Participant> members = new ArrayList<>();

    public Team(String name) {
        this.name=name;
    }

    public int getTeamID() {
        return teamID;
    }

    public String getName() {
        return name;
    }

    public ArrayList<Participant> getMembers(){
        return members;
    }

    public void addMember(Participant p){
        members.add(p);
    }

    public int getMemberCount(){
        return members.size();
    }

    public int countPersonality(String type){
        int count=0;
        for(Participant p : members){
            if(p.getPersonalityType().equals(type)) count++;
        }
        return count;
    }

    public int countRole(String role){
        int count = 0;
        for(Participant p :members){
            if(p.getRole().equals(role)) count++;
        }
        return count;
    }

    public int countSports(String sport){
        int count = 0;
        for(Participant p :members){
            if(p.getSport().equals(sport)) count++;
        }
        return count;
    }

    public double avgSkill(){
        if(members.isEmpty()) return 0;
        int total = 0;
        for(Participant p :members){
            total += p.getSkill();
        }
        return (double) total/members.size();
    }
}
