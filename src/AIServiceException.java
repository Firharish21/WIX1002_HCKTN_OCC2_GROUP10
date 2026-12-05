/**
 * AIServiceException - thrown by AIHelper when the AI service cannot be used,
 * for example when the API key is missing, there is no internet connection,
 * or the AI server returns an error. The caller catches it and shows a
 * fallback message so the rest of the program keeps working.
 */
public class AIServiceException extends Exception {

    public AIServiceException(String message) {
        super(message);
    }
}
