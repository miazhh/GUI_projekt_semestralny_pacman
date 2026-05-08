import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HighScoreManager {
    private static final String FILE_NAME = "highscores.dat";
    private final List<HighScoreEntry> entries;

    public HighScoreManager() {
        List<HighScoreEntry> tempList;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            Object obj = in.readObject();
            if (obj instanceof List) {
                tempList = (List<HighScoreEntry>) obj;
            } else {
                tempList = new ArrayList<>();
            }
        } catch (IOException | ClassNotFoundException e) {
            tempList = new ArrayList<>();
        }
        entries = tempList;
    }

    public synchronized void addEntry(String nick, int score) {
        entries.add(new HighScoreEntry(nick, score));
        Collections.sort(entries);
        saveToFile();
    }

    public synchronized List<HighScoreEntry> getHighScores() {
        return new ArrayList<>(entries);
    }

    private synchronized void saveToFile() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(entries);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
