public class PersonalityClassifier {

    // Personality type constants
    public static final String LEADER = "Leader";
    public static final String BALANCED = "Balanced";
    public static final String THINKER = "Thinker";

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
}

