
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.time.Duration;
import java.util.Base64;

public class AIService {

    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

    // NORMAL TEXT MESSAGE

    public static String getResponse(String message) {
        return getResponse(message, null);
    }

    // TEXT MESSAGE WITH IMAGE

    public static String getResponse(
            String message,
            Path imagePath
    ) {

        try {

            String apiKey = System.getenv("GEMINI_API_KEY");

            if (apiKey == null || apiKey.isBlank()) {
                return "API key not found!";
            }

            StringBuilder parts = new StringBuilder();

            // ADD IMAGE

            if (imagePath != null) {

                if (!Files.exists(imagePath)) {
                    return "Selected image was not found.";
                }

                if (Files.size(imagePath) > 15L * 1024 * 1024) {
                    return "Image is too large. Select an image under 15 MB.";
                }

                String mimeType = detectMimeType(imagePath);

                if (mimeType == null) {
                    return "Unsupported image format. Use PNG, JPG, JPEG or WEBP.";
                }

                byte[] imageBytes = Files.readAllBytes(imagePath);

                String base64Image =
                        Base64.getEncoder().encodeToString(imageBytes);

                parts.append("""
                    {
                      "inline_data": {
                        "mime_type": "%s",
                        "data": "%s"
                      }
                    },
                    """.formatted(mimeType, base64Image));
            }

            // ADD TEXT

            parts.append("""
                {
                  "text": "%s"
                }
                """.formatted(escapeJson(message)));

            // CREATE JSON REQUEST

            String json = """
                {
                  "contents": [{
                    "parts": [
                      %s
                    ]
                  }]
                }
                """.formatted(parts);

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(20))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .timeout(Duration.ofSeconds(90))
                    .header("x-goog-api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .POST(
                        HttpRequest.BodyPublishers.ofString(
                                json,
                                StandardCharsets.UTF_8
                        )
                    )
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                return "API Error (" + response.statusCode()
                        + "): " + response.body();
            }

            return extractResponse(response.body());

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            return "Request interrupted. Please try again.";

        } catch (Exception e) {

            return "Error: " + e.getMessage();
        }
    }

    // IMAGE FORMAT

    private static String detectMimeType(Path path) {

        String name = path.getFileName()
                .toString()
                .toLowerCase();

        if (name.endsWith(".png")) return "image/png";

        if (name.endsWith(".jpg")
                || name.endsWith(".jpeg")) {
            return "image/jpeg";
        }

        if (name.endsWith(".webp")) return "image/webp";

        return null;
    }

    // ESCAPE JSON TEXT

    private static String escapeJson(String text) {

        StringBuilder result = new StringBuilder();

        for (char c : text.toCharArray()) {

            switch (c) {

                case '\\':
                    result.append("\\\\");
                    break;

                case '"':
                    result.append("\\\"");
                    break;

                case '\n':
                    result.append("\\n");
                    break;

                case '\r':
                    result.append("\\r");
                    break;

                case '\t':
                    result.append("\\t");
                    break;

                case '\b':
                    result.append("\\b");
                    break;

                case '\f':
                    result.append("\\f");
                    break;

                default:

                    if (c < 0x20) {
                        result.append(
                                String.format("\\u%04x", (int) c)
                        );
                    } else {
                        result.append(c);
                    }
            }
        }

        return result.toString();
    }

    // EXTRACT GEMINI RESPONSE WITHOUT REGEX

    private static String extractResponse(String json) {

        StringBuilder answer = new StringBuilder();

        int i = 0;

        while (i < json.length()) {

            if (json.charAt(i) != '"') {
                i++;
                continue;
            }

            JsonString key = readJsonString(json, i);

            if (key == null) {
                i++;
                continue;
            }

            i = key.endIndex;

            if (!key.value.equals("text")) {
                continue;
            }

            int colon = skipWhitespace(json, i);

            if (colon >= json.length()
                    || json.charAt(colon) != ':') {
                continue;
            }

            int valueStart =
                    skipWhitespace(json, colon + 1);

            if (valueStart >= json.length()
                    || json.charAt(valueStart) != '"') {
                continue;
            }

            JsonString value =
                    readJsonString(json, valueStart);

            if (value != null) {

                if (answer.length() > 0) {
                    answer.append("\n");
                }

                answer.append(value.value);

                i = value.endIndex;
            }
        }

        if (answer.length() > 0) {
            return answer.toString();
        }

        return "No text response received: " + json;
    }

    // READ ONE JSON STRING

    private static JsonString readJsonString(
            String json,
            int start
    ) {

        if (start >= json.length()
                || json.charAt(start) != '"') {
            return null;
        }

        StringBuilder value = new StringBuilder();

        int i = start + 1;

        while (i < json.length()) {

            char c = json.charAt(i);

            if (c == '"') {

                return new JsonString(
                        value.toString(),
                        i + 1
                );
            }

            if (c == '\\') {

                i++;

                if (i >= json.length()) {
                    return null;
                }

                char next = json.charAt(i);

                switch (next) {

                    case 'n':
                        value.append('\n');
                        break;

                    case 'r':
                        value.append('\r');
                        break;

                    case 't':
                        value.append('\t');
                        break;

                    case 'b':
                        value.append('\b');
                        break;

                    case 'f':
                        value.append('\f');
                        break;

                    case '"':
                        value.append('"');
                        break;

                    case '\\':
                        value.append('\\');
                        break;

                    case '/':
                        value.append('/');
                        break;

                    case 'u':

                        if (i + 4 >= json.length()) {
                            return null;
                        }

                        try {

                            String hex =
                                    json.substring(i + 1, i + 5);

                            value.append(
                                    (char) Integer.parseInt(hex, 16)
                            );

                        } catch (NumberFormatException e) {

                            return null;
                        }

                        i += 4;
                        break;

                    default:
                        return null;
                }

            } else {

                value.append(c);
            }

            i++;
        }

        return null;
    }

    // SKIP SPACES IN JSON

    private static int skipWhitespace(
            String json,
            int index
    ) {

        while (index < json.length()
                && Character.isWhitespace(json.charAt(index))) {

            index++;
        }

        return index;
    }

    // JSON STRING RESULT

    private static class JsonString {

        String value;
        int endIndex;

        JsonString(String value, int endIndex) {

            this.value = value;
            this.endIndex = endIndex;
        }
    }
}
