
package solver;

import java.util.*;

public class Deadlock {

    private final boolean[] simpleDeadlocks;
    private final int width;
    private final int height;

    //constructor
    public Deadlock(char[][] map, List<Coordinate> goals) {
        this.height = map.length;
        this.width = map[0].length;
        this.simpleDeadlocks = computeSimpleDeadlocks(map, goals);
    }

    //return number of simple
    public boolean[] getSimpleDeadlocks() {
        return simpleDeadlocks;
    }

    //main checker 
    public boolean isDeadlocked(Node node, char[][] map, Set<Coordinate> goalSet) {
        // check corner deadlocks
        if (hasCornerDeadlock(node, map, goalSet)) {
            return true;
        }
        
        //check freeze deadlocks
        if (hasFreezeDeadlock(node, map, goalSet)){
			return true;
		}

        return false;
    }
    
    //HELPER FUNCTIONS

    /* Simple corner deadlock
        - checks if box will be pushed into corner
        return: true if deadlock / false if not
    */
    private boolean hasCornerDeadlock(Node node, char[][] map, Set<Coordinate> goalSet) {
        for (Coordinate box : node.getBoxes()) {
            int x = box.getX();
            int y = box.getY();

            if (goalSet.contains(box)) {
                continue;
            }

            if (y <= 0 || y >= height - 1 || x <= 0 || x >= width - 1) {
                continue;
            }

            boolean wallAbove = (map[y - 1][x] == '#');
            boolean wallBelow = (map[y + 1][x] == '#');
            boolean wallLeft = (map[y][x - 1] == '#');
            boolean wallRight = (map[y][x + 1] == '#');

            if ((wallAbove && wallLeft) || (wallAbove && wallRight) ||
                (wallBelow && wallLeft) || (wallBelow && wallRight)) {
                return true;
            }           
        }
        return false;
    }

    /* Compute simple deadlocks
        -checks for simple deadlocks at the start of the program
     */
    private boolean[] computeSimpleDeadlocks(char[][] map, List<Coordinate> goals) {
        boolean[] deadlockArray = new boolean[height * width];
        Arrays.fill(deadlockArray, true); // Assume all are deadlocked (set all to true, change to false if can be visited)

        // For each goal search all reachable squares
        for (Coordinate goal : goals) {
            boolean[] visited = new boolean[height * width];
            Arrays.fill(visited, true);

            Queue<Coordinate> openList = new LinkedList<>();
            openList.add(goal);

            // For this loop try to expand to all four directions tas
            // Only move if there’s enough space for a box to be pushed
            // means the immediate square and the square beyond are free
            while (!openList.isEmpty()) {
                Coordinate current = openList.poll();
                int x = current.getX();
                int y = current.getY();
                int index = x + y * width;

                visited[index] = false;

                // Try all four directions, check immediate and next position
                // Check left
                if (x > 1 && visited[x - 1 + y * width]) {
                    char near = map[y][x - 1];
                    char far = map[y][x - 2];
                    if (near != '#' && far != '#') {
                        openList.add(new Coordinate(x - 1, y));
                    }
                }

                // Check right side
                if (x < width - 2 && visited[x + 1 + y * width]) {
                    char near = map[y][x + 1];
                    char far = map[y][x + 2];
                    if (near != '#' && far != '#') {
                        openList.add(new Coordinate(x + 1, y));
                    }
                }

                // Check up
                if (y > 1 && visited[x + (y - 1) * width]) {
                    char near = map[y - 1][x];
                    char far = map[y - 2][x];
                    if (near != '#' && far != '#') {
                        openList.add(new Coordinate(x, y - 1));
                    }
                }

                // Check down
                if (y < height - 2 && visited[x + (y + 1) * width]) {
                    char near = map[y + 1][x];
                    char far = map[y + 2][x];
                    if (near != '#' && far != '#') {
                        openList.add(new Coordinate(x, y + 1));
                    }
                }
            }

            // Mark all visited squares as not deadlocked (if di siya reachable
            for (int i = 0; i < height * width; i++) {
                if (!visited[i]) {
                    deadlockArray[i] = false;
                }
            }
        }

        return deadlockArray;
    }

	/* Has freeze deadlock
	    -checks if boxes will be deadlocked when pushed against another box
	 */
	private boolean hasFreezeDeadlock(Node node, char[][] map, Set<Coordinate> goalSet){
                
        for (Coordinate box : node.getBoxes()) {
            int x = box.getX();
            int y = box.getY();

            if (goalSet.contains(box)) {
                    continue;
            }

            boolean boxAbove = node.getBoxes().contains(new Coordinate(x, y - 1));
            boolean boxBelow = node.getBoxes().contains(new Coordinate(x, y + 1));
            boolean boxLeft  = node.getBoxes().contains(new Coordinate(x - 1, y));
            boolean boxRight = node.getBoxes().contains(new Coordinate(x + 1, y));

            // simple horizontal twin box freeze
            if ((map[y - 1][x] == '#' && map[y - 1][x + 1] == '#' && boxRight) ||
                (map[y - 1][x] == '#' && map[y - 1][x - 1] == '#' && boxLeft)  ||
                (map[y + 1][x - 1] == '#' && map[y + 1][x] == '#' && boxLeft)  ||
                (map[y + 1][x + 1] == '#' && map[y + 1][x] == '#' && boxRight)) {
                    return true;
                }         
            
            // simple vertical twin box freeze
            if ((map[y - 1][x + 1] == '#' && map[y][x + 1] == '#' && boxAbove) ||
                (map[y + 1][x + 1] == '#' && map[y][x + 1] == '#' && boxBelow) ||
                (map[y - 1][x - 1] == '#' && map[y][x - 1] == '#' && boxAbove) ||
                (map[y + 1][x - 1] == '#' && map[y][x - 1] == '#' && boxBelow)) {
                    return true;
                }
        }
        return false;
	}
}