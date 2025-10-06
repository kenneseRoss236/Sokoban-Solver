package solver;

import java.util.Arrays;

public class Node {

    private final int x, y;              // loc ng bot
    private final int[] boxes;           // loc ng boxes (array of coordinates)
    private final Node parent;           // previous state
    private final char move;             // move that led to this state
    private final int g;                 // cost so far
    private int h;                       // heauristic placeholder 

    public Node(int x, int y, int[] boxes, Node parent, char move, int g) {
        this.x = x;
        this.y = y;
        this.boxes = boxes;
        this.parent = parent;
        this.move = move;
        this.g = g;
    }
//getters and setters
    public char getMove(){
        return move;
    }
    public Node getParent(){
        return parent;
    }
//UPDATES
   //more getters
    public int getX() { return x; }
    public int getY() { return y; }
    public int[] getBoxes() { return Arrays.copyOf(boxes, boxes.length); }
    public int getG() { return g; }
    public int getH() { return h; }
    public void setH(int h) { this.h = h; } //need setter for heuristics

    //For A* I just used A* formula F() = g() + h()
    public int getF() { return g + h; }

    //
}





