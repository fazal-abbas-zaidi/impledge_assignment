# Longest Compounded Words :-

Finds the 2 longest words in a file that can be made by combining two or more smaller words from the same file. It also displays the process time of each file took.

## Run :-

Needs Java 11+.

    javac CompoundedWord.java
    java CompoundedWord Input_01.txt Input_02.txt

With no arguments it looks for Input_01.txt and Input_02.txt in the current folder.

## How it works :-

I read the words into a HashSet to drop duplicates, then sort them longest 1st. For each word I run a DP check (dp[i] is right if the first i letters can be built from smaller words). Since we go longest first, the first two hits are the answer, so it stops there and avoid checking the reamining words once two matches are found.

For the lookups I used a trie stored in flat arrays instead of substring() and HashSet, because that makes a new string on every check and the trie just checks characters directly. It also stops early when a prefix is not in the trie. The word itself is skipped so it can not match itself.

It only works for lowercase a-z, like the problem says. If two words have the same length, whichever comes first after sorting selected. The timing for Input_01 is mostly JVM startup since the file is so small.

## Output :-

Input_01.txt: ratcatdogcat, catsdogcats
Input_02.txt: ethylenediaminetetraacetates, electroencephalographically