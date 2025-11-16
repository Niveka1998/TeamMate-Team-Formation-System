import java.util.InputMismatchException;
import java.util.Scanner;

public class Participant {
    private String name;
    private int participantId;
    private String phoneNo;
    private String email;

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

    public String chooseInterests(){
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


}

