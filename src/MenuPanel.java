import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {
    private ScenePanel scenePanel;

    public void setScenePanel (ScenePanel scenePanel) {
        this.scenePanel = scenePanel;
    }

    public MenuPanel (int x, int y, int width, int height) {
        this.setBounds(x, y, width, height);
        this.setLayout(new GridLayout(4, 1));

        JLabel text = new JLabel(
                "<html><div style='text-align:center'>Explanation of the game:<br>" +
                        "You need to catch the balls using LEFT and RIGHT buttons.</div></html>",
                SwingConstants.CENTER
        );

        JButton startButton = new JButton("start");
        startButton.addActionListener((event) -> {
            if (this.scenePanel != null) {
                this.scenePanel.startGame();
                this.scenePanel.requestFocusInWindow();
            }
        });


        this.add(text);
        this.add(startButton);
    }
}
