import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Класс для map задачи
 */
public class MapTask extends Task {
    private final Path filePath;
    private final int reduceCount;

    public MapTask(int id, Path filePath, int reduceCount) {
        super(id);
        this.filePath = filePath;
        this.reduceCount = reduceCount;
    }

    @Override
    public void execute(Worker worker) throws Exception {
        String content = Files.readString(filePath);
        List<KeyValue> pairs = map(filePath.getFileName().toString(), content);

        for (KeyValue kv : pairs) {
            int bucket = Math.abs(kv.key().hashCode()) % reduceCount;
            String fileName = "mr-" + id + "-" + bucket;
            Path out = Paths.get("tmp", fileName);
            Files.writeString(out, kv.key() + " " + kv.value() + "\n",
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
    }

    @Override
    public boolean isMapTask() {
        return true;
    }

    private static List<KeyValue> map(String fileName, String content) {
        List<KeyValue> result = new java.util.ArrayList<>();
        String[] words = content.split("\\W+");
        for (String word : words) {
            word = word.toLowerCase().trim();
            if (!word.isEmpty()) {
                result.add(new KeyValue(word, "1"));
            }
        }
        return result;
    }
}