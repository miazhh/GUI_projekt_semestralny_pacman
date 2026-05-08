import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class GameView extends JFrame {
    private final GameTableModel tableModel;
    private final JLabel scoreLabel;
    private final JLabel timeLabel;
    private final JLabel livesLabel;

    public GameView(GameModel model, GameController controller) {
        setTitle("Game");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        int cellSize = 8;
        int maxLen = Math.max(model.getWidth(), model.getHeight());
        if (maxLen <= 50) cellSize = 16;
        if (maxLen <= 25) cellSize = 32;
        if (model.getWidth() > 50 && model.getHeight() < 50) cellSize = 12;

        tableModel = new GameTableModel(model);
        JTable table = new JTable(tableModel);
        table.setTableHeader(null);
        table.setCellSelectionEnabled(false);

        table.setRowHeight(cellSize);
        for (int i = 0; i < table.getColumnCount(); i++) {
            TableColumn col = table.getColumnModel().getColumn(i);
            col.setMinWidth(cellSize);
            col.setMaxWidth(cellSize);
            col.setPreferredWidth(cellSize);
        }

        MyCellRenderer renderer = new MyCellRenderer(controller);
        renderer.setTable(table);
        table.setDefaultRenderer(Object.class, renderer);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP    -> controller.setDirection(Direction.UP);
                    case KeyEvent.VK_DOWN  -> controller.setDirection(Direction.DOWN);
                    case KeyEvent.VK_LEFT  -> controller.setDirection(Direction.LEFT);
                    case KeyEvent.VK_RIGHT -> controller.setDirection(Direction.RIGHT);
                }
            }
        });

        setFocusable(true);
        add(table, BorderLayout.CENTER);

        JPanel infoPanel = new JPanel(new GridLayout(1, 3));
        scoreLabel = new JLabel("0");
        timeLabel  = new JLabel("0s");
        livesLabel = new JLabel("3");
        infoPanel.add(scoreLabel);
        infoPanel.add(timeLabel);
        infoPanel.add(livesLabel);
        add(infoPanel, BorderLayout.SOUTH);

        long startTime = System.currentTimeMillis();
        new Thread(() -> {
            while (true) {
                long elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000;
                SwingUtilities.invokeLater(() -> timeLabel.setText(elapsedSeconds + "s"));
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }).start();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void refresh() {
        tableModel.fireTableDataChanged();
    }

    public void setScore(int score) {
        scoreLabel.setText(String.valueOf(score));
    }

    public void decreaseLives() {
        int currLives = Integer.parseInt(livesLabel.getText());
        currLives--;
        livesLabel.setText(String.valueOf(currLives));
    }

    public void increaseLives() {
        int currLives = Integer.parseInt(livesLabel.getText());
        currLives++;
        livesLabel.setText(String.valueOf(currLives));
    }

    public int getLives() {
        return Integer.parseInt(livesLabel.getText());
    }
}
