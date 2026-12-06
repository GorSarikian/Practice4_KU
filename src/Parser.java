import java.util.ArrayList;
import java.util.List;

final class Parser {
    static List<Instruction> parse(List<String> lines) {
        List<Instruction> program = new ArrayList<>();
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index).strip();
            if (index == 0 && line.startsWith("\uFEFF")) {
                line = line.substring(1).strip();
            }
            if (!line.isEmpty()) {
                program.add(parseLine(line, index + 1));
            }
        }
        return program;
    }

    private static Instruction parseLine(String line, int number) {
        String[] words = line.split("\\s+");
        try {
            Operation operation = Operation.named(words[0]);
            int expected = operation.hasOperand() ? 1 : 0;
            if (words.length - 1 != expected) {
                throw new IllegalArgumentException(operation + " ожидает операндов " + expected);
            }
            return new Instruction(operation, operation.hasOperand() ? number(words[1]) : 0);
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("Строка " + number + ". " + error.getMessage(), error);
        }
    }

    private static long number(String word) {
        if (!word.matches("[0-9]+")) {
            throw new IllegalArgumentException("Ожидалось целое неотрицательное число, получено " + word);
        }
        try {
            return Long.parseLong(word);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Слишком большое число " + word);
        }
    }
}
