package asteroids;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Mohamed Farah Mohamed
 * December 8, 2026
 *
 * Saves and loads the best score in a text file, so it is kept
 * after the game is closed.
 */
public class HighScoreFile {
    // The file that holds the best score
    private final Path file;

    /**
     * Creates a high score file with the given name.
     *
     * @param fileName the name of the text file
     */
    public HighScoreFile(String fileName) {
        file = Paths.get(fileName);
    }

    /**
     * Reads the best score from the file.
     *
     * @return the saved score, or 0 if there is no saved score yet
     */
    public int load() {
        try {
            String text = Files.readString(file).trim();
            return Integer.parseInt(text);
        } catch (IOException | NumberFormatException e) {
            // No file yet, or the file is broken: start from 0
            return 0;
        }
    }

    /**
     * Writes a score to the file, replacing the old one.
     *
     * @param score the score to save
     */
    public void save(int score) {
        try {
            Files.writeString(file, String.valueOf(score));
        } catch (IOException e) {
            // Could not save: the game keeps running without it
        }
    }
}