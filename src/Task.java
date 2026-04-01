/**
 * Абстрактная задача (map или reduce).
 */
public abstract class Task {
    public final int id;

    public Task(int id) {
        this.id = id;
    }

    /**
     * Выполнить задачу.
     * @param worker воркер, который выполняет задачу
     * @throws Exception в случае ошибки
     */
    public abstract void execute(Worker worker) throws Exception;

    /**
     * @return true, если это map-задача
     */
    public abstract boolean isMapTask();
}