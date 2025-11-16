public class PersonalityClassifier {
    public String classifyPersonality(int calculatedScore){
        if(calculatedScore >=90 && calculatedScore<=100){
            return "Leader";
        } else if (calculatedScore>=70 && calculatedScore<=89) {
            return "Balanced";
        } else if (calculatedScore>= 50 && calculatedScore<= 69) {
            return "Thinker";
        }else {
            return "The score is invalid.";
        }
    }
}

