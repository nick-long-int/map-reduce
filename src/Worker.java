/**
 * Класс, объекты которого
 * выполняют задачи в разных потоках (map, reduce)
 */

public class Worker implements Runnable {
    private final Coordinator coordinator;
    private final int workerId;
    private volatile boolean running = true;

    public Worker(Coordinator coordinator, int workerId) {
        this.coordinator = coordinator;
        this.workerId = workerId;
    }

    /**
     * Берет задачу на испольнение и запускает ее
     */
    @Override
    public void run() {
        while (running) {
            try {
                Task task = coordinator.getTask(this);
                if (task == null) {
                    running = false;
                    break;
                }
                try {
                    task.execute(this);
                    coordinator.completeTask(task, true);
                } catch (Exception e) {
                    System.err.println("Worker " + workerId + " failed task " + task.id + ": " + e.getMessage());
                    coordinator.completeTask(task, false);
                    running = false;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("Worker " + workerId + " finished.");
    }
}