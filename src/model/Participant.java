package model;

import util.AppLogger;

import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.logging.Logger;

public class Participant {
    private static final Logger logger = AppLogger.getLogger(Participant.class);
    private String participantId;
    private String name;
    private String email;
    private String sport;
    private int skill;
    private String role;
    private int personalityScore;
    private String personalityType;

    public Participant(String participantId, String name, String email, String sport,
                       int skill, String role, int personalityScore, String personalityType) {
        this.participantId = participantId;
        this.name = name;
        this.email = email;
        this.sport = sport;
        this.skill = skill;
        this.role = role;
        this.personalityScore = personalityScore;
        this.personalityType = personalityType;
    }

    public Participant(String participantId, String name, String email, int skill,
                       int personalityScore, String personalityType) {
        this.participantId = participantId;
        this.name = name;
        this.email = email;
        this.skill = skill;
        this.personalityScore = personalityScore;
        this.personalityType = personalityType;
        this.sport = "";
        this.role = "";
    }

    public String getParticipantId() {
        return participantId;
    }


    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getSport() {
        return sport;
    }

    public int getSkill() {
        return skill;
    }

    public String getRole() {
        return role;
    }

    public int getPersonalityScore() {
        return personalityScore;
    }

    public String getPersonalityType() {
        return personalityType;
    }

    public void setPersonalityType(String personalityType) {
        this.personalityType = personalityType;
    }

    public void chooseSport() {
        Scanner input = new Scanner(System.in);
        String[] sports = {"Valorant", "Dota 2", "FIFA", "Basketball", "Badminton", "Chess", "CS:GO"};

        System.out.println("\n=== SELECT YOUR INTERESTED SPORT TYPE ===");
        for (int i = 0; i < sports.length; i++) {
            System.out.println((i + 1) + ". " + sports[i]);
        }

        int selectedSport = 0;
        boolean isValid = false;

        while (!isValid) {
            System.out.print("Enter the number of your sport (1-" + sports.length + "): ");
            try {
                selectedSport = input.nextInt();
                if (selectedSport >= 1 && selectedSport <= sports.length) {
                    isValid = true;
                } else {
                    logger.fine("Invalid sport selection: " + selectedSport);
                    System.out.println("Please enter a number between 1 and " + sports.length);
                }
            } catch (InputMismatchException ex) {
                logger.fine("Non-numeric sport input");
                System.out.println("Invalid input. Please enter an integer number.");
                input.next();
            }
        }

        this.sport = sports[selectedSport - 1];
        logger.fine("Sport selected: " + this.sport + " for participant: " + this.name);
        System.out.println("✓ Sport selected: " + this.sport);
    }

    public void chooseRole() {
        Scanner input = new Scanner(System.in);

        String[] roleNames = {"Strategist", "Attacker", "Defender", "Supporter", "Coordinator"};

        String[] roleDescriptions = {
                "Strategist - Focuses on tactics and planning. Keeps the bigger picture in mind during gameplay.",
                "Attacker - Frontline player. Good reflexes, offensive tactics, quick execution.",
                "Defender - Protects and supports team stability. Good under pressure and team-focused.",
                "Supporter - Jack-of-all-trades. Adapts roles, ensures smooth coordination.",
                "Coordinator - Communication lead. Keeps the team informed and organized in real time."
        };

        System.out.println("\n=== SELECT YOUR PREFERRED ROLE ===");
        for (int i = 0; i < roleDescriptions.length; i++) {
            System.out.println((i + 1) + ". " + roleDescriptions[i]);
        }

        int selectedRole = 0;
        boolean isValid = false;

        while (!isValid) {
            System.out.print("Enter the number of your role (1-5): ");
            try {
                selectedRole = input.nextInt();
                if (selectedRole >= 1 && selectedRole <= roleNames.length) {
                    isValid = true;
                } else {
                    logger.fine("Invalid role selection: " + selectedRole);
                    System.out.println("Please enter a number between 1 and " + roleNames.length);
                }
            } catch (InputMismatchException ex) {
                logger.fine("Non-numeric role input");
                System.out.println("Invalid input. Please enter an integer number.");
                input.next();
            }
        }

        this.role = roleNames[selectedRole - 1];
        logger.fine("Role selected: " + this.role + " for participant: " + this.name);
        System.out.println("✓ Role selected: " + this.role);
    }

    @Override
    public String toString() {
        return String.format(
                "Participant[ID=%s, Name=%s, Email=%s, Sport=%s, Skill=%d, Role=%s, Score=%d, Type=%s]",
                participantId, name, email, sport, skill, role, personalityScore, personalityType
        );
    }

}