import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public class ChatHistory {

    private static final Path FOLDER =
            Paths.get(
                    System.getProperty("user.home"),
                    "SmartChatHistory"
            );



    public static void save(
            String id,
            String title,
            String conversation
    ) {

        try {

            Files.createDirectories(FOLDER);

            String safeTitle = title
                    .replace("\n", " ")
                    .replace("\r", " ");

            String data = safeTitle + "\n" + conversation;

            Files.writeString(
                    FOLDER.resolve(id + ".txt"),
                    data,
                    StandardCharsets.UTF_8
            );

        } catch (IOException e) {

            System.out.println(
                    "History save error: " + e.getMessage()
            );
        }
    }

    // LOAD ALL CHATS

    public static Map<String, String> loadAll() {

        Map<String, String> history =
                new LinkedHashMap<>();

        try {

            Files.createDirectories(FOLDER);

            try (Stream<Path> files = Files.list(FOLDER)) {

                files.filter(Files::isRegularFile)

                        .filter(file ->
                                file.getFileName()
                                        .toString()
                                        .endsWith(".txt")
                        )

                        .sorted(
                                Comparator.comparingLong(
                                        ChatHistory::getModifiedTime
                                ).reversed()
                        )

                        .forEach(file -> {

                            try {

                                String fileName =
                                        file.getFileName().toString();

                                String id = fileName.substring(
                                        0,
                                        fileName.length() - 4
                                );

                                String content = Files.readString(
                                        file,
                                        StandardCharsets.UTF_8
                                );

                                history.put(id, content);

                            } catch (IOException e) {

                                System.out.println(
                                        "Could not read history file."
                                );
                            }
                        });
            }

        } catch (IOException e) {

            System.out.println(
                    "History load error: " + e.getMessage()
            );
        }

        return history;
    }

    // GET FILE MODIFICATION TIME

    private static long getModifiedTime(Path file) {

        try {

            return Files.getLastModifiedTime(file).toMillis();

        } catch (IOException e) {

            return 0L;
        }
    }

    // DELETE CHAT

    public static void delete(String id) {

        try {

            Files.deleteIfExists(
                    FOLDER.resolve(id + ".txt")
            );

        } catch (IOException e) {

            System.out.println(
                    "History delete error: " + e.getMessage()
            );
        }
    }
}