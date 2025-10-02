package solver;

public class Node {

    public final int x, y;              // loc ng bot
    public final int[] boxes;           // loc ng boxes (array of coordinates)
    public final Node parent;           // previous state
    public final char move;             // move that led to this state
    public final int g;                 // cost so far
    public int h;                       // heauristic placeholder 

    public Node(int x, int y, int[] boxes, Node parent, char move, int g) {
        this.x = x;
        this.y = y;
        this.boxes = boxes;
        this.parent = parent;
        this.move = move;
        this.g = g;
    }

    public char getMove(Node node){
        return node.move;
    }

}


