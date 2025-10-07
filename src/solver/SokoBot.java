package solver;


import java.util.List;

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
        return "lrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlr";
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
    private boolean isDeadlocked(){
        //will implement
        //check if box is in corner, (other criteria)
        return false;
    }

    //A* solve implementation
    private String solve(char map[][]){
        //Initialize player positions and game state first
        int playerX = -1, playerY = -1;
        List<Coordinate> boxes = new java.util.ArrayList<>();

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
        List<Coordinate> goals = extractGoalStates(); // im assuming we need this
        Node startNode = new Node(playerX, playerY, boxes, null, ' ', 0);
        startNode.setH(0); //placeholder since idk yet pero 0 nman ata

        return ""; //placeholder
    }

    private List<Coordinate> extractGoalStates() {

    }


}


