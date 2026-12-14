package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.window.Canvas;

import java.util.Collections;
import java.util.List;

/**
 * A lever which the player switches by pushing it. It is a signal: it is on when the lever is down.
 * It is up at the start.
 */
public final class Lever extends AreaEntity implements Logic {

    /** Indicates whether the lever is down. */
    private boolean isDown = false;

    /** Image of the lever when it is up. */
    private final Sprite leverUp = new Sprite("LeverUp", 1f, 1f, this);

    /** Image of the lever when it is down. */
    private final Sprite leverDown = new Sprite("LeverDown", 1f, 1f, this);

    /**
     * Lever constructor
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the lever, not null
     */
    public Lever(Area area, DiscreteCoordinates position) {
        super(area, Orientation.DOWN, position);
    }

    /**
     * Switches the lever: up if it was down, down if it was up.
     */
    public void toggle() {
        isDown = !isDown;
    }

    /**
     * Indicates whether the lever is on.
     *
     * @return (boolean): true if the lever is down
     */
    @Override
    public boolean isOn() {
        return isDown;
    }

    /**
     * Indicates whether the lever is off.
     *
     * @return (boolean): the opposite of isOn
     */
    @Override
    public boolean isOff() {
        return !isOn();
    }

    /**
     * Draws the lever, with the image of its current position.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        if (isDown) {
            leverDown.draw(canvas);
        } else {
            leverUp.draw(canvas);
        }
    }

    /**
     * Gives the cells occupied by the lever: only its main cell.
     *
     * @return (List of DiscreteCoordinates): the occupied cells
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    /**
     * Indicates whether the lever prevents other entities from entering its cell: it is pushed, not walked on.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean takeCellSpace() {
        return true;
    }

    /**
     * Indicates whether the lever accepts contact interactions.
     *
     * @return (boolean): always false
     */
    @Override
    public boolean isCellInteractable() {
        return false;
    }

    /**
     * Indicates whether the lever accepts distance interactions: the player switches it by pushing it.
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
