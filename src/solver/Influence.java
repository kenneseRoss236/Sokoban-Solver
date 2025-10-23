package solver;

import java.util.*;

public class Influence {

    private final int width;
    private final int height;
    private final int[] alternativeScores; // flattened (y * width + x)

    public Influence(char[][] map, List<Coordinate> boxes) {
        this.height = map.length;
        this.width = map[0].length;
        this.alternativeScores = computeInfluenceScores(map, boxes);
    }


    public int getAlternativeScore(int x, int y) {
        //bounds check copypaste
        if (x < 0 || x >= width || y < 0 || y >= height)
            return 0;
        return alternativeScores[y * width + x];
    }

    private int[] computeInfluenceScores(char[][] map, List<Coordinate> boxes) {
        int[] influenceMap = new int[width * height];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                // skip walls influence is 0
                if (map[y][x] == '#') {
                    influenceMap[x + y * width] = 0;
                    continue;
                }

                int influence = computeInfluence(map, boxes, x, y);
                influenceMap[x + y * width] = influence;
            }
        }

        return influenceMap;
    }

    private int computeInfluence(char[][] map, List<Coordinate> boxes, int centerX, int centerY) {
        int score = 0;
        int[][] directions = {
                {0, -1},  // up
                {0, 1},   // down
                {-1, 0},  // left
                {1, 0}    // right
        };

        for (int[] dir : directions) {
            int dx = dir[0]; // change in x direction
            int dy = dir[1]; // change in y direction

            int nx = centerX + dx;
            int ny = centerY + dy;

            // bounds check
            if (ny < 0 || ny >= map.length || nx < 0 || nx >= map[0].length)
                continue;

            if (map[ny][nx] == '#')
                continue; // wall 0 points

            // check if neighbor has a box
            boolean hasBox = false;
            for (Coordinate c : boxes) {
                if (c.getX() == nx && c.getY() == ny) {
                    hasBox = true;
                    break;
                }
            }

            if (hasBox) {
                // check if that box is pushable
                int pushX = nx + dir[0];
                int pushY = ny + dir[1];
                if (pushY >= 0 && pushY < map.length && pushX >= 0 && pushX < map[0].length
                        && map[pushY][pushX] != '#') {
                    // not blocked by another box
                    boolean blocked = false;
                    for (Coordinate c : boxes) {
                        if (c.getX() == pushX && c.getY() == pushY) {
                            blocked = true;
                            break;
                        }
                    }
                    if (!blocked)
                        score += 2; // pushable box
                }
            } else {
                score += 1; //
            }
        }

        return score;
    }
}
