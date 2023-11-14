package GUI;

import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JCheckBox;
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

    protected static final String[] resources = { "bg_gamedata.png" };
    protected ImageIcon menuBackground;

    protected Game myGame;

    protected Component emptyGlassPanel;

    protected GamePanel gamePanel;
    protected JPanel menuPanel;
    protected ScorePanel scorePanel;

    protected CentralAnimator animator;
    protected int pendingAnimations;
    protected boolean stopInterchanges;

    public Gui(Game game) {

        // minimum width: 700
        final int width = 800;
        final int height = width - 150;
        final Dimension dim = new Dimension(width, height);

        setTitle(gameName);
        setResizable(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setPreferredSize(dim);
        pack();
        setLocationRelativeTo(null);
        emptyGlassPanel = getGlassPane();

        myGame = game;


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
        updateResources();

        animator = new CentralAnimator(this);
        pendingAnimations = 0;
        stopInterchanges = false;

        openPanel(menuPanel);
        //openPanel(gamePanel);

        initializeMenuPanel();
        initializeGamePanel();

        setVisible(true);

    }

    protected void initializeMenuPanel() {
        JLabel menu = new JLabel("MAIN MENU");
        menu.setFont(new Font(menuFont, Font.PLAIN, 60));
        menu.setHorizontalAlignment(JLabel.CENTER);

        JCheckBox changeThemeCheckBox = new JCheckBox("MENU ANTIGUO", false);
        changeThemeCheckBox.setHorizontalAlignment(JCheckBox.CENTER);
        changeThemeCheckBox.addItemListener( (ItemEvent ev) -> {
                setTheme(ev.getStateChange() == ItemEvent.SELECTED);
                if (myGame.isLoaded()) {
                    myGame.reloadLevelWithoutGraphicalUpdate();
                    myGame.resetScore();
                }
        });


        JCheckBox muteCheckBox = new JCheckBox("Mute", false);
        muteCheckBox.addItemListener( (ItemEvent ev) -> {
            if (ev.getStateChange() == ItemEvent.SELECTED) {
                System.out.println("MUTE");
            }
        });

        JButton continueButton = new JButton("Continue Game");
        continueButton.setHorizontalAlignment(JButton.CENTER);
        continueButton.addActionListener( (ActionEvent ev) -> { if (myGame.isLoaded()) openGame(); });
        
        JButton checkMaxScoresButton = new JButton("SCORES");
        checkMaxScoresButton.addActionListener((ActionEvent ev) -> {
            Component toOpen = getGlassPane() == scorePanel ? emptyGlassPanel : scorePanel;
            openOverlayPanel(toOpen);
            //showMaxScores();
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20); // Optional: Add some padding

        JPanel levels = new JPanel(new GridBagLayout());
        for (int i = 1; i <= Game.getAmountLevels(); i++) {
            JButton level = new JButton("Level " + i);
            final int idx_level = i;
            level.addActionListener( (ActionEvent ev) -> { myGame.loadLevel(idx_level); openGame(); resetScore(); });

            gbc.gridx = i - 1;
            gbc.gridy = i - 1;
            levels.add(level, gbc);
        }

        gbc.gridx = Game.getAmountLevels()-1;
        gbc.gridy = 0;
        JButton level_6 = new JButton("Level 6");
        level_6.addActionListener( (ActionEvent ev) -> { myGame.loadLevel(6); openGame(); });
        levels.add(level_6, gbc);

        menuPanel.setLayout(new BorderLayout());
        menuPanel.setFocusable(true);

        JPanel checkBoxesPanel = new JPanel();
        checkBoxesPanel.setLayout(new BoxLayout(checkBoxesPanel, BoxLayout.Y_AXIS));

        checkBoxesPanel.add(muteCheckBox);
        checkBoxesPanel.add(changeThemeCheckBox);

        JPanel topPanel = new JPanel(new BorderLayout());
        JPanel centerPanel = new JPanel(new BorderLayout());
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        topPanel.add(checkMaxScoresButton, BorderLayout.WEST);
        topPanel.add(menu, BorderLayout.CENTER);
        topPanel.add(checkBoxesPanel, BorderLayout.EAST);

        centerPanel.add(levels, BorderLayout.CENTER);

        bottomPanel.add(continueButton);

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
                    case KeyEvent.VK_S:     { if (!animator.isActive() && !myGame.isAnimating()) myGame.swap(Game.DOWN); break; }
                    case KeyEvent.VK_A:     { if (!animator.isActive() && !myGame.isAnimating()) myGame.swap(Game.LEFT); break; }
                    case KeyEvent.VK_D:     { if (!animator.isActive() && !myGame.isAnimating()) myGame.swap(Game.RIGHT); break; }
                    case KeyEvent.VK_O:     { if (!animator.isActive()) myGame.lost(); break; }
                    case KeyEvent.VK_J:     { System.out.println(gamePanel.boardPanel.getComponents().length); break; }
                    case KeyEvent.VK_ESCAPE:
                    case KeyEvent.VK_P:     {  if (!animator.isActive() && !myGame.isAnimating()) openMenu(); break; }
                    //case KeyEvent.VK_P:     { executeAfterAnimation(() -> { openMenu(); }); break; }
                }
            }
        });
    }

    public void openPanel(JPanel panel) { setContentPane(panel); panel.requestFocus(true); }
    public void openOverlayPanel(Component component) {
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

    private void resetScore() {
        myGame.resetScore();
        updateScore(0);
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
    public void showMessage(String message) { JOptionPane.showMessageDialog(getContentPane(), message); }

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

    @Override public void animateMovement(Drawable c) { animator.animateChangePosition(c); }
    @Override public void animateChangeState(Drawable c) { animator.animateChangeState(c); }
    @Override public void playSound(SoundPlayer sound) { animator.playSound(sound); }

    public int getPendingAnimations() { return pendingAnimations; }

    synchronized public void setTheme(boolean old) {
        Resources.setTheme(old ? 1 : 0);
        gamePanel.updateResources();
        updateResources();
        menuPanel.repaint();
    }

    public void updateResources() {
        Dimension s = menuPanel.getPreferredSize();
        menuBackground = new ImageIcon(Resources.getImagesFolderPath() + resources[0]);
        menuBackground.setImage(menuBackground.getImage().getScaledInstance(s.width, s.height, 0));
    }

    public void close() { this.dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING)); }

	public String requestPlayerName() {
	    return "Nombre";
		//return JOptionPane.showInputDialog(getContentPane(), "Ingrese su nombre");
	}

    @Override public void deleteDrawable(Drawable drawable) { gamePanel.removeEntity(drawable); }
}