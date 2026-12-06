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

    static Instruction decode(byte[] bytes) {
        if (bytes.length != SIZE) {
            throw new IllegalArgumentException("Неполная команда");
        }
        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int code = Byte.toUnsignedInt(buffer.get());
        long operand = Integer.toUnsignedLong(buffer.getInt());
        for (Operation operation : Operation.values()) {
            if (operation.code == code) {
                return new Instruction(operation, operand);
            }
        }
        throw new IllegalArgumentException("Неизвестный код " + code);
    }

    static String format(byte[] bytes) {
        return HEX.formatHex(bytes);
    }
}
