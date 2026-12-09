/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package os.pkg2_project;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Finds the text files that must be analysed.
 *
 * Responsibilities (Project #2: Word statistics):
 *  - Take a directory as input.
 *  - Collect every text file inside it.
 *  - Optionally search the sub-directories too ("Include subdirectories").
 *  - Optionally report each file the moment it is found, so the GUI can
 *    display the file names while scanning is still in progress.
 *
 * This class does NOT read file contents and does NOT touch the GUI.
 * It only returns {@link Path} objects; the thread manager hands them to the
 * word analyzer workers.
 */
public class FileScanner {

    /** File extensions that are treated as text files (lower case). */
    private static final String[] TEXT_EXTENSIONS = {".txt", ".text"};

    private final Path directory;
    private final boolean includeSubdirectories;

    /**
     * @param directory             the directory chosen by the user
     * @param includeSubdirectories true if sub-directories must be searched too
     * @throws IllegalArgumentException if the path is not an existing directory
     */
    public FileScanner(Path directory, boolean includeSubdirectories) {
        if (directory == null || !Files.isDirectory(directory)) {
            throw new IllegalArgumentException("Not a valid directory: " + directory);
        }
        this.directory = directory;
        this.includeSubdirectories = includeSubdirectories;
    }

    /**
     * Scans the directory and returns all text files found (sorted by path).
     * Blocks until the whole scan is finished.
     */
    public List<Path> scan() throws IOException {
        List<Path> result = new ArrayList<>();
        scan(result::add);
        result.sort(Comparator.comparing(Path::toString, String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    /**
     * Scans the directory and calls {@code onFileFound} for every text file
     * as soon as it is discovered. Useful for showing files in the GUI
     * while the scan is still running (call it from a background thread
     * and update the GUI through SwingUtilities.invokeLater / SwingWorker).
     *
     * @param onFileFound callback that receives each text file path
     */
    public void scan(Consumer<Path> onFileFound) throws IOException {
        int maxDepth = includeSubdirectories ? Integer.MAX_VALUE : 1;

        FileVisitor<Path> visitor = new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (attrs.isRegularFile() && isTextFile(file) && Files.isReadable(file)) {
                    onFileFound.accept(file);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                // Unreadable file/folder (permissions, ...): skip it, keep scanning.
                return FileVisitResult.CONTINUE;
            }
        };

        // Do not follow symbolic links, to avoid infinite loops.
        Files.walkFileTree(directory, EnumSet.noneOf(java.nio.file.FileVisitOption.class), maxDepth, visitor);
    }

    /** @return true if the file name ends with a known text extension. */
    public static boolean isTextFile(Path file) {
        Path name = file.getFileName();
        if (name == null) {
            return false;
        }
        String lower = name.toString().toLowerCase(Locale.ROOT);
        for (String ext : TEXT_EXTENSIONS) {
            if (lower.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    public Path getDirectory() {
        return directory;
    }

    public boolean isIncludeSubdirectories() {
        return includeSubdirectories;
    }

    /** Quick manual test: java FileScanner <directory> [-r] */
    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.out.println("Usage: java FileScanner <directory> [-r]");
            return;
        }
        boolean recursive = args.length > 1 && args[1].equals("-r");
        FileScanner scanner = new FileScanner(Path.of(args[0]), recursive);
        List<Path> files = scanner.scan();
        files.forEach(System.out::println);
        System.out.println("Found " + files.size() + " text file(s).");
    }
}