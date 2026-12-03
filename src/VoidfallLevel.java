
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.Random;

public class VoidfallLevel extends JPanel {

    private JFrame frame;

    private BufferedImage background;
    private BufferedImage playerSheet;
    private BufferedImage shardImage;
    private BufferedImage guardianImage;
    private BufferedImage coreImage;
    private BufferedImage portalImage;

    private int playerX = 80;
    private int playerY = 430;

    private final int playerWidth = 65;
    private final int playerHeight = 85;

    private int health = 5;
    private int shardsCollected = 0;

    private Rectangle[] shards = new Rectangle[4];

    // Moving Guardian
    private int guardianX = 625;
    private int guardianY = 220;
    private int guardianDirection = 1;
    private final int guardianSpeed = 2;

    private Rectangle guardianArea =
            new Rectangle(625, 220, 80, 100);

    // Void Core
    private Rectangle coreArea =
            new Rectangle(735, 155, 95, 105);

    // Portal collision area
    // Adjusted slightly downward
    private Rectangle portalArea =
            new Rectangle(780, 440, 85, 140);

    private boolean coreActivated = false;
    private boolean puzzlePromptOpen = false;
    private boolean needsLeaveCore = false;
    private boolean gameCompleted = false;

    private boolean up, down, left, right;

    private int direction = 0;
    private int animationFrame = 0;
    private int animationCounter = 0;

    private long lastDamageTime = 0;
    private final long damageCooldown = 2500;

    private Timer timer;
    private Random random = new Random();

    public VoidfallLevel(JFrame frame) {

        this.frame = frame;

        setPreferredSize(new Dimension(900, 600));
        setBackground(Color.BLACK);
        setFocusable(true);

        loadImages();
        createShards();

        addKeyListener(new KeyAdapter() {

            public void keyPressed(KeyEvent e) {

                int key = e.getKeyCode();

                if (key == KeyEvent.VK_W ||
                    key == KeyEvent.VK_UP) {
                    up = true;
                    direction = 1;
                }

                if (key == KeyEvent.VK_S ||
                    key == KeyEvent.VK_DOWN) {
                    down = true;
                    direction = 0;
                }

                if (key == KeyEvent.VK_A ||
                    key == KeyEvent.VK_LEFT) {
                    left = true;
                    direction = 2;
                }

                if (key == KeyEvent.VK_D ||
                    key == KeyEvent.VK_RIGHT) {
                    right = true;
                    direction = 3;
                }
            }

            public void keyReleased(KeyEvent e) {

                int key = e.getKeyCode();

                if (key == KeyEvent.VK_W ||
                    key == KeyEvent.VK_UP) up = false;

                if (key == KeyEvent.VK_S ||
                    key == KeyEvent.VK_DOWN) down = false;

                if (key == KeyEvent.VK_A ||
                    key == KeyEvent.VK_LEFT) left = false;

                if (key == KeyEvent.VK_D ||
                    key == KeyEvent.VK_RIGHT) right = false;
            }
        });

        addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {
                stopMovement();
            }
        });

        timer = new Timer(20, e -> {
            updateGame();
            repaint();
        });

        timer.start();
    }

    private BufferedImage loadImage(String fileName) {

        try {
            return ImageIO.read(
                new File("resources/images/" + fileName)
            );
        } catch (Exception e) {
            System.out.println("Could not load: " + fileName);
            return null;
        }
    }

    private void loadImages() {

        background = loadImage("voidfall-background.png");
        playerSheet = loadImage("player-walking.png");
        shardImage = loadImage("energy-shard.png");
        guardianImage = loadImage("void-guardian.png");
        coreImage = loadImage("void-core.png");
        portalImage = loadImage("voidfall-portal.png");
    }

    private void createShards() {

        for (int i = 0; i < 4; i++) {

            boolean valid = false;
            int attempts = 0;

            while (!valid && attempts < 200) {

                attempts++;

                int x = 130 + random.nextInt(590);
                int y = 100 + random.nextInt(350);

                Rectangle newShard =
                    new Rectangle(x, y, 38, 38);

                Rectangle playerStart =
                    new Rectangle(70, 420, 100, 110);

                valid =
                    !newShard.intersects(playerStart)
                    && !newShard.intersects(guardianArea)
                    && !newShard.intersects(coreArea)
                    && !newShard.intersects(portalArea);

                for (int j = 0; j < i; j++) {
                    if (newShard.intersects(shards[j])) {
                        valid = false;
                    }
                }

                if (valid) {
                    shards[i] = newShard;
                }
            }

            if (shards[i] == null) {
                shards[i] = new Rectangle(
                    150 + i * 90, 120, 38, 38
                );
            }
        }
    }

    private void stopMovement() {
        up = false;
        down = false;
        left = false;
        right = false;
    }

    private Rectangle getPlayerBounds() {

        return new Rectangle(
            playerX + 10,
            playerY + 15,
            45,
            65
        );
    }

    private void updateGame() {

        if (gameCompleted || puzzlePromptOpen) {
            return;
        }

        int speed = 5;

        if (up) playerY -= speed;
        if (down) playerY += speed;
        if (left) playerX -= speed;
        if (right) playerX += speed;

        playerX = Math.max(0,
            Math.min(playerX, 900 - playerWidth));

        playerY = Math.max(0,
            Math.min(playerY, 600 - playerHeight));

        boolean moving = up || down || left || right;

        if (moving) {
            animationCounter++;

            if (animationCounter >= 8) {
                animationFrame = 1 - animationFrame;
                animationCounter = 0;
            }
        } else {
            animationFrame = 0;
            animationCounter = 0;
        }

        // Move Guardian left and right
        guardianX += guardianDirection * guardianSpeed;

        if (guardianX >= 740) {
            guardianDirection = -1;
        }

        if (guardianX <= 570) {
            guardianDirection = 1;
        }

        guardianArea.setLocation(guardianX, guardianY);

        Rectangle playerBounds = getPlayerBounds();

        // Collect shards
        for (int i = 0; i < 4; i++) {

            if (shards[i] != null &&
                playerBounds.intersects(shards[i])) {

                shards[i] = null;
                shardsCollected++;
            }
        }

        // Guardian collision
        if (playerBounds.intersects(guardianArea)) {

            long now = System.currentTimeMillis();

            if (now - lastDamageTime >= damageCooldown) {

                health--;
                lastDamageTime = now;

                playerX = 80;
                playerY = 430;

                stopMovement();

                if (health <= 0) {
                    restartLevel();
                }

                return;
            }
        }

        // Void Core puzzle
        if (shardsCollected == 4 &&
            !coreActivated &&
            playerBounds.intersects(coreArea)) {

            if (!puzzlePromptOpen && !needsLeaveCore) {
                openPuzzle();
            }
        }

        if (!playerBounds.intersects(coreArea)) {
            needsLeaveCore = false;
        }

        // Portal
        if (coreActivated &&
            playerBounds.intersects(portalArea)) {
            completeLevel();
        }
    }

    private String[] generatePuzzle() {

        int a, b, c, answer;
        String equation;

        switch (random.nextInt(5)) {

            case 0:
                a = 5 + random.nextInt(15);
                b = 3 + random.nextInt(12);
                c = 2 + random.nextInt(8);

                equation = "(" + a + " + " + b + ") × " + c;
                answer = (a + b) * c;
                break;

            case 1:
                a = 5 + random.nextInt(15);
                b = 5 + random.nextInt(15);
                c = 2 + random.nextInt(20);

                equation = a + " × " + b + " - " + c;
                answer = a * b - c;
                break;

            case 2:
                a = 5 + random.nextInt(15);
                b = 2 + random.nextInt(5);
                c = 2 + random.nextInt(8);

                equation = "(" + a + " - " + b + ") × " + c;
                answer = (a - b) * c;
                break;

            case 3:
                a = 5 + random.nextInt(20);
                b = 3 + random.nextInt(12);
                c = 2 + random.nextInt(10);

                equation = a + " + " + b + " × " + c;
                answer = a + b * c;
                break;

            default:
                b = 2 + random.nextInt(8);
                c = 3 + random.nextInt(12);
                a = b * (2 + random.nextInt(10));

                equation = a + " ÷ " + b + " + " + c;
                answer = a / b + c;
                break;
        }

        return new String[] {
            equation,
            String.valueOf(answer)
        };
    }

    private void openPuzzle() {

        puzzlePromptOpen = true;
        stopMovement();

        String[] puzzle = generatePuzzle();

        String answerText = JOptionPane.showInputDialog(
            frame,
            "THE VOID CORE CHALLENGE\n\n"
            + "Solve this equation:\n\n"
            + puzzle[0] + "\n\n"
            + "Enter your answer:",
            "Void Core Puzzle",
            JOptionPane.QUESTION_MESSAGE
        );

        if (answerText == null) {

            needsLeaveCore = true;

        } else {

            try {

                int answer = Integer.parseInt(answerText.trim());

                if (answer == Integer.parseInt(puzzle[1])) {

                    coreActivated = true;

                    JOptionPane.showMessageDialog(
                        frame,
                        "ACCESS GRANTED!\n\n"
                        + "The Void Core is activated.\n"
                        + "Find the portal!",
                        "Core Activated",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                } else {

                    JOptionPane.showMessageDialog(
                        frame,
                        "INCORRECT ANSWER!\n\n"
                        + "The Core remains locked.\n"
                        + "Try again!",
                        "Access Denied",
                        JOptionPane.WARNING_MESSAGE
                    );

                    needsLeaveCore = true;
                }

            } catch (NumberFormatException e) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Please enter a valid whole number!",
                    "Invalid Answer",
                    JOptionPane.WARNING_MESSAGE
                );

                needsLeaveCore = true;
            }
        }

        puzzlePromptOpen = false;
        requestFocusInWindow();
    }

    private void restartLevel() {

        health = 5;
        shardsCollected = 0;

        coreActivated = false;
        puzzlePromptOpen = false;
        needsLeaveCore = false;

        playerX = 80;
        playerY = 430;

        guardianX = 625;
        guardianDirection = 1;
        guardianArea.setLocation(guardianX, guardianY);

        lastDamageTime = System.currentTimeMillis();

        stopMovement();

        shards = new Rectangle[4];
        createShards();

        JOptionPane.showMessageDialog(
            frame,
            "You ran out of health!\n\n"
            + "Voidfall is restarting.\n"
            + "Collect all four shards again!",
            "Game Over",
            JOptionPane.WARNING_MESSAGE
        );

        requestFocusInWindow();
    }

    private void completeLevel() {

        gameCompleted = true;
        timer.stop();
        stopMovement();

        JOptionPane.showMessageDialog(
            frame,
            "VERSESCAPE COMPLETED!\n\n"
            + "You activated the Void Core.\n"
            + "You conquered all three dimensions!\n\n"
            + "Congratulations, Explorer!",
            "Final Victory",
            JOptionPane.INFORMATION_MESSAGE
        );

        Main.showMainMenu(frame);

    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        // Background
        if (background != null) {
            g2.drawImage(background, 0, 0, 900, 600, null);
        } else {
            g2.setColor(new Color(15, 10, 35));
            g2.fillRect(0, 0, 900, 600);
        }

        // Shards
        for (int i = 0; i < 4; i++) {

            if (shards[i] != null) {

                if (shardImage != null) {
                    g2.drawImage(
                        shardImage,
                        shards[i].x,
                        shards[i].y,
                        38,
                        38,
                        null
                    );
                } else {
                    g2.setColor(Color.CYAN);
                    g2.fillOval(
                        shards[i].x,
                        shards[i].y,
                        30,
                        30
                    );
                }
            }
        }

        // Guardian
        if (guardianImage != null) {
            g2.drawImage(
                guardianImage,
                guardianX,
                guardianY,
                80,
                100,
                null
            );
        } else {
            g2.setColor(Color.MAGENTA);
            g2.fillRect(guardianX, guardianY, 80, 100);
        }

        // Core
        if (coreImage != null) {
            g2.drawImage(
                coreImage,
                coreArea.x,
                coreArea.y,
                coreArea.width,
                coreArea.height,
                null
            );
        } else {
            g2.setColor(coreActivated ? Color.GREEN : Color.BLUE);
            g2.fillOval(
                coreArea.x,
                coreArea.y,
                coreArea.width,
                coreArea.height
            );
        }

        // Portal
        if (portalImage != null) {
            g2.drawImage(
                portalImage,
                portalArea.x,
                portalArea.y,
                portalArea.width,
                portalArea.height,
                null
            );
        } else {
            g2.setColor(Color.MAGENTA);
            g2.fillOval(
                portalArea.x,
                portalArea.y,
                portalArea.width,
                portalArea.height
            );
        }

        // Player
        if (playerSheet != null) {

            int frameWidth = playerSheet.getWidth() / 8;
            int spriteIndex = direction * 2 + animationFrame;

            int sourceX = spriteIndex * frameWidth;

            int sourceEnd = (spriteIndex == 7)
                ? playerSheet.getWidth()
                : sourceX + frameWidth;

            g2.drawImage(
                playerSheet,
                playerX,
                playerY,
                playerX + playerWidth,
                playerY + playerHeight,
                sourceX,
                0,
                sourceEnd,
                playerSheet.getHeight(),
                null
            );

        } else {

            g2.setColor(Color.WHITE);
            g2.fillRect(
                playerX,
                playerY,
                playerWidth,
                playerHeight
            );
        }

        // HUD
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(15, 15, 300, 90, 15, 15);

        g2.setFont(new Font("Arial", Font.BOLD, 23));
        g2.setColor(Color.WHITE);
        g2.drawString("HEALTH:", 30, 48);

        for (int i = 0; i < health; i++) {
            g2.setColor(Color.RED);
            g2.fillOval(135 + i * 30, 27, 22, 22);
        }

        g2.setFont(new Font("Arial", Font.BOLD, 19));
        g2.setColor(Color.CYAN);

        g2.drawString(
            "ENERGY SHARDS: " + shardsCollected + "/4",
            30, 83
        );

        g2.setFont(new Font("Arial", Font.BOLD, 16));

        if (coreActivated) {
            g2.setColor(Color.GREEN);
            g2.drawString(
                "VOID CORE: ACTIVATED",
                650, 35
            );
        } else if (shardsCollected == 4) {
            g2.setColor(Color.YELLOW);
            g2.drawString(
                "THE VOID CORE IS UNLOCKED!",
                560, 35
            );
        } else {
            g2.setColor(Color.WHITE);
            g2.drawString(
                "COLLECT ALL 4 ENERGY SHARDS",
                540, 35
            );
        }

        g2.dispose();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        requestFocusInWindow();
    }
}
