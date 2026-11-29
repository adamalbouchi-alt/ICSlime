package ch.epfl.cs107.icslime.actor.obstacles;

import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

/**
 * A block: an obstacle of one cell which is meant to be pushed.
 */
public class Block extends Obstacle {

    /**
     * Block constructor
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the block, not null
     */
    public Block(Area area, DiscreteCoordinates position) {
        super(area, position, 1, 1);
    }

    /**
     * Tries to push the block. Provisional: the block never moves.
     *
     * @param orientation (Orientation): direction of the push, not null
     * @param force       (int): strength of the push
     * @return (boolean): false for now
     */
    public boolean push(Orientation orientation, int force) {
        return false;
    }

    /**
     * Accepts to have its interactions handled by a visitor. Provisional: does nothing yet.
     *
     * @param v                 (AreaInteractionVisitor): the visitor, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
    }
}
