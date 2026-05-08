public class GameModel {
    private final int width;
    private final int height;
    private final CellType[][] board;

    public GameModel(int width, int height) {
        this.width = width;
        this.height = height;
        board = new CellType[height][width];

        int centerY = height / 2;
        int centerX = width / 2;
        int maxLayer = Math.min(centerX, centerY);

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (i == 0 || j == 0 || i == height - 1 || j == width - 1) {
                    board[i][j] = CellType.WALL;
                } else {
                    int layer = Math.min(
                            Math.min(i, j),
                            Math.min(height - 1 - i, width - 1 - j)
                    );

                    if (layer == maxLayer - 1) {
                        board[i][j] = (i + j) % 2 == 0
                                ? CellType.DOT
                                : CellType.EMPTY;
                    } else if (layer == 0 || (layer % 2 == 0 && Math.random() > 0.3)) {
                        board[i][j] = CellType.WALL;
                    } else {
                        board[i][j] = CellType.DOT;
                    }
                }
            }
        }

        if (width % 2 == 1 && height % 2 == 1) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    board[centerY + dy][centerX + dx] = CellType.EMPTY;
                }
            }
        } else {
            board[centerY][centerX] = CellType.EMPTY;
        }

        board[1][1] = CellType.PACMAN;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public synchronized CellType getCell(int row, int col) {
        return board[row][col];
    }

    public synchronized void setCell(int row, int col, CellType type) {
        board[row][col] = type;
    }
}
