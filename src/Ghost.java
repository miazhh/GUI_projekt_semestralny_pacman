import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;

public class Ghost {
    private int row, col;
    private Direction direction;
    private final BufferedImage image;
    private CellType previousCell;
    private final GameController controller;
    private final Random random = new Random();

    private long lastPowerUpDropTime;

    public Ghost(int row, int col, GameController controller) {
        this.row = row;
        this.col = col;
        this.controller = controller;
        this.direction = Direction.values()[random.nextInt(4)];

        BufferedImage tmpGhost = null;
        try {
            tmpGhost = ImageIO.read(new File("src/ghost.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.image = tmpGhost;

        this.previousCell = controller.getModel().getCell(row, col);
        this.lastPowerUpDropTime = System.currentTimeMillis();
    }

    public BufferedImage getImage() {
        return image;
    }
    public int getRow() {
        return row;
    }
    public int getCol() {
        return col;
    }

    public void start(GameModel model, Runnable onMove, GameView view) {
        new Thread(() -> {
            while (true) {
                int newRow = row;
                int newCol = col;
                switch (direction) {
                    case UP    -> newRow--;
                    case DOWN  -> newRow++;
                    case LEFT  -> newCol--;
                    case RIGHT -> newCol++;
                }

                if (newRow >= 0 && newRow < model.getHeight() &&
                        newCol >= 0 && newCol < model.getWidth()) {

                    CellType next = model.getCell(newRow, newCol);
                    if (next == CellType.WALL || next == CellType.GHOST) {
                        direction = Direction.values()[random.nextInt(4)];
                    }
                    else if (next == CellType.PACMAN) {
                        controller.ghostCollision();
                    }
                    else {
                        synchronized (model) {
                            model.setCell(row, col, previousCell);
                        }
                        previousCell = model.getCell(newRow, newCol);
                        row = newRow;
                        col = newCol;
                        synchronized (model) {
                            model.setCell(row, col, CellType.GHOST);
                        }
                    }
                } else {
                    direction = Direction.values()[random.nextInt(4)];
                }

                onMove.run();

                try {
                    long sleepTime = controller.isSlowGhosts() ? 600 : 400;
                    Thread.sleep(sleepTime);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }, "Ghost-Move-Thread").start();

        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    break;
                }

                if (Math.random() < 0.25) {
                    CellType[] powerups = {
                            CellType.POWERUP_EXTRA_LIFE,
                            CellType.POWERUP_SPEED,
                            CellType.POWERUP_SLOW_GHOSTS,
                            CellType.POWERUP_INVINCIBLE,
                            CellType.POWERUP_DOUBLE_SCORE
                    };
                    CellType chosen = powerups[random.nextInt(powerups.length)];

                    synchronized (model) {
                        if (model.getCell(row, col) == CellType.GHOST) {
                            model.setCell(row, col, chosen);
                            previousCell = chosen;

                            int dropRow = row;
                            int dropCol = col;
                            CellType dropType = chosen;
                            new Thread(() -> {
                                try {
                                    Thread.sleep(3000);
                                } catch (InterruptedException ignored) { }
                                synchronized (model) {
                                    if (model.getCell(dropRow, dropCol) == dropType) {
                                        model.setCell(dropRow, dropCol, CellType.EMPTY);
                                        onMove.run();
                                    }
                                }
                            }, "Ghost-Drop-Removal-Thread").start();
                        }
                    }
                }
            }
        }, "Ghost-Drop-Thread").start();
    }

    public static Ghost createAndPlace(GameModel model, Runnable onMove, GameView view, GameController controller) {
        int row = model.getHeight() / 2;
        int col = model.getWidth() / 2;
        Ghost ghost = new Ghost(row, col, controller);
        synchronized (model) {
            ghost.previousCell = model.getCell(row, col);
            model.setCell(row, col, CellType.GHOST);
        }
        ghost.start(model, onMove, view);
        return ghost;
    }
}
