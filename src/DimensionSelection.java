
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;

public class DimensionSelection extends JPanel {

    private Image backgroundImage;
    private float sparklePhase = 0;

    private int[] sparkleX = new int[35];
    private int[] sparkleY = new int[35];
    private float[] sparkleSize = new float[35];

    public DimensionSelection(JFrame frame) {

        setLayout(null);

        // Load background image
        ImageIcon image = new ImageIcon(
            "resources/images/dimension-background.png"
        );

        backgroundImage = image.getImage();

        // Create random sparkle positions
        Random random = new Random();

        for (int i = 0; i < 35; i++) {
            sparkleX[i] = random.nextInt(1000);
            sparkleY[i] = random.nextInt(650);
            sparkleSize[i] = 2 + random.nextFloat() * 4;
        }

        // Terra card
        JButton terra = new FancyButton(
            "TERRA",
            "THE LOST FOREST",
            new Color(25, 85, 45)
        );

        terra.setBounds(80, 250, 250, 200);
        add(terra);

        // Cyberion card
        JButton cyberion = new FancyButton(
            "CYBERION",
            "THE DIGITAL REALM",
            new Color(25, 65, 115)
        );

        cyberion.setBounds(375, 250, 250, 200);
        add(cyberion);

        // Voidfall card
        JButton voidfall = new FancyButton(
            "VOIDFALL",
            "THE FINAL DIMENSION",
            new Color(75, 35, 95)
        );

        voidfall.setBounds(670, 250, 250, 200);
        add(voidfall);

        
        terra.addActionListener(e -> {
    frame.setContentPane(new TerraLevel(frame));
    frame.revalidate();
    frame.repaint();
});

        cyberion.addActionListener(e -> {
    frame.setContentPane(new CyberionLevel(frame));
    frame.revalidate();
    frame.repaint();
});

        voidfall.addActionListener(e -> {
    frame.setContentPane(new VoidfallLevel(frame));
    frame.revalidate();
    frame.repaint();
});

        // Animate the sparkles
        Timer sparkleTimer = new Timer(100, e -> {
            sparklePhase += 0.2f;
            repaint();
        });

        sparkleTimer.start();
    }

    // Draw the background, heading and sparkles
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Background image
        if (backgroundImage != null) {
            g2.drawImage(
                backgroundImage,
                0, 0,
                getWidth(), getHeight(),
                this
            );
        }

        // Decorative heading lines
        g2.setColor(new Color(230, 180, 85));
        g2.setStroke(new BasicStroke(2));

        g2.drawLine(280, 45, 720, 45);
        g2.drawLine(340, 112, 660, 112);

        // Main heading with magical golden effect
        String heading = "CHOOSE YOUR DIMENSION";

        Font titleFont = new Font(
            "Serif", Font.BOLD, 38
        );

        drawGoldenText(
            g2, heading, titleFont,
            getWidth() / 2, 88
        );

        // Subtitle
        String subtitle =
            "Three worlds. Three challenges. One adventure.";

        Font subtitleFont = new Font(
            "Serif", Font.ITALIC, 19
        );

        FontMetrics fm = g2.getFontMetrics(subtitleFont);

        g2.setFont(subtitleFont);

        int subtitleX =
            (getWidth() - fm.stringWidth(subtitle)) / 2;

        g2.setColor(new Color(255, 235, 190));
        g2.drawString(subtitle, subtitleX, 145);

        // Animated magical sparkles
        drawSparkles(g2);

