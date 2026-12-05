import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.Scanner;

/**
 * AIHelper - the ONLY class that talks to the AI service.
 * Reads the API key, URL and model from config.txt, sends the prompt with
 * HttpURLConnection, and pulls the reply text out of the JSON response using
 * String methods (indexOf, substring, charAt) without any JSON library.
 * Throws AIServiceException whenever the AI cannot be used.
 */
public class AIHelper {

    private String apiKey;
    private String apiUrl;
    private String model;

    /** Loads settings from the config file. Missing values are left empty. */
    public AIHelper(String configFile) {
        apiKey = "";
        apiUrl = "https://api.z.ai/api/paas/v4/chat/completions";
        model = "glm-4.5-flash";
        try (Scanner in = new Scanner(new File(configFile))) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#") || line.indexOf('=') == -1) continue;
                String key = line.substring(0, line.indexOf('=')).trim();
                String value = line.substring(line.indexOf('=') + 1).trim();
                if (key.equals("API_KEY")) apiKey = value;
                else if (key.equals("API_URL")) apiUrl = value;
                else if (key.equals("MODEL")) model = value;
            }
        } catch (FileNotFoundException e) {
            // no config.txt: ask() will throw AIServiceException
        }
    }

    /** True when a real API key has been configured. */
    public boolean hasKey() {
        return !apiKey.isEmpty() && !apiKey.equals("your_api_key_here");
    }

    /**
     * Sends a prompt to the AI and returns its reply as plain text.
     * @throws AIServiceException if there is no key, no internet, or the server fails
     */
    public String ask(String prompt) throws AIServiceException {
        if (!hasKey()) {
            throw new AIServiceException("No API key found in config.txt");
        }

        String body = "{\"model\":\"" + escapeJson(model) + "\","
                + "\"messages\":[{\"role\":\"user\",\"content\":\"" + escapeJson(prompt) + "\"}],"
                + "\"temperature\":0.7}";

        try {
            HttpURLConnection con = (HttpURLConnection) new URI(apiUrl).toURL().openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("Authorization", "Bearer " + apiKey);
            con.setConnectTimeout(10000);
            con.setReadTimeout(60000);
            con.setDoOutput(true);

            try (OutputStream out = con.getOutputStream()) {
                out.write(body.getBytes("UTF-8"));
            }

            int code = con.getResponseCode();
            if (code == 401 || code == 403) {
                throw new AIServiceException("API key was rejected (HTTP " + code + ")");
            }
            if (code != 200) {
                throw new AIServiceException("AI server error (HTTP " + code + ")");
            }

            String json = readAll(con.getInputStream());
            return extractContent(json);

        } catch (AIServiceException e) {
            throw e;
        } catch (IOException e) {
            throw new AIServiceException("No internet connection or AI server not responding");
        } catch (Exception e) {
            throw new AIServiceException("Invalid API_URL in config.txt");
        }
    }

    /** Reads an entire input stream as text. */
    private String readAll(InputStream stream) {
        try (Scanner in = new Scanner(stream, "UTF-8")) {
            in.useDelimiter("\\A");
            return in.hasNext() ? in.next() : "";
        }
    }

    /**
     * Finds "content":"..." in the JSON reply and returns the text inside,
     * turning escape sequences such as \n and \" back into normal characters.
     */
    private String extractContent(String json) throws AIServiceException {
        int key = json.indexOf("\"content\"");
        if (key == -1) {
            throw new AIServiceException("Unexpected reply from AI server");
        }
        int colon = json.indexOf(':', key);
        int quote = json.indexOf('"', colon + 1);
        if (colon == -1 || quote == -1 || !json.substring(colon + 1, quote).trim().isEmpty()) {
            throw new AIServiceException("AI reply was empty");
        }

        StringBuilder sb = new StringBuilder();
        int i = quote + 1;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '"') {
                break;                       // end of the content string
            }
            if (c == '\\' && i + 1 < json.length()) {
                char next = json.charAt(i + 1);
                if (next == 'n') sb.append('\n');
                else if (next == 't') sb.append('\t');
                else if (next == 'r') { /* skip */ }
                else if (next == 'u' && i + 5 < json.length()) {
                    sb.append((char) Integer.parseInt(json.substring(i + 2, i + 6), 16));
                    i += 4;
                } else sb.append(next);      // \" \\ \/
                i += 2;
            } else {
                sb.append(c);
                i++;
            }
        }
        String reply = sb.toString().trim();
        if (reply.isEmpty()) {
            throw new AIServiceException("AI reply was empty");
        }
        return reply;
    }

    /** Makes text safe to put inside a JSON string. */
    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "")
                   .replace("\t", "\\t");
    }
}
