import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class StaticLessonsPage {
    private final Path outputPath;

    public StaticLessonsPage() {
        this(Path.of("target", "lessons.html"));
    }

    public StaticLessonsPage(Path outputPath) {
        this.outputPath = outputPath;
    }

    public void publish(List<Lesson> lessons) throws IOException {
        if (lessons == null || lessons.stream().anyMatch(lesson -> lesson == null)) {
            throw new IllegalArgumentException("Для сторінки потрібен коректний список занять.");
        }
        Path parent = outputPath.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temporaryPath = Files.createTempFile(parent, "lessons-", ".html.tmp");
        try {
            Files.writeString(temporaryPath, render(lessons), StandardCharsets.UTF_8);
            Files.move(temporaryPath, outputPath, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(temporaryPath);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    private String render(List<Lesson> lessons) {
        StringBuilder html = new StringBuilder("""
                <!doctype html>
                <html lang="uk">
                <head>
                  <meta charset="UTF-8">
                  <title>Заняття курсу</title>
                </head>
                <body>
                  <table>
                    <thead>
                      <tr><th>Ідентифікатор</th><th>Тема</th></tr>
                    </thead>
                    <tbody>
                """);
        for (Lesson lesson : lessons) {
            html.append("      <tr><td>").append(lesson.getId()).append("</td><td>")
                    .append(escapeHtml(lesson.getTopic())).append("</td></tr>\n");
        }
        return html.append("""
                    </tbody>
                  </table>
                </body>
                </html>
                """).toString();
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
