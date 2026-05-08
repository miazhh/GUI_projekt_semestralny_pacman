import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.SwingUtilities;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.awt.event.KeyEvent;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(
                    UIManager.getCrossPlatformLookAndFeelClassName()
            );
        } catch (ClassNotFoundException | InstantiationException |
                 IllegalAccessException | UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .addKeyEventDispatcher(new KeyEventDispatcher() {
                    @Override
                    public boolean dispatchKeyEvent(KeyEvent e) {
                        if (e.getID() == KeyEvent.KEY_PRESSED
                                && e.isControlDown()
                                && e.isShiftDown()
                                && e.getKeyCode() == KeyEvent.VK_Q) {
                            Window active = KeyboardFocusManager
                                    .getCurrentKeyboardFocusManager()
                                    .getActiveWindow();

                            if (active != null) {
                                String className = active.getClass().getSimpleName();
                                if (className.equals("GameView") ||
                                        className.equals("HighScoreView")) {
                                    active.dispose();
                                }
                            }
                        }
                        return false;
                    }
                });

        SwingUtilities.invokeLater(() -> {
            MenuModel model = new MenuModel();
            MenuView  view  = new MenuView(model);
            new MenuController(model, view);
        });
    }
}
