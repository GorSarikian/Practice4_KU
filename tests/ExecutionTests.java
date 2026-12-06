import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;

final class ExecutionTests {
    static void run() throws Exception {
        check("copy", 10, 17, 42, 93, 0, 0, 0, 0, 0, 0, 0, 17, 42, 93);
        invalidPrograms();
        highAddress();
        vectors();
        check("sqrt", 30, 9, 1.4142135623730951, 0);
        Tests.rejects(() -> execute("d802000000d300000000a800000000"));
    }

    private static void vectors() throws Exception {
        check("vector1", 100, 1, 2, 3, 4, 5, 6);
        check("vector2", 100, 0, 9, 7, 12, 100, 20);
        check("vector3", 100, 1.4142135623730951, 1.7320508075688772, 2.23606797749979,
                2.6457513110645907, 3.1622776601683795, 3.872983346207417);
    }

    static void check(String name, long first, double... values) throws Exception {
        Path folder = Files.createTempDirectory("uvm");
        Path binary = folder.resolve("program.bin");
        Path xml = folder.resolve("dump.xml");
        try {
            Assembler.assemble(new String[]{"examples/" + name + ".asm", binary.toString()});
            String last = Long.toString(first + values.length - 1);
            Interpreter.run(new String[]{binary.toString(), xml.toString(), Long.toString(first), last});
            verify(xml, first, values);
        } finally {
            Files.deleteIfExists(xml);
            Files.deleteIfExists(binary);
            Files.deleteIfExists(folder);
        }
    }

    private static void verify(Path file, long first, double[] expected) throws Exception {
        var builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Element root = builder.parse(file.toFile()).getDocumentElement();
        Tests.equal("memory", root.getTagName());
        var cells = root.getElementsByTagName("cell");
        Tests.equal(expected.length, cells.getLength());
        for (int index = 0; index < expected.length; index++) {
            Element cell = (Element) cells.item(index);
            Tests.equal(Long.toString(first + index), cell.getAttribute("address"));
            Tests.equal(expected[index], Double.parseDouble(cell.getTextContent()));
        }
    }

    private static Memory execute(String hex) throws Exception {
        return new Machine().execute(new ByteArrayInputStream(HexFormat.of().parseHex(hex)));
    }

    private static void invalidPrograms() throws Exception {
        for (String hex : new String[]{"d8", "ff00000000", "d800000020", "a801000000", "d300000001"}) {
            Tests.rejects(() -> execute(hex));
        }
        Tests.rejects(() -> new MemoryDump(10, 9));
        Tests.rejects(() -> new MemoryDump(-1, 0));
        Tests.rejects(() -> new MemoryDump(0, 4294967296L));
        Tests.rejects(() -> Interpreter.run(new String[]{}));
        Tests.equal(0.0, execute("").read(0));
    }

    private static void highAddress() throws Exception {
        Memory memory = execute("d82a000000f4ffffffff");
        long last = 4294967295L;
        Path file = Files.createTempFile("last", ".xml");
        try {
            new MemoryDump(last, last).write(file, memory);
            verify(file, last, new double[]{42});
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
