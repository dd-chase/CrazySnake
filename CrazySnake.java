package crazysnake;

/**
 * @author Ace
 */
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.swing.*;

public class CrazySnake extends JPanel implements ActionListener, KeyListener {

    private final int TILE_SIZE = 25;
    private final int WIDTH = 600;
    private final int HEIGHT = 600;

    private int[] x = new int[(WIDTH * HEIGHT) / (TILE_SIZE * TILE_SIZE)];
    private int[] y = new int[(WIDTH * HEIGHT) / (TILE_SIZE * TILE_SIZE)];
    private int bodyParts = 3;
    private int applesEaten = 0;
    private int currentLevel = 1;
    private final int POINTS_PER_LEVEL = 5; // Set to 5 for easy presenting!

    private int appleX, appleY, goldenX, goldenY, poisonX, poisonY;
    private boolean goldenActive = false, poisonActive = false;
    private int goldenTimer = 0, poisonTimer = 0;

    private boolean levelWon = false;
    private boolean paused = false;
    private boolean gameFinished = false;

    private int[][] obstacles = new int[400][2];
    private int obstacleCount = 0;

    private char direction = 'R';
    private boolean running = false;
    private boolean gameStarted = false;
    private boolean canChangeDirection = true;

    private Timer timer;
    private Random random;

    public CrazySnake() {
        random = new Random();
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(new Color(25, 20, 35));
        this.setFocusable(true);
        this.addKeyListener(this);
        timer = new Timer(100, this);
    }

    public void startGame() {
        running = true;
        levelWon = false;
        paused = false;
        gameFinished = false;
        direction = 'R';
        bodyParts = 3;
        applesEaten = 0;
        goldenActive = false;
        poisonActive = false;

        setupLevel();

        int startX = WIDTH / 2;
        int startY = HEIGHT / 2;

        for (int i = 0; i < bodyParts; i++) {
            x[i] = startX - (i * TILE_SIZE);
            y[i] = startY;
        }

        spawnRedApple();
        timer.setDelay(Math.max(60, 110 - (currentLevel * 10)));
        timer.start();
    }

    public void setupLevel() {
        obstacleCount = 0;
        if (currentLevel == 1) {
            createBox(100, 100, 2, 2); createBox(450, 100, 2, 2);
            createBox(100, 450, 2, 2); createBox(450, 450, 2, 2);
        } else if (currentLevel == 2) {
            for(int i=0; i<10; i++) {
                addObstacle(450, 150 + (i*TILE_SIZE));
                addObstacle(150 + (i*TILE_SIZE), 450);
            }
        } else if (currentLevel == 3) {
            for(int i=0; i<6; i++) {
                addObstacle(150, i*TILE_SIZE);
                addObstacle(150, HEIGHT - (i*TILE_SIZE) - TILE_SIZE);
                addObstacle(400, i*TILE_SIZE);
                addObstacle(400, HEIGHT - (i*TILE_SIZE) - TILE_SIZE);
            }
        }
    }

    private void createBox(int sx, int sy, int w, int h) {
        for(int i=0; i<w; i++)
            for(int j=0; j<h; j++)
                addObstacle(sx + i*TILE_SIZE, sy + j*TILE_SIZE);
    }

    private void addObstacle(int ox, int oy) {
        obstacles[obstacleCount][0] = ox;
        obstacles[obstacleCount][1] = oy;
        obstacleCount++;
    }

    private boolean isOccupied(int px, int py) {
        for (int i = 0; i < bodyParts; i++)
            if (x[i] == px && y[i] == py) return true;
        for (int i = 0; i < obstacleCount; i++)
            if (obstacles[i][0] == px && obstacles[i][1] == py) return true;
        return false;
    }

    public void spawnRedApple() {
        do {
            appleX = random.nextInt(WIDTH / TILE_SIZE) * TILE_SIZE;
            appleY = random.nextInt(HEIGHT / TILE_SIZE) * TILE_SIZE;
        } while (isOccupied(appleX, appleY));
    }

