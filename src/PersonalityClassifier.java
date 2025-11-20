//public class PersonalityClassifier {
//    public String classifyPersonality(int calculatedScore){
//        if(calculatedScore >=90 && calculatedScore<=100){
//            return "Leader";
//        } else if (calculatedScore>=70 && calculatedScore<=89) {
//            return "Balanced";
//        } else if (calculatedScore>= 50 && calculatedScore<= 69) {
//            return "Thinker";
//        }else {
//            return "The score is invalid.";
//        }
//    }
//}

public class PersonalityClassifier {

    // Personality type constants
    public static final String LEADER = "Leader";
    public static final String BALANCED = "Balanced";
    public static final String THINKER = "Thinker";
    public static final String UNKNOWN = "Unknown";

    public String classifyPersonality(int score) {

        if (score < 20 || score > 100) {
            throw new IllegalArgumentException(
                    "Invalid personality score: " + score + ". Score must be between 20 and 100."
            );
        }

        if (score >= 90 && score <= 100) {
            return LEADER;
        } else if (score >= 70 && score <= 89) {
            return BALANCED;
        } else if (score >= 50 && score <= 69) {
            return THINKER;
        } else {

            return THINKER;
        }
    }

    public static String classify(int score) {
        PersonalityClassifier classifier = new PersonalityClassifier();
        return classifier.classifyPersonality(score);
    }


    public String getPersonalityDescription(String personalityType) {
        switch (personalityType) {
            case LEADER:
                return "Confident, decision-maker, naturally takes charge";
            case BALANCED:
                return "Adaptive, communicative, team-oriented";
            case THINKER:
                return "Observant, analytical, prefers planning before action";
            default:
                return "Unknown personality type";
        }
    }

    /**
     * Displays personality information
     */
    public void displayPersonalityInfo(int score, String type) {
        System.out.println("\n========== PERSONALITY ANALYSIS ==========");
        System.out.println("Score:       " + score + "/100");
        System.out.println("Type:        " + type);
        System.out.println("Description: " + getPersonalityDescription(type));
        System.out.println("=========================================\n");
    }
}

