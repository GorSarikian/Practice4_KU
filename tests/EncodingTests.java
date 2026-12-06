import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;

final class EncodingTests {
    static void run() throws Exception {
        Path binary = Files.createTempFile("spec", ".bin");
        try {
            Assembler.assemble(new String[]{"examples/spec.asm", binary.toString()});
            String expected = "d86e000000a800000000f479030000d300000000";
            Tests.equal(expected, HexFormat.of().formatHex(Files.readAllBytes(binary)));
        } finally {
            Files.deleteIfExists(binary);
        }
        check(Operation.LOAD, 536870911L, "0xD8, 0xFF, 0xFF, 0xFF, 0x1F");
        check(Operation.STORE, 4294967295L, "0xF4, 0xFF, 0xFF, 0xFF, 0xFF");
    }

    private static void check(Operation operation, long value, String expected) {
        byte[] bytes = MachineCode.encode(new Instruction(operation, value));
        Tests.equal(expected, MachineCode.format(bytes));
    }
}
