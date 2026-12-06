import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class Assembler {
    private static final int REQUIRED = 2;
    private static final int WITH_TEST = REQUIRED + 1;

    public static void main(String[] args) {
        try {
            assemble(args);
        } catch (IOException | IllegalArgumentException error) {
            System.err.println("Ошибка сборки. " + error.getMessage());
            System.exit(1);
        }
    }

    static void assemble(String[] args) throws IOException {
        if (!valid(args)) {
            throw new IllegalArgumentException("Assembler input.asm output.bin [--test]");
        }
        Path source = Path.of(args[0]);
        Path output = Path.of(args[1]);
        if (Files.exists(output) && Files.isSameFile(source, output)) {
            throw new IllegalArgumentException("Входной и выходной файлы совпадают");
        }
        List<Instruction> program = Parser.parse(Files.readAllLines(source));
        if (args.length == WITH_TEST) {
            program.forEach(instruction -> System.out.println(instruction.fields()));
        }
    }

    private static boolean valid(String[] args) {
        boolean format = args.length == REQUIRED || (args.length == WITH_TEST && args[REQUIRED].equals("--test"));
        return format && !args[0].isBlank() && !args[1].isBlank();
    }
}
