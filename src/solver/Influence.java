package solver;

import java.util.List;

public class Influence {

    private final int[] influenceScores;
    private final int width;
    private final int height;

    // constructor
    public Influence(char[][] map, List<Coordinate> goals) {
        this.height = map.length;
        this.width = map[0].length;
        this.influenceScores = getInfluenceScores(map, goals);
    }

}
