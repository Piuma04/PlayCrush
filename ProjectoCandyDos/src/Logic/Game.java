package Logic;

import java.util.ArrayList;
import java.util.List;
import GUI.Gui;
import Interfaces.Equivalent;
import Interfaces.GameOverOnly;
import Interfaces.PausableObserver;

public class Game implements GameOverOnly {

    private static int label_size = 80;

    public static final int UP = 15000;
    public static final int DOWN = 15001;
    public static final int LEFT = 15002;
    public static final int RIGHT = 15003;

    private final int SCORE_SIGNIFICANT_PROGRESS = 500;

    private Gui myGui;
    private Board myBoard;
    private Level myLevel;
    private Timer myTimer;
    private int lives;
    private boolean animationNextLevel;
    private Score score;
    private int lastLevelScore;
    private List<PausableObserver> pausableObservers;

    public Game() {
        myGui = new Gui(this);
        myTimer = new Timer(this, myGui);
        score = new Score();
        lastLevelScore = 0;
        lives = 3;
        pausableObservers = new ArrayList<>();
    }

    public void loadLevel(int level) {
        resetPausableObservers();
        myGui.reset();
        myBoard = new Board(myGui);
        myLevel = LevelGenerator.generateLevel("level" + String.valueOf(level) + ".txt", myBoard, this, myGui);
        myGui.updateLives(lives);
        myTimer.startTimer(myLevel.getTimeLimit());

        lastLevelScore = score.get();
        setScore(lastLevelScore);
    }

    public void reloadLevelWithoutGraphicalUpdate() {
        setScore(lastLevelScore);
        loadLevel(myLevel.getCurrentLevel());
        setPaused(true);
    }

    public void swap(int direction) {
        List<Equivalent> destroyed = myBoard.swap(direction);
        update(destroyed);
        // if won do not enter.
        if (!destroyed.isEmpty()) {
            boolean notMovesAvailable = myBoard.getHint().isEmpty();
            if (notMovesAvailable) {
                reshuffle();
            }
        }
    }

    public void reshuffle() {
        myGui.executeAfterAnimation( () -> {
            myGui.showMessage("Reshuffle", "continue");
            update(myBoard.reshuffle());
            if (myBoard.getHint().isEmpty()) {
                reshuffle();
            }
        });

    }

    public void move(int direction) {
        myBoard.movePlayerDirection(direction);
    }

    public void timerEnded() { if (!animationNextLevel && !myLevel.lost()) { lost(); } }

    public void update(List<Equivalent> destroyed) {
        final int currentScore = score.update(destroyed);
        myGui.executeAfterAnimation(() -> { myGui.updateScore(currentScore); });
        myLevel.update(destroyed);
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
        myGui.playWinSound();
        myGui.showMessage("Triumph is yours!", "Exit");
        score.save(myGui.requestPlayerName());
        myGui.close();
    }

    private void _win() {
        setPaused(true);
        myGui.playWinSound();
        myGui.showMessage("Next Level", "Continue");
        int newLevel = myLevel.getCurrentLevel()+1;
        loadLevel(newLevel);
        myGui.notifyNextLevel(newLevel);
        setPaused(false);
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
        myGui.stopBackgroundMusic();
        myGui.playGameOverSound();

        myGui.showMessage("Level Lost", "Try again");
        myGui.continueBackgroundMusic();

        setScore(lastLevelScore);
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
        myGui.stopBackgroundMusic();
        myGui.playGameOverSound();
        myGui.showMessage("GAME OVER", "Exit");
        score.save(myGui.requestPlayerName());
        myGui.close();
    }

    @Override public void addPausableObserver(PausableObserver toAdd) { pausableObservers.add(toAdd); }
    @Override public void removePausableObserver(PausableObserver poToRemove) { pausableObservers.remove(poToRemove); }
    public void setPaused(boolean isPaused) {
        myTimer.setPaused(isPaused);
        for (PausableObserver e : pausableObservers)
            e.setPaused(isPaused);
    }
    private void resetPausableObservers() {
        for (PausableObserver e : pausableObservers)
            e.setPaused(true);
        pausableObservers = new ArrayList<>();
    }
    @Override
    public void playBombSound() { myGui.playBombSound(); }

    public void startAnimation() { animationNextLevel = true; }
    public void endAnimation() { animationNextLevel = false; }
    public boolean isAnimating() { return animationNextLevel; }

    public static int getLabelSize() { return label_size; }
    public static void setLabelSize(int size) { label_size = size; }

    public boolean isLoaded() { return myLevel != null; }
    public static final int getAmountLevels() { return Level.getAmountLevels(); }

    public boolean hasSignificantLevelProgress() { return score.get() - lastLevelScore >= SCORE_SIGNIFICANT_PROGRESS; }

    public int getLastLevelScore() { return lastLevelScore; }
    public void setScore(int newScore) {
        score.set(newScore);
        myGui.updateScore(newScore);
    }

	public void getHint() {
		for(Block b : myBoard.getHint())
            b.getEntity().getGraphicalEntity().notifyHint();
    }
}
