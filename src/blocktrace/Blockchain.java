package blocktrace;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Blockchain {
    private final List<Block> blocks = new ArrayList<>();
    private final String target;

    public Blockchain(int difficulty) {
        if (difficulty < 1 || difficulty > 5)
            throw new IllegalArgumentException("Difficulty must be 1 to 5");
        target = "0".repeat(difficulty);
        append("Genesis");
    }

    public Block append(String data) {
        if (data == null || data.isBlank() || data.length() > 256 || data.chars().anyMatch(Character::isISOControl)
                || !java.nio.charset.StandardCharsets.UTF_8.newEncoder().canEncode(data))
            throw new IllegalArgumentException("Enter 1 to 256 printable characters");
        String previous = blocks.isEmpty() ? "0" : blocks.get(blocks.size() - 1).hash();
        Block block = Block.mine(blocks.size(), System.currentTimeMillis(), previous, data, target);
        blocks.add(block);
        return block;
    }

    public List<Block> snapshot() {
        return List.copyOf(blocks);
    }

    public Optional<String> validate(List<Block> candidate) {
        if (candidate.isEmpty()) return Optional.of("Missing genesis block");
        String previous = "0";
        for (int i = 0; i < candidate.size(); i++) {
            Block b = candidate.get(i);
            String label = "Block " + i + " - ";
            if (b.index() != i) return Optional.of(label + "wrong index");
            if (!previous.equals(b.previousHash())) return Optional.of(label + "broken link");
            if (b.data() == null || !b.calculateHash().equals(b.hash()))
                return Optional.of(label + "hash mismatch");
            if (!b.hash().startsWith(target)) return Optional.of(label + "insufficient proof of work");
            previous = b.hash();
        }
        return Optional.empty();
    }
}
