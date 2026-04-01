import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Класс координатора, который раздает задачи
 */
public class Coordinator {
    private final int reduceCount;
    private final List<Path> inputFiles;
    private final int totalMapTasks;

    private final BlockingQueue<MapTask> pendingMapTasks = new LinkedBlockingQueue<>();
    private final BlockingQueue<ReduceTask> pendingReduceTasks = new LinkedBlockingQueue<>();

    private int completedMaps = 0;
    private int completedReduces = 0;
    private boolean reduceTasksCreated = false;

    public Coordinator(List<Path> inputFiles, int reduceCount) {
        this.inputFiles = inputFiles;
        this.reduceCount = reduceCount;
        this.totalMapTasks = inputFiles.size();

        for (int i = 0; i < totalMapTasks; i++) {
            pendingMapTasks.add(new MapTask(i, inputFiles.get(i), reduceCount));
        }
    }

    /**
     * Возвращает задачу для воркера. Если все задачи выполнены, возвращает null.
     */
    public synchronized Task getTask(Worker worker) throws InterruptedException {
        // Если все map и reduce завершены, завершаем воркеров
        if (completedMaps == totalMapTasks && completedReduces == reduceCount) {
            return null;
        }

        // Сначала отдаём map-задачи
        if (completedMaps < totalMapTasks) {
            MapTask task = pendingMapTasks.poll();
            if (task != null) {
                return task;
            } else {
                // Если очередь пуста, но ещё не все map выполнены, значит воркеры заняты
                // Ждём, пока кто-то освободится (или просто ждём завершения map)
                wait();
                return getTask(worker);
            }
        }

        // Все map выполнены, создаём reduce-задачи, если ещё не созданы
        if (!reduceTasksCreated) {
            for (int i = 0; i < reduceCount; i++) {
                pendingReduceTasks.add(new ReduceTask(i, i, totalMapTasks));
            }
            reduceTasksCreated = true;
        }

        // Отдаём reduce-задачи
        if (completedReduces < reduceCount) {
            ReduceTask task = pendingReduceTasks.poll();
            if (task != null) {
                return task;
            } else {
                wait();
                return getTask(worker);
            }
        }

        return null;
    }

    /**
     * Сообщает координатору, что задача выполнена.
     */
    public synchronized void completeTask(Task task, boolean success) {
        if (task.isMapTask()) {
            completedMaps++;
        } else {
            completedReduces++;
        }
        notifyAll();
    }
}