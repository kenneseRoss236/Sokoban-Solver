package solver;


import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

public class SokoBot {

    public String solveSokobanPuzzle(int width, int height, char[][] mapData, char[][] itemsData) {
        String solution = "";

        try {solution = solve(mapData, itemsData);}
        catch (IOException e) {
            e.printStackTrace();
        }
        finally {return solution;}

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

    /*  MOVE NODE
        -moves the player in the given direction if the move is valid
         returns the new node representing the game state after the move

         Invalid States
          -Player cannot walk through a wall
          -Player can only push one box at a time(player cannot push a box to another box)
          -Player cannot push a box through a wall
     */
    private Node moveNode(Node currentNode, char map[][], char moveDirection, Deadlock deadlock) {
        int dx = 0;
        int dy = 0;
        switch (moveDirection) {
            case 'u': dy = -1; break;
            case 'd': dy = 1;  break;
            case 'l': dx = -1; break;
            case 'r': dx = 1;  break;
            default:
                return null;
        }

        //next player position
        int playerX = currentNode.getX();
        int playerY = currentNode.getY();
        int nextX = playerX + dx;
        int nextY = playerY + dy;

        //  bounds and wall check for the cell player wants to move into
        if (nextY < 0 || nextY >= map.length || nextX < 0 || nextX >= map[0].length)
            return null;
        if (map[nextY][nextX] == '#')
            return null;

        // copy boxes and find if there's a box at next cell where the player will be moving into
        List<Coordinate> newBoxes = new ArrayList<>(currentNode.getBoxes());
        Coordinate nextPos = new Coordinate(nextX, nextY);
        int boxIndex = -1;
        for (int i = 0; i < newBoxes.size(); i++) {
            if (newBoxes.get(i).equals(nextPos)) {
                boxIndex = i;
                break;
            }
        }

        // if there is no box to push then just make a normall move
        if (boxIndex == -1) {
            return new Node(nextX, nextY, new ArrayList<>(newBoxes), currentNode, moveDirection, currentNode.getG() + 1);
        }

        // compute new box position and validate
        //get coords of box to push
        Coordinate boxToPush = newBoxes.get(boxIndex);
        int newBoxX = boxToPush.getX() + dx;
        int newBoxY = boxToPush.getY() + dy;


        //bounds check the destination of the box (dapat inbound and not a wall)
        if (newBoxY < 0 || newBoxY >= map.length || newBoxX < 0 || newBoxX >= map[0].length)
            return null;
        if (map[newBoxY][newBoxX] == '#')
            return null;

        Coordinate newBoxPos = new Coordinate(newBoxX, newBoxY);

        //prune immediately if its a precomputed deadlock
        int index = newBoxX + newBoxY * map[0].length;
        if (index >= 0 && index < deadlock.getSimpleDeadlocks().length && deadlock.getSimpleDeadlocks()[index])
            return null; // prune move immediately

        // cannot push into other box
        for (int i = 0; i < newBoxes.size(); i++) {
            if (i != boxIndex && newBoxes.get(i).equals(newBoxPos)) {
                return null;
            }
        }

        // update box position (replace)
        newBoxes.set(boxIndex, newBoxPos);

        //same as a while ago
        return new Node(nextX, nextY, new ArrayList<>(newBoxes), currentNode, moveDirection, currentNode.getG() + 1);
    }

    //check if the game is solved
    //UPDATED: checks if the hashset of boxes contains all goals and the hashset of goals contains all boxes
    private boolean isSolved(Node node, List<Coordinate> goals) {
        return new HashSet<>(node.getBoxes()).containsAll(goals) && new HashSet<>(goals).containsAll(node.getBoxes());
    }

    //A* solve implementation
    private String solve(char map[][], char items[][]) throws IOException{

        // TESTING ========================
        // Shows solution so far at time seconds halted
        long startTime = System.nanoTime();
        long TIME_LIMIT = 30L * 1_000_000_000L; // edit: xxL * 1_000_000_000L, where xx = num of seconds (e.g. 30L = 30 seconds, 15L  15L seconds)
        // TESTING ========================

        //Initialize player positions and game state first
        int playerX = -1, playerY = -1;
        List<Coordinate> boxes = new ArrayList<>();


        for (int y = 0; y < items.length; y++) {
            for (int x = 0; x < items[y].length; x++) {
                char cell = items[y][x];

                if (cell == '@' || cell == '+') { // player
                    playerX = x;
                    playerY = y;
                } else if (cell == '$' || cell == '*') { // box
                    boxes.add(new Coordinate(x, y));
                }
            }
        }

        //Apply starting state details to starting node
        List<Coordinate> goals = getGoalPositions(map, items);
        Set<Coordinate> goalSet = new HashSet<>(goals);

        // initialize deadlocks and heuristics
        Deadlock deadlockDetector = new Deadlock(map, goals);
        Heuristic heuristic = new Heuristic();

        //initialize starting node
        Node startNode = new Node(playerX, playerY, boxes, null, ' ', 0);
        startNode.setH(heuristic.computeHeuristic(startNode, goals)); //actual setHeuristic

        //Open and closed list
        PriorityQueue<Node> openList = new PriorityQueue<>(Comparator.comparingDouble(Node::getH));
        Set<Node> closedList = new HashSet<>(); //closed list

        openList.add(startNode); //override equals works here (check node class)

        System.out.println("Starting position of Bot: \n");

        FileWriter fileWriter = new FileWriter("testcase.txt");
        PrintWriter printWriter = new PrintWriter(fileWriter);

        try{
            while (!openList.isEmpty()) {
                Node currentNode = openList.poll();

                //must remove first node from priroity queue since thats the one with the lowest cost
                if (closedList.contains(currentNode)) //override hashCode works here
                    continue;

                closedList.add(currentNode);

                printWriter.println("Expanding node:");
                printNodeState(currentNode, map, printWriter);

                if (System.nanoTime() - startTime > TIME_LIMIT) {
                        System.out.println("Solver timed out: returning result so far.");
                        return getPath1(currentNode); // return partial solution from current node
                }

                if(isSolved(currentNode, goals)){
                    System.out.println("Boxes: " + boxes);
                    System.out.println("Goals: " + goals);
                    System.out.println("solved na bro");
                return getPath1(currentNode);
                }

                //Generate Expandable Neighbors/Nodes
                char[] moves = { 'u', 'd', 'l', 'r'};

                for(char move: moves){
                    Node next = moveNode(currentNode, map, move, deadlockDetector);

                    if (next == null)
                        continue;

                    if (deadlockDetector.isDeadlocked(next, map, goalSet))
                        continue;

                    if (closedList.contains(next))
                        continue;

                    next.setH(heuristic.computeGBFS(next, goals));
                    openList.add(next);
                }
            }

            return "No Solution"; //placeholder

        } finally {
            printWriter.close();
            fileWriter.close();
        }
    }


    //gets the positions of all goals
    private List<Coordinate> getGoalPositions(char[][] map, char[][] items) {
        List<Coordinate> goals = new ArrayList<>();

        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                char mapCell = map[y][x];
                char itemCell = items[y][x];

                //added checks for all goal state charas idk if need though
                if (mapCell == '.' || itemCell == '+' || itemCell == '*') {
                    goals.add(new Coordinate(x, y));
                }
            }
        }
        return goals;
    }

    private void printNodeState(Node node, char[][] map, PrintWriter pw) {
        // Copy the map so we don't modify the original
        char[][] display = new char[map.length][map[0].length];
        for (int y = 0; y < map.length; y++) {
            System.arraycopy(map[y], 0, display[y], 0, map[y].length);
        }

        // Place boxes
        for (Coordinate box : node.getBoxes()) {
            int x = box.getX();
            int y = box.getY();
            display[y][x] = '$';
        }

        // Place player
        display[node.getY()][node.getX()] = '@';

        // Print grid on file
        for (int y = 0; y < display.length; y++) {
            for (int x = 0; x < display[y].length; x++) {
                pw.print(display[y][x]);
            }
            pw.println();
        }

        // Debug info
        pw.println("g = " + node.getG() +
                        ", h = " + node.getH() +
                        ", f = " + node.getF() +
                        ", move = " + node.getMove());
        pw.println("---------------------------");
        pw.flush();
    }


}