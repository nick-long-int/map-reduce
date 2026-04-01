import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.stream.Stream;

/**
 * Класс reduce задачи
 */

public class ReduceTask extends Task {
    private final int reduceId;
    private final int totalMapTasks;

    public ReduceTask(int id, int reduceId, int totalMapTasks) {
        super(id);
        this.reduceId = reduceId;
        this.totalMapTasks = totalMapTasks;
    }

    @Override
    public void execute(Worker worker) throws Exception {
        Map<String, List<String>> grouped = new HashMap<>();

        for (int mapId = 0; mapId < totalMapTasks; mapId++) {
            Path file = Paths.get("tmp", "mr-" + mapId + "-" + reduceId);
            if (Files.exists(file)) {
                try (Stream<String> lines = Files.lines(file)) {
                    lines.forEach(line -> {
                        String[] parts = line.split(" ", 2);
                        if (parts.length == 2) {
                            grouped.computeIfAbsent(parts[0], k -> new ArrayList<>()).add(parts[1]);
                        }
                    });
                }
            }
        }

        List<String> sortedKeys = new ArrayList<>(grouped.keySet());
        Collections.sort(sortedKeys);

        Path output = Paths.get("result", "mr-out-" + reduceId);
        try (BufferedWriter writer = Files.newBufferedWriter(output,
            StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (String key : sortedKeys) {
                List<String> values = grouped.get(key);
                String result = reduce(key, values);
                writer.write(key + " " + result);
                writer.newLine();
            }
        }
    }

    @Override
    public boolean isMapTask() {
        return false;
    }

    private static String reduce(String key, List<String> values) {
        int sum = values.stream().mapToInt(Integer::parseInt).sum();
        return String.valueOf(sum);
    }
}