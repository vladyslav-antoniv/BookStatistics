package bookstats;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;

public class FileParserTask implements Callable<Map<String, Integer>> {
    private final File file;
    private final String attribute;

    public FileParserTask(File file, String attribute) {
        this.file = file;
        this.attribute = attribute;
    }

    @Override
    public Map<String, Integer> call() throws Exception {
        Map<String, Integer> stats = new HashMap<>();
        JsonFactory factory = new JsonFactory();

        try (JsonParser parser = factory.createParser(file)) {
            if (parser.nextToken() == JsonToken.START_ARRAY) {
                while (parser.nextToken() != JsonToken.END_ARRAY) {
                    while (parser.nextToken() != JsonToken.END_OBJECT) {
                        String fieldName = parser.getCurrentName();
                        if (attribute.equals(fieldName)) {
                            parser.nextToken();
                            String val = parser.getText();
                            for (String part : val.split(",")) {
                                String key = part.strip();
                                if (!key.isEmpty()) stats.merge(key, 1, Integer::sum);
                            }
                        } else {
                            parser.nextToken();
                        }
                    }
                }
            }
        }
        return stats;
    }
}