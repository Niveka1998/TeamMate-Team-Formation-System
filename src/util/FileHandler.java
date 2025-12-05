package util;

import model.Participant;
import model.Team;
import personalityClassify.PersonalityClassifier;

import java.io.*;
import java.util.*;

import java.util.logging.Logger;

public class FileHandler {
    //attributes
    private static final Logger logger = AppLogger.getLogger(util.FileHandler.class);
    private final PersonalityClassifier classifier = new PersonalityClassifier();

    public List<Participant> loadCsv(String filePath){
        logger.info("Loading participants from: " + filePath);
        List<Participant> participants= new ArrayList<>(); //return this list at the end
        BufferedReader br = null; //reading text line by line. instead of reading char by char.
        int lineNumber=0; //to tell user which line has problems, to skip header line
        try{
            br = new BufferedReader(new FileReader(filePath)); //FileReader opens the file for READING
            String line;
            while ((line = br.readLine()) != null) { //readLine() - reads next line from the file, store in line variable
                lineNumber++;
                if(line.trim().isEmpty()){ //.trim() =removes spaces from
                    logger.fine("Skipping empty line at line "+lineNumber);
                    continue;
                }
                if(lineNumber == 1 || line.contains("ParticipantID") || line.contains("Name")){
                    logger.fine("Skipping header line: " + line);
                    System.out.println("Skipping the header: "+line);
                    continue;
                }
                //parsing file
                try{
                    Participant p =parseParticipantLine(line, lineNumber);
                    if(p!=null){
                        participants.add(p);
                        logger.fine("Parsed participant: " + p.getName() + " (ID: " + p.getParticipantId() + ")");
                    }
                }catch (Exception ex){
                    System.err.println("Error parsing line "+lineNumber+":"+ex.getMessage());
                    System.err.println("Line content: "+line);
                    logger.warning("Error parsing line " + lineNumber + ": " + ex.getMessage());
                    logger.fine("Line content: " + line);
                }
                System.out.println("\n Successfully loaded "+participants.size()+" participants from "+filePath);
            }
            logger.info("Successfully loaded " + participants.size() + " participants from " + filePath);

        } catch (FileNotFoundException ex) {
            System.err.println("File not found: "+filePath);
            System.err.println("Check the file path n try again.");

            logger.severe("File not found: " + filePath);
            logger.info("Check the file path and try again.");
            return new ArrayList<>();
        }catch (IOException ex){
            logger.severe("Error reading file: " + ex.getMessage());
            System.err.println("Error reading file: "+ex.getMessage());
        }finally {
            if(br != null){ //If file opening failed, br is still null
                try{
                    br.close(); //only close if the file was open
                }catch (IOException ex){
                    logger.warning("Error closing file: " + ex.getMessage());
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
                logger.fine("Classified personality for " + name + ": " + personalityType);
            }
            if(!isValidPersonalityType(personalityType)){
                throw new IllegalArgumentException("Invalid personality: "+personalityType);
            }
            if(!isValidRole(role)){
                logger.warning("Unusual role '" + role + "' at line " + lineNumber);
                System.out.println("Unusual role "+role+" in line "+lineNumber); //less strict
            }
            if(!isValidSport(sport)){
                logger.warning("Unusual sport '" + sport + "' at line " + lineNumber);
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
        String[] validSports = {"Valorant", "DOTA 2", "FIFA", "Basketball", "Badminton", "Chess", "CS:GO"};
        for(String valid: validSports){
            if(sport.equalsIgnoreCase(valid)){
                return true;
            }
        }
        return false;
    }

    public static boolean saveFormedTeams(String filePath, List<Team> teams){
        logger.info("Saving formed teams to: " + filePath);
        if(teams.isEmpty() || teams == null){
            System.out.println("No teams to save!");
            return false;
        }
        BufferedWriter bw = null; //write in chunks instead of one char at a time
        try {
            File file = new File(filePath); //create a File object
            bw = new BufferedWriter(new FileWriter(file, true)); //FileWriter overwrites the content [dlt old content]. (file, true) -appends
            bw.write("TeamID, TeamName, ParticipantID, ParticipantName, Email, Sport, Skill, Role, PersonalityScore, PersonalityType");
            bw.newLine();// moves to next line
            int totalParticipants = 0;
            for(Team team : teams) {
                logger.fine("Writing team: " + team.getName() + " with " + team.getMemberCount() + " members");

                for (Participant p : team.getMembers()) {
                    bw.write(String.format("%d,%s,%s,%s,%s,%s,%d,%s,%d,%s",
                            team.getTeamID(),
                            escapeCsv(team.getName()),
                            escapeCsv(p.getParticipantId()),
                            escapeCsv(p.getName()),
                            escapeCsv(p.getEmail()),
                            escapeCsv(p.getSport()),
                            p.getSkill(),
                            escapeCsv(p.getRole()),
                            p.getPersonalityScore(),
                            escapeCsv(p.getPersonalityType())
                    ));
                    bw.newLine();
                    totalParticipants++;
                }
            }
            bw.flush(); //forces buffered data to be written to disc [BufferedWriter stores data in memory temporarily]
            // flush() -ensures everything is actually written to file [if the program crashes, data is not lost]
            logger.info("Formed teams saved successfully to: " + file.getAbsolutePath());
            logger.info("Teams: " + teams.size() + " | Participants: " + totalParticipants);

            System.out.println("\n Formed teams saved successfully to: "+file.getAbsolutePath()); //gets full path
            System.out.println("Teams: "+teams.size()+ " |Participants: "+totalParticipants);
            return true;
        }catch (IOException ex){
            logger.severe("Error writing to file: " + ex.getMessage());
            System.err.println("Error writing to file: "+ex.getMessage());
            ex.printStackTrace();
            return false;
        }finally{
            if(bw != null){
                try{ //closing can throw IOException
                    bw.close();
                }catch (IOException ex){
                    logger.warning("Error closing file: " + ex.getMessage());
                    System.err.println("Error closing file: "+ex.getMessage());
                }
            }
        }
    }
    private static String escapeCsv(String field){
        if(field == null){
            return "";
        }
        if(field.contains(",") || field.contains("\"") || field.contains("\n")){
            return "\"" +field.replace("\"", "\"\"")+"\"";
        }
        return field;
    }

    public static boolean saveTeamSummary(String filePath, List<Team> teams){
        logger.info("Saving team summary to: " + filePath);

        if(teams == null || teams.isEmpty()){
            logger.warning("No teams to save summary.");
            System.out.println("No teams to save summary.");
            return false;
        }
        BufferedWriter bw = null;
        try {
            File file = new File(filePath);
            bw = new BufferedWriter(new FileWriter(file));
            bw.write("=".repeat(60));
            bw.newLine();
            bw.write("TEAM FORMATION SUMMARY");
            bw.newLine();
            bw.write("Generated: "+new java.util.Date());
            bw.newLine();
            bw.write("=".repeat(60));
            bw.newLine();
            bw.newLine();

            for(Team team: teams){
                bw.write("=".repeat(60));
                bw.newLine();
                bw.write("Team: "+team.getName()+" (ID: "+team.getTeamID()+")");
                bw.newLine();
                bw.write("Members: "+team.getMemberCount());
                bw.newLine();
                bw.write("Average skill: "+String.format("%.2f", team.getAverageSkill()));
                bw.newLine();
                bw.write("Balanced: "+team.getBalancedScore());
                bw.newLine();
                bw.newLine();

                bw.write("Sport Distribution: " + team.getSportDistribution());
                bw.newLine();
                bw.write("Role Distribution:  " + team.getRoleDistribution());
                bw.newLine();
                bw.write("Personality Mix:    " + team.getPersonalityDistribution());
                bw.newLine();
                bw.newLine();

                bw.write("Team Members:");
                bw.newLine();
                for (Participant p : team.getMembers()) {
                    bw.write(String.format("  • %-20s | %-10s | %-12s | %-15s | Skill: %d",
                            p.getName(),
                            p.getPersonalityType(),
                            p.getSport(),
                            p.getRole(),
                            p.getSkill()));
                    bw.newLine();
                }

                bw.newLine();
            }
            bw.write("=".repeat(60));
            bw.flush();
            logger.info("Team summary saved successfully to: " + file.getAbsolutePath());
            System.out.println("Team summary saved to: "+file.getAbsolutePath());
            return true;
        }catch (IOException ex){
            logger.severe("Error writing summary file: " + ex.getMessage());
            System.err.println("Error writing summary file: "+ex.getMessage());
            return false;
        }finally{
            if(bw != null){
                try{
                    bw.close();
                }catch (IOException ex){
                    logger.warning("Error closing file: " + ex.getMessage());
                    System.err.println("Error closing file: "+ex.getMessage());
                }
            }
        }
    }

    public static boolean saveParticipant(String filePath, List<Participant> participants){
        logger.info("Saving participants to: " + filePath);
        if(participants==null || participants.isEmpty()){
            System.out.println("No participants to save.");
            return false;
        }
        BufferedWriter bw = null;
        try{
            File file = new File(filePath);
            bw = new BufferedWriter(new FileWriter(file));
            bw.write("ParticipantID,Name,Email,Sport,Skill,Role,PersonalityScore,PersonalityType");
            bw.newLine();
            for(Participant p : participants){
                bw.write(String.format("%s,%s,%s,%s,%d,%s,%d,%s",
                        escapeCsv(p.getParticipantId()),
                        escapeCsv(p.getName()),
                        escapeCsv(p.getEmail()),
                        escapeCsv(p.getSport()),
                        p.getSkill(),
                        escapeCsv(p.getRole()),
                        p.getPersonalityScore(),
                        escapeCsv(p.getPersonalityType())));
                bw.newLine();
            }
            bw.flush();
            logger.info("Participants saved successfully to: " + file.getAbsolutePath());
            logger.info("Total saved: " + participants.size() + " participants");

            System.out.println("Participants saved successfully to: "+file.getAbsolutePath());
            System.out.println("Total saved: "+participants.size()+" participants");
            return true;
        }catch (IOException ex){
            logger.severe("Error writing to file: " + ex.getMessage());
            System.err.println("Error writing to file: "+ex.getMessage());
            ex.printStackTrace();
            return false;
        }finally{
            if(bw !=null){
                try{
                    bw.close();
                }catch (IOException ex){
                    logger.warning("Error closing file: " + ex.getMessage());
                    System.err.println("Error closing file: "+ex.getMessage());
                }
            }
        }
    }

}