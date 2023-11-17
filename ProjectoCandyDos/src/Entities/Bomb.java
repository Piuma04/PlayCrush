package Entities;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.LinkedList;
import java.util.List;

import javax.swing.JLabel;

import Interfaces.Equivalent;
import Interfaces.GameOverOnly;
import Interfaces.PausableObserver;
import Enums.Colour;
import GUI.GraphicalEntity;
import Logic.Block;
import Logic.Board;

public class Bomb extends Entity implements PausableObserver {
    protected GameOverOnly game;
    protected Runnable myTask;
    protected Thread myThread;
    protected int seconds;
    volatile protected boolean stopped;
    protected JLabel myTimer;

    public Bomb(int rowPosition, int columnPosition, GameOverOnly game, int sec) {
        super(rowPosition, columnPosition, Colour.BOMB);
        this.game = game;
        seconds = sec;
        stopped = false;
        myTimer = new JLabel();
        final String EXPLODE = "explosion.gif";

        myTask = () -> {
            while (seconds >= 0 && !stopped) {
                myTimer.setText(String.valueOf(seconds));
                try { Thread.sleep(1000); }
                catch (InterruptedException e) { System.out.println(e.getMessage()); }
                if (!stopped)
                    seconds--;
            }
            if (!stopped) {
                myTimer.setText("");
                gEntity.setSkipQueue(true);
                playGif(EXPLODE);
                game.playBombSound();
                game.finalLost();
            }
        };
        myThread = new Thread(myTask);
    }

    public void destroy() {
        myTimer.setText("F");
        stopped = true;
        game.removePausableObserver(this);
        playGif(explosionGif);
        setImage(null);
    }

    public void setGraphicalEntity(GraphicalEntity graphicalEntity) {
        gEntity = graphicalEntity;

        myTimer.setText(String.valueOf(seconds));
        myTimer.setForeground(Color.WHITE);
        myTimer.setFont( new Font(Font.SANS_SERIF, Font.BOLD, 30));
        gEntity.addComponent(myTimer, BorderLayout.CENTER);
    }

    @Override public boolean isEquivalent(Equivalent e) { return e.isEquivalent(this); }
    @Override public boolean isEqual(Bomb b) { return true; }
    @Override public boolean hasCollateralDamage() { return true; }

    @Override
    public void setPaused(boolean isPaused) {
        stopped = isPaused;
        if (!stopped && !myThread.isAlive()) {
            myThread = new Thread(myTask);
            myThread.start();
        }
    }


    @Override
    public List<Block> getDestroyables(Board b) {
        List<Block> toReturn = new LinkedList<Block>();
        toReturn.add(b.getBlock(row, column));
        return toReturn;
    }

    public String toString() { return super.setStringColor("Q"); }
}
