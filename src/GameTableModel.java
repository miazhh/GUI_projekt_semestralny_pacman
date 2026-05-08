import javax.swing.table.AbstractTableModel;

public class GameTableModel extends AbstractTableModel {
    private final GameModel model;

    public GameTableModel(GameModel model) {
        this.model = model;
    }

    @Override
    public int getRowCount() {
        return model.getHeight();
    }

    @Override
    public int getColumnCount() {
        return model.getWidth();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return model.getCell(rowIndex, columnIndex);
    }

    public void refresh() {
        fireTableDataChanged();
    }
}