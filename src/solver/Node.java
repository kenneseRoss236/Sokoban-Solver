package solver;

import java.util.*;

public class Node {

    private final int x, y;                  // location ng bot
    private final List<Coordinate> boxes;    // location ng boxes (List of coordinates)
    private final Node parent;               // previous state
    private final char move;                 // move that led to this state
    private final int g;                     // cost so far
    private double h;                        // heuristic placeholder

    public Node(int x, int y, List<Coordinate> boxes, Node parent, char move, int g) {
        this.x = x;
        this.y = y;
        this.boxes = new ArrayList<>(boxes);
        this.boxes.sort(Comparator.comparingInt(Coordinate::getY).thenComparingInt(Coordinate::getX));
        this.parent = parent;
        this.move = move;
        this.g = g;
    }
    //Getters and setters
    public char getMove(){
        return move;
    }
    public Node getParent(){
        return parent;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public List<Coordinate> getBoxes() { return new ArrayList<>(boxes); }
    public int getG() { return g; }
    public double getH() { return h; }
    public void setH(double h) { this.h = h; } //need setter for heuristics

    //For A*: formula F() = g() + h()
    public double getF() { return g + h; }

    @Override
    public boolean equals(Object object) {
        if (this == object)
            return true;
        if (!(object instanceof Node))
            return false;

        Node other = (Node)object; //typecast

        // Player position and box configuration must match
        return this.x == other.x && this.y == other.y &&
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

    // for states
    public String getStateString() {
        StringBuilder sb = new StringBuilder();
        sb.append(x).append(",").append(y).append("|");

        for (Coordinate box : boxes) {
            sb.append(box.getX()).append(",").append(box.getY()).append(";");
        }
        return sb.toString();
    }
}





