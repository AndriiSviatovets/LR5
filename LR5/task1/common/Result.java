package task1.common;
import java.io.Serializable;

public interface Result<T> extends Serializable {
    T getResultData();
    long getExecutionTimeMs();
}