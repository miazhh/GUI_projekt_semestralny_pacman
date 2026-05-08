import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class GameController {
    private final GameModel model;
    private final GameView view;

    private int pacmanRow = 1;
    private int pacmanCol = 1;
    private Direction direction = Direction.RIGHT;

    private int score = 0;

    private boolean invincible = false;
    private boolean speedBoost = false;
    private boolean slowGhosts = false;
    private int scoreMultiplier = 1;

    public GameController(int width, int height) {
        model = new GameModel(width, height);
        view = new GameView(model, this);

        model.setCell(pacmanRow, pacmanCol, CellType.PACMAN);

        int minSide = Math.min(width, height);
        int numGhosts = (minSide / 10) + 1;

        for (int i = 0; i < numGhosts; i++) {
            Ghost.createAndPlace(model, this::refreshGameView, view, this);
        }

        new Thread(() -> {
            while (true) {
                int newRow = pacmanRow;
                int newCol = pacmanCol;

                switch (direction) {
                    case UP    -> newRow--;
                    case DOWN  -> newRow++;
                    case LEFT  -> newCol--;
                    case RIGHT -> newCol++;
                }

                if (newRow >= 0 && newRow < model.getHeight() &&
                        newCol >= 0 && newCol < model.getWidth()) {

                    CellType next = model.getCell(newRow, newCol);

                    if (next != CellType.WALL) {
                        if (next == CellType.DOT) {
                            score += 1 * scoreMultiplier;
                            view.setScore(score);
                        }else if (next == CellType.GHOST) {
                            if (!invincible) {
                                view.decreaseLives();
                                model.setCell(pacmanRow, pacmanCol, CellType.EMPTY);
                                pacmanRow = 1;
                                pacmanCol = 1;
                                model.setCell(pacmanRow, pacmanCol, CellType.PACMAN);

                                if (view.getLives() <= 0) {
                                    SwingUtilities.invokeLater(() -> {
                                        String nick = JOptionPane.showInputDialog(
                                                view,
                                                "Game Over!\nTwój wynik: " + score + "\nPodaj nick do rankingu:",
                                                "Zapisz wynik",
                                                JOptionPane.QUESTION_MESSAGE
                                        );
                                        if (nick != null && !nick.trim().isEmpty()) {
                                            HighScoreManager hsm = new HighScoreManager();
                                            hsm.addEntry(nick.trim(), score);
                                            new HighScoreView();
                                        }
                                        view.dispose();
                                        System.exit(0);
                                    });
                                    break;
                                }
                                view.refresh();
                                try {
                                    Thread.sleep(300);
                                } catch (InterruptedException e) {
                                    break;
                                }
                                continue;
                            } else {
                                model.setCell(pacmanRow, pacmanCol, CellType.EMPTY);
                                pacmanRow = newRow;
                                pacmanCol = newCol;
                                model.setCell(pacmanRow, pacmanCol, CellType.PACMAN);

                                view.refresh();
                                int delay = speedBoost ? 150 : 300;
                                try {
                                    Thread.sleep(delay);
                                } catch (InterruptedException e) {
                                    break;
                                }
                                continue;
                            }
                        }
                        else if (next == CellType.POWERUP_EXTRA_LIFE) {
                            view.increaseLives();
                            model.setCell(newRow, newCol, CellType.EMPTY);
                        }
                        else if (next == CellType.POWERUP_SPEED) {
                            if (!speedBoost) {
                                activateSpeedBoost();
                            }
                            model.setCell(newRow, newCol, CellType.EMPTY);
                        }
                        else if (next == CellType.POWERUP_SLOW_GHOSTS) {
                            if (!slowGhosts) {
                                activateSlowGhosts();
                            }
                            model.setCell(newRow, newCol, CellType.EMPTY);
                        }
                        else if (next == CellType.POWERUP_INVINCIBLE) {
                            if (!invincible) {
                                activateInvincible();
                            }
                            model.setCell(newRow, newCol, CellType.EMPTY);
                        }
                        else if (next == CellType.POWERUP_DOUBLE_SCORE) {
                            if (scoreMultiplier == 1) {
                                activateDoubleScore();
                            }
                            model.setCell(newRow, newCol, CellType.EMPTY);
                        }

                        if (next != CellType.WALL && next != CellType.GHOST) {
                            model.setCell(pacmanRow, pacmanCol, CellType.EMPTY);
                            pacmanRow = newRow;
                            pacmanCol = newCol;
                            model.setCell(pacmanRow, pacmanCol, CellType.PACMAN);

                            if (next == CellType.DOT) {
                                boolean anyDotLeft = false;
                                for (int i = 0; i < model.getHeight(); i++) {
                                    for (int j = 0; j < model.getWidth(); j++) {
                                        if (model.getCell(i, j) == CellType.DOT) {
                                            anyDotLeft = true;
                                            break;
                                        }
                                    }
                                    if (anyDotLeft) break;
                                }
                                if (!anyDotLeft) {
                                    SwingUtilities.invokeLater(() -> {
                                        String nick = JOptionPane.showInputDialog(
                                                view,
                                                "You Win!\nTwój wynik: " + score + "\nPodaj nick do rankingu:",
                                                "Zapisz wynik",
                                                JOptionPane.QUESTION_MESSAGE
                                        );
                                        if (nick != null && !nick.trim().isEmpty()) {
                                            HighScoreManager hsm = new HighScoreManager();
                                            hsm.addEntry(nick.trim(), score);
                                            new HighScoreView();
                                        }
                                        view.dispose();
                                        System.exit(0);
                                    });
                                    break;
                                }
                            }
                        }
                    }
                }

                view.refresh();
                int baseDelay = 300;
                int delay = speedBoost ? (baseDelay / 2) : baseDelay;
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }).start();
    }
    public void setDirection(Direction newDirection) {
        int newRow = pacmanRow;
        int newCol = pacmanCol;

        switch (newDirection) {
            case UP    -> newRow--;
            case DOWN  -> newRow++;
            case LEFT  -> newCol--;
            case RIGHT -> newCol++;
        }

        if (newRow >= 0 && newRow < model.getHeight() &&
                newCol >= 0 && newCol < model.getWidth() &&
                model.getCell(newRow, newCol) != CellType.WALL) {
            direction = newDirection;
        }
    }

    public void refreshGameView() {
        view.refresh();
    }

    public Direction getDirection() {
        return direction;
    }

    public void ghostCollision() {
        if (invincible) {
            return;
        }

        view.decreaseLives();
        model.setCell(pacmanRow, pacmanCol, CellType.EMPTY);
        pacmanRow = 1;
        pacmanCol = 1;
        model.setCell(pacmanRow, pacmanCol, CellType.PACMAN);

        if (view.getLives() <= 0) {
            SwingUtilities.invokeLater(() -> {
                String nick = JOptionPane.showInputDialog(
                        view,
                        "Game Over!\nTwój wynik: " + score + "\nPodaj nick do rankingu:",
                        "Zapisz wynik",
                        JOptionPane.QUESTION_MESSAGE
                );
                if (nick != null && !nick.trim().isEmpty()) {
                    HighScoreManager hsm = new HighScoreManager();
                    hsm.addEntry(nick.trim(), score);
                    new HighScoreView();
                }
                view.dispose();
                System.exit(0);
            });
        } else {
            view.refresh();
        }
    }

    private void activateSpeedBoost() {
        speedBoost = true;
        new Thread(() -> {
            try {
                Thread.sleep(5_000);
            } catch (InterruptedException ignored) { }
            speedBoost = false;
        }).start();
    }

    private void activateSlowGhosts() {
        slowGhosts = true;
        new Thread(() -> {
            try {
                Thread.sleep(5_000);
            } catch (InterruptedException ignored) { }
            slowGhosts = false;
        }).start();
    }

    private void activateInvincible() {
        invincible = true;
        new Thread(() -> {
            try {
                Thread.sleep(5_000);
            } catch (InterruptedException ignored) { }
            invincible = false;
        }).start();
    }

    private void activateDoubleScore() {
        scoreMultiplier = 2;
        new Thread(() -> {
            try {
                Thread.sleep(10_000);
            } catch (InterruptedException ignored) { }
            scoreMultiplier = 1;
        }).start();
    }

    public GameModel getModel() {
        return model;
    }

    public boolean isSlowGhosts() {
        return slowGhosts;
    }
}
