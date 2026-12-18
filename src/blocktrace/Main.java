package blocktrace;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws IOException {
        try {
            int difficulty = args.length == 0 ? 3 : Integer.parseInt(args[0]);
            Blockchain chain = new Blockchain(difficulty);
            String[] events = args.length <= 1
                ? new String[]{"Batch 041 packed", "Departed Delhi", "Delivered in Lucknow"}
                : Arrays.copyOfRange(args, 1, args.length);
            for (String event : events) chain.append(event);
            var blocks = chain.snapshot();
            chain.validate(blocks).ifPresent(reason -> { throw new IllegalStateException(reason); });
            for (Block b : blocks)
                System.out.printf("#%d  %s  (%d attempts)%n    %s%n", b.index(), b.data(), b.nonce()+1, b.hash());

            String json = blocks.stream().map(Main::json).collect(Collectors.joining(",\n", "[\n", "\n]"));
            String template = Files.readString(Path.of("report-template.html"));
            Files.writeString(Path.of("chain.json"), json);
            Files.writeString(Path.of("report.html"), template.replace("/*LEVEL*/", "" + difficulty)
                .replace("/*CHAIN*/", json));
            System.out.println("Chain valid. Open report.html to inspect blocks or chain.json for raw data.");
        } catch (IllegalArgumentException e) {
            System.err.println("Usage: java -cp out blocktrace.Main [difficulty 1-5] [\"event\" ...]");
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }

    private static String json(Block b) {
        // Escape HTML delimiters too, as this JSON also goes inside a script element.
        String data = b.data().replace("\\", "\\\\").replace("\"", "\\\"").replace("<", "\\u003c");
        return """
            {"index":%d,"timestamp":%d,"previousHash":"%s","data":"%s","nonce":%d,"hash":"%s"}"""
            .formatted(b.index(), b.timestamp(), b.previousHash(), data, b.nonce(), b.hash());
    }
}
