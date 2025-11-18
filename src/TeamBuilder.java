import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;

public class TeamBuilder {
    private ArrayList<Participant> participants;
    private int teamSize;
    private ArrayList<Team> teams;

    public TeamBuilder(ArrayList<Participant> participants, int teamSize) {
        this.participants = participants;
        this.teamSize = teamSize;
        this.teams = new ArrayList<>();
    }

    public ArrayList<Team> formTeams(){
        //creating empty teams
        int teamCount= participants.size() / teamSize;
        for(int i=0; i<teamCount; i++){
            teams.add(new Team("Team"+(i+1)));
        }

        //sorting
        participants.sort((p1,p2)-> {
            int personalityRankCompare = personalityRank(p1.getPersonalityType())- personalityRank(p2.getPersonalityType());
            if(personalityRankCompare != 0){
                return personalityRankCompare;
            }
            return Integer.compare(p2.getSkill(), p1.getSkill());

        });

        //assigning
        for(Participant p : participants){
            Team selectedTeam = findBestTeam(p);
            selectedTeam.addMember(p);
        }
        return teams;

    }
    private int personalityRank(String type){
        if(type.equalsIgnoreCase("Leader")){
            return 0;
        } else if (type.equalsIgnoreCase("Balanced")) {
            return 1;
        } else if (type.equalsIgnoreCase("Thinker")) {
            return 2;
        }else {
            return 3;
        }
    }

    private Team findBestTeam(Participant p){
        ArrayList<Team> formedTeams = new ArrayList<>();

        for(Team t: teams){
            //skipping full teams
            if(t.getMemberCount() == teamSize){
                continue;
            }

            //personality type rule
            boolean personalityOK = fitPersonality(p,t);
            if(!personalityOK){
                continue;
            }

            //check role
            boolean roleOK = fitRoles(p,t);
            if(!roleOK){
                continue;
            }

            //check sport
            boolean sportOK = fitSports(p,t);
            if(!sportOK){
                continue;
            }
            formedTeams.add(t);

        }
        if(formedTeams.isEmpty()){
            return leastFilledTeam();
        }

        formedTeams.sort(Comparator.comparingDouble(Team::avgSkill));

        double bestSkill = formedTeams.get(0).avgSkill();
        ArrayList<Team> topCandidates = new ArrayList<>();
        for(Team t: formedTeams){
            if(Math.abs(t.avgSkill() - bestSkill) <=3){
                topCandidates.add(t);
            }
        }
        Random r =new Random();
        return topCandidates.get(r.nextInt(topCandidates.size()));
    }


    //personality balance
    private boolean fitPersonality(Participant p, Team t){
        String type = p.getPersonalityType();
        if(type.equalsIgnoreCase("Leader")){
            return t.countPersonality("Leader") == 0;
        } else if (type.equalsIgnoreCase("Thinker")) {
            return t.countPersonality("Thinker") <2;
        } else if (type.equalsIgnoreCase("Balanced")) {
            return true;
        }
        return true;
    }

    private boolean fitRoles(Participant p, Team t){
        String role = p.getRole();
        int count = t.countRole(role);
        if(count<2){
            return true;
        }else {
            return false;
        }
    }

    private boolean fitSports(Participant p, Team t){
        String sport = p.getSport();
        int count = t.countSports(sport);
        if(count<2){
            return true;
        }else {
            return false;
        }
    }

    private Team leastFilledTeam(){
        Team minimumTeam = teams.get(0);
        for(Team t : teams){
            if(t.getMemberCount() < minimumTeam.getMemberCount()){
                minimumTeam = t;
            }
        }
        return minimumTeam;
    }
}

