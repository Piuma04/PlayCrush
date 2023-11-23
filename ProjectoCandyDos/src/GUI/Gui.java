package GUI;

import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.WindowEvent;

import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JOptionPane;

import Logic.Game;
import VisualPlayers.Resources;
import VisualPlayers.SoundPlayer;
import Interfaces.VisualEntity;
import Animations.CentralAnimator;


@SuppressWarnings("serial")
public class Gui extends JFrame implements GuiAnimable, GuiNotifiable {

    private static final String gameName = "PlayCrush";
    private static final String menuFont = "Helvetica";

    protected ImageIcon menuBackground;

    protected JLabel levelLabels[];
    protected JLabel muteLabel;
    protected JLabel menuTypeLabel;
    protected JLabel menuTitleLabel;

    protected ImageIcon continueLabelIcon;
    protected ImageIcon continueLabelIconHover;

    protected ImageIcon scoreLabelIcon;
    protected ImageIcon scoreLabelIconHover;

    protected boolean bMuted;

    protected Game myGame;

    protected Component emptyGlassPanel;

    protected GamePanel gamePanel;
    protected JPanel menuPanel;
    protected ScorePanel scorePanel;

    protected SoundManager soundManager;

    protected CentralAnimator animator;
    protected int pendingAnimations;
    protected boolean stopInterchanges;

