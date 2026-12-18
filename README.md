# BlockTrace

A Java 17 proof-of-work blockchain that tracks a shipment from packing to delivery. Open [the sample explorer](docs/index.html) locally in Chrome or Edge after downloading this repo. Change **Departed Delhi** to **Departed Mumbai**. Block 2 fails verification because the new event produces a different SHA-256 digest. Reset events to recover the original chain.

## Run locally

Use a JDK 17 or newer from the repository root. No external Java libraries are required.

```sh
javac -encoding UTF-8 --release 17 -d out src/blocktrace/*.java test/blocktrace/*.java
java -cp out blocktrace.BlockchainTest
java -cp out blocktrace.Main
```

Open `report.html` in a browser or read `chain.json`. Each run replaces both generated files. To supply your own events, put the difficulty first and quote each event.

```sh
java -cp out blocktrace.Main 4 "Build compiled" "Tests passed" "Release tagged"
```

## Follow a block through the code

1. [Blockchain](src/blocktrace/Blockchain.java) mines a genesis block with parent marker 0. Each append uses the last stored hash as its parent.
2. [Block](src/blocktrace/Block.java) encodes `index|timestamp|previousHash|nonce|data` in UTF-8. Time is Unix milliseconds. The miner starts at nonce zero and increases it until the hexadecimal digest starts with the required number of zeros.
3. The validator walks the chain once, checking position, parent link, recomputed digest and proof of work, including genesis.
4. [Main](src/blocktrace/Main.java) exports the validated snapshot. The browser independently recomputes hashes with Web Crypto. Editing a field leaves the mined values untouched.

Difficulty ranges from 1 to 5. With uniformly distributed hashes, difficulty 3 needs 4,096 attempts on average and difficulty 4 needs 65,536. Actual counts vary. Compare the same events at both settings over several runs.

## Scope

This single-process demo checks internal consistency. Someone who replaces the entire chain can mine a new history. Detecting that requires an independent trusted reference. There are no peers, wallets, signatures or network consensus. Only use fictional public data in a published sample.

## Publish the demo

After pushing to GitHub, configure Pages to deploy from the main branch and /docs folder. The sample is static. To refresh it, replace docs/index.html with a newly generated report.html and commit it.

## Credit

Inspired by [Kass, Creating Your First Blockchain with Java, Part 1](https://medium.com/programmers-blockchain/create-simple-blockchain-java-tutorial-from-scratch-6eeed3cb03fa). This implementation adds immutable records, validation of the genesis block, automated checks and a browser-based tampering experiment.
