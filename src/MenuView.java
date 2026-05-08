import javax.swing.*;
import java.awt.*;

public class MenuView extends JFrame {
    JButton newGameButton = new JButton("New Game");
    JButton highScoresButton = new JButton("High Scores");
    JButton exitButton = new JButton("Exit");

    public MenuView(MenuModel model) {
        setTitle("Main Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(300, 250);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(3, 1, 15, 15));
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        customizeButton(newGameButton);
        customizeButton(highScoresButton);
        customizeButton(exitButton);

        panel.add(newGameButton);
        panel.add(highScoresButton);
        panel.add(exitButton);

        add(panel);
        setVisible(true);
    }

    private void customizeButton(JButton button) {
        button.setBackground(Color.YELLOW);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(200, 40));
    }
}