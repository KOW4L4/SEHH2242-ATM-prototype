import java.awt.*;
import javax.swing.*;

public class GUIUtils {
    

    // Method to create a button with standard properties
    public static JButton createButton(String text, int x, int y, int width, int height, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setBounds(x, y, width, height);
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        return button;
    }

    // Method to create a label with standard properties
    public static JLabel createLabel(String text, int x, int y, int width, int height, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, width, height);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JLabel createLabelCenter(String text, int x, int y, int width, int height, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, width, height);
        label.setFont(font);
        label.setForeground(color);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    // Optional: Other reusable utilities, like resetting panels
    public static void resetPanel(Container container) {
        container.removeAll();
        container.revalidate();
        container.repaint();
    }
}
