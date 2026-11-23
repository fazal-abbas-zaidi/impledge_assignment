# Word Composition Problem (Longest Compounded Words)

## Problem
Given a file of words (one per line, lowercase), find the **longest** and **second longest compounded word**, i.e. words that can be built by concatenating two or more other (shorter) words from the same file. The program also prints the time taken to process each file.

## How to Run
Requires Java 11 or later.

```bash
javac CompoundedWord.java
java CompoundedWord Input_01.txt Input_02.txt
```

If no arguments are given, it looks for `Input_01.txt` and `Input_02.txt` in the current directory. For each file it prints the total unique words, the longest compounded word, the second longest compounded word, and the time taken in milliseconds.

## Approach
1. **Read and clean:** every line is trimmed, blank lines are skipped, and duplicates are dropped using a `HashSet`.
2. **Sort by length, descending:** words are ordered longest first.
3. **Check each word with dynamic programming:** a word is tested to see whether it can be split into smaller words from the file.
4. **Stop early:** because words are checked longest first, the **first two compounded words found are the answer**. The loop exits immediately instead of testing all 100,000+ words.

## Data Structure Choices and Why

**HashSet (de-duplication).** Duplicates would only cause repeated work, and a `HashSet` removes them in O(1) average time per word while the file is read.

**Trie (dictionary lookup).** The core operation is "is this piece of the word a valid word?", asked many times per candidate. A naive solution calls `substring()` and `HashSet.contains()` for every possible split, which allocates a new `String` and hashes it (O(length) each time), giving roughly O(L²) lookups of O(L) cost per word. A trie improves on this in two ways:
- **No allocation:** we walk the characters of the word in place, one step per character, instead of creating substrings.
- **Early termination:** as soon as the current prefix does not exist in the trie, we stop scanning from that start position. Most start positions die after 2 to 3 characters, so we avoid trying every possible end position.

The trie is stored as flat arrays (`next[node * 26 + letter]` and an `end[]` flag array) rather than node objects. This avoids object overhead and pointer chasing, and it is cache-friendly, which matters at 100,000+ words.

**Boolean DP array (per word).** `dp[i]` is true if the first `i` characters can be formed from smaller words. It is filled left to right in one pass, so every sub-problem is solved once. This avoids the exponential blowup of plain recursion and the deep call stacks of recursive memoization. The word itself is explicitly excluded as a match so a word can never "compose" itself.

**Sorting by length (greedy ordering).** Sorting costs O(N log N) once, but it turns the problem from "check every word, keep the best two" into "check until two hits are found". In the best case only a handful of words are ever examined.

## Complexity
- Reading and building the trie: O(total characters in the file).
- Sorting: O(N log N).
- Checking one word of length L: O(L x average match depth), which is close to O(L) in practice because most trie walks end within a few characters.
- Overall: the early exit means the DP runs only on the longest words until two compounded ones are found. The worst case, where few words are compounded, is bounded by the sum of those checks.

## Design Decisions and Trade-offs
- **Memory vs. speed:** the flat trie uses 26 ints per node, so it uses more memory than a `HashSet` alone but gives faster lookups. A `HashMap`-based or compressed trie could be used if memory were tighter.
- **Input assumption:** words are lowercase `a-z` only, as the problem states. Other characters would index outside the trie array.
- **Ties:** if two compounded words have the same length, the one that comes first in sorted order is chosen, since the problem does not define tie-breaking.
- **Timing:** measured with `System.nanoTime()` from file read to result, reported in milliseconds. Results for the tiny `Input_01.txt` are dominated by JVM startup and JIT warm-up.

## Expected Output
| File | Longest | Second Longest |
|------|---------|----------------|
| Input_01.txt | `ratcatdogcat` | `catsdogcats` |
| Input_02.txt | `ethylenediaminetetraacetates` | `electroencephalographically` |