import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HexFormat;

final class MachineCode {
    static final int SIZE = Byte.BYTES + Integer.BYTES;
    private static final HexFormat HEX = HexFormat.ofDelimiter(", ").withPrefix("0x").withUpperCase();

    static byte[] encode(Instruction instruction) {
        return ByteBuffer.allocate(SIZE).order(ByteOrder.LITTLE_ENDIAN)
                .put((byte) instruction.operation().code)
                .putInt((int) instruction.operand())
                .array();
    }

    static String format(byte[] bytes) {
        return HEX.formatHex(bytes);
    }
}
