package os.pkg2_project;

public interface StatsListener {
    void onFileDiscovered(String fileName);
    void onFileDone(FileStats fileStats, DirectoryStats.Snapshot dirSnapshot);
    void onAllDone(DirectoryStats.Snapshot finalSnapshot);
    void onError(String message);
}