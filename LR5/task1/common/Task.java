package task1.common;
import java.io.Serializable;

public interface Task<T> extends Serializable {
    T execute();
}