package Logic;

import java.util.ArrayList;
import java.util.List;

import GUI.Gui;
import Interfaces.Equivalent;
import Interfaces.GameOverOnly;
import Interfaces.PausableObserver;
import VisualPlayers.SoundPlayer;

public class Game implements GameOverOnly {

    private static int label_size = 80;
    private static final SoundPlayer backgroundMusic = new SoundPlayer("ps/introMusic.wav");
    private static final SoundPlayer lostSound = new SoundPlayer("ps/ps2error.wav");

    public static final int UP = 15000;
    public static final int DOWN = 15001;
    public static final int LEFT = 15002;
    public static final int RIGHT = 15003;

    private Gui myGui;
    private Board myBoard;
    private Level myLevel;
    private Timer myTimer;
    private int lives;
    private boolean animationNextLevel;
    private Score score;
    private List<PausableObserver> pausableObservers;

    public Game() {
        myGui = new Gui(this);
        myTimer = new Timer(this, myGui);
        score = new Score();
        lives = 3;
        pausableObservers = new ArrayList<>();
    }

    public void startBackgroundMusic() { backgroundMusic.loop(); }
    public void stopBackgroundMusic() { backgroundMusic.stop();}

    public void loadLevel(int level) {
        resetPausableObservers();
        myGui.reset();
        myBoard = new Board(myGui);
        myLevel = LevelGenerator.generateLevel("level" + String.valueOf(level) + ".txt", myBoard, this, myGui);
        myGui.updateLives(lives);
        myTimer.startTimer(myLevel.getTimeLimit());
    }

    public void reloadLevelWithoutGraphicalUpdate() {
        loadLevel(myLevel.getCurrentLevel());
        setPaused(true);
    }

    public void swap(int direction) {
        List<Equivalent> destroyed = myBoard.swap(direction);
        update(destroyed);
    }

    public void move(int direction) {
        myBoard.movePlayerDirection(direction);
    }

    public void timerEnded() { if (!animationNextLevel && !myLevel.lost()) { lost(); } }

    public void update(List<Equivalent> destroyed) {

        myLevel.update(destroyed);
        final int currentScore = score.update(destroyed);
        myGui.executeAfterAnimation(() -> { myGui.updateScore(currentScore); });
    }

    public void win() {
        if (!isAnimating()) {
            startAnimation();
            myGui.executeAfterAnimation(() -> {
                if (myLevel.isLastLevel())
                    _finalWin();
                else
                    _win();
                endAnimation();
            });
        }
    }

    private void _finalWin() {
        setPaused(true);
        myGui.showMessage("Felicitaciones! Ha ganado el juego");
        score.save(myGui.requestPlayerName());
        myGui.close();
    }

    private void _win() {
        setPaused(true);
        myGui.showMessage("Siguiente nivel?");
        loadLevel(myLevel.getCurrentLevel()+1);
    }

    synchronized public void lost() {
        if (!isAnimating()) {
            startAnimation();
            myGui.executeAfterAnimation(() -> {
                if (lives == 1)
                    _finalLost();
                else
                    _lost();
                endAnimation();
            });
        }
    }

    private void _lost() {
        setPaused(true);
        lives--;
        myGui.updateLives(lives);
        lostSound.play();
        myGui.showMessage("Perdio una vida, reintente!");
        loadLevel(myLevel.getCurrentLevel());
        setPaused(false);
    }

    @Override
    synchronized public void finalLost() {
        if (!isAnimating()) {
            startAnimation();
            myGui.executeAfterAnimation(() -> {
                _finalLost();
                endAnimation();
            });
        }
    }

    public void _finalLost() {
        setPaused(true);
        lostSound.play();
        myGui.showMessage("Perdio el juego");
        score.save(myGui.requestPlayerName());
        myGui.close();
    }

    @Override public void addPausableObserver(PausableObserver toAdd) { pausableObservers.add(toAdd); }
    @Override public void removePausableObserver(PausableObserver poToRemove) { pausableObservers.remove(poToRemove); }
    public void setPaused(boolean isPaused) {
        myTimer.setPaused(isPaused);
        for (PausableObserver e : pausableObservers)
            e.setPaused(isPaused);

        if (isPaused)
            stopBackgroundMusic();
        else
            startBackgroundMusic();
    }
    private void resetPausableObservers() {
        for (PausableObserver e : pausableObservers)
            e.setPaused(true);
        pausableObservers = new ArrayList<>();
    }

    public void startAnimation() { animationNextLevel = true; }
    public void endAnimation() { animationNextLevel = false; }
    public boolean isAnimating() { return animationNextLevel; }

    public static int getLabelSize() { return label_size; }
    public static void setLabelSize(int size) { label_size = size; }

    public boolean isLoaded() { return myLevel != null; }
    public static final int getAmountLevels() { return Level.getAmountLevels(); }

    public void resetScore() { score.resetScore(); }
}
