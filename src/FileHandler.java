import java.io.*;
import java.util.*;


public class FileHandler {

    private final PersonalityClassifier classifier = new PersonalityClassifier();

    public List<Participant> loadParticipantsCsv(String filePath) {
        List<Participant> participants = new ArrayList<>();
        BufferedReader br = null;
        int lineNumber = 0;

        try {
            br = new BufferedReader(new FileReader(filePath));
            String line;

            while ((line = br.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                if (lineNumber == 1 || line.contains("ParticipantID") || line.contains("Name")) {
                    System.out.println("Skipping header line: " + line);
                    continue;
                }

                try {
                    Participant p = parseParticipantLine(line, lineNumber);
                    if (p != null) {
                        participants.add(p);
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing line " + lineNumber + ": " + e.getMessage());
                    System.err.println("Line content: " + line);
                }
            }

            System.out.println("\n Successfully loaded " + participants.size() + " participants from " + filePath);

        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + filePath);
            System.err.println("Please check the file path and try again.");
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                    System.err.println("Error closing file: " + e.getMessage());
                }
            }
        }

        return participants;
    }

    private Participant parseParticipantLine(String line, int lineNumber) throws IllegalArgumentException {
        String[] data = line.split(",");

        if (data.length < 7) {
            throw new IllegalArgumentException(
                    "Missing fields: Expected at least 7 fields, found " + data.length
            );
        }

        try {
            String participantId = data[0].trim();
            String name = data[1].trim();
            String email = data[2].trim();
            String sport = data[3].trim();
            int skill = Integer.parseInt(data[4].trim());
            String role = data[5].trim();
            int personalityScore = Integer.parseInt(data[6].trim());

            if (participantId.isEmpty() || name.isEmpty()) {
                throw new IllegalArgumentException("ParticipantID and Name cannot be empty");
            }

            if (skill < 1 || skill > 10) {
                throw new IllegalArgumentException(
                        "Skill must be between 1 and 10 (found: " + skill + ")"
                );
            }

            if (personalityScore < 20 || personalityScore > 100) {
                throw new IllegalArgumentException(
                        "Personality score must be between 20 and 100 (found: " + personalityScore + ")"
                );
            }

            String personalityType;
            if (data.length >= 8 && !data[7].trim().isEmpty()) {
                personalityType = data[7].trim();
            } else {
                personalityType = classifier.classifyPersonality(personalityScore);
            }

            if (!isValidPersonalityType(personalityType)) {
                throw new IllegalArgumentException("Invalid personality type: " + personalityType);
            }

            if (!isValidRole(role)) {
                System.out.println("Warning: Unusual role '" + role + "' in line " + lineNumber);
            }

            if (!isValidSport(sport)) {
                System.out.println("Warning: Unusual sport '" + sport + "' in line " + lineNumber);
            }

            return new Participant(participantId, name, email, sport, skill, role,
                    personalityScore, personalityType);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid number format: " + e.getMessage()
            );
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new IllegalArgumentException(
                    "Missing required field at position: " + e.getMessage()
            );
        }
    }

    private boolean isValidPersonalityType(String type) {
        return type.equalsIgnoreCase("Leader") ||
                type.equalsIgnoreCase("Balanced") ||
                type.equalsIgnoreCase("Thinker");
    }

    private boolean isValidRole(String role) {
        String[] validRoles = {"Strategist", "Attacker", "Defender", "Supporter", "Coordinator"};
        for (String valid : validRoles) {
            if (role.equalsIgnoreCase(valid)) {
                return true;
            }
        }
        return false;
    }

    private boolean isValidSport(String sport) {
        String[] validSports = {"Valorant", "Dota", "FIFA", "Basketball", "Badminton"};
        for (String valid : validSports) {
            if (sport.equalsIgnoreCase(valid)) {
                return true;
            }
        }
        return false;
    }

    public boolean saveFormedTeams(String filePath, List<Team> teams) {
        if (teams == null || teams.isEmpty()) {
            System.out.println("No teams to save.");
            return false;
        }

        BufferedWriter bw = null;

        try {
            File file = new File(filePath);
            bw = new BufferedWriter(new FileWriter(file));

            bw.write("TeamID,TeamName,ParticipantID,ParticipantName,Email,Sport,Skill,Role,PersonalityScore,PersonalityType");
            bw.newLine();

            int totalParticipants = 0;

            for (Team team : teams) {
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

            bw.flush();

            System.out.println("\n Formed teams saved successfully to: " + file.getAbsolutePath());
            System.out.println("   Teams: " + teams.size() + " | Participants: " + totalParticipants);

            return true;

        } catch (IOException e) {
            System.err.println("Error writing to file: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (bw != null) {
                try {
                    bw.close();
                } catch (IOException e) {
                    System.err.println("Error closing file: " + e.getMessage());
                }
            }
        }
    }

    private String escapeCsv(String field) {
        if (field == null) {
            return "";
        }

        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }

        return field;
    }

    public boolean saveTeamSummary(String filePath, List<Team> teams) {
        if (teams == null || teams.isEmpty()) {
            System.out.println("No teams to save.");
            return false;
        }

        BufferedWriter bw = null;

        try {
            File file = new File(filePath);
            bw = new BufferedWriter(new FileWriter(file));

            bw.write("=".repeat(70));
            bw.newLine();
            bw.write("TEAM FORMATION SUMMARY REPORT");
            bw.newLine();
            bw.write("Generated: " + new java.util.Date());
            bw.newLine();
            bw.write("=".repeat(70));
            bw.newLine();
            bw.newLine();

            for (Team team : teams) {
                bw.write("━".repeat(70));
                bw.newLine();
                bw.write("Team: " + team.getName() + " (ID: " + team.getTeamID() + ")");
                bw.newLine();
                bw.write("━".repeat(70));
                bw.newLine();
                bw.write("Members: " + team.getMemberCount());
                bw.newLine();
                bw.write("Average Skill: " + String.format("%.2f", team.getAverageSkill()));
                bw.newLine();
                bw.write("Balance Score: " + String.format("%.1f%%", team.getBalanceScore()));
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

            bw.write("=".repeat(70));
            bw.newLine();
            bw.write("END OF REPORT");
            bw.newLine();
            bw.write("=".repeat(70));
            bw.newLine();

            bw.flush();

            System.out.println("Team summary saved to: " + file.getAbsolutePath());
            return true;

        } catch (IOException e) {
            System.err.println("Error writing summary file: " + e.getMessage());
            return false;
        } finally {
            if (bw != null) {
                try {
                    bw.close();
                } catch (IOException e) {
                    System.err.println("Error closing file: " + e.getMessage());
                }
            }
        }
    }

    public boolean validateCSVFormat(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String firstLine = br.readLine();

            if (firstLine == null) {
                System.err.println("File is empty");
                return false;
            }

            String[] headers = firstLine.split(",");

            if (headers.length < 7) {
                System.err.println("Invalid CSV format. Expected at least 7 columns, found " + headers.length);
                System.err.println("Required format: ParticipantID,Name,Email,Sport,Skill,Role,PersonalityScore[,PersonalityType]");
                return false;
            }

            System.out.println("CSV format validated successfully");
            return true;

        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + filePath);
            return false;
        } catch (IOException e) {
            System.err.println("Cannot read file: " + e.getMessage());
            return false;
        }
    }
}
