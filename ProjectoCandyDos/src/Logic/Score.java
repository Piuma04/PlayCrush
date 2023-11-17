package Logic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import Interfaces.Equivalent;
import VisualPlayers.Resources;


public class Score {

    public static final int MAX_USERS = 5;
    private static final String SCORE_FILENAME = Resources.getScorePath();
    private int score;

    public Score() { score = 0; }

    public int update(List<Equivalent> values) {
        for (Equivalent e : values)
            score += e.getScore();
        return score;
    }

    public int get() { return score; }
    public void set(int newScore) { score = newScore; }

    public void save(String playerName) {
        List<String> maxScores = LevelGenerator.readFileLines(SCORE_FILENAME);
        maxScores.add(playerName + "," + score);
        Collections.sort(maxScores, new Comparator<String>() {
            @Override
            public int compare(String lhs, String rhs) {
                // -1 - less than, 1 - greater than, 0 - equal, all inversed for descending
                int _lhs = Integer.parseInt(lhs.split(",")[1]);
                int _rhs = Integer.parseInt(rhs.split(",")[1]);
                return _lhs > _rhs ? -1 : (_lhs < _rhs) ? 1 : 0;
            }
        });

        while (maxScores.size() > MAX_USERS)
            maxScores.remove(MAX_USERS);

        try {
            Files.write(Paths.get(SCORE_FILENAME), maxScores);
        } catch (IOException e)  { System.err.println("Error writing to file: " + e.getMessage()); }
    }
}
