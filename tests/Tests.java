import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class Tests {
    public static void main(String[] args) throws Exception {
        fields();
        syntax();
        EncodingTests.run();
        ExecutionTests.run();
        System.out.println("Все проверки пройдены");
    }

    private static void fields() throws IOException {
        var commands = Parser.parse(Files.readAllLines(Path.of("examples/spec.asm")));
        var expected = List.of("(A=216, B=110)", "(A=168)", "(A=244, B=889)", "(A=211)");
        equal(expected, commands.stream().map(Instruction::fields).toList());
    }

    private static void syntax() throws Exception {
        equal(List.of(new Instruction(Operation.LOAD, 42)), Parser.parse(List.of("", "  load  42  ")));
        for (String line : List.of("ADD", "READ 1", "SQRT 0", "LOAD", "LOAD -1", "LOAD 536870912",
                "STORE 4294967296", "STORE 1 2", "LOAD 0.5")) {
            rejects(() -> Parser.parse(List.of(line)));
        }
        rejects(() -> Assembler.assemble(new String[]{"a", "b", "--bad"}));
    }

    static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Ожидалось " + expected + ", получено " + actual);
        }
    }

    interface Action {
        void run() throws Exception;
    }

    static void rejects(Action action) throws Exception {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Ожидалась ошибка входных данных");
    }
}
