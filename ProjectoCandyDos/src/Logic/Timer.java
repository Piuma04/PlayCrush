package Logic;

import javax.swing.SwingUtilities;

import GUI.Gui;
import Interfaces.PausableObserver;

public class Timer implements PausableObserver{

    private Gui myGui;
    private Game myGame;
    private long seconds, minutes;
    volatile private boolean stopped;
    volatile private boolean canFinish;
    volatile private boolean finished;
    private Runnable myTask;
    private Thread myThread;

    public Timer(Game game, Gui gui) {
        super();
        myGame = game;
        myGui = gui;
        seconds = 0;
        minutes = 0;
        stopped = true;
        canFinish = true;
        finished = false;
        
        myTask = () -> {
            myGui.setTime(String.format("%02d", minutes) + ":" + String.format("%02d", seconds));
            while ((seconds > 0 || minutes > 0) && !stopped) {
                try { Thread.sleep(1000); } catch (InterruptedException e) { System.out.println(e.getMessage()); }
                seconds--;
                if (seconds < 0) {
                    minutes--;
                    seconds = 59;
                }
                finished = seconds <= 0 && minutes <= 0; 
                myGui.setTime(String.format("%02d", minutes) + ":" + String.format("%02d", seconds));
            }
            if (!stopped && canFinish && finished)
                SwingUtilities.invokeLater(() -> { myGame.timerEnded(); });
        };

        myThread = new Thread(myTask);
    }

    public void startTimer(long time) {
        minutes = time / 60;
        seconds = time % 60;
        canFinish = true;
        setPaused(false);
    }

    @Override
    public void setPaused(boolean stopped) {
        this.stopped = stopped;
        if (!stopped && !myThread.isAlive()) {
            myThread = new Thread(myTask);
            myThread.start();
        }
    }
    @Override
    public void finish() { canFinish = false; }

    @Override
    public String toString() { return "Paused: " + stopped + " "+ minutes + ":" + seconds;  }

}
