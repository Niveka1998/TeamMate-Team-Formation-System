import java.io.*;
import java.util.ArrayList;

public class FileHandler {
    public ArrayList<Participant> loadParticipantsCsv(String filePath){
        ArrayList<Participant> participants = new ArrayList<>();
        try{
            BufferedReader bufferedReader = new BufferedReader(new FileReader(filePath));
            String line;
            bufferedReader.readLine();
            while ((line =bufferedReader.readLine()) != null){
                String[] data = line.split(",");
                if(data.length < 6){
                    System.out.println("Missing fields: "+line);
                    continue;
                }
                String name = data[0].trim();
                int participantId = Integer.parseInt(data[1].trim());
                String sport = data[2].trim();
                String role = data[3].trim();
                int skillLevel;
                int personalityScore;

                try{
                    skillLevel = Integer.parseInt(data[4].trim());
                    personalityScore = Integer.parseInt(data[5].trim());
                } catch (NumberFormatException ex) {
                    System.out.println("Number format error in line: "+line);
                    continue;
                }
                String personalityType =getPersonalityType(personalityScore);
                Participant p = new Participant(name,participantId,skillLevel,personalityType,role,sport);

            }
        }catch (FileNotFoundException ex){
            System.out.println("File path is not found: "+ex.getMessage());
        }catch (IOException ex){
            System.out.println("An error occurred while reading the file: "+ex.getMessage());
        }
        return participants;
    }

    public void saveFormedTeams(String filePath, ArrayList<Team> teams){
        try{
            BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(filePath));
            bufferedWriter.write("Team ID,Team Name,Name,Participant ID, Sport, Role, Skill, Personality Type");
            bufferedWriter.newLine();

            for(Team t: teams){
                for(Participant p :t.getMembers()){
                    bufferedWriter.write(t.getTeamID()+","+
                            t.getName()+","+
                            p.getName()+","+
                            p.getParticipantId()+","+
                            p.getSport()+","+
                            p.getRole()+","+
                            p.getSkill()+","+
                            p.getPersonalityType());
                    bufferedWriter.newLine();
                }
            }
            System.out.println("Formed teams saved successfully to "+filePath);
        }catch (IOException ex){
            System.out.println("An error occurred while writing to CSV: "+ex.getMessage());
        }
    }

    private String getPersonalityType(int personalityScore){
        if(personalityScore >= 90 && personalityScore<=100){
            return "Leader";
        } else if (personalityScore >=70 && personalityScore<=89) {
            return "Balanced";
        } else if (personalityScore >=50 && personalityScore<=69) {
            return "Thinker";
        }else {
            return "Unknown personality";
        }
    }

}
