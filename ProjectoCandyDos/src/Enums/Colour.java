package Enums;

public enum Colour {
    NONE,
    RED(5), YELLOW(20), GREEN(10), PURPLE(25), BLUE(20),
    GLAZED(25), BOMB(150);

    private final int score;
    private Colour() { score = 0; }
    private Colour(int score) { this.score = score; }
    public int getValue() { return score; }
}
