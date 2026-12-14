package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.window.Canvas;

import java.util.Collections;
import java.util.List;

/**
 * A friendly, non-playable slime: the soul mate that the player looks for during its quest.
 * Meeting it makes hearts appear and ends the game with a victory.
 * Provisional version: it is not drawn yet and meeting it has no visible effect.
 */
public final class FriendlySlime extends AreaEntity {

    /**
     * FriendlySlime constructor
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the slime, not null
     */
    public FriendlySlime(Area area, DiscreteCoordinates position) {
        super(area, Orientation.DOWN, position);
    }

    /**
     * Makes the slime meet the player.
     * Provisional version: does nothing yet.
     */
    public void meet() {
    }

    /**
     * Draws the slime.
     * Provisional version: draws nothing yet.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    public void draw(Canvas canvas) {
    }

    /**
     * Gives the cells occupied by the slime: only its main cell.
     *
     * @return (List of DiscreteCoordinates): the occupied cells
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    /**
     * Indicates whether the slime prevents other entities from entering its cell.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean takeCellSpace() {
        return true;
    }

    /**
     * Indicates whether the slime accepts contact interactions.
     *
     * @return (boolean): always false
     */
    @Override
    public boolean isCellInteractable() {
        return false;
    }

    /**
     * Indicates whether the slime accepts distant interactions: the player meets it by facing it.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean isViewInteractable() {
        return true;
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
