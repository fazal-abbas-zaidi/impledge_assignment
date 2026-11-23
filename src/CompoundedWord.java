import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class CompoundedWord {

    static final class Trie {
        int[] next = new int[26 * 1024];
        boolean[] end = new boolean[1024];
        int size = 1; // node 0 is the root

        void insert(String w) {
            int node = 0;
            for (int k = 0; k < w.length(); k++) {
                int idx = node * 26 + (w.charAt(k) - 'a');
                if (next[idx] == 0) {
                    if (size == end.length) {
                        end = Arrays.copyOf(end, end.length * 2);
                        next = Arrays.copyOf(next, next.length * 2);
                    }
                    next[idx] = size++;
                }
                node = next[idx];
            }
            end[node] = true;
        }
    }

    public static void main(String[] args) throws IOException {
        String[] files = args.length > 0 ? args
                : new String[]{"input/Input_01.txt", "input/Input_02.txt"};
        for (String f : files) process(f);
    }

    static void process(String file) throws IOException {
        long start = System.nanoTime();

        Set<String> unique = new HashSet<>();
        Trie trie = new Trie();
        for (String line : Files.readAllLines(Path.of(file))) {
            String w = line.trim();
            if (!w.isEmpty() && unique.add(w)) trie.insert(w);
        }

        List<String> sorted = new ArrayList<>(unique);
        sorted.sort(Comparator.comparingInt(String::length).reversed());

        String longest = null, second = null;
        for (String word : sorted) {
            if (isCompounded(word, trie)) {
                if (longest == null) longest = word;
                else { second = word; break; }
            }
        }

        double ms = (System.nanoTime() - start) / 1_000_000.0;
        System.out.println("\nFile: " + file);
        System.out.println("Total unique words: " + unique.size());
        System.out.println("Longest compounded word: " + longest);
        System.out.println("Second longest compounded word: " + second);
        System.out.printf("Time taken: %.2f ms%n", ms);
    }

    static boolean isCompounded(String w, Trie t) {
        int n = w.length();
        boolean[] dp = new boolean[n + 1];
        dp[0] = true;
        for (int i = 0; i < n; i++) {
            if (!dp[i]) continue;
            int node = 0;
            for (int j = i; j < n; j++) {
                node = t.next[node * 26 + (w.charAt(j) - 'a')];
                if (node == 0) break;
                if (t.end[node] && !(i == 0 && j == n - 1)) {
                    if (j == n - 1) return true;
                    dp[j + 1] = true;
                }
            }
        }
        return false;
    }
}