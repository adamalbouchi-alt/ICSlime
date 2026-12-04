package ch.epfl.cs107.icslime.actor.util;

import ch.epfl.cs107.play.math.DiscreteCoordinates;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility methods about cell coordinates.
 */
public final class CellUtils {

    /**
     * CellUtils is not meant to be instantiated.
     */
    private CellUtils() {
    }

    /**
     * Gives the cells of a rectangle.
     *
     * @param origin (DiscreteCoordinates): bottom-left cell of the rectangle, not null
     * @param width  (int): width in cells, non-negative
     * @param height (int): height in cells, non-negative
     * @return (List of DiscreteCoordinates): a new modifiable list, starting with the origin if not empty
     */
    public static List<DiscreteCoordinates> rectangle(DiscreteCoordinates origin, int width, int height) {
        List<DiscreteCoordinates> cells = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                cells.add(origin.jump(x, y));
            }
        }
        return cells;
    }
}
