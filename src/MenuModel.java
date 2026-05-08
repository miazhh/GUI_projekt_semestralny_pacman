import javax.swing.*;

public class MenuModel {
    public void startNewGame(int width, int height) {
        new GameController(width, height);
    }

    public void showHighScores() {
        SwingUtilities.invokeLater(() -> new HighScoreView());
    }
}
