package blocktrace;

import java.util.List;

public class BlockchainTest {
    static void check(boolean result, String name) {
        if (!result) throw new AssertionError(name);
        System.out.println("PASS " + name);
    }

    public static void main(String[] args) {
        Blockchain chain = new Blockchain(2);
        Block a = chain.snapshot().get(0);
        check(a.previousHash().equals("0") && chain.validate(chain.snapshot()).isEmpty(), "genesis");
        Block b = chain.append("Delhi | दिल्ली");
        check(b.previousHash().equals(a.hash()) && b.hash().startsWith("00")
                && chain.validate(chain.snapshot()).isEmpty(), "linked proof of work");
        check(chain.validate(List.of()).isPresent(), "empty chain rejected");
        Block edited = new Block(0, a.timestamp(), "0", "Edited", a.nonce(), a.hash());
        check(chain.validate(List.of(edited,b)).orElseThrow().contains("hash mismatch"), "genesis edit");
        Block orphan = Block.mine(1, 1, "0", "Alternate", "00");
        check(chain.validate(List.of(a,orphan)).orElseThrow().contains("broken link"), "wrong parent");
        Block changed = new Block(1, b.timestamp(), a.hash(), b.data(), b.nonce()+1, b.hash());
        check(chain.validate(List.of(a,changed)).orElseThrow().contains("hash mismatch"), "nonce edit");
        long nonce = 0;
        String hash;
        do {
            hash = Block.digest(0, 1, "0", nonce++, "Genesis");
        } while (hash.startsWith("00"));
        check(chain.validate(List.of(new Block(0,1,"0","Genesis",nonce-1,hash)))
                .orElseThrow().contains("insufficient"), "unmined hash rejected");
        for (int level : new int[]{0,6}) {
            try {
                new Blockchain(level);
                throw new AssertionError("bad difficulty");
            } catch (IllegalArgumentException expected) { check(true, "reject difficulty " + level); }
        }
        check(chain.validate(chain.snapshot()).isEmpty(), "original chain intact");
    }
}
