package task1.client;
import task1.common.Task;
import java.math.BigInteger;

public class FactorialTask implements Task<BigInteger> {
    private static final long serialVersionUID = 1L;
    private final int number;

    public FactorialTask(int number) {
        this.number = number;
    }

    @Override
    public BigInteger execute() {
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= number; i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }
        return result;
    }
}