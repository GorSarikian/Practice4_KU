import java.util.HashMap;
import java.util.Map;

final class Memory {
    private final Map<Long, Double> cells = new HashMap<>();

    static long address(double value) {
        if (value < 0 || value > Operation.STORE.maximum() || value != Math.rint(value)) {
            throw new IllegalArgumentException("Недопустимый адрес " + value);
        }
        return (long) value;
    }

    double read(long address) {
        return cells.getOrDefault(address, 0.0);
    }

    void write(long address, double value) {
        cells.put(address, value);
    }
}
