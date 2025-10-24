package solver;

import java.util.Objects;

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

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Coordinate))
            return false;

        Coordinate c = (Coordinate) o;

        return x == c.x && y == c.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
	public String toString() {
		return "(" + x + ", " + y + ")";
	}

}
