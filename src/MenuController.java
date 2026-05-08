import javax.swing.*;

public class MenuController {
    private MenuModel model;
    private MenuView view;

    public MenuController(MenuModel model, MenuView view) {
        this.model = model;
        this.view = view;

        view.newGameButton.addActionListener(e -> {
            try {
                String widthStr = JOptionPane.showInputDialog(view, "Enter width (10–100):");
                int width = Integer.parseInt(widthStr);
                if (width < 10 || width > 100) {
                    throw new NumberFormatException("Width out of range");
                }

                String heightStr = JOptionPane.showInputDialog(view, "Enter height (10–100):");
                int height = Integer.parseInt(heightStr);
                if (height < 10 || height > 100) {
                    throw new NumberFormatException("Height out of range");
                }

                model.startNewGame(width, height);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(view, "Invalid input. Enter numbers between 10 and 100.");
            }
        });

        view.highScoresButton.addActionListener(e -> model.showHighScores());
        view.exitButton.addActionListener(e -> System.exit(0));
    }
}