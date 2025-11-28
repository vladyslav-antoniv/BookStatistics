package bookstats;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import java.io.File;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class StatisticsService {

    public void process(String folderPath, String attr, int threads) {
        File dir = new File(folderPath);
        File[] files = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".json"));

        if (files == null || files.length == 0) {
            System.out.println("JSON файли не знайдено.");
            return;
        }

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<Map<String, Integer>>> futures = new ArrayList<>();

        for (File f : files) {
            futures.add(executor.submit(new FileParserTask(f, attr)));
        }

        Map<String, Integer> totalStats = new HashMap<>();

        // Збір результатів
        for (Future<Map<String, Integer>> fut : futures) {
            try {
                fut.get().forEach((k, v) -> totalStats.merge(k, v, Integer::sum));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        executor.shutdown();

        writeXml(totalStats, attr);
    }

    private void writeXml(Map<String, Integer> stats, String attr) {
        List<StatItem> items = stats.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .map(e -> new StatItem(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        try {
            XmlMapper mapper = new XmlMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            mapper.writeValue(new File("statistics_by_" + attr + ".xml"), new StatisticsWrapper(items));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}