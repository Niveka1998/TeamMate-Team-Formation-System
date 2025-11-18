import java.util.InputMismatchException;
import java.util.Scanner;

public class Participant {
    private String name;
    private int participantId;
    private int skill;
    private String personalityType;
    private String role;
    private String sport;

    public Participant(String name, int participantId, int skill, String personalityType, String role, String sport) {
        this.name = name;
        this.participantId = participantId;
        this.skill = skill;
        this.personalityType = personalityType;
        this.role = role;
        this.sport = sport;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getParticipantId() {
        return participantId;
    }

    public void setParticipantId(int participantId) {
        this.participantId = participantId;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getSkill() {
        return skill;
    }

    public String getPersonalityType() {
        return personalityType;
    }

    public String getRole() {
        return role;
    }

    public String getSport() {
        return sport;
    }

    public String chooseSport(){
        Scanner input = new Scanner(System.in);
        String[] sports = {"Valorant", "Dota", "FIFA", "Basketball", "Badminton"};

        System.out.println("=== SELECT YOUR INTERESTED SPORT TYPE ===");
        for(int i=0; i<sports.length; i++){
            System.out.println((i+1)+". "+sports[i]);
        }

        int selectedSport = 0;
        boolean isValid = false;

        while (!isValid){
            System.out.println("Enter the number of your sport: ");
            try{
                selectedSport = input.nextInt();
                if(selectedSport>=1 && selectedSport<= sports.length){
                    isValid = true;
                }else{
                    System.out.println("Please enter a number between 1 and "+sports.length);
                }
            }catch (InputMismatchException ex){
                System.out.println("Invalid number. Please enter an integer number.");
                input.next();
            }
        }
        return sports[selectedSport-1];
    }


    public String chooseRole(){
        Scanner input = new Scanner(System.in);
        String[] roles = {
                "Strategist - Focuses on tactics and planning. Keeps the bigger picture in mind during gameplay.",
                "Attacker - Front line player. Good reflexes, offensive tactics, quick execution.",
                "Defender - Protects and supports team stability. Good under pressure and team-focused.",
                "Supporter - Jack-of-all-trades. Adapts roles, ensures smooth coordination.",
                "Coordinator - Communication lead. Keeps the team informed and organized in real time."
        };

        System.out.println("=== SELECT YOUR PREFERRED ROLE");
        for(int i=0; i<roles.length; i++){
            System.out.println((i+1)+". "+roles[i]);
        }

        int selectedRole = 0;
        boolean isValid = false;

        while (!isValid){
            System.out.println("Enter the number of your role (1-5): ");

            try{
                selectedRole = input.nextInt();

                if(selectedRole >= 1 && selectedRole<= roles.length){
                    isValid = true;
                }else {
                    System.out.println("Please enter a number between 1 and "+roles.length);
                }
            }catch (InputMismatchException ex){
                System.out.println("Invalid number. Please enter an integer number.");
                input.next();
            }
        }
        return roles[selectedRole - 1];
    }
}

