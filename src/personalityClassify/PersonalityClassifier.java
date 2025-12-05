package personalityClassify;

import util.AppLogger;
import java.util.logging.Logger;

public class PersonalityClassifier {
    private static final Logger logger = AppLogger.getLogger(PersonalityClassifier.class);

    // Personality type constants
    public static final String LEADER = "Leader";
    public static final String BALANCED = "Balanced";
    public static final String THINKER = "Thinker";

    public String classifyPersonality(int score) { //seq2 : 5
        logger.fine("Classifying personality for score: " + score);
        if (score < 20 || score > 100) {
            logger.warning("Invalid personality score attempted: " + score);
            throw new IllegalArgumentException(
                    "Invalid personality score: " + score + ". Score must be between 20 and 100."
            );
        }
        String result;
        if (score >= 90 && score <= 100) {
            result = LEADER;
        } else if (score >= 70 && score <= 89) {
            result = BALANCED;
        } else if (score >= 50 && score <= 69) {
            result = THINKER;
        } else {
            result = THINKER;
        }
        logger.info("Personality classified: " + result + " (score: " + score + ")"); //seq2: 6
        return result;

    }
}

