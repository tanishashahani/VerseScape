
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.Random;

public class TerraLevel extends JPanel {

    private final int MAP_WIDTH = 900;
    private final int MAP_HEIGHT = 600;

    private JFrame frame;

    // Images
    private Image backgroundImage;
    private Image crystalImage;

    private BufferedImage[] playerFrames = new BufferedImage[8];

    // Player
    private int playerX = 400;
    private int playerY = 350;

    private final int playerWidth = 110;
    private final int playerHeight = 140;

    // Animation
    private int currentDirection = 0;
    private int walkingPose = 0;
    private boolean isWalking = false;

    private int moveDX = 0;
    private int moveDY = 0;

    private Timer movementTimer;

    // Crystals
    private int crystalsCollected = 0;

    private Rectangle[] crystals = new Rectangle[5];
    private boolean[] crystalCollected = new boolean[5];

    private boolean completed = false;
    private boolean completionMenuShown = false;

    // Constructor
    public TerraLevel(JFrame frame) {

        this.frame = frame;

        setPreferredSize(new Dimension(900, 600));
        setLayout(null);
        setFocusable(true);

        createCrystalLayout();
        loadImages();

        movementTimer = new Timer(140, e -> {

            if (completed) {
                isWalking = false;
                walkingPose = 0;
                repaint();
                return;
            }

            int oldX = playerX;
            int oldY = playerY;

            movePlayer();

            isWalking = (playerX != oldX || playerY != oldY);

            if (isWalking) {
                walkingPose = 1 - walkingPose;
            } else {
                walkingPose = 0;
            }

            repaint();
        });

        // Movement controls
        addMovementKey("W", KeyEvent.VK_W, 0, -10, 1);
        addMovementKey("UP", KeyEvent.VK_UP, 0, -10, 1);

        addMovementKey("S", KeyEvent.VK_S, 0, 10, 0);
        addMovementKey("DOWN", KeyEvent.VK_DOWN, 0, 10, 0);

        addMovementKey("A", KeyEvent.VK_A, -10, 0, 2);
        addMovementKey("LEFT", KeyEvent.VK_LEFT, -10, 0, 2);

        addMovementKey("D", KeyEvent.VK_D, 10, 0, 3);
        addMovementKey("RIGHT", KeyEvent.VK_RIGHT, 10, 0, 3);
    }

    // Create random crystal arrangement
    private void createCrystalLayout() {

        int[][][] layouts = {

            {
                {260, 115}, {650, 130}, {300, 430},
                {600, 450}, {450, 220}
            },

            {
                {200, 200}, {500, 100}, {350, 350},
                {620, 250}, {500, 450}
            },

            {
                {300, 100}, {550, 170}, {220, 380},
                {450, 430}, {650, 460}
            },

            {
                {200, 300}, {400, 100}, {600, 180},
                {300, 450}, {620, 450}
            }
        };

        int selectedLayout = new Random().nextInt(layouts.length);

        for (int i = 0; i < 5; i++) {

            crystals[i] = new Rectangle(
                layouts[selectedLayout][i][0],
                layouts[selectedLayout][i][1],
                35,
                35
            );
        }
    }

    // Load images
    private void loadImages() {

        backgroundImage = new ImageIcon(
            "resources/images/terra-background.png"
        ).getImage();

        crystalImage = new ImageIcon(
            "resources/images/crystal.png"
        ).getImage();

        try {

            BufferedImage spriteSheet = ImageIO.read(
                new File("resources/images/player-walking.png")
            );

            int sheetWidth = spriteSheet.getWidth();

            for (int i = 0; i < 8; i++) {

                int startX = i * sheetWidth / 8;
                int endX = (i + 1) * sheetWidth / 8;

                playerFrames[i] = spriteSheet.getSubimage(
                    startX,
                    0,
                    endX - startX,
                    spriteSheet.getHeight()
                );
            }

        } catch (Exception e) {

            System.out.println("Could not load walking sprite sheet!");
            e.printStackTrace();

            loadOriginalPlayer();
        }
    }

