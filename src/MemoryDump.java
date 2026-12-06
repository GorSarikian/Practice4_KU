import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

record MemoryDump(long first, long last) {
    MemoryDump {
        Memory.address(first);
        Memory.address(last);
        if (first > last) {
            throw new IllegalArgumentException("Начальный адрес больше конечного");
        }
    }

    void write(Path file, Memory memory) throws IOException {
        try (var writer = Files.newBufferedWriter(file)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<memory>\n");
            for (long address = first; address <= last; address++) {
                String value = format(memory.read(address));
                writer.write("  <cell address=\"" + address + "\">" + value + "</cell>\n");
            }
            writer.write("</memory>\n");
        }
    }

    private static String format(double value) {
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }
}
