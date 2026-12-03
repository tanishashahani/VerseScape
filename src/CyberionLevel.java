
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.Random;

public class CyberionLevel extends JPanel {

    private JFrame frame;
    private Timer timer;
    private Random random = new Random();

    private BufferedImage background;
    private BufferedImage playerSheet;
    private BufferedImage keyImage;
    private BufferedImage botImage;
    private BufferedImage portalImage;
    private BufferedImage coreImage;

    private int playerX = 80;
    private int playerY = 400;
    private int playerWidth = 65;
    private int playerHeight = 85;

    private int health = 5;
    private int keysCollected = 0;

    private boolean coreActivated = false;
    private boolean puzzleAttempted = false;

    private boolean up, down, left, right;

    private int direction = 0;
    private int animationFrame = 0;
    private int animationCounter = 0;

    private long lastDamageTime = 0;
    private final long damageCooldown = 2500;

    private Rectangle[] keys = new Rectangle[3];

    private Rectangle[] bots = {
        new Rectangle(350, 300, 55, 55),
        new Rectangle(650, 430, 55, 55)
    };

    private int[] botDirections = {2, -2};

    private Rectangle coreArea =
        new Rectangle(690, 70, 100, 100);

    private Rectangle portalArea =
        new Rectangle(770, 430, 100, 150);

    private final int GAME_WIDTH = 900;
    private final int GAME_HEIGHT = 600;