        g2.dispose();
    }

    // Draw glowing metallic golden text
    private void drawGoldenText(
        Graphics2D g2,
        String text,
        Font font,
        int centerX,
        int y
    ) {

        g2.setFont(font);

        FontMetrics fm = g2.getFontMetrics();

        int x = centerX - fm.stringWidth(text) / 2;

        // Soft outer glow
        for (int i = 5; i >= 1; i--) {

            g2.setColor(new Color(
                255, 190, 65, 12
            ));

            g2.drawString(
                text,
                x - i, y
            );

            g2.drawString(
                text,
                x + i, y
            );

            g2.drawString(
                text,
                x, y - i
            );

            g2.drawString(
                text,
                x, y + i
            );
        }

        // Deep 3D shadow
        g2.setColor(new Color(30, 15, 0));
        g2.drawString(text, x + 4, y + 5);

        g2.setColor(new Color(105, 65, 20));
        g2.drawString(text, x + 2, y + 3);

        // Metallic gold gradient
        GradientPaint gold = new GradientPaint(
            x, y - fm.getAscent(),
            new Color(255, 248, 205),

            x, y,
            new Color(190, 125, 35)
        );

        g2.setPaint(gold);
        g2.drawString(text, x, y);
    }

    // Draw twinkling stars
    private void drawSparkles(Graphics2D g2) {

        for (int i = 0; i < sparkleX.length; i++) {

            float brightness = (float)
                (0.5 + 0.5 * Math.sin(
                    sparklePhase + i
                ));

            int alpha = (int) (brightness * 210);

            int size = (int) sparkleSize[i];

            g2.setColor(new Color(
                255, 220, 140, alpha
            ));

            // Vertical sparkle
            g2.drawLine(
                sparkleX[i],
                sparkleY[i] - size * 2,
                sparkleX[i],
                sparkleY[i] + size * 2
            );

            // Horizontal sparkle
            g2.drawLine(
                sparkleX[i] - size * 2,
                sparkleY[i],
                sparkleX[i] + size * 2,
                sparkleY[i]
            );

            // Bright centre
            g2.fillOval(
                sparkleX[i] - 2,
                sparkleY[i] - 2,
                4, 4
            );
        }
    }

    // Fancy dimension card
    private class FancyButton extends JButton {

        private String title;
        private String description;
        private Color baseColor;

        public FancyButton(
            String title,
            String description,
            Color baseColor
        ) {

            this.title = title;
            this.description = description;
            this.baseColor = baseColor;

            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);

            setCursor(
                new Cursor(Cursor.HAND_CURSOR)
            );
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int w = getWidth();
            int h = getHeight();

            boolean hovered = getModel().isRollover();

            // Card gradient
            GradientPaint cardGradient = new GradientPaint(
                0, 0, baseColor.brighter(),
                0, h, baseColor.darker()
            );

            g2.setPaint(cardGradient);

            g2.fill(
                new RoundRectangle2D.Double(
                    5, 5, w - 10, h - 10, 25, 25
                )
            );

            // Golden outer border
            g2.setColor(
                hovered
                    ? new Color(255, 245, 170)
                    : new Color(230, 180, 85)
            );

            g2.setStroke(
                new BasicStroke(hovered ? 4 : 3)
            );

            g2.draw(
                new RoundRectangle2D.Double(
                    5, 5, w - 10, h - 10, 25, 25
                )
            );

            // Inner border
            g2.setColor(
                new Color(255, 220, 160, 170)
            );

            g2.setStroke(new BasicStroke(1));

            g2.draw(
                new RoundRectangle2D.Double(
                    12, 12, w - 24, h - 24, 20, 20
                )
            );

            // Dimension title
            Font titleFont = new Font(
                "Serif", Font.BOLD, 29
            );

            FontMetrics fm = g2.getFontMetrics(titleFont);

            int titleX =
                (w - fm.stringWidth(title)) / 2;

            // Text shadow
            g2.setFont(titleFont);
            g2.setColor(new Color(0, 0, 0, 200));

            g2.drawString(
                title, titleX + 3, 94
            );

            // Golden metallic title
            GradientPaint gold = new GradientPaint(
                0, 65,
                new Color(255, 245, 190),

                0, 100,
                new Color(190, 125, 35)
            );

            g2.setPaint(gold);

            g2.drawString(
                title, titleX, 91
            );

            // Decorative divider
            g2.setColor(
                new Color(255, 210, 120)
            );

            g2.drawLine(45, 115, w - 45, 115);

            // Description
            Font descFont = new Font(
                "Serif", Font.ITALIC, 17
            );

            g2.setFont(descFont);

            fm = g2.getFontMetrics();

            int descX =
                (w - fm.stringWidth(description)) / 2;

            g2.setColor(
                new Color(255, 235, 195)
            );

            g2.drawString(
                description, descX, 150
            );

            g2.dispose();
        }
    }
}
