package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.actor.collectable.Fragment;
import ch.epfl.cs107.icslime.actor.harmful.Monster;
import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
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
 * A fragment thrown through an area. It hurts the monster it meets: a red fragment kills it,
 * the others hurt it with a standard damage.
 */
public class FragmentProjectile extends MovableAreaEntity implements SoftBody, Interactor {

    /** Number of frames taken by a move of one cell. */
    private static final int MOVE_DURATION = 8;

    /** Graphical representation of the projectile. */
    private final Animation animation;

    /** Type of the thrown fragment. */
    private final FragmentType fragmentType;

    /** Indicates whether the projectile is stopped, by a monster or by a cell it cannot enter. */
    private boolean stopped;

    /** Handler of the interactions of the projectile. */
    private final ProjectileInteractionHandler handler = new ProjectileInteractionHandler();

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
     * Gives the cells which the projectile sees: only the cell in front of it.
     *
     * @return (List of DiscreteCoordinates): the cell in front of the projectile
     */
    @Override
    public List<DiscreteCoordinates> getFieldOfViewCells() {
        DiscreteCoordinates cellInFront = getCurrentMainCellCoordinates().jump(getOrientation().toVector());
        return Collections.singletonList(cellInFront);
    }

    /**
     * Indicates whether the projectile wants contact interactions.
     *
     * @return (boolean): always false
     */
    @Override
    public boolean wantsCellInteraction() {
        return false;
    }

    /**
     * Indicates whether the projectile wants distance interactions.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean wantsViewInteraction() {
        return true;
    }

    /**
     * Interacts with an interactable by letting the handler of the projectile manage it.
     *
     * @param other             (Interactable): the interactable, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(handler, isCellInteraction);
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
     * once it is stopped, by a monster or by a cell it cannot enter.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (!isDisplacementOccurs()) {
            if (!stopped) {
                stopped = !move(MOVE_DURATION);
            }
            if (stopped) {
                getOwnerArea().unregisterActor(this);
                getOwnerArea().registerActor(
                        new Fragment(getOwnerArea(), getCurrentMainCellCoordinates(), fragmentType));
            }
        }
        animation.update(deltaTime);
    }

    /**
     * Specific handler of the interactions of the projectile.
     */
    private class ProjectileInteractionHandler implements ICSlimeInteractionHandler {

        /**
         * Hurts a monster which the projectile sees in front of it: a red fragment kills it,
         * the others hurt it with a standard damage. The projectile then stops.
         *
         * @param monster           (Monster): the monster, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(Monster monster, boolean isCellInteraction) {
            if (!isCellInteraction) {
                if (fragmentType == FragmentType.RED) {
                    monster.kill();
                } else {
                    monster.damage(StatusEffect.NONE);
                }
                stopped = true;
            }
        }
    }
}