    public CyberionLevel(JFrame frame) {

        this.frame = frame;

        setPreferredSize(new Dimension(GAME_WIDTH, GAME_HEIGHT));
        setFocusable(true);
        setLayout(null);

        loadImages();
        generateKeyPositions();

        addKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                    case KeyEvent.VK_W:
                        up = true;
                        direction = 1;
                        break;

                    case KeyEvent.VK_DOWN:
                    case KeyEvent.VK_S:
                        down = true;
                        direction = 0;
                        break;

                    case KeyEvent.VK_LEFT:
                    case KeyEvent.VK_A:
                        left = true;
                        direction = 2;
                        break;

                    case KeyEvent.VK_RIGHT:
                    case KeyEvent.VK_D:
                        right = true;
                        direction = 3;
                        break;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                    case KeyEvent.VK_W:
                        up = false;
                        break;

                    case KeyEvent.VK_DOWN:
                    case KeyEvent.VK_S:
                        down = false;
                        break;

                    case KeyEvent.VK_LEFT:
                    case KeyEvent.VK_A:
                        left = false;
                        break;

                    case KeyEvent.VK_RIGHT:
                    case KeyEvent.VK_D:
                        right = false;
                        break;
                }
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                stopMovement();
            }
        });

        timer = new Timer(20, e -> gameUpdate());
        timer.start();

        SwingUtilities.invokeLater(() -> requestFocusInWindow());
    }

    private BufferedImage loadImage(String fileName) {

        try {
            File file = new File("resources/images/" + fileName);

            if (file.exists()) {
                return ImageIO.read(file);
            }

            System.out.println("Could not load: " + fileName);

        } catch (Exception e) {
            System.out.println("Image error: " + fileName);
        }

        return null;
    }

    private void loadImages() {

        background = loadImage("cyberion-background.png");
        playerSheet = loadImage("player-walking.png");
        keyImage = loadImage("access-key.png");
        botImage = loadImage("security-bot.png");
        portalImage = loadImage("cyberion-portal.png");
        coreImage = loadImage("digital-core.png");
    }

    // Generate three new key positions.
    private void generateKeyPositions() {

        for (int i = 0; i < 3; i++) {

            boolean validPosition = false;
            int x = 0;
            int y = 0;

            while (!validPosition) {

                x = 100 + random.nextInt(700);
                y = 100 + random.nextInt(350);

                Rectangle newKey =
                    new Rectangle(x, y, 35, 35);

                validPosition = true;

                // Keep keys away from the starting position.
                if (newKey.intersects(
                    new Rectangle(40, 360, 130, 140))) {
                    validPosition = false;
                }

                // Keep keys away from the Digital Core.
                if (newKey.intersects(coreArea)) {
                    validPosition = false;
                }

                // Keep keys away from the portal.
                if (newKey.intersects(portalArea)) {
                    validPosition = false;
                }

                // Keep keys away from security bots.
                for (Rectangle bot : bots) {
                    if (newKey.intersects(bot)) {
                        validPosition = false;
                    }
                }

                // Keep keys away from other keys.
                for (int j = 0; j < i; j++) {
                    if (newKey.intersects(keys[j])) {
                        validPosition = false;
                    }
                }
            }

            keys[i] = new Rectangle(x, y, 35, 35);
        }
    }

    private void stopMovement() {
        up = false;
        down = false;
        left = false;
        right = false;
    }

    private void gameUpdate() {

        int speed = 5;

        if (up) playerY -= speed;
        if (down) playerY += speed;
        if (left) playerX -= speed;
        if (right) playerX += speed;

        playerX = Math.max(0,
            Math.min(GAME_WIDTH - playerWidth, playerX));

        playerY = Math.max(0,
            Math.min(GAME_HEIGHT - playerHeight, playerY));

        if (up || down || left || right) {

            animationCounter++;

            if (animationCounter >= 8) {
                animationFrame = (animationFrame + 1) % 2;
                animationCounter = 0;
            }

        } else {
            animationFrame = 0;
            animationCounter = 0;
        }

        // Move security bots.
        for (int i = 0; i < bots.length; i++) {

            bots[i].x += botDirections[i];

            if (bots[i].x < 200 || bots[i].x > 750) {
                botDirections[i] *= -1;
            }
        }

        checkCollisions();
        repaint();
    }

    private void checkCollisions() {

        Rectangle player =
            new Rectangle(playerX, playerY,
                playerWidth, playerHeight);

        long currentTime = System.currentTimeMillis();

        // Security bot collision.
        for (Rectangle bot : bots) {

            if (player.intersects(bot)) {

                if (currentTime - lastDamageTime >= damageCooldown) {

                    health--;
                    lastDamageTime = currentTime;

                    stopMovement();

                    playerX = 80;
                    playerY = 80;

                    if (health <= 0) {

                        health = 5;
                        keysCollected = 0;
                        coreActivated = false;
                        puzzleAttempted = false;

                        playerX = 80;
                        playerY = 80;

                        generateKeyPositions();

                        stopMovement();

                        lastDamageTime =
                            System.currentTimeMillis();

                        JOptionPane.showMessageDialog(
                            frame,
                            "CYBERION OVERLOADED!\n"
                            + "Your journey has restarted."
                        );
                    }
                }

                return;
            }
        }

        // Collect access keys.
        for (int i = 0; i < keys.length; i++) {

            if (keys[i] != null && player.intersects(keys[i])) {

                keys[i] = null;
                keysCollected++;

                repaint();
            }
        }

        // Digital Core puzzle.
        if (!player.intersects(coreArea)) {
            puzzleAttempted = false;
        }

        if (keysCollected == 3
                && !coreActivated
                && !puzzleAttempted
                && player.intersects(coreArea)) {

            puzzleAttempted = true;
            openPuzzle();
        }

        // Portal.
        if (coreActivated && player.intersects(portalArea)) {
            completeLevel();
        }
    }

    // Generate a new medium-difficulty equation.
    private int[] generatePuzzle() {

        int a, b, c, answer;
        int type = random.nextInt(5);

        switch (type) {

            case 0:
                // Addition followed by multiplication.
                a = 2 + random.nextInt(15);
                b = 2 + random.nextInt(9);
                c = 2 + random.nextInt(8);
                answer = a + (b * c);
                break;

            case 1:
                // Multiplication followed by subtraction.
                a = 3 + random.nextInt(9);
                b = 2 + random.nextInt(8);
                c = 2 + random.nextInt(15);
                answer = (a * b) - c;
                break;

            case 2:
                // Division followed by addition.
                b = 2 + random.nextInt(8);
                a = b * (2 + random.nextInt(9));
                c = 2 + random.nextInt(15);
                answer = (a / b) + c;
                break;

            case 3:
                // Multiplication followed by addition.
                a = 2 + random.nextInt(9);
                b = 2 + random.nextInt(9);
                c = 2 + random.nextInt(20);
                answer = (a * b) + c;
                break;

            default:
                // Subtraction followed by division.
                b = 2 + random.nextInt(8);
                c = 2 + random.nextInt(9);
                a = (b * c) + (2 + random.nextInt(15));
                answer = (a - (a % b)) / b;
                break;
        }

        return new int[] {a, b, c, answer, type};
    }

    private void openPuzzle() {

        int[] puzzle = generatePuzzle();

        int a = puzzle[0];
        int b = puzzle[1];
        int c = puzzle[2];
        int answer = puzzle[3];
        int type = puzzle[4];

        String equation = "";

        switch (type) {

            case 0:
                equation = a + " + " + b + " x " + c;
                break;

            case 1:
                equation = a + " x " + b + " - " + c;
                break;

            case 2:
                equation = a + " / " + b + " + " + c;
                break;

            case 3:
                equation = a + " x " + b + " + " + c;
                break;

            default:
                equation = "(" + a + " - "
                    + (a % b) + ") / " + b
                    + " + " + c;
                answer = ((a - (a % b)) / b) + c;
                break;
        }

        while (true) {

            String input = JOptionPane.showInputDialog(
                frame,
                "DIGITAL CORE SECURITY PUZZLE\n\n"
                + "Solve this equation:\n\n"
                + equation + " = ?\n\n"
                + "Enter your answer:",
                "Cyberion Security",
                JOptionPane.QUESTION_MESSAGE
            );

            if (input == null) {
                puzzleAttempted = false;
                return;
            }

            try {

                int playerAnswer = Integer.parseInt(input.trim());

                if (playerAnswer == answer) {

                    coreActivated = true;

                    JOptionPane.showMessageDialog(
                        frame,
                        "ACCESS GRANTED!\n\n"
                        + "Digital Core activated.\n"
                        + "Find the portal!"
                    );

                    return;

                } else {

                    JOptionPane.showMessageDialog(
                        frame,
                        "INCORRECT ANSWER!\n"
                        + "Try the security puzzle again."
                    );

                    puzzleAttempted = false;
                    return;
                }

            } catch (NumberFormatException e) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Please enter a valid number."
                );
            }
        }
    }

    private void completeLevel() {

    timer.stop();
    stopMovement();

    JOptionPane.showMessageDialog(
        frame,
        "CYBERION COMPLETED!\n\n"
        + "You activated the Digital Core.\n"
        + "Your next adventure awaits!",
        "Dimension Completed",
        JOptionPane.INFORMATION_MESSAGE
    );

    frame.setContentPane(new DimensionSelection(frame));
    frame.revalidate();
    frame.repaint();
}

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        // Background.
        if (background != null) {
            g2.drawImage(background, 0, 0,
                getWidth(), getHeight(), null);
        } else {
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0,
                getWidth(), getHeight());
        }

        // Access keys.
        for (Rectangle key : keys) {

            if (key != null && keyImage != null) {
                g2.drawImage(keyImage,
                    key.x, key.y, 35, 35, null);
            }
        }

        // Security bots.
        for (Rectangle bot : bots) {

            if (botImage != null) {
                g2.drawImage(botImage,
                    bot.x, bot.y, 55, 55, null);
            } else {
                g2.setColor(Color.RED);
                g2.fillOval(bot.x, bot.y, 55, 55);
            }
        }

        // Digital Core.
        if (coreImage != null) {
            g2.drawImage(coreImage,
                coreArea.x, coreArea.y,
                coreArea.width, coreArea.height, null);
        }

        // Portal.
        if (portalImage != null) {
            g2.drawImage(portalImage,
                portalArea.x, portalArea.y,
                portalArea.width, portalArea.height, null);
        }

        // Animated player.
        if (playerSheet != null) {

            int frameWidth = playerSheet.getWidth() / 8;
            int frameHeight = playerSheet.getHeight();

            int spriteIndex = direction * 2 + animationFrame;

            int sourceX = spriteIndex * frameWidth;
            int sourceEnd = (spriteIndex == 7)
                ? playerSheet.getWidth()
                : sourceX + frameWidth;

            g2.drawImage(
                playerSheet,
                playerX, playerY,
                playerX + playerWidth,
                playerY + playerHeight,
                sourceX, 0,
                sourceEnd, frameHeight,
                null
            );

        } else {

            g2.setColor(Color.CYAN);
            g2.fillRect(playerX, playerY,
                playerWidth, playerHeight);
        }

        // Health.
        g2.setFont(new Font("Arial",
            Font.BOLD, 25));

        for (int i = 0; i < health; i++) {
            g2.setColor(Color.RED);
            g2.drawString("♥", 20 + (i * 32), 40);
        }

        // Key counter.
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial",
            Font.BOLD, 20));

        g2.drawString(
            "Keys: " + keysCollected + " / 3",
            20, 75
        );

        // Core status.
        if (coreActivated) {

            g2.setColor(Color.GREEN);

            g2.drawString(
                "DIGITAL CORE ACTIVATED!",
                620, 35
            );

        } else if (keysCollected == 3) {

            g2.setColor(Color.YELLOW);

            g2.drawString(
                "FIND THE DIGITAL CORE!",
                600, 35
            );
        }
    }
}
