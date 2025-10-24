package solver;

import java.util.*;

public class Influence {

    private final int width;
    private final int height;
    private final double[] alternativeScores; // flattened (y * width + x)
    private final double[][] distanceToNearestGoal;

    public Influence(char[][] map, List<Coordinate> boxes, List<Coordinate> goals) {
        this.height = map.length;
        this.width = map[0].length;
        this.distanceToNearestGoal = computeDistanceToGoals(goals, map);
        this.alternativeScores = computeInfluenceScores(map, boxes);
    }

    public double getAlternativeScore(int x, int y) {
        //bounds check copypaste
        if (x < 0 || x >= width || y < 0 || y >= height)
            return 0;
        return alternativeScores[y * width + x];
    }

    private double[] computeInfluenceScores(char[][] map, List<Coordinate> boxes) {
        double[] influenceMap = new double[width * height];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // skip walls influence is 0
                if (map[y][x] == '#') {
                    influenceMap[x + y * width] = 0;
                    continue;
                }

                double influence = computeInfluence(map, boxes, x, y);
                influenceMap[x + y * width] = influence;
            }
        }

        return influenceMap;
    }

    private double computeInfluence(char[][] map, List<Coordinate> boxes, int centerX, int centerY) {
        double score = 0.0;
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

            double alternativeScore = 0.0;
            double connectionScore = computeConnectionScore(map, centerX, centerY, nx, ny);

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
                        alternativeScore += 2.0; // pushable box
                }
            } else {
                alternativeScore += 1.0; //
            }

            // if goal skew found, divide alternative by 2, optimal path: the least distance out of neighbors
            double currentDistance = distanceToNearestGoal[centerY][centerX];
            double neighborDistance = distanceToNearestGoal[ny][nx];

            if (neighborDistance < currentDistance) {
                alternativeScore /= 2.0;
            }

            score += alternativeScore + connectionScore;
        }

        return score;
    }

    private double[][] computeDistanceToGoals(List<Coordinate> goals, char[][] map) {

        double[][] distanceToNearestGoal = new double[height][width];

        for (int y = 0; y < height; y++) {
            Arrays.fill(distanceToNearestGoal[y], Double.MAX_VALUE);
        }

        Deque<Coordinate> q = new ArrayDeque<>();

        for (Coordinate goal : goals) {
            int gx = goal.getX();
            int gy = goal.getY();

            if (gx >= 0 && gx < width && gy >= 0 && gy < height && map[gy][gx] != '#') {
                distanceToNearestGoal[gy][gx] = 0;
                q.add(goal);
            }
        }

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        while (!q.isEmpty()) {
            Coordinate cur = q.poll();
            int cx = cur.getX();
            int cy = cur.getY();

            double currentDistance = distanceToNearestGoal[cy][cx];

            for (int i = 0; i < 4; i++) {
                int nx = cx + dx[i];
                int ny = cy + dy[i];

                if (nx < 0 || nx >= width || ny < 0 || ny >= height)
                    continue;

                if (map[ny][nx] == '#')
                    continue;

                if (distanceToNearestGoal[ny][nx] > currentDistance + 1) {
                    distanceToNearestGoal[ny][nx] = currentDistance + 1;
                    q.add(new Coordinate(nx, ny));
                }
            }
        }

        return distanceToNearestGoal;
    }

    private double computeConnectionScore(char[][] map, int fromX, int fromY, int toX, int toY) {
        int dx = toX - fromX;
        int dy = toY - fromY;

        double score = 0.0;

        if (toX < 0 || toX >= width || toY < 0 || toY >= height)
            return 0;
        if (map[toY][toX] == '#')
            return 0;

        int beyondX = toX + dx;
        int beyondY = toY + dy;

        boolean boxCanBePushed =
                beyondX >= 0 && beyondX < width &&
                        beyondY >= 0 && beyondY < height &&
                        map[beyondY][beyondX] != '#';

        boolean onlyManCanMove = !boxCanBePushed && map[toY][toX] != '#';

        if (boxCanBePushed)
            score += 1.0;
        else if (onlyManCanMove)
            score += 2.0;

        return score;
    }
}
