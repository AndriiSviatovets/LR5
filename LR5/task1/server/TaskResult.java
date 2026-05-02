package task1.server;
import task1.common.Result;

public class TaskResult<T> implements Result<T> {
    private static final long serialVersionUID = 1L;
    private final T data;
    private final long executionTimeMs;

    public TaskResult(T data, long executionTimeMs) {
        this.data = data;
        this.executionTimeMs = executionTimeMs;
    }

    @Override public T getResultData() { return data; }
    @Override public long getExecutionTimeMs() { return executionTimeMs; }
}