
package os.pkg2_project;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class WordAnalyzer {
    public static FileStats analyze(Path file) throws IOException {

        // Read file
        String content = Files.readString(file, StandardCharsets.UTF_8);
        // Split the content into words
        String[] wordsArray = content.split("\\s+");

        int wordsCount = 0;
        int isCount = 0;
        int areCount = 0;
        int youCount = 0;

        String longest = "";
        String shortest = "";

        // Analyzing each word
        for (String word : wordsArray) {
            // Remove punctuation from the beginning and end
            word = word.replaceAll("^[\\p{Punct}]+|[\\p{Punct}]+$", "");
            if (word.isEmpty()) {
                continue;
            }
            //total 
            wordsCount++;

            String lowerWord = word.toLowerCase(Locale.ROOT);

            if (lowerWord.equals("is")) {
                isCount++;
            }
            if (lowerWord.equals("are")) {
                areCount++;
            }
            if (lowerWord.equals("you")) {
                youCount++;
            }
            if (longest.isEmpty() || word.length() > longest.length()) {
                longest = word;
            }
            if (shortest.isEmpty() || word.length() < shortest.length()) {
                shortest = word;
            }
        }

        //result object
        return new FileStats(
                file.getFileName().toString(),
                wordsCount,
                isCount,
                areCount,
                youCount,
                longest,
                shortest
        );
    }
}
