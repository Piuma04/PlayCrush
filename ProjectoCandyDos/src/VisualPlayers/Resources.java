package VisualPlayers;

import java.awt.Color;
import java.util.LinkedList;
import java.util.List;

public class Resources {
    private static int theme = 0;
    private static String[] themes = { "PlayCrush", "CandyCrush" };
    private static Color[] foregroundColors = { Color.WHITE, Color.DARK_GRAY };
    private static List<Observer> observers = new LinkedList<Observer>();

    private Resources() {};

    public static void setTheme(int id) {
        theme = id > themes.length - 1 ? theme : id;
        notifyObservers();
    }

    public static int getTheme() { return theme; }
    public static int getAmountThemes() { return themes.length; }

    public static String getMenuImagesFolderPath() { return "src/resources/menu/"; }
    public static String getImagesFolderPath() { return "src/resources/" + themes[theme] + "/images/"; }
    public static String getAudioFolderPath()  { return "src/resources/" + themes[theme] + "/music/"; }
    public static String getLevelsFolderPath() { return "src/resources/levels/"; }
    public static String getScorePath() { return "src/resources/levels/scores.txt"; }
    public static Color getForegroundColor() { return foregroundColors[theme]; }

    public static String getBoardGif() { return getImagesFolderPath() + "bg_board.gif"; }
    public static String getBackgroundImage() { return getImagesFolderPath() + "background.png"; }
    public static String getLifeGif() { return getImagesFolderPath() + "life.gif"; }
    
    public static String getContinueImage() { return getImagesFolderPath() + "Continue.png"; }
    public static String getContinueHoverImage() { return getImagesFolderPath() + "ContinueHover.png"; }

    public static String getSoundImage() { return getMenuImagesFolderPath() + "Sound.png"; }
    public static String getMuteImage() { return getMenuImagesFolderPath() + "Mute.png"; }

    public static String getScoresImage() { return getImagesFolderPath() + "Scores.png"; }
    public static String getScoresHoverImage() { return getImagesFolderPath() + "ScoresHover.png"; }
    
    public static String getMenuIconPath()  { return getImagesFolderPath() + "MainMenu.png"; }

    // START SUBJECT METHODS.
    public static void registerObserver(Observer observer) { observers.add(observer); }
    public static void removeObserver(Observer observer) { observers.remove(observer); }

    public static void notifyObservers() {
        for (Observer observer : observers)
            observer.update(theme);
    }
    // END SUBJECT METHODS.
}

