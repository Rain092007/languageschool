import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StaticLessonsPageTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void publishesEscapedUtf8HtmlWithUkrainianLanguageAndHeaders() throws Exception {
        Path pagePath = temporaryDirectory.resolve("lessons.html");
        StaticLessonsPage page = new StaticLessonsPage(pagePath);

        page.publish(List.of(new Lesson(4, "Тема & <html> \"важлива\" '!", null)));

        String html = Files.readString(pagePath, StandardCharsets.UTF_8);
        assertTrue(html.contains("<html lang=\"uk\">"));
        assertTrue(html.contains("<meta charset=\"UTF-8\">"));
        assertTrue(html.contains("<th>Ідентифікатор</th><th>Тема</th>"));
        assertTrue(html.contains("Тема &amp; &lt;html&gt; &quot;важлива&quot; &#39;!"));
        assertFalse(html.contains("<html>"));
    }

    @Test
    void publishesAnEmptyTableAndLeavesNoTemporaryFile() throws Exception {
        Path pagePath = temporaryDirectory.resolve("lessons.html");
        StaticLessonsPage page = new StaticLessonsPage(pagePath);
        page.publish(List.of(new Lesson(1, "Застаріла тема", null)));

        page.publish(List.of());

        String html = Files.readString(pagePath, StandardCharsets.UTF_8);
        assertTrue(html.contains("<th>Ідентифікатор</th><th>Тема</th>"));
        assertEquals(0, html.split("<tr><td>", -1).length - 1);
        assertFalse(html.contains("Застаріла тема"));
        try (var files = Files.list(temporaryDirectory)) {
            assertEquals(List.of(pagePath), files.toList());
        }
    }

    @Test
    void removesTemporaryFileWhenAtomicPublicationFails() throws Exception {
        Path outputDirectory = Files.createDirectory(temporaryDirectory.resolve("lessons.html"));

        assertThrows(
                java.io.IOException.class,
                () -> new StaticLessonsPage(outputDirectory)
                        .publish(List.of(new Lesson(1, "Тема", null))));

        try (var files = Files.list(temporaryDirectory)) {
            assertEquals(List.of(outputDirectory), files.toList());
        }
    }
}
