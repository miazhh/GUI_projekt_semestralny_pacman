import java.io.Serializable;

public class HighScoreEntry implements Serializable, Comparable<HighScoreEntry> {
    private static final long serialVersionUID = 1L;

    private final String nick;
    private final int score;

    public HighScoreEntry(String nick, int score) {
        this.nick = nick;
        this.score = score;
    }

    @Override
    public int compareTo(HighScoreEntry other) {
        return Integer.compare(other.score, this.score);
    }

    @Override
    public String toString() {
        return nick + " – " + score;
    }
}
