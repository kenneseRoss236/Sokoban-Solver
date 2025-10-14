package solver;

import java.util.*;

public class Node {

    private final int x, y;              // loc ng bot
    private final List<Coordinate> boxes;           // loc ng boxes (array of coordinates)
    private final Node parent;           // previous state
    private final char move;             // move that led to this state
    private final int g;                 // cost so far
    private double h;                       // heauristic placeholder 

    public Node(int x, int y, List<Coordinate> boxes, Node parent, char move, int g) {
        this.x = x;
        this.y = y;
        this.boxes = new ArrayList<>(boxes);
        this.boxes.sort(Comparator.comparingInt(Coordinate::getY).thenComparingInt(Coordinate::getX));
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
    public List<Coordinate> getBoxes() { return new ArrayList<>(boxes); }
    public int getG() { return g; }
    public double getH() { return h; }
    public void setH(double h) { this.h = h; } //need setter for heuristics

    //For A* I just used A* formula F() = g() + h()
    public double getF() { return g + h; }

    @Override
    public boolean equals(Object object) {
        if (this == object)
            return true;
        if (!(object instanceof Node))
            return false;

        Node other = (Node)object; //typecast

        // Player position and box configuration must match
        return this.x == other.x && this.y == other.y && //player position is x y(player position is same as other node player position)
                this.boxes.equals(other.boxes); //position of boxes is same as other node positon of boxes
    }

    @Override
    public int hashCode() {
        // Combine player position and box list into a unique hash
        return Objects.hash(x, y, boxes);
    }

    @Override 
    public String toString() {
        return ("X: " + x + " Y: " + y + " Cost: " + g + " Heuristic: " + h);
    }
}





