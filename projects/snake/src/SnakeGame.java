import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseAdapter;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Random;
import javax.swing.border.Border;

public class SnakeGame {
    
    String mode;

    JPanel mainPanel = new JPanel(new CardLayout());
    StartMenuPanel startPanel = new StartMenuPanel();
    GamePanel gamePanel = new GamePanel();
    JFrame frame = new JFrame();

    JButton easyModeBtn;
    JButton hardModeBtn;
    JLabel modeLabel;

    Consumables consumables = new Consumables();
    
    private int boardSize = 600;
    
    public static void main(String[] args) {

        SnakeGame snake = new SnakeGame();

    }

    public SnakeGame() {


        frame.setName("Snake Game");
        frame.setSize(boardSize, boardSize);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        
        mainPanel.add(startPanel, "StartPanel");
        mainPanel.add(gamePanel, "GamePanel");
        
        // listener for easyModeBtn button, switches to the gamepanel.
        startPanel.easyModeBtnListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                CardLayout cardLayout = (CardLayout) mainPanel.getLayout();
                cardLayout.show(mainPanel, "GamePanel");
                mode = "easy";
                gamePanel.requestFocusInWindow();
                gamePanel.startGame();
            }
        });
        // listener for hardModeBtn button, switches to the gamepanel.
        startPanel.hardModeBtnListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                CardLayout cardLayout = (CardLayout) mainPanel.getLayout();
                cardLayout.show(mainPanel, "GamePanel");
                mode = "hard";
                gamePanel.requestFocusInWindow();
                gamePanel.startGame();
            }
        });
        // tooltip for easyModeBtn
        easyModeBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                modeLabel.setText("Unmodified, Casual Snake - Fixed at 400ms per tick");
            }
            @Override
            public void mouseExited(MouseEvent e) {
                modeLabel.setText("");
            }
        });
        hardModeBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                modeLabel.setText("Modified Snake - 20ms speed increase per apple");
            }
            @Override
            public void mouseExited(MouseEvent e) {
                modeLabel.setText("");
            }
        });

        frame.add(mainPanel);
        frame.setVisible(true);
        frame.setLocationRelativeTo(null);
    }

    public class StartMenuPanel extends JPanel {

        private JLabel title;
        private JLabel subTitle;
        
        public StartMenuPanel() {
        	
        	setLayout(new GridBagLayout());
            
            JPanel p = new JPanel();

            p.setLayout(new BoxLayout(p, BoxLayout.PAGE_AXIS));
            p.setOpaque(false); 

            title = new JLabel("SNAKE GAME");
            title.setFont(new Font("Bauhaus 93", Font.BOLD, 60));
            title.setForeground(Color.GREEN);
            title.setAlignmentX(Component.CENTER_ALIGNMENT); 
            p.add(title);

            subTitle = new JLabel("created by BVRT.");
            subTitle.setFont(new Font("Bauhaus 93", Font.PLAIN, 20));
            subTitle.setForeground(Color.BLACK);
            subTitle.setAlignmentX(Component.CENTER_ALIGNMENT); 
            p.add(subTitle);
        
            easyModeBtn = new JButton("Easy Mode");
            easyModeBtn.setFont(new Font("Arial", Font.BOLD, 18));
            easyModeBtn.setAlignmentX(Component.CENTER_ALIGNMENT); 
            p.add(easyModeBtn);

            hardModeBtn = new JButton("Hard Mode");
            hardModeBtn.setFont(new Font("Arial", Font.BOLD, 18));
            hardModeBtn.setAlignmentX(Component.CENTER_ALIGNMENT); 
            p.add(hardModeBtn);

            modeLabel = new JLabel();
            modeLabel.setFont(new Font("Arial", Font.PLAIN, 18));
            modeLabel.setForeground(Color.BLACK);
            modeLabel.setAlignmentX(Component.CENTER_ALIGNMENT); 
            p.add(modeLabel);
            
            add(p);
            
        }

        public void easyModeBtnListener(ActionListener listener) {
            easyModeBtn.addActionListener(listener);
        }
        

        public void hardModeBtnListener(ActionListener listener) {
            hardModeBtn.addActionListener(listener);
        }
    }

    public class GamePanel extends JPanel {

        private int score;
        private int highScore;
        JLabel scoreLabel = new JLabel("Score: 0");
    
        private int snakeX;
        private int snakeY;
        
        private String snakeDirection;
		private int speed;
        private boolean hasStarted;
        private int snakeLength;

        private String nextDirection = "LEFT"; // 3/21/2025, Vincent Lu, IMPORTANT: Through much testing I came to the conclusion that movement should be queued rather than immediately calculated from the first node
                                                // Otherwise the snake will think it ran into itself when node position is changed too rapidly
                                                // refer to: https://stackoverflow.com/questions/34702521/java-snake-changing-the-direction

        LinkedList<Integer> snakePosX = new LinkedList<Integer>();
        LinkedList<Integer> snakePosY = new LinkedList<Integer>();

        public GamePanel() {
            
            setLayout(new BorderLayout());
            
            add(scoreLabel, BorderLayout.NORTH);
           
            scoreLabel.setFont(new Font("Bauhaus 93", Font.PLAIN, 20));
            scoreLabel.setForeground(Color.BLACK);
            scoreLabel.setHorizontalAlignment(SwingConstants.CENTER);
            
            //these two allow the panel to receive keyboard input:
            setFocusable(true);
            requestFocusInWindow();


            this.addKeyListener(new KeyAdapter() {
            	@Override
            	public void keyPressed(KeyEvent e) {
            	    try {
            	        int keyCode = e.getKeyCode();

            	        if (!hasStarted) { 
            	            hasStarted = true;
            	        }

            	        if (keyCode == KeyEvent.VK_UP && !snakeDirection.equals("DOWN") && !snakeDirection.equals("UP")) {
            	            nextDirection = "UP";
            	        } else if (keyCode == KeyEvent.VK_DOWN && !snakeDirection.equals("UP") && !snakeDirection.equals("DOWN")) {
            	            nextDirection = "DOWN";
            	        } else if (keyCode == KeyEvent.VK_RIGHT && !snakeDirection.equals("LEFT") && !snakeDirection.equals("RIGHT")) {
            	            nextDirection = "RIGHT";
            	        } else if (keyCode == KeyEvent.VK_LEFT && !snakeDirection.equals("RIGHT") && !snakeDirection.equals("LEFT")) {
            	            nextDirection = "LEFT";
            	        }

            	        if (hasStarted && !timer.isRunning()) {
            	            timer.start(); 
            	        }

            	    } catch (Exception ex) {
            	        ex.printStackTrace();

            	        // Message to the user
            	        JOptionPane.showMessageDialog(GamePanel.this,
            	            "Game Failed, you will go back to start screen",
            	            "Input Error",
            	            JOptionPane.ERROR_MESSAGE);

            	        // Stop the game
            	        timer.stop();
            	        hasStarted = false;

            	        // Start Game over
            	        CardLayout cardLayout = (CardLayout) mainPanel.getLayout();
            	        cardLayout.show(mainPanel, "StartPanel");
            	    }
            	}

            });
        }
        
        public void startGame() {
        	
            snakeX = 200;
            snakeY = 200;
            
            snakeDirection = "LEFT";
            speed = 400;
            snakeLength = 5;

            timer.stop(); 

            snakePosX.clear();
            snakePosY.clear();
            score = 0;
            hasStarted = false;

            timer.setDelay(speed);

            for (int i = 0; i < snakeLength; i++) {
                snakePosX.add(snakeX + i * 50);
                snakePosY.add(snakeY);
            }

            consumables.itemPosXLL.clear();
            consumables.itemPosYLL.clear();
            consumables.randomPosition(snakePosX, snakePosY, snakeLength);

            snakeDirection = "LEFT";
            scoreLabel.setText("Score: 0");

            repaint();
            revalidate();
            requestFocusInWindow();
        }

        @Override
        public void paintComponent(Graphics g) {

            super.paintComponent(g);
            int posX = (int) consumables.itemPosXLL.get(0);
            int posY = (int) consumables.itemPosYLL.get(0);
            //made the head red so you know which direction to go
            for (int i = 0; i < snakeLength; i++) {
                if(i == 0) {
                    g.setColor(Color.RED);
                    g.drawRect(snakePosX.get(i), snakePosY.get(i), 50, 50);
                    g.fillRect(snakePosX.get(i), snakePosY.get(i), 50, 50);
                    
                    //Draws the eyes in proper direction
                    g.setColor(Color.BLACK);
                    if(snakeDirection == "LEFT") {
                        g.fillRect(snakePosX.get(i), snakePosY.get(i) + 10, 10, 10);
                        g.fillRect(snakePosX.get(i), snakePosY.get(i) + 30, 10, 10);
                    }
                    if(snakeDirection == "UP") {
                        g.fillRect(snakePosX.get(i) + 10, snakePosY.get(i), 10, 10);
                        g.fillRect(snakePosX.get(i) + 30, snakePosY.get(i), 10, 10);
                    }
                    if(snakeDirection == "RIGHT") {
                        g.fillRect(snakePosX.get(i) + 40, snakePosY.get(i) + 10, 10, 10);
                        g.fillRect(snakePosX.get(i) + 40, snakePosY.get(i) + 30, 10, 10);
                    }
                    if(snakeDirection == "DOWN") {
                        g.fillRect(snakePosX.get(i) + 10, snakePosY.get(i) + 40, 10, 10);
                        g.fillRect(snakePosX.get(i) + 30, snakePosY.get(i) + 40, 10, 10);
                    }
                }
                else {
                    g.setColor(Color.GREEN);
                    
                    g.drawRect(snakePosX.get(i), snakePosY.get(i), 50, 50);
                    g.fillRect(snakePosX.get(i), snakePosY.get(i), 50, 50);
                }
                
                
                
            }
            
            g.setColor(Color.cyan);
            g.drawRect(posX, posY, 50, 50);
            g.fillRect(posX, posY, 50, 50);
            
            g.setColor(Color.GREEN);          
            g.drawRect(posX+10, posY+10, 30, 30);
            g.fillRect(posX+10, posY+10, 30, 30);
        }
        
        public void itemCollision() {
            if (hasStarted) {
                int posX = (int) consumables.itemPosXLL.get(0);
                int posY = (int) consumables.itemPosYLL.get(0);
                
                if (snakePosX.get(0).equals(posX) && snakePosY.get(0).equals(posY)) {
                    System.out.println("Connect");
                    consumables.itemPosXLL.remove(0);
                    consumables.itemPosYLL.remove(0);

                    consumables.randomPosition(snakePosX, snakePosY, snakeLength);
                    score += 10;
                    
                    snakePosX.addLast(snakePosX.getLast()); 
                    snakePosY.addLast(snakePosY.getLast());

                    snakeLength ++; 
                    /* enhanced game with speed increasing each time you eat a consumable,
                     * line 162 also resets the game speed to 400 and resets the timer delay
                     * updated 03/20/25 BL
                     */ 
                    if (speed > 100 && mode =="hard") {
                    	speed -= 20;
                    	timer.setDelay(speed);
                    	System.out.println("New Speed: " + speed + "ms");
                    }
                    
                    
                    
                }
            }
        }
 
        public void collisionDetection() {
            if(hasStarted) {
                //body collision
            	for (int i = 1; i < Math.min(snakeLength, snakePosX.size()); i++) {
                    if(snakePosX.get(0).equals(snakePosX.get(i)) && snakePosY.get(0).equals(snakePosY.get(i))) {
                        System.out.println("timer stopped");
                        gameOver();
                    }
                }
                
                //border collision
                if(snakePosX.getFirst() >= boardSize || snakePosY.getFirst() >= boardSize || snakePosX.getFirst() < 0 || snakePosY.getFirst() < 0 ) {
                    gameOver();
                    System.out.println("timer stopped");
                    
                }
                
                
            }

        }
        
        public void gameOver() {
            
            timer.stop();
            hasStarted = false;

            if (score > highScore) highScore = score;
            JOptionPane.showMessageDialog(this, "Game Over! Your Score: " + score + "\nHigh Score: " + highScore, "Game Over", JOptionPane.INFORMATION_MESSAGE);

            CardLayout cardLayout = (CardLayout) mainPanel.getLayout();
            cardLayout.show(mainPanel, "StartPanel");
        }

        Timer timer = new Timer(speed, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    snakeDirection = nextDirection;

                    if (snakeDirection.equals("UP")) {
                        snakeY = snakePosY.get(0) - 50;
                    }
                    if (snakeDirection.equals("DOWN")) {
                        snakeY = snakePosY.get(0) + 50;
                    }
                    if (snakeDirection.equals("RIGHT")) {
                        snakeX = snakePosX.get(0) + 50;
                    }
                    if (snakeDirection.equals("LEFT")) {
                        snakeX = snakePosX.get(0) - 50;
                    }

                    // Move player
                    snakePosX.addFirst(snakeX);
                    snakePosY.addFirst(snakeY);
                    snakePosX.removeLast();
                    snakePosY.removeLast();

                    // Check collisions
                    itemCollision();
                    collisionDetection();

                    // Update UI
                    scoreLabel.setText("Score: " + score);
                    scoreLabel.revalidate();
                    scoreLabel.repaint();
                    repaint();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    timer.stop(); // stop game
                    JOptionPane.showMessageDialog(GamePanel.this,
                        "Oops! An error occurred during gameplay.\nThe game has stopped.",
                        "Unexpected Error",
                        JOptionPane.ERROR_MESSAGE);

                    // reset to start panel
                    CardLayout cl = (CardLayout) mainPanel.getLayout();
                    cl.show(mainPanel, "StartPanel");
                }
            }
        });

    }

