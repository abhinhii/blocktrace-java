package blocktrace;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public record Block(int index, long timestamp, String previousHash, String data,
                    long nonce, String hash) {
    // The first four fields have fixed syntax. Everything after the fourth pipe is data.
    static String digest(int index, long time, String previous, long nonce, String data) {
        String input = index + "|" + time + "|" + previous + "|" + nonce + "|" + data;
        try {
            byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public String calculateHash() {
        return digest(index, timestamp, previousHash, nonce, data);
    }

    static Block mine(int index, long time, String previous, String data, String target) {
        for (long nonce = 0; nonce < Long.MAX_VALUE; nonce++) {
            String hash = digest(index, time, previous, nonce, data);
            if (hash.startsWith(target)) {
                return new Block(index, time, previous, data, nonce, hash);
            }
        }
        throw new IllegalStateException("Nonce range exhausted");
    }
}
