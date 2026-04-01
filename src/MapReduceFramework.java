import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MapReduceFramework {
    private static final int REDUCE_COUNT = 3;
    private static final int WORKER_COUNT = 4;

    public static void main(String[] args) throws IOException, InterruptedException {

        Path filesDir = Paths.get("./files");
        Path intermediateDir = Paths.get("./tmp");
        Path resultDir = Paths.get("./result");

        if (!Files.exists(filesDir)) {
            Files.createDirectory(filesDir);
            System.out.println("Создана директория ./files. Поместите туда .txt файлы и запустите программу снова.");
            return;
        }
        if (!Files.exists(intermediateDir)) {
            Files.createDirectory(intermediateDir);
        }
        if (!Files.exists(resultDir)) {
            Files.createDirectory(resultDir);
        } else {
            try (Stream<Path> files = Files.list(resultDir)) {
                files.forEach(p -> {
                    try {
                        Files.delete(p);
                    } catch (IOException e) {
                        System.out.println("Не удалось удалить промежуточный файл: + " + p.getFileName());
                    }
                });
            }
        }

        List<Path> inputFiles;
        try (Stream<Path> files = Files.list(filesDir)) {
            inputFiles = files.filter(Files::isRegularFile)
                .filter(p -> p.getFileName().toString().endsWith(".txt"))
                .collect(Collectors.toList());
        }

        if (inputFiles.isEmpty()) {
            System.out.println("Нет .txt файлов в ./files. Завершение работы.");
            return;
        }

        Coordinator coordinator = new Coordinator(inputFiles, REDUCE_COUNT);
        ExecutorService workerPool = Executors.newFixedThreadPool(WORKER_COUNT);

        for (int i = 0; i < WORKER_COUNT; i++) {
            workerPool.submit(new Worker(coordinator, i));
        }

        workerPool.shutdown();
        if (!workerPool.awaitTermination(1, TimeUnit.HOURS)) {
            workerPool.shutdownNow();
        }

        System.out.println("MapReduce job завершён. Результаты в директории ./result/");
    }
}