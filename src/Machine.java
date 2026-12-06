import java.io.IOException;
import java.io.InputStream;

final class Machine {
    private final Memory memory = new Memory();
    private double accumulator;

    Memory execute(InputStream program) throws IOException {
        long position = 0;
        while (true) {
            byte[] bytes = program.readNBytes(MachineCode.SIZE);
            if (bytes.length == 0) {
                return memory;
            }
            position++;
            try {
                execute(MachineCode.decode(bytes));
            } catch (IllegalArgumentException error) {
                throw new IllegalArgumentException("Команда " + position + ". " + error.getMessage(), error);
            }
        }
    }

    private void execute(Instruction instruction) {
        switch (instruction.operation()) {
            case LOAD -> accumulator = instruction.operand();
            case READ -> accumulator = memory.read(Memory.address(accumulator));
            case STORE -> memory.write(instruction.operand(), accumulator);
            case SQRT -> throw new IllegalArgumentException("SQRT доступна с этапа 4");
        }
    }
}
