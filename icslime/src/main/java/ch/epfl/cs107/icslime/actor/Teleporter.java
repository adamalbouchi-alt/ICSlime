package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.signal.logic.Logic;

/**
 * A door covering a rectangle of cells.
 */
public class Teleporter extends Door {

    /**
     * Teleporter constructor
     *
     * @param area        (Area): owner area, not null
     * @param destination (String): title of the destination area, not null
     * @param arrival     (DiscreteCoordinates): arrival position in the destination area, not null
     * @param signal      (Logic): signal which opens the teleporter, not null
     * @param position    (DiscreteCoordinates): position of the bottom-left cell, not null
     * @param width       (int): width in cells, positive
     * @param height      (int): height in cells, positive
     */
    public Teleporter(Area area, String destination, DiscreteCoordinates arrival, Logic signal,
                      DiscreteCoordinates position, int width, int height) {
        super(area, destination, arrival, signal, position);
        // Provisional version: the size is not used yet.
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
