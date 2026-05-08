import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class MyCellRenderer extends DefaultTableCellRenderer {
    private final BufferedImage[] pacmanFrames = new BufferedImage[2];
    private final BufferedImage ghostImage;
    private final BufferedImage dotImage;

    private final BufferedImage extraLifeImage;
    private final BufferedImage speedImage;
    private final BufferedImage slowGhostsImage;
    private final BufferedImage invincibleImage;
    private final BufferedImage doubleScoreImage;

    private final GameController controller;
    private int currentFrame = 0;
    private JTable table;

    private ImageIcon scaledDotIcon = null;
    private int lastDotSize = -1;

    public MyCellRenderer(GameController controller) {
        this.controller = controller;

        BufferedImage tmpPac0 = null, tmpPac1 = null, tmpGhost = null, tmpDot = null;
        BufferedImage tmpExtra = null, tmpSpeed = null, tmpSlow = null, tmpInv = null, tmpDouble = null;
        try {
            tmpPac0  = ImageIO.read(new File("src/pacman1.png"));
            tmpPac1  = ImageIO.read(new File("src/pacman2.png"));
            tmpGhost = ImageIO.read(new File("src/ghost.png"));
            tmpDot   = ImageIO.read(new File("src/dot.png"));

            tmpExtra  = ImageIO.read(new File("src/extra_life.png"));
            tmpSpeed  = ImageIO.read(new File("src/speed.png"));
            tmpSlow   = ImageIO.read(new File("src/slow_ghosts.png"));
            tmpInv    = ImageIO.read(new File("src/invincible.png"));
            tmpDouble = ImageIO.read(new File("src/double_score.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        pacmanFrames[0] = tmpPac0;
        pacmanFrames[1] = tmpPac1;
        ghostImage      = tmpGhost;
        dotImage        = tmpDot;

        extraLifeImage   = tmpExtra;
        speedImage       = tmpSpeed;
        slowGhostsImage  = tmpSlow;
        invincibleImage  = tmpInv;
        doubleScoreImage = tmpDouble;

        new Thread(() -> {
            while (true) {
                currentFrame = (currentFrame + 1) % pacmanFrames.length;
                if (table != null) {
                    SwingUtilities.invokeLater(table::repaint);
                }
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }).start();
    }

    public void setTable(JTable table) {
        this.table = table;
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value,
            boolean isSelected, boolean hasFocus,
            int row, int column) {
        JLabel label = new JLabel();
        label.setOpaque(true);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBackground(Color.BLACK);
        CellType type = (CellType) value;

        switch (type) {
            case WALL:
                label.setBackground(Color.BLUE);
                break;

            case DOT:
                label.setBackground(Color.BLACK);
                int sizeDot = table.getRowHeight();
                if (scaledDotIcon == null || sizeDot != lastDotSize) {
                    Image scaled = dotImage.getScaledInstance(sizeDot, sizeDot, Image.SCALE_SMOOTH);
                    scaledDotIcon = new ImageIcon(scaled);
                    lastDotSize = sizeDot;
                }
                label.setIcon(scaledDotIcon);
                break;

            case PACMAN:
                label.setBackground(Color.BLACK);
                int sizePac = table.getRowHeight();
                BufferedImage original = pacmanFrames[currentFrame];

                Direction dir = controller.getDirection();
                Image finalPacIcon;
                if (dir == Direction.RIGHT) {
                    finalPacIcon = original.getScaledInstance(sizePac, sizePac, Image.SCALE_SMOOTH);
                }
                else if (dir == Direction.LEFT) {
                    BufferedImage flipped = flipImageHorizontally(original);
                    finalPacIcon = flipped.getScaledInstance(sizePac, sizePac, Image.SCALE_SMOOTH);
                }
                else if (dir == Direction.UP) {
                    BufferedImage rotatedUp = rotateBufferedImage(original, -90);
                    finalPacIcon = rotatedUp.getScaledInstance(sizePac, sizePac, Image.SCALE_SMOOTH);
                }
                else {
                    BufferedImage rotatedDown = rotateBufferedImage(original, 90);
                    finalPacIcon = rotatedDown.getScaledInstance(sizePac, sizePac, Image.SCALE_SMOOTH);
                }
                label.setIcon(new ImageIcon(finalPacIcon));
                break;

            case GHOST:
                label.setBackground(Color.BLACK);
                int sizeG = table.getRowHeight();
                Image scaledG = ghostImage.getScaledInstance(sizeG, sizeG, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledG));
                break;

            case POWERUP_EXTRA_LIFE:
                label.setBackground(Color.BLACK);
                Image scaledEL = extraLifeImage.getScaledInstance(
                        table.getRowHeight(), table.getRowHeight(), Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledEL));
                break;

            case POWERUP_SPEED:
                label.setBackground(Color.BLACK);
                Image scaledSP = speedImage.getScaledInstance(
                        table.getRowHeight(), table.getRowHeight(), Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledSP));
                break;

            case POWERUP_SLOW_GHOSTS:
                label.setBackground(Color.BLACK);
                Image scaledSL = slowGhostsImage.getScaledInstance(
                        table.getRowHeight(), table.getRowHeight(), Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledSL));
                break;

            case POWERUP_INVINCIBLE:
                label.setBackground(Color.BLACK);
                Image scaledIN = invincibleImage.getScaledInstance(
                        table.getRowHeight(), table.getRowHeight(), Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledIN));
                break;

            case POWERUP_DOUBLE_SCORE:
                label.setBackground(Color.BLACK);
                Image scaledDS = doubleScoreImage.getScaledInstance(
                        table.getRowHeight(), table.getRowHeight(), Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledDS));
                break;

            default:
                label.setBackground(Color.BLACK);
                break;
        }

        return label;
    }

    private BufferedImage rotateBufferedImage(BufferedImage img, double angle) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage rotated = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = rotated.createGraphics();
        g2d.translate(w / 2.0, h / 2.0);
        g2d.rotate(Math.toRadians(angle));
        g2d.translate(-w / 2.0, -h / 2.0);
        g2d.drawImage(img, 0, 0, null);
        g2d.dispose();
        return rotated;
    }

    private BufferedImage flipImageHorizontally(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage flipped = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = flipped.createGraphics();
        g.drawImage(img, 0, 0, w, h, w, 0, 0, h, null);
        g.dispose();
        return flipped;
    }
}
