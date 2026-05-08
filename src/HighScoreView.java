import javax.swing.*;
import java.awt.*;
import java.util.List;

public class HighScoreView extends JFrame {
    public HighScoreView() {
        setTitle("High Scores");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(300, 400);
        setLocationRelativeTo(null);

        HighScoreManager hsm = new HighScoreManager();
        List<HighScoreEntry> highs = hsm.getHighScores();

        DefaultListModel<HighScoreEntry> model = new DefaultListModel<>();
        for (HighScoreEntry entry : highs) {
            model.addElement(entry);
        }

        JList<HighScoreEntry> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFont(new Font("Monospaced", Font.PLAIN, 14));

        add(new JScrollPane(list), BorderLayout.CENTER);
        setVisible(true);
    }
}
