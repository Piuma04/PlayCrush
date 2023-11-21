package Enums;

public enum Colour {
    NONE,
    RED(SCORE_VALUES.RED), YELLOW(SCORE_VALUES.YELLOW), GREEN(SCORE_VALUES.GREEN), PURPLE(SCORE_VALUES.PURPLE), BLUE(SCORE_VALUES.BLUE),
    GLAZED(SCORE_VALUES.GLAZED), BOMB(SCORE_VALUES.BOMB);

    private final int score;
    private Colour() { score = 0; }
    private Colour(int score) { this.score = score; }
    public int getValue() { return score; }
}
