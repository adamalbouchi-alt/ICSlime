package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.signal.logic.Logic;

import java.util.Collections;
import java.util.List;

/**
 * A door connecting an area to another one, which can be open or closed.
 */
public class Door extends AreaEntity {

    /**
     * Door constructor
     *
     * @param area        (Area): owner area, not null
     * @param destination (String): title of the destination area, not null
     * @param arrival     (DiscreteCoordinates): arrival position in the destination area, not null
     * @param signal      (Logic): signal which opens the door, not null
     * @param position    (DiscreteCoordinates): position of the main cell, not null
     * @param otherCells  (DiscreteCoordinates...): other cells occupied by the door, possibly none
     */
    public Door(Area area, String destination, DiscreteCoordinates arrival, Logic signal,
                DiscreteCoordinates position, DiscreteCoordinates... otherCells) {
        super(area, Orientation.DOWN, position);
        // Provisional version: the other parameters are not used yet.
    }

    /**
     * Gives the cells occupied by the door.
     *
     * @return (List of DiscreteCoordinates): the occupied cells
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        // Provisional version: only the main cell.
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    /**
     * Indicates whether the door takes up the space of its cells.
     *
     * @return (boolean): false, as it can be walked on
     */
    @Override
    public boolean takeCellSpace() {
        return false;
    }

    /**
     * Indicates whether the door accepts contact interactions.
     *
     * @return (boolean): true if it accepts them
     */
    @Override
    public boolean isCellInteractable() {
        // Provisional version: no contact interaction yet.
        return false;
    }

    /**
     * Indicates whether the door accepts distance interactions.
     *
     * @return (boolean): always false
     */
    @Override
    public boolean isViewInteractable() {
        return false;
    }

    /**
     * Accepts to have its interactions handled by a visitor.
     *
     * @param v                 (AreaInteractionVisitor): the visitor, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICSlimeInteractionHandler) v).interactWith(this, isCellInteraction);
    }
}
