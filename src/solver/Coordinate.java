package solver;

public class Coordinate {
    private final int x;
    private final int y;

    public Coordinate(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    //returns a new coordinate given change dx and dy
    public Coordinate move(int dx, int dy) {
        return new Coordinate(x + dx, y + dy);
    }

}
