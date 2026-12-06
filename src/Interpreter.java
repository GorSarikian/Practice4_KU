import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Interpreter {
    private static final int ARGUMENTS = 4;
    private static final int FIRST_ADDRESS = 2;
    private static final int LAST_ADDRESS = 3;

    public static void main(String[] args) {
        try {
            run(args);
        } catch (IOException | IllegalArgumentException error) {
            System.err.println("Ошибка выполнения. " + error.getMessage());
            System.exit(1);
        }
    }

    static void run(String[] args) throws IOException {
        if (args.length != ARGUMENTS || args[0].isBlank() || args[1].isBlank()) {
            throw new IllegalArgumentException("Interpreter input.bin dump.xml first last");
        }
        Path input = Path.of(args[0]);
        Path output = Path.of(args[1]);
        if (Files.exists(output) && Files.isSameFile(input, output)) {
            throw new IllegalArgumentException("Входной и выходной файлы совпадают");
        }
        MemoryDump dump = new MemoryDump(parseAddress(args[FIRST_ADDRESS]), parseAddress(args[LAST_ADDRESS]));
        Memory memory;
        try (var stream = new BufferedInputStream(Files.newInputStream(input))) {
            memory = new Machine().execute(stream);
        }
        dump.write(output, memory);
    }

    private static long parseAddress(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Ожидался десятичный адрес, получено " + text);
        }
    }
}
