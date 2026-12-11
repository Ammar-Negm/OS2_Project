package os.pkg2_project;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class ProcessingManager {

    private final Path directory;
    private final boolean includeSubdirs;
    private final StatsListener listener;
    private final long delayMs;

    private boolean started = false;
    private Thread managerThread;
    private volatile ExecutorService pool;

    public ProcessingManager(Path directory, boolean includeSubdirs, StatsListener listener) {
        this(directory, includeSubdirs, listener, 50);
    }

    public ProcessingManager(Path directory, boolean includeSubdirs, StatsListener listener, long delayMs) {
        this.directory = directory;
        this.includeSubdirs = includeSubdirs;
        this.listener = listener;
        this.delayMs = delayMs < 0 ? 0 : delayMs;
    }

    public synchronized void start() {
        if (started) {
            return;
        }
        if (directory == null || !Files.isDirectory(directory)) {
            if (listener != null) {
                listener.onError("Invalid directory: " + directory);
            }
            return;
        }

        started = true;
        managerThread = new Thread(() -> processFiles());
        managerThread.start();
    }

    public synchronized void stop() {
        if (managerThread != null) {
            managerThread.interrupt();
        }
        if (pool != null) {
            pool.shutdownNow();
        }
    }

    private void processFiles() {
        BlockingQueue<Path> queue = new LinkedBlockingQueue<>();
        AtomicBoolean scanDone = new AtomicBoolean(false);
        DirectoryStats dirStats = new DirectoryStats();

        int cores = Runtime.getRuntime().availableProcessors();
        pool = Executors.newFixedThreadPool(cores);

        for (int i = 0; i < cores; i++) {
            pool.submit(new Worker(queue, scanDone, dirStats, listener, delayMs));
        }

        // scan directory and push files to the queue as they are found
        try {
            FileScanner scanner = new FileScanner(directory, includeSubdirs);
            scanner.scan(path -> {
                if (!Thread.currentThread().isInterrupted()) {
                    // notify first, so the GUI always sees a file before its result
                    if (listener != null) {
                        listener.onFileDiscovered(path.getFileName().toString());
                    }
                    queue.offer(path);
                }
            });
        } catch (Exception e) {
            if (listener != null) {
                listener.onError("Scan error: " + e.getMessage());
            }
        } finally {
            scanDone.set(true);
        }

        pool.shutdown();
        try {
            pool.awaitTermination(1, TimeUnit.HOURS);
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }

        if (listener != null) {
            listener.onAllDone(dirStats.snapshot());
        }
    }

    public static void main(String[] args) {
        Path dir = args.length > 0 ? Path.of(args[0]) : Path.of("D:\\test_folder");

        ProcessingManager manager = new ProcessingManager(dir, true, new StatsListener() {
            @Override
            public void onFileDiscovered(String fileName) {
                System.out.println("Found: " + fileName);
            }

            @Override
            public void onFileDone(FileStats fs, DirectoryStats.Snapshot snap) {
                System.out.println(Thread.currentThread().getName() + " -> " + fs.getFileName()
                        + " | words: " + fs.getWords()
                        + ", is: " + fs.getIsCount()
                        + ", are: " + fs.getAreCount()
                        + ", you: " + fs.getYouCount()
                        + ", longest: " + fs.getLongest()
                        + ", shortest: " + fs.getShortest());
            }

            @Override
            public void onAllDone(DirectoryStats.Snapshot finalSnap) {
                System.out.println("--- Done ---");
                System.out.println("Files: " + finalSnap.getFilesProcessed());
                System.out.println("Total words: " + finalSnap.getTotalWords());
                System.out.println("Longest: " + finalSnap.getLongestWord());
                System.out.println("Shortest: " + finalSnap.getShortestWord());
            }

            @Override
            public void onError(String message) {
                System.err.println("Error: " + message);
            }
        });

        manager.start();
    }
}