//	public class GameOverPanel extends JPanel{
//		private JButton restartButton;
//
//		public GameOverPanel() {
//			setLayout(new BorderLayout());
//
//	        restartButton = new JButton("Start Game");
//
//	        add(restartButton, BorderLayout.CENTER);
//		}
//		
//		public void restartButtonListener(ActionListener listener) {
//			
//	        restartButton.addActionListener(listener);
//	    }
//	}

}

class Consumables{
    
    int randomTileX;
    int randomTileY;

    LinkedList itemPosXLL = new LinkedList<Integer>();
    LinkedList itemPosYLL = new LinkedList<Integer>();

    public void randomPosition(LinkedList snakePosX, LinkedList snakePosY, int snakeLength) {
        
        Random r = new Random();

        int maxTileX = 10;
        int maxTileY = 10;

        int increment = 50;

        int randomTileX = increment * (r.nextInt(maxTileX+1));
        int randomTileY = increment * (r.nextInt(maxTileY+1));

        itemPosXLL.add(randomTileX); 
        itemPosYLL.add(randomTileY);

        for (int i = 0; i < Math.min(snakeLength, snakePosX.size()); i++) { // Recursively calls the function until a position not on the snake is found
            if(itemPosXLL.get(0).equals(snakePosX.get(i)) && itemPosYLL.get(0).equals(snakePosY.get(i))) {
                itemPosXLL.removeFirst();
                itemPosYLL.removeFirst();
                randomPosition(snakePosX, snakePosY, snakeLength);
            }
        }
        System.out.println("Item Pos Gen: "+ randomTileX+" "+randomTileY);   
    }
}


