package solver;


import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;

public class SokoBot {

    public String solveSokobanPuzzle(int width, int height, char[][] mapData, char[][] itemsData) {
        /*
         * YOU NEED TO REWRITE THE IMPLEMENTATION OF THIS METHOD TO MAKE THE BOT SMARTER
         */
        /*
         * Default stupid behavior: Think (sleep) for 3 seconds, and then return a
         * sequence
         * that just moves left and right repeatedly.
         */
        try {
            Thread.sleep(3000);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        String solution = solve(mapData);
        return solution;
    }


    //trace path method helper

    // iterative version
    public String getPath1(Node goalState) {
        StringBuilder path = new StringBuilder();
        Node current = goalState;

        while (current.getParent() != null) {
            path.insert(0, current.getMove()); // Add moves in reverse order
            current = current.getParent();
        }

        return path.toString();
    }

    // recursive version
    public String getPath2(Node goalState) {

        if (goalState.getParent() == null) { // starting node
            return "";
        }

        return getPath2(goalState.getParent()) + goalState.getMove();
    }

    //move node function (will cleanup comments after)
    /*
        -moves the player in the given direction if the move is valid
         returns the new node representing the game state after the move

         Invalid States
          -Player cannot walk through a wall
          -Player can only push one box at a time(player cannot push a box to another box)
          -Player cannot push a box through a wall
     */
    private Node moveNode(Node currentNode, char map[][], char moveDirection) {
        // x and y direction
        int dx = 0;
        int dy = 0;
        switch (moveDirection) {
            case 'u':
                dy = -1;
                break; // up  = decrease y
            case 'd':
                dy = 1;
                break; // down = increase y
            case 'l':
                dx = -1;
                break; // left = decrease x
            case 'r':
                dx = 1;
                break; // right = increase x
        }

        // next player position
        int playerX = currentNode.getX();
        int playerY = currentNode.getY();
        int nextX = playerX + dx;   // where the player is trying to move
        int nextY = playerY + dy;

        //create a copy of current boxes positions
        List<Coordinate> newBoxes = currentNode.getBoxes();
        Coordinate nextPosition = new Coordinate(nextX, nextY);

        //check if the player is trying to push a box
        Coordinate boxToPush = null; // the box (will find, then null parin if none)
        for (Coordinate box : newBoxes) {
            if (box.equals(nextPosition)) {
                boxToPush = box; // box found
                break;
            }
        }

        //if there is no box to push then the player will make a move and then that state will be returned
        if (boxToPush == null) {
            return new Node(
                    nextX, nextY,                  // new player position
                    newBoxes,                      // boxes unchanged
                    currentNode,                   // parent = current node
                    moveDirection,                 // move taken to reach this node
                    currentNode.getG() + 1         // IM GONNA ASSUME THAT THE COST IS + 1 MUNA FOR SIMPLICITY
            );
        }

        //if there is a box then calculate the boxes new position
        Coordinate newBoxPosition = boxToPush.move(dx, dy);


        /*INVALID NODES (NOT EXPANDABLE NODE STATES)
             # is the wall
          check if there is a wall, will return null if next position of the player is a wall
         */
        if (map[nextY][nextX] == '#') {
            return null; // cannot move into a wall
        }

        // cannot push box into walls
        if (map[newBoxPosition.getY()][newBoxPosition.getX()] == '#') {
            return null;
        }

        // cannot push into another box
        for (Coordinate box : newBoxes) {
            if (!box.equals(boxToPush) && box.equals(newBoxPosition)) {
                return null;
            }
        }

        //update box positions
        newBoxes.remove(boxToPush);   // remove old box position
        newBoxes.add(newBoxPosition); // add updated position

        //same return command as: if box to push == null
        return new Node(nextX, nextY, newBoxes, currentNode, moveDirection, currentNode.getG() + 1);
    }

    //check if the game is solved
    private boolean isSolved(Node node, char map[][]){
        for (Coordinate box: node.getBoxes()){
            if(map[box.getY()][box.getX()] != '.'){
                return false;
            }
        }
        return true;
    }

    //check if the game is deadlocked
    private boolean isDeadlocked(Node node, char map [][]){
        //get map height and width to make sure it doesnt go out of bounds
        int height = map.length;
        int width = map[0].length;

        for (Coordinate box : node.getBoxes()) {
            //get box coords X AND Y WILL REFER TO THE BOX COORDS AND WHEN
            // REFERENCING POSITIONS IN THIS FUNCTION IT REFERS TO THE POSITION OF THE BOX
            int x = box.getX();
            int y = box.getY();

            // Skip if box is on goal
            if (map[y][x] == '.') {
                continue;
            } else if (y > 0 && y < height - 1 && x > 0 && x < width - 1) {
                // check if inbounds before checking if stuck

                boolean wallAbove = (map[y - 1][x] == '#');
                boolean wallBelow = (map[y + 1][x] == '#');
                boolean wallLeft  = (map[y][x - 1] == '#');
                boolean wallRight = (map[y][x + 1] == '#');

                //Corner Deadlock - box is stuck in corner
                boolean isCornered = (wallAbove && wallLeft) || (wallAbove && wallRight)
                        || (wallBelow && wallLeft) || (wallBelow && wallRight);

                if (isCornered) {
                    return true; // Found a deadlocked box
                }

                //check if deadlocked in row
                if (wallAbove || wallBelow) {
                    boolean goalInRow = false;

                    for(int col = 0; col < width; col++) { //loop through map to find a goal (col is just x is taken kasi)
                        if (map[y][col] == '.') {
                            goalInRow = true;
                            break;
                        }
                    }
                    //if no goal in row then..
                    if (!goalInRow) {
                        return true; // deadlock
                    }
                }

                //check if deadlocked in column
                if (wallLeft || wallRight) {
                    boolean goalInColumn = false;
                    for (char[] chars : map) {
                        if (chars[x] == '.') {
                            goalInColumn = true;
                            break;
                        }
                    }
                    if (!goalInColumn) {
                        return true; // deadlock
                    }
                }


            }
        }
        // No deadlocks found
        return false;
    }

    //A* solve implementation
    private String solve(char map[][]){
        //Initialize player positions and game state first
        int playerX = -1, playerY = -1;
        List<Coordinate> boxes = new java.util.ArrayList<>();
        String solution = "";
        System.out.println("Initialization works");

        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                char cell = map[y][x];

                if (cell == '@' || cell == '+') { // player
                    playerX = x;
                    playerY = y;
                } else if (cell == '$' || cell == '*') { // box
                    boxes.add(new Coordinate(x, y));
                }
            }
        }
        //Apply starting state details to starting node
        List<Coordinate> goals = getGoalStates(map); // im assuming we need this
        Node startNode = new Node(playerX, playerY, boxes, null, ' ', 0);
        startNode.setH(0); //placeholder since idk yet pero 0 nman ata

