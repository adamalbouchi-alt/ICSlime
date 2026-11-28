package ch.epfl.cs107.icslime.actor.obstacles;

import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.math.DiscreteCoordinates;

import java.util.ArrayList;
import java.util.List;

import static ch.epfl.cs107.play.math.Orientation.DOWN;

/**
 * A motionless obstacle occupying a rectangle of cells.
 */
public abstract class Obstacle extends AreaEntity {

    /** Width of the obstacle, in cells. */
    private final int width;

    /** Length of the obstacle, in cells. */
    private final int length;

    /**
     * Obstacle constructor
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the main cell, not null
     * @param width    (int): width in cells, positive
     * @param length   (int): length in cells, positive
     */
    protected Obstacle(Area area, DiscreteCoordinates position, int width, int length) {
        super(area, DOWN, position);
        this.width = width;
        this.length = length;
    }

    /**
     * Gives the cells occupied by the obstacle: the rectangle starting at its main cell.
     *
     * @return (List of DiscreteCoordinates): the occupied cells
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        List<DiscreteCoordinates> cells = new ArrayList<>();
        for (int w = 0; w < width; w++) {
            for (int h = 0; h < length; h++) {
                cells.add(getCurrentMainCellCoordinates().jump(w, h));
            }
        }
        return cells;
    }

    /**
     * Indicates whether the obstacle takes up the space of its cells.
     *
     * @return (boolean): true by default
     */
    @Override
    public boolean takeCellSpace() {
        return true;
    }

    /**
     * Indicates whether the obstacle accepts contact interactions.
     *
     * @return (boolean): true
     */
    @Override
    public boolean isCellInteractable() {
        return true;
    }

    /**
     * Indicates whether the obstacle accepts distance interactions.
     *
     * @return (boolean): true
     */
    @Override
    public boolean isViewInteractable() {
        return true;
    }
}