    // Backup player image
    private void loadOriginalPlayer() {

        try {

            BufferedImage spriteSheet = ImageIO.read(
                new File("resources/images/player.png")
            );

            int frameWidth = spriteSheet.getWidth() / 4;
            int cropMargin = 29;

            for (int i = 0; i < 4; i++) {

                BufferedImage playerFrame = spriteSheet.getSubimage(
                    i * frameWidth + cropMargin,
                    0,
                    frameWidth - cropMargin * 2,
                    spriteSheet.getHeight()
                );

                playerFrames[i * 2] = playerFrame;
                playerFrames[i * 2 + 1] = playerFrame;
            }

        } catch (Exception e) {

            System.out.println("Original player image could not be loaded!");
            e.printStackTrace();
        }
    }

    // Map scaling
    private double scaleX() {
        return getWidth() / (double) MAP_WIDTH;
    }

    private double scaleY() {
        return getHeight() / (double) MAP_HEIGHT;
    }

    // Create polygons in map coordinates
    private Polygon createScaledPolygon(int[] xPoints, int[] yPoints) {

        return new Polygon(
            xPoints,
            yPoints,
            xPoints.length
        );
    }

    // Water collision zones
    private Polygon[] getWaterZones() {

        Polygon upperLeftRiver = createScaledPolygon(
            new int[] {0, 75, 105, 130, 150, 145, 125, 95, 55, 0},
            new int[] {0, 0, 35, 85, 145, 175, 185, 165, 125, 115}
        );

        Polygon lowerLeftRiver = createScaledPolygon(
            new int[] {0, 45, 80, 110, 125, 110, 80, 40, 0},
            new int[] {275, 270, 290, 335, 395, 440, 470, 480, 465}
        );

        Polygon bottomRiver = createScaledPolygon(
            new int[] {
                0, 100, 200, 320, 450, 580, 720,
                820, 900, 900, 750, 600, 450, 300, 150, 0
            },
            new int[] {
                525, 510, 515, 530, 540, 535, 520,
                515, 530, 600, 600, 600, 600, 590, 575, 565
            }
        );

        Polygon rightPool = createScaledPolygon(
            new int[] {690, 730, 790, 850, 900, 900, 865, 810, 750, 700},
            new int[] {355, 325, 315, 330, 350, 420, 435, 435, 420, 390}
        );

        return new Polygon[] {
            upperLeftRiver,
            lowerLeftRiver,
            bottomRiver,
            rightPool
        };
    }

    // Player's feet collision area
    private Rectangle getPlayerBounds(int x, int y) {

        return new Rectangle(
            x + 35,
            y + 105,
            40,
            25
        );
    }

    // Check whether player's feet touch water
    private boolean touchesWater(int x, int y) {

        Rectangle feet = getPlayerBounds(x, y);

        for (Polygon water : getWaterZones()) {

            if (water.intersects(feet)) {
                return true;
            }
        }

        return false;
    }

    // Move player
    private void movePlayer() {

        if (completed) {
            return;
        }

        int newX = playerX + moveDX;
        int newY = playerY + moveDY;

        newX = Math.max(0, Math.min(newX, MAP_WIDTH - playerWidth));
        newY = Math.max(0, Math.min(newY, MAP_HEIGHT - playerHeight));

        if (!touchesWater(newX, newY)) {

            playerX = newX;
            playerY = newY;
        }

        checkCrystalCollection();
    }

    // Keyboard controls
    private void addMovementKey(
        String name,
        int key,
        int dx,
        int dy,
        int direction
    ) {

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(key, 0, false),
            name + "Pressed"
        );

        getActionMap().put(name + "Pressed", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (completed) {
                    return;
                }

                moveDX = dx;
                moveDY = dy;

                currentDirection = direction;

                if (!movementTimer.isRunning()) {
                    movementTimer.start();
                }

                repaint();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(key, 0, true),
            name + "Released"
        );

        getActionMap().put(name + "Released", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (moveDX == dx && moveDY == dy) {

                    moveDX = 0;
                    moveDY = 0;

                    movementTimer.stop();

                    isWalking = false;
                    walkingPose = 0;

                    repaint();
                }
            }
        });
    }

    // Collect crystals
    private void checkCrystalCollection() {

        if (completed) {
            return;
        }

        Rectangle playerBounds = getPlayerBounds(playerX, playerY);

        for (int i = 0; i < crystals.length; i++) {

            if (!crystalCollected[i] &&
                playerBounds.intersects(crystals[i])) {

                crystalCollected[i] = true;
                crystalsCollected++;

                if (crystalsCollected == 5) {

                    completed = true;

                    movementTimer.stop();

                    moveDX = 0;
                    moveDY = 0;

                    isWalking = false;
                    walkingPose = 0;

                    repaint();

                    Timer delayTimer = new Timer(3000, e -> {
                        showCompletionScreen();
                    });

                    delayTimer.setRepeats(false);
                    delayTimer.start();

                    return;
                }
            }
        }
    }

    // Show completion menu on the SAME forest screen
    private void showCompletionScreen() {

        if (completionMenuShown) {
            return;
        }

        completionMenuShown = true;

        // Replay button
        JButton replayButton = new JButton("REPLAY TERRA");

        replayButton.setBounds(245, 490, 220, 65);

        styleButton(replayButton);

        replayButton.addActionListener(e -> {

            movementTimer.stop();

            frame.setContentPane(new TerraLevel(frame));

            frame.revalidate();
            frame.repaint();
        });

        // Main menu button
        JButton menuButton = new JButton("MAIN MENU");

        menuButton.setBounds(535, 490, 220, 65);

        styleButton(menuButton);

        menuButton.addActionListener(e -> {

            movementTimer.stop();

            frame.setContentPane(new DimensionSelection(frame));

            frame.revalidate();
            frame.repaint();
        });

        add(replayButton);
        add(menuButton);

        revalidate();
        repaint();
    }

    // Style completion buttons
    private void styleButton(JButton button) {

        button.setFont(new Font("Serif", Font.BOLD, 21));
        button.setForeground(new Color(255, 240, 190));
        button.setBackground(new Color(35, 85, 48));
        button.setOpaque(true);

        button.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(235, 190, 90), 3
                ),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
            )
        );

        button.setFocusPainted(false);

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );
    }

    // Draw game
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.scale(scaleX(), scaleY());

        // Forest background
        if (backgroundImage != null) {

            g2.drawImage(
                backgroundImage,
                0, 0,
                MAP_WIDTH, MAP_HEIGHT,
                this
            );
        }

        // Draw crystals
        for (int i = 0; i < crystals.length; i++) {

            if (!crystalCollected[i] && crystalImage != null) {

                Rectangle crystal = crystals[i];

                g2.drawImage(
                    crystalImage,
                    crystal.x,
                    crystal.y,
                    crystal.width,
                    crystal.height,
                    this
                );
            }
        }

        // Player animation
        int frameIndex = currentDirection * 2;

        if (isWalking) {
            frameIndex += walkingPose;
        }

        if (playerFrames[frameIndex] != null) {

            g2.drawImage(
                playerFrames[frameIndex],
                playerX,
                playerY,
                playerWidth,
                playerHeight,
                this
            );
        }

        // Crystal counter
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(20, 20, 190, 45, 15, 15);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 20));

        g2.drawString(
            "Crystals: " + crystalsCollected + "/5",
            35, 49
        );

        // Completion message on the same screen
        if (completed) {

            g2.setColor(new Color(0, 0, 0, 175));
            g2.fillRoundRect(200, 385, 500, 170, 25, 25);

            g2.setColor(new Color(255, 230, 160));
            g2.setFont(new Font("Serif", Font.BOLD, 32));

            String message = "TERRA COMPLETED!";
            FontMetrics fm = g2.getFontMetrics();

            int textX = (MAP_WIDTH - fm.stringWidth(message)) / 2;

            g2.drawString(message, textX, 440);

            g2.setFont(new Font("Arial", Font.PLAIN, 17));
            g2.setColor(Color.WHITE);

            String subtitle = "You collected all five crystals!";
            fm = g2.getFontMetrics();

            textX = (MAP_WIDTH - fm.stringWidth(subtitle)) / 2;

            g2.drawString(subtitle, textX, 470);
        }

        g2.dispose();
    }
}
