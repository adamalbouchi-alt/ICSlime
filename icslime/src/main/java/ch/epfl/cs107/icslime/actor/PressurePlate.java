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
 * A pressure plate, which is also a logic signal.
 */
public class PressurePlate extends AreaEntity implements Logic {

    /**
     * PressurePlate constructor
     *
     * @param area      (Area): owner area, not null
     * @param position  (DiscreteCoordinates): position of the bottom-left cell, not null
     * @param width     (int): width in cells, positive
     * @param height    (int): height in cells, positive
     * @param slimeOnly (boolean): true if only slimes can activate the plate
     */
    public PressurePlate(Area area, DiscreteCoordinates position, int width, int height, boolean slimeOnly) {
        super(area, Orientation.DOWN, position);
        // Provisional version: the other parameters are not used yet.
    }

    /**
     * Indicates whether the plate is activated.
     *
     * @return (boolean): true if activators cover the whole plate
     */
    @Override
    public boolean isOn() {
        // Provisional version: never activated.
        return false;
    }

    /**
     * Indicates whether the plate is not activated.
     *
     * @return (boolean): the opposite of isOn
     */
    @Override
    public boolean isOff() {
        return !isOn();
    }

    /**
     * Gives the cells occupied by the pressure plate.
     *
     * @return (List of DiscreteCoordinates): the occupied cells
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        // Provisional version: only the main cell.
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    /**
     * Indicates whether the pressure plate takes up the space of its cells.
     *
     * @return (boolean): false, as it can be walked on
     */
    @Override
    public boolean takeCellSpace() {
        return false;
    }

    /**
     * Indicates whether the pressure plate accepts contact interactions.
     *
     * @return (boolean): true if it accepts them
     */
    @Override
    public boolean isCellInteractable() {
        // Provisional version: no contact interaction yet.
        return false;
    }

    /**
     * Indicates whether the pressure plate accepts distance interactions.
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