    public Gui(Game game) {

        // minimum width: 700
        final int width = 800;
        final int height = width - 150;
        final Dimension dim = new Dimension(width, height);

        setTitle(gameName);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setPreferredSize(dim);
        pack();
        setLocationRelativeTo(null);
        emptyGlassPanel = getGlassPane();

        myGame = game;
        soundManager = new SoundManager();
        soundManager.loopBackgroundMusic();

        gamePanel = new GamePanel(getContentPane().getSize());
        menuPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                menuBackground.paintIcon(this, g, 0, 0);
            }
        };

        scorePanel = new ScorePanel();

        menuPanel.setPreferredSize(getContentPane().getSize());
        scorePanel.setPreferredSize(getContentPane().getSize());

        animator = new CentralAnimator(this);
        pendingAnimations = 0;
        stopInterchanges = false;

        initializeMenuPanel();
        initializeGamePanel();

        updateResources();
        bMuted = true;
        toggleMuteState();

        levelLabels[0].setVisible(true);

        openPanel(menuPanel);
        //openPanel(gamePanel);

        setVisible(true);

    }

    protected void initializeMenuPanel() {
        Dimension size = getPreferredSize();
        
        
        menuTitleLabel = new JLabel();
        
        ImageIcon menuLabelIcon = new ImageIcon(Resources.getMenuIconPath());
        menuLabelIcon.setImage(menuLabelIcon.getImage().getScaledInstance(size.width/2, size.height/5, Image.SCALE_SMOOTH));
        menuTitleLabel.setIcon(menuLabelIcon);
        
        menuTitleLabel.setHorizontalAlignment(JLabel.CENTER);

        final Color MOUSE_HOVER_COLOR = new Color(210, 210, 210);

        int padding = 10;
        final Border borderPadding = BorderFactory.createEmptyBorder(padding, padding, padding, padding);

        menuTypeLabel = new JLabel();
        menuTypeLabel.setBorder(borderPadding);
        menuTypeLabel.setBackground(MOUSE_HOVER_COLOR);
        menuTypeLabel.setOpaque(false);
        menuTypeLabel.addMouseListener(new MouseAdapter() {

                            @Override
                            public void mousePressed(MouseEvent e) {
                                menuTypeLabel.setOpaque(false);

                                if (myGame.isLoaded()) {

                                    if (myGame.hasSignificantLevelProgress()) {
                                        if (askUserMayLoseLive("You will forfeit one life.")) {
                                            openGame();
                                            myGame.lost();
                                            nextTheme();
                                            myGame.reloadLevelWithoutGraphicalUpdate();
                                            myGame.setPaused(false);
                                            gamePanel.repaint();
                                        }
                                    } else {
                                        if (askUserMayLoseLive("The game in progress will be reloaded.\nDo you wish to proceed?")) {
                                            nextTheme();
                                            myGame.reloadLevelWithoutGraphicalUpdate();
                                        }
                                    }
                                } else {
                                    nextTheme();
                                }
                                menuTypeLabel.repaint();
                            }

                            @Override
                            public void mouseEntered(MouseEvent e) {
                                menuTypeLabel.setOpaque(true);
                                menuTypeLabel.repaint();
                            }

                            @Override
                            public void mouseExited(MouseEvent e) {
                                menuTypeLabel.setOpaque(false);
                                menuTypeLabel.repaint();
                            }
                        });

        muteLabel = new JLabel();
        muteLabel.setBorder(borderPadding);

        muteLabel.setBackground(MOUSE_HOVER_COLOR);
        muteLabel.setOpaque(false);
        muteLabel.addMouseListener(new MouseAdapter() {
                            @Override
                            public void mousePressed(MouseEvent e) {
                                muteLabel.setOpaque(false);
                                // MUTE
                                toggleMuteState();

                                muteLabel.repaint();
                            }

                            @Override
                            public void mouseEntered(MouseEvent e) {
                                muteLabel.setOpaque(true);
                                muteLabel.repaint();
                            }

                            @Override
                            public void mouseExited(MouseEvent e) {
                                muteLabel.setOpaque(false);
                                muteLabel.repaint();
                            }
                        });

        continueLabelIcon = new ImageIcon();
        continueLabelIconHover = new ImageIcon();

        JLabel continueLabel = new JLabel();
        continueLabel.setHorizontalAlignment(JButton.CENTER);
        continueLabel.setIcon(continueLabelIcon);
        
        continueLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                continueLabel.setIcon(continueLabelIcon);
                if (!myGame.isLoaded())
                    myGame.loadLevel(1);
                openGame();
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                continueLabel.setIcon(continueLabelIconHover);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                continueLabel.setIcon(continueLabelIcon);
            }
        });

        scoreLabelIcon = new ImageIcon();
        scoreLabelIconHover = new ImageIcon();

        JLabel checkMaxScoresLabel = new JLabel();
        checkMaxScoresLabel.setIcon(scoreLabelIcon);
        checkMaxScoresLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Component toOpen = getGlassPane() == scorePanel ? emptyGlassPanel : scorePanel;
                openOverlayPane(toOpen);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                checkMaxScoresLabel.setIcon(scoreLabelIconHover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                checkMaxScoresLabel.setIcon(scoreLabelIcon);
            }
        });


        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20); // Optional: Add some padding

        levelLabels = new JLabel[Game.getAmountLevels()];
        JPanel levels = new JPanel(new GridBagLayout());
        for (int i = 1; i <= Game.getAmountLevels(); i++) {
            final int idx_level = i;
            JLabel level = new JLabel();
            levelLabels[idx_level-1] = level;
            level.setBackground(MOUSE_HOVER_COLOR);
            level.setOpaque(false);
            level.setVisible(false);

            level.addMouseListener(new MouseAdapter() {
                                @Override
                                public void mousePressed(MouseEvent e) {
                                    level.setOpaque(false);
                                    boolean bEnterLevel = true;

                                    if (myGame.isLoaded() && myGame.hasSignificantLevelProgress()) {
                                        if(askUserMayLoseLive("You will forfeit one life.")) {
                                            bEnterLevel = false;
                                            openGame();
                                            myGame.lost();
                                        }
                                        else {
                                            bEnterLevel = false;
                                        }
                                    }
                                    
                                    if (bEnterLevel) {
                                        myGame.setScore(myGame.getLastLevelScore());
                                        myGame.loadLevel(idx_level);
                                        openGame();
                                    }

                                    level.repaint();
                                }

                                @Override
                                public void mouseEntered(MouseEvent e) {
                                    level.setOpaque(true);
                                    level.repaint();
                                }

                                @Override
                                public void mouseExited(MouseEvent e) {
                                    level.setOpaque(false);
                                    level.repaint();
                                }
                            });

            gbc.gridx = i - 1;
            gbc.gridy = i - 1;
            levels.add(level, gbc);
        }

        menuPanel.setLayout(new BorderLayout());
        menuPanel.setFocusable(true);

        JPanel checkBoxesPanel = new JPanel();
        checkBoxesPanel.setLayout(new BoxLayout(checkBoxesPanel, BoxLayout.Y_AXIS));

        checkBoxesPanel.add(muteLabel);
        checkBoxesPanel.add(menuTypeLabel);

        JPanel topPanel = new JPanel(new BorderLayout());
        JPanel centerPanel = new JPanel(new BorderLayout());
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        topPanel.add(checkMaxScoresLabel, BorderLayout.WEST);
        topPanel.add(menuTitleLabel, BorderLayout.CENTER);
        topPanel.add(checkBoxesPanel, BorderLayout.EAST);

        centerPanel.add(levels, BorderLayout.CENTER);

        bottomPanel.add(continueLabel);

        checkBoxesPanel.setOpaque(false);
        levels.setOpaque(false);
        topPanel.setOpaque(false);
        centerPanel.setOpaque(false);
        bottomPanel.setOpaque(false);
        // Add panels to the frame
        menuPanel.add(topPanel, BorderLayout.NORTH);
        menuPanel.add(centerPanel, BorderLayout.CENTER);
        menuPanel.add(bottomPanel, BorderLayout.SOUTH);
    }

    protected void initializeGamePanel() {
        gamePanel.setFocusable(true);
        gamePanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch(e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:  { myGame.move(Game.LEFT); break; }
                    case KeyEvent.VK_RIGHT: { myGame.move(Game.RIGHT); break; }
                    case KeyEvent.VK_UP:    { myGame.move(Game.UP); break; }
                    case KeyEvent.VK_DOWN:  { myGame.move(Game.DOWN); break; }
                    case KeyEvent.VK_W:     { if (!animator.isActive() && !myGame.isAnimating()) myGame.swap(Game.UP); break; }
                    case KeyEvent.VK_A:     { if (!animator.isActive() && !myGame.isAnimating()) myGame.swap(Game.LEFT); break; }
                    case KeyEvent.VK_S:     { if (!animator.isActive() && !myGame.isAnimating()) myGame.swap(Game.DOWN); break; }
                    case KeyEvent.VK_D:     { if (!animator.isActive() && !myGame.isAnimating()) myGame.swap(Game.RIGHT); break; }
                    case KeyEvent.VK_O:     { if (!animator.isActive()) myGame.lost(); break; }
                    case KeyEvent.VK_ESCAPE:
                    case KeyEvent.VK_P:     {  if (!animator.isActive() && !myGame.isAnimating()) openMenu(); break; }
                    case KeyEvent.VK_I:     {  if (!animator.isActive() && !myGame.isAnimating()) myGame.showHint(); break; }
                }
            }
        });
    }


    public void toggleMuteState() {

        bMuted = !bMuted;
        int newSize = Game.getLabelSize()/2;

        soundManager.setMute(bMuted);

        String currentMutedPath = bMuted ? Resources.getMuteImage() : Resources.getSoundImage(); 
        ImageIcon temp = new ImageIcon(currentMutedPath);
        temp.setImage(temp.getImage().getScaledInstance(newSize, newSize, 0));

        muteLabel.setIcon(temp);
    }

    public void openPanel(JPanel panel) { setContentPane(panel); panel.requestFocus(true); }
    public void openOverlayPane(Component component) {
        //getGlassPane().setVisible(false);
        setGlassPane(component);
        component.setVisible(true);
        //panel.requestFocus(true);
    }

    public void openGame() {
        openPanel(gamePanel);
        myGame.setPaused(false);
       }

    public void openMenu() {
        openPanel(menuPanel);
        myGame.setPaused(true);
    }



    public void associateVisualEntity(VisualEntity e) {
        Drawable drawable = new Drawable(this, e, e.getPicSize());
        gamePanel.addEntity(drawable);
        e.setGraphicalEntity(drawable);
    }

    public void showObjective(List<String> entities, List<Integer> remaining) { gamePanel.showObjective(entities, remaining); }
    public void updateGraphicObjective(List<Integer> list) { gamePanel.updateGraphicObjective(list); }
    public void updateLives(int lives)        { gamePanel.updateLives(lives); }
    public void updateMoves(int i)            { gamePanel.updateMoves(i); }
    public void updateScore(int i)            { gamePanel.updateScore(i); }
    public void setCurrentLevel(String level) { gamePanel.setCurrentLevel(level); }
    public void setTime(String timeString)    { gamePanel.setTime(timeString); }
    public void setLevelType(String type)     { gamePanel.setLevelType(type); }
    public void reset()                       { gamePanel.reset(); }

    public int chooseLevel() { return Integer.valueOf(JOptionPane.showInputDialog(getContentPane(), "Ingrese el nivel")); }
    public void showMessage(String message, String buttonMessage) {
        new MessageDialog(this, message, buttonMessage);
    }

    public void executeAfterAnimation(Runnable r) { animator.executeAfterAnimation(r); }

    @Override
    synchronized public void notifyAnimationInProgress() {
            pendingAnimations++;
            stopInterchanges = true;
    }
    
    @Override
    synchronized public void notifyAnimationEnd() {
        pendingAnimations--;
        stopInterchanges = pendingAnimations > 0;
    }

    public void notifyNextLevel(int nextLevel) {
        JLabel oldLevelLabel = levelLabels[nextLevel-2];
        MouseListener[] listeners = oldLevelLabel.getMouseListeners();
        for (MouseListener listener : listeners)
            oldLevelLabel.removeMouseListener(listener);

        levelLabels[nextLevel-1].setVisible(true);
    }

    @Override public void animateMovement(Drawable c) { animator.animateChangePosition(c); }
    @Override public void animateChangeState(Drawable c) { animator.animateChangeState(c); }
    @Override public void animateHint(Drawable c) { animator.animateHint(c); }
    @Override public void playExplosionSound() { animator.playExplosionSound(); }
    @Override public void deleteDrawable(Drawable drawable) { gamePanel.removeEntity(drawable); }

    public int getPendingAnimations() { return pendingAnimations; }

    synchronized public void setTheme(int theme) {
        Resources.setTheme(theme);
        gamePanel.updateResources();
        updateResources();
        menuPanel.repaint();
    }

    synchronized public void nextTheme() {
        setTheme((Resources.getTheme() + 1) % Resources.getAmountThemes());
    }

    public void updateResources() {
        Dimension size = menuPanel.getPreferredSize();
        menuBackground = new ImageIcon(Resources.getBackgroundImage());
        menuBackground.setImage(menuBackground.getImage().getScaledInstance(size.width, size.height, 0));

        menuTitleLabel.setForeground(Resources.getForegroundColor());

        int newSize = Game.getLabelSize()/2;

        ImageIcon temp;
        for (int i = 0; i < levelLabels.length; i++) {
            temp = new ImageIcon(Resources.getImagesFolderPath() + "Levels/" + (i+1) + ".png");
            temp.setImage(temp.getImage().getScaledInstance(newSize, newSize, 0));
            levelLabels[i].setIcon(temp);
        }

        temp = new ImageIcon(Resources.getLifeGif());
        temp.setImage(temp.getImage().getScaledInstance(newSize, newSize, 0));
        menuTypeLabel.setIcon(temp);

        ImageIcon menuLabelIcon = new ImageIcon(Resources.getMenuIconPath());
        menuLabelIcon.setImage(menuLabelIcon.getImage().getScaledInstance(size.width/2, size.height/5, Image.SCALE_SMOOTH));
        menuTitleLabel.setIcon(menuLabelIcon);
        
        int continueIconWidth = size.width/8;
        int continueIconHeight = continueIconWidth;
        temp = new ImageIcon(Resources.getContinueImage());
        continueLabelIcon.setImage(temp.getImage().getScaledInstance(continueIconWidth, continueIconHeight, Image.SCALE_SMOOTH));

        temp = new ImageIcon(Resources.getContinueHoverImage());
        continueLabelIconHover.setImage(temp.getImage().getScaledInstance(continueIconWidth, continueIconHeight, Image.SCALE_SMOOTH));


        int scoreIconWidth = size.width/5;
        int scoreIconHeight = size.height/8;
        temp = new ImageIcon(Resources.getScoresImage());
        scoreLabelIcon.setImage(temp.getImage().getScaledInstance(scoreIconWidth, scoreIconHeight, Image.SCALE_SMOOTH));

        temp = new ImageIcon(Resources.getScoresHoverImage());
        scoreLabelIconHover.setImage(temp.getImage().getScaledInstance(scoreIconWidth, scoreIconHeight, Image.SCALE_SMOOTH));

        soundManager.loopBackgroundMusic();
    }

    public void close() { this.dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING)); }
    public boolean askUserMayLoseLive(String message) {
        return JOptionPane.showConfirmDialog(null, message, "WARNING", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public void stopBackgroundMusic() { soundManager.stopBackgroundMusic(); }
    public void continueBackgroundMusic() { soundManager.loopBackgroundMusic(); }
    public void playGameOverSound() { soundManager.gameOver(); }
    public void playBlockMoveSound() { soundManager.blockMove(); }
    public void playEntityMoveSound() { soundManager.entityMove(); }
    public void playBombSound() { soundManager.bombExplosion(); }
    public void playWinSound() { soundManager.win(); }

    public SoundPlayer getExplosionSound() { return soundManager.getExplosionSound(); }

    public String requestPlayerName() {
        return JOptionPane.showInputDialog(getContentPane(), "Ingrese su nombre");
    }

}