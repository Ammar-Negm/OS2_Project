package os.pkg2_project;

import java.util.concurrent.locks.ReentrantLock;

public class DirectoryStats {

    private final ReentrantLock lock = new ReentrantLock();

    private int filesProcessed;
    private long totalWords;
    private long totalIs;
    private long totalAre;
    private long totalYou;
    private String longestWord = "";
    private String shortestWord = "";

    /** Merges one file's stats and returns the totals as they stand right after this merge. */
    public Snapshot merge(FileStats stats) {
        if (stats == null) {
            return snapshot();
        }

        lock.lock();
        try {
            filesProcessed++;
            totalWords += stats.getWords();
            totalIs += stats.getIsCount();
            totalAre += stats.getAreCount();
            totalYou += stats.getYouCount();

            String fileLongest = stats.getLongest();
            if (fileLongest != null && !fileLongest.isEmpty()
                    && (longestWord.isEmpty() || fileLongest.length() > longestWord.length())) {
                longestWord = fileLongest;
            }

            String fileShortest = stats.getShortest();
            if (fileShortest != null && !fileShortest.isEmpty()
                    && (shortestWord.isEmpty() || fileShortest.length() < shortestWord.length())) {
                shortestWord = fileShortest;
            }

            return new Snapshot(filesProcessed, totalWords, totalIs, totalAre,
                    totalYou, longestWord, shortestWord);
        } finally {
            lock.unlock();
        }
    }

    public Snapshot snapshot() {
        lock.lock();
        try {
            return new Snapshot(filesProcessed, totalWords, totalIs, totalAre,
                    totalYou, longestWord, shortestWord);
        } finally {
            lock.unlock();
        }
    }

    public void reset() {
        lock.lock();
        try {
            filesProcessed = 0;
            totalWords = 0;
            totalIs = 0;
            totalAre = 0;
            totalYou = 0;
            longestWord = "";
            shortestWord = "";
        } finally {
            lock.unlock();
        }
    }

    public static final class Snapshot {

        private final int filesProcessed;
        private final long totalWords;
        private final long totalIs;
        private final long totalAre;
        private final long totalYou;
        private final String longestWord;
        private final String shortestWord;

        private Snapshot(int filesProcessed, long totalWords, long totalIs,
                long totalAre, long totalYou, String longestWord, String shortestWord) {
            this.filesProcessed = filesProcessed;
            this.totalWords = totalWords;
            this.totalIs = totalIs;
            this.totalAre = totalAre;
            this.totalYou = totalYou;
            this.longestWord = longestWord;
            this.shortestWord = shortestWord;
        }

        public int getFilesProcessed() {
            return filesProcessed;
        }

        public long getTotalWords() {
            return totalWords;
        }

        public long getTotalIs() {
            return totalIs;
        }

        public long getTotalAre() {
            return totalAre;
        }

        public long getTotalYou() {
            return totalYou;
        }

        public String getLongestWord() {
            return longestWord;
        }

        public String getShortestWord() {
            return shortestWord;
        }

        @Override
        public String toString() {
            return "files=" + filesProcessed
                    + ", words=" + totalWords
                    + ", is=" + totalIs
                    + ", are=" + totalAre
                    + ", you=" + totalYou
                    + ", longest=" + longestWord
                    + ", shortest=" + shortestWord;
        }
    }
}