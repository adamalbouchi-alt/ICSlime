package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.actor.collectable.Fragment;
import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.actor.MovableAreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

import java.util.Collections;
import java.util.List;

/**
 * A fragment thrown through an area.
 */
public class FragmentProjectile extends MovableAreaEntity implements SoftBody {

    /** Number of frames taken by a move of one cell. */
    private static final int MOVE_DURATION = 8;

    /** Graphical representation of the projectile. */
    private final Animation animation;

    /** Type of the thrown fragment. */
    private final FragmentType fragmentType;

    /** Indicates whether the projectile is stopped, in which case it no longer moves. */
    private boolean stopped;

    /**
     * Creates a projectile of a given type.
     *
     * @param area        (Area): owner area, not null
     * @param orientation (Orientation): initial orientation, not null
     * @param position    (DiscreteCoordinates): initial position, not null
     * @param fragmentType (FragmentType): type of the thrown fragment, not null
     */
    public FragmentProjectile(Area area, Orientation orientation, DiscreteCoordinates position,
                              FragmentType fragmentType) {
        super(area, orientation, position);
        this.fragmentType = fragmentType;
        animation = new Animation(FragmentType.PATH + fragmentType.spriteName, 13, 1.6f, 1.6f,
                this, 128, 128, new Vector(-0.3f, 0.15f), 3, true);
    }

    /**
     * Gives the cells occupied by the projectile.
     *
     * @return (List of DiscreteCoordinates): only its main cell
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    /**
     * Indicates whether the projectile takes up the space of its cell.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean takeCellSpace() {
        return true;
    }

    /**
     * Indicates whether the projectile accepts contact interactions.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean isCellInteractable() {
        return true;
    }

    /**
     * Indicates whether the projectile accepts distance interactions.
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

    /**
     * Draws the animation of the projectile.
     *
     * @param canvas (Canvas): the canvas to draw on, not null
     */
    @Override
    public void draw(Canvas canvas) {
        animation.draw(canvas);
    }

    /**
     * Moves the projectile straight ahead and turns it into a collectable fragment
     * once it can no longer move.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (!isDisplacementOccurs()) {
            if (stopped || !move(MOVE_DURATION)) {
                getOwnerArea().unregisterActor(this);
                getOwnerArea().registerActor(
                        new Fragment(getOwnerArea(), getCurrentMainCellCoordinates(), fragmentType));
            }
        }
        animation.update(deltaTime);
    }
}
