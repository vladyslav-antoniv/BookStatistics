package bookstats;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FileParserTaskTest {
    @Test
    void testParsing(@TempDir Path tempDir) throws Exception {
        File file = tempDir.resolve("test.json").toFile();
        Files.writeString(file.toPath(), "[{\"genre\": \"Sci-Fi, Drama\"}, {\"genre\": \"Sci-Fi\"}]");

        FileParserTask task = new FileParserTask(file, "genre");
        Map<String, Integer> res = task.call();

        assertEquals(2, res.get("Sci-Fi"));
        assertEquals(1, res.get("Drama"));
    }
}