package os.pkg2_project;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class Worker implements Runnable {

    private final BlockingQueue<Path> queue;
    private final AtomicBoolean scanDone;
    private final DirectoryStats dirStats;
    private final StatsListener listener;
    private final long delayMs;

    public Worker(BlockingQueue<Path> queue, AtomicBoolean scanDone, DirectoryStats dirStats, StatsListener listener, long delayMs) {
        this.queue = queue;
        this.scanDone = scanDone;
        this.dirStats = dirStats;
        this.listener = listener;
        this.delayMs = delayMs;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            Path file;
            try {
                file = queue.poll(50, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            if (file == null) {
                if (scanDone.get() && queue.isEmpty()) {
                    break;
                }
                continue;
            }

            try {
                // analyze locally first, then merge into shared stats
                FileStats stats = WordAnalyzer.analyze(file);
                DirectoryStats.Snapshot snap = dirStats.merge(stats);

                if (listener != null) {
                    listener.onFileDone(stats, snap);
                }

                if (delayMs > 0) {
                    Thread.sleep(delayMs);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (IOException e) {
                if (listener != null) {
                    listener.onError("Failed to read " + file.getFileName() + ": " + e.getMessage());
                }
            }
        }
    }
}