    public void checkSpecialSpawns() {
        if (!poisonActive && random.nextInt(100) < 2) {
            do {
                poisonX = random.nextInt(WIDTH / TILE_SIZE) * TILE_SIZE;
                poisonY = random.nextInt(HEIGHT / TILE_SIZE) * TILE_SIZE;
            } while (isOccupied(poisonX, poisonY));
            poisonActive = true;
            poisonTimer = 150;
        }
        if (!goldenActive && random.nextInt(100) < 1) {
            do {
                goldenX = random.nextInt(WIDTH / TILE_SIZE) * TILE_SIZE;
                goldenY = random.nextInt(HEIGHT / TILE_SIZE) * TILE_SIZE;
            } while (isOccupied(goldenX, goldenY));
            goldenActive = true;
            goldenTimer = 100;
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (!gameStarted) {
            g.setColor(new Color(255, 105, 180));
            g.setFont(new Font("Monospaced", Font.BOLD, 45));
            drawCentered(g, "CRAZY SNAKE", HEIGHT / 2 - 120);
            g.setFont(new Font("Monospaced", Font.PLAIN, 16));
            g.setColor(Color.WHITE);
            drawCentered(g, "HOW TO PLAY:", HEIGHT / 2 - 60);
            g.setColor(Color.RED);
            drawCentered(g, "RED APPLE = +1", HEIGHT / 2 - 30);
            g.setColor(Color.YELLOW);
            drawCentered(g, "GOLDEN = +10", HEIGHT / 2);
            g.setColor(new Color(180, 100, 255));
            drawCentered(g, "POISON = -50", HEIGHT / 2 + 30);
            g.setColor(Color.WHITE);
            drawCentered(g, "Press ANY KEY to Start", HEIGHT / 2 + 100);
            return;
        }

        if (paused) {
            g.setColor(new Color(0,0,0,180));
            g.fillRect(0,0,WIDTH,HEIGHT);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Monospaced", Font.BOLD, 30));
            drawCentered(g,"PAUSED",HEIGHT/2);
            g.setFont(new Font("Monospaced", Font.PLAIN, 15));
            drawCentered(g,"ESC to Resume",HEIGHT/2+35);
            return;
        }

        if (gameFinished) {
            g.setColor(new Color(25, 20, 35));
            g.fillRect(0, 0, WIDTH, HEIGHT);
            g.setColor(new Color(255, 182, 193));
            g.setFont(new Font("Monospaced", Font.BOLD, 40));
            drawCentered(g,"GAME COMPLETED!",HEIGHT/2-60);
            g.setFont(new Font("Monospaced", Font.PLAIN, 18));
            g.setColor(Color.WHITE);
            drawCentered(g,"You mastered all levels!",HEIGHT/2-20);
            g.setColor(Color.CYAN);
            drawCentered(g,"R:Restart | T:Menu | ESC:Exit", HEIGHT/2+40);
            return;
        }

        if (levelWon) {
            g.setColor(new Color(0,0,0,200));
            g.fillRect(0,0,WIDTH,HEIGHT);
            g.setColor(Color.PINK);
            g.setFont(new Font("Monospaced", Font.BOLD, 35));
            drawCentered(g,"LEVEL " + currentLevel + " CLEAR!", HEIGHT/2 - 20);
            g.setFont(new Font("Monospaced", Font.PLAIN, 20));
            g.setColor(Color.WHITE);
            drawCentered(g,"Press ANY KEY for LEVEL " + (currentLevel + 1), HEIGHT/2 + 30);
            return;
        }

        if (running) {
            // Draw Obstacles
            g.setColor(new Color(60, 50, 80));
            for(int i=0;i<obstacleCount;i++)
                g.fillRoundRect(obstacles[i][0],obstacles[i][1],TILE_SIZE,TILE_SIZE, 8, 8);

            // --- RED APPLE ---
            g.setColor(new Color(255, 50, 50));
            g.fillOval(appleX + 2, appleY + 4, TILE_SIZE - 4, TILE_SIZE - 6);
            g.setColor(new Color(34, 139, 34));
            g.fillRect(appleX + 10, appleY + 1, 4, 4);

            // --- GOLDEN APPLE ---
            if(goldenActive) {
                g.setColor(new Color(255, 215, 0));
                g.fillOval(goldenX + 2, goldenY + 4, TILE_SIZE - 4, TILE_SIZE - 6);
                g.setColor(Color.WHITE);
                g.fillOval(goldenX + 6, goldenY + 8, 5, 5);
                g.setColor(new Color(34, 139, 34));
                g.fillRect(goldenX + 10, goldenY + 1, 4, 4);
            }

            // --- POISON APPLE ---
            if(poisonActive) {
                g.setColor(new Color(138, 43, 226));
                g.fillOval(poisonX + 2, poisonY + 4, TILE_SIZE - 4, TILE_SIZE - 6);
                g.setColor(new Color(50, 20, 80));
                g.fillRect(poisonX + 10, poisonY + 1, 4, 4);
            }

            // --- PINK SNAKE ---
            for(int i=0; i<bodyParts; i++){
                if(i == 0) { // HEAD
                    g.setColor(new Color(255, 105, 180));
                    g.fillRoundRect(x[i], y[i], TILE_SIZE, TILE_SIZE, 15, 15);
                   
                    g.setColor(Color.BLACK);
                    int eyeS = 5;
                    if(direction == 'R' || direction == 'L') {
                        g.fillOval(x[i]+15, y[i]+4, eyeS, eyeS);
                        g.fillOval(x[i]+15, y[i]+16, eyeS, eyeS);
                    } else {
                        g.fillOval(x[i]+4, y[i]+4, eyeS, eyeS);
                        g.fillOval(x[i]+16, y[i]+4, eyeS, eyeS);
                    }
                   
                    g.setColor(new Color(255, 182, 193, 200));
                    g.fillOval(x[i]+2, y[i]+10, 6, 6);
                    g.fillOval(x[i]+17, y[i]+10, 6, 6);
                   
                    if(System.currentTimeMillis() % 500 < 250) {
                        g.setColor(new Color(255, 80, 80));
                        if(direction == 'R') g.fillRect(x[i]+TILE_SIZE-2, y[i]+11, 8, 3);
                        if(direction == 'L') g.fillRect(x[i]-6, y[i]+11, 8, 3);
                        if(direction == 'U') g.fillRect(x[i]+11, y[i]-6, 3, 8);
                        if(direction == 'D') g.fillRect(x[i]+11, y[i]+TILE_SIZE-2, 3, 8);
                    }
                } else { // BODY
                    g.setColor(new Color(255, 182, 193));
                    g.fillRoundRect(x[i]+2, y[i]+2, TILE_SIZE-4, TILE_SIZE-4, 12, 12);
                }
            }

            // UI
            g.setColor(Color.WHITE);
            g.setFont(new Font("Monospaced", Font.BOLD, 15));
            g.drawString("LEVEL: " + currentLevel, 10, 25);
            g.drawString("SCORE: " + applesEaten, 10, 45);
            g.setColor(new Color(255, 182, 193));
            g.drawString("GOAL:  " + (currentLevel * POINTS_PER_LEVEL), 10, 65);

        } else {
            g.setColor(new Color(0,0,0,150));
            g.fillRect(0,0,WIDTH,HEIGHT);
            g.setColor(new Color(255, 105, 180));
            g.setFont(new Font("Monospaced", Font.BOLD, 45));
            drawCentered(g,"GAME OVER",HEIGHT/2);
            g.setFont(new Font("Monospaced", Font.PLAIN, 15));
            g.setColor(Color.WHITE);
            drawCentered(g,"Press ANY KEY to Retry",HEIGHT/2 + 45);
        }
    }

    public void move() {
        for(int i=bodyParts;i>0;i--){ x[i]=x[i-1]; y[i]=y[i-1]; }
        switch (direction){
            case 'U': y[0]-=TILE_SIZE; break;
            case 'D': y[0]+=TILE_SIZE; break;
            case 'L': x[0]-=TILE_SIZE; break;
            case 'R': x[0]+=TILE_SIZE; break;
        }
        if(goldenActive && --goldenTimer<=0) goldenActive=false;
        if(poisonActive && --poisonTimer<=0) poisonActive=false;
    }

    public void checkCollisions() {
        // Apple Collisions
        if(x[0]==appleX && y[0]==appleY){ bodyParts++; applesEaten++; spawnRedApple(); }
        if(goldenActive && x[0]==goldenX && y[0]==goldenY){ bodyParts+=2; applesEaten+=10; goldenActive=false; }
        if(poisonActive && x[0]==poisonX && y[0]==poisonY){
            applesEaten=Math.max(0,applesEaten-50);
            bodyParts=Math.max(2,bodyParts-3);
            poisonActive=false;
        }
       
        // Obstacle Collisions
        for(int i=0;i<obstacleCount;i++) if(x[0]==obstacles[i][0] && y[0]==obstacles[i][1]) running=false;
       
        // BORDER Collisions
        if(x[0]<0||x[0]>=WIDTH||y[0]<0||y[0]>=HEIGHT) running=false;

        // SELF-COLLISION (Head touches body)
        // We start at i=1 because index 0 is the head
        for(int i=1; i<bodyParts; i++) {
            if(x[0] == x[i] && y[0] == y[i]) {
                running = false;
            }
        }

        if(!running) timer.stop();

        // Level Completion Logic
        if(running && applesEaten >= currentLevel * POINTS_PER_LEVEL){
            timer.stop();
            if(currentLevel == 3) gameFinished = true;
            else levelWon = true;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(running && !paused && !levelWon){
            canChangeDirection=true;
            checkSpecialSpawns();
            move();
            checkCollisions();
        }
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if(!gameStarted){ gameStarted=true; startGame(); return; }
       
        if(gameFinished){
            if(e.getKeyCode()==KeyEvent.VK_R){ currentLevel=1; startGame(); }
            if(e.getKeyCode()==KeyEvent.VK_T){ gameStarted=false; gameFinished=false; running=false; currentLevel=1; timer.stop(); repaint(); }
            if(e.getKeyCode()==KeyEvent.VK_ESCAPE){ System.exit(0); }
            return;
        }

        if(e.getKeyCode()==KeyEvent.VK_ESCAPE){ if(running && !levelWon) paused=!paused; return; }
        if(levelWon){ currentLevel++; startGame(); return; }
        if(!running){ startGame(); return; }
        if(paused || !canChangeDirection) return;

        switch(e.getKeyCode()){
            case KeyEvent.VK_LEFT: if(direction!='R'){ direction='L'; canChangeDirection=false;} break;
            case KeyEvent.VK_RIGHT: if(direction!='L'){ direction='R'; canChangeDirection=false;} break;
            case KeyEvent.VK_UP: if(direction!='D'){ direction='U'; canChangeDirection=false;} break;
            case KeyEvent.VK_DOWN: if(direction!='U'){ direction='D'; canChangeDirection=false;} break;
        }
    }

    @Override public void keyReleased(KeyEvent e){}
    @Override public void keyTyped(KeyEvent e){}

    private void drawCentered(Graphics g,String text,int y){
        FontMetrics m=g.getFontMetrics(g.getFont());
        g.drawString(text,(WIDTH-m.stringWidth(text))/2,y);
    }

    public static void main(String[] args){
        JFrame frame=new JFrame("Crazy Snake");
        frame.add(new CrazySnake());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}