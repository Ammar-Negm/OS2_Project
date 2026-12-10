
package os.pkg2_project;

public class FileStats {

    private String fileName;
    private int words;
    private int isCount;
    private int areCount;
    private int youCount;
    private String longest;
    private String shortest;

    public FileStats(String fileName, int words, int isCount, int areCount,int youCount, String longest, String shortest) {
        this.fileName = fileName;
        this.words = words;
        this.isCount = isCount;
        this.areCount = areCount;
        this.youCount = youCount;
        this.longest = longest;
        this.shortest = shortest;
    }

    public String getFileName() {
        return fileName;
    }

    public int getWords() {
        return words;
    }

    public int getIsCount() {
        return isCount;
    }

    public int getAreCount() {
        return areCount;
    }

    public int getYouCount() {
        return youCount;
    }

    public String getLongest() {
        return longest;
    }

    public String getShortest() {
        return shortest;
    }
}
