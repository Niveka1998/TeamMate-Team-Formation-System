import java.io.*;
import java.security.PublicKey;
import java.util.*;

public class FileHandler {
    //attributes
    private final PersonalityClassifier classifier = new PersonalityClassifier();

    public List<Participant> loadCsv(String filePath){
        List<Participant> participants= new ArrayList<>(); //return this list at the end
        BufferedReader br = null; //reading text line by line. instead of reading char by char.
        int lineNumber=0; //to tell user which line has problems, to skip header line
        try{
            br = new BufferedReader(new FileReader(filePath)); //FileReader opens the file for READING
            String line;
            while ((line = br.readLine()) != null) { //readLine() - reads next line from the file, store in line variable
                lineNumber++;
                if(line.trim().isEmpty()){ //.trim() =removes spaces from
                    continue;
                }
                if(lineNumber == 1 || line.contains("ParticipantID") || line.contains("Name")){
                    System.out.println("Skipping the header: "+line);
                    continue;
                }
                //parsing file
                try{
                    Participant p =parseParticipantLine(line, lineNumber);
                    if(p!=null){
                        participants.add(p);
                    }
                }catch (Exception ex){
                    System.err.println("Error parsing line "+lineNumber+":"+ex.getMessage());
                    System.err.println("Line content: "+line);
                }
                System.out.println("\n Successfully loaded "+participants.size()+" participants from "+filePath);
            }

        } catch (FileNotFoundException ex) {
            System.err.println("File not found: "+filePath);
            System.err.println("Check the file path n try again.");
            return new ArrayList<>();
        }catch (IOException ex){
            System.err.println("Error reading file: "+ex.getMessage());
        }finally {
            if(br != null){ //If file opening failed, br is still null
                try{
                    br.close(); //only close if the file was open
                }catch (IOException ex){
                    System.err.println("Error closing file: "+ex.getMessage());
                }
            }
        }
        return participants;
    }

    //helper methods
    private Participant parseParticipantLine(String line, int lineNumber) throws IllegalArgumentException{ //if data invalid, this exception is thrown
        String[] data= line.split(",");
        if(data.length <8){
            throw new IllegalArgumentException(
                "Missing fields: Expected at least 8 fields, found "+data.length
            );
        }
        try{
            //extracting and cleaning fields
            String participantId = data[0].trim();
            String name = data[1].trim();
            String email = data[2].trim();
            String sport = data[3].trim();
            int skill = Integer.parseInt(data[4].trim());
            String role = data[5].trim();
            int personalityScore = Integer.parseInt(data[6].trim());


            if(participantId.isEmpty() || name.isEmpty()){ //can't create participant without these
                throw new IllegalArgumentException("ParticipantID and name cannot be empty");
            }
            if(skill <1 || skill>10){
                throw new IllegalArgumentException("Skill must be between 1 nad 10 (found: "+skill+")");
            }
            if(personalityScore<20 || personalityScore>100){
                throw new IllegalArgumentException("Personality score must be between 50 and 100 (found:"+personalityScore+")");
            }
            String personalityType;
            if(!data[7].trim().isEmpty()){
                personalityType = data[7].trim();
            }else{
                personalityType = classifier.classifyPersonality(personalityScore);
            }
            if(!isValidPersonalityType(personalityType)){
                throw new IllegalArgumentException("Invalid personality: "+personalityType);
            }
            if(!isValidRole(role)){
                System.out.println("Unusual role "+role+" in line "+lineNumber); //less strict
            }
            if(!isValidSport(sport)){
                System.out.println("Unusual sport "+sport+" in line "+lineNumber);
            }
            return new Participant(participantId,name,email,sport,skill,role,personalityScore,personalityType);

        }catch (NumberFormatException ex){
            throw new IllegalArgumentException("Invalid number format: "+ex.getMessage());
        }catch (ArrayIndexOutOfBoundsException ex){
            throw new IllegalArgumentException("Missing required field at position: "+ex.getMessage());
        }
    }

    private boolean isValidPersonalityType(String type){
        return type.equalsIgnoreCase("Leader") ||
                type.equalsIgnoreCase("Balanced") ||
                type.equalsIgnoreCase("Thinker");
    }
    private boolean isValidRole(String role){
        String[] validRoles = {"Strategist", "Attacker", "Defender", "Supporter", "Coordinator"};
        for(String valid : validRoles){
            if(role.equalsIgnoreCase(valid)){
                return true;
            }
        }
        return false;
    }

    private boolean isValidSport(String sport){
        String[] validSports = {"Valorant", "Dota", "FIFA", "Basketball", "Badminton"};
        for(String valid: validSports){
            if(sport.equalsIgnoreCase(valid)){
                return true;
            }
        }
        return false;
    }

//    private boolean saveFormedTeams(String filePath, List<Team> teams){
//        if(teams.isEmpty() || teams == null){
//            System.out.println("No teams to save!");
//            return false;
//        }
//    }
}