        //Open and closed list
        PriorityQueue<Node> openList = new PriorityQueue<>(Comparator.comparingDouble(Node::getF)); //open list

        PriorityQueue<Node> closedList = new PriorityQueue<>(Comparator.comparingDouble(Node::getF)); //closed list

        openList.add(startNode);
        System.out.println("This works");

        HashMap<Node, boolean> closedList = new HashMap<Node, boolean>();
        
        
        while (!openList.isEmpty()) {
            Node currentNode = openList.peek();
            Node bestNode = currentNode;
            char bmove = 'l';

          // if(isSolved(currentNode, map)){ // This currently always returns true even if it isn't
           //    return getPath1(currentNode);
           //}


            //Generate Expandable Neighbors/Nodes

            char[] moves = { 'u', 'd', 'l', 'r'};

            for(char move: moves){
                Node next = moveNode(currentNode, map, move);

                if (next == null)
                    continue;

                if(isDeadlocked(next, map))
                    continue;
                    
                openList.add(next);

                if (bestNode.getG() + bestNode.getH() + currentNode.getH() > next.getG() + next.getH() || bestNode == currentNode) {
                    bestNode = next;
                    bmove = move;
                }

                /**
                 * We might need to call another loop in the event the best node to move is the box.
                 * We call the same for loop here and determine the best way to reach the goal
                 * I.E: If the best node to move is a box, we simply go:
                 * 
                 * char[] boxmoves = { 'u', 'd', 'l', 'r'}
                 * for (char boxmove : boxmoves)
                 * {same process until it reaches the BEST goal to place it in}
                 * 
                 */

                        
            }

            int heuristicnew = bestNode.getG() + bestNode.getH() + currentNode.getG() + currentNode.getH();
            bestNode.setH(heuristicnew);
            closedList.add(currentNode);
            openList.remove(currentNode);
            currentNode = bestNode;

            solution = solution + bmove;
            System.out.println(solution + "\n");

        }


        System.out.println(solution);
        return solution; //placeholder
    }

    private List<Coordinate> getGoalStates(char map[][]) {
        //List of positions of the goals
        List<Coordinate> goals = new ArrayList<>();

        //loop through the whole map
        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                if (map[y][x] == '.') { // if its a goal state then add it to the list
                    goals.add(new Coordinate(x, y));
                }
            }
        }
        return goals;
    }


}




