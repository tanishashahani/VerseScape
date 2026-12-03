
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class Main {

    public static void main(String[] args) {

        JFrame frame = new JFrame("VerseScape");

        frame.setSize(1000, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        showMainMenu(frame);

        frame.setVisible(true);
        
    }

    public static void showMainMenu(JFrame frame) {

        String imagePath = "resources/images/background.png";
        File imageFile = new File(imagePath);

        if (!imageFile.exists()) {
            System.out.println("Background image not found!");
            System.out.println(imageFile.getAbsolutePath());
            return;
        }

        Image backgroundImage = new ImageIcon(
            imageFile.getAbsolutePath()
        ).getImage();

        JPanel background = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                g.drawImage(
                    backgroundImage,
                    0, 0,
                    getWidth(), getHeight(),
                    this
                );
            }
        };

        background.setLayout(null);

        background.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                int x = e.getX();
                int y = e.getY();

                System.out.println("Mouse clicked: " + x + ", " + y);

                // Temporary test: click anywhere to check detection
                frame.setContentPane(
                    new DimensionSelection(frame)
                );

                frame.revalidate();
                frame.repaint();
            }
        });

        frame.setContentPane(background);

        frame.revalidate();
        frame.repaint();
    }
}
