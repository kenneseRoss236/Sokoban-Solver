package solver;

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

    public char getMove(){
        return move;
    }

    public Node getParent(){
        return parent;
    }

}


