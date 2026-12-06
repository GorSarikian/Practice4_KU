import java.util.Locale;

enum Operation {
    LOAD(216, 29),
    READ(168, 0),
    STORE(244, Integer.SIZE),
    SQRT(211, 0);

    final int code;
    final int bits;

    Operation(int code, int bits) {
        this.code = code;
        this.bits = bits;
    }

    boolean hasOperand() {
        return bits > 0;
    }

    long maximum() {
        return (1L << bits) - 1;
    }

    static Operation named(String name) {
        try {
            return valueOf(name.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("Неизвестная команда " + name);
        }
    }
}
