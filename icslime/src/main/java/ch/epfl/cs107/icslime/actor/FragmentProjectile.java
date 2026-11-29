package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.play.areagame.actor.MovableAreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

import java.util.Collections;
import java.util.List;

/**
 * A fragment thrown through an area.
 */
public class FragmentProjectile extends MovableAreaEntity implements SoftBody {

    /**
     * Creates a projectile. Provisional: the type is not stored yet.
     *
     * @param area        (Area): owner area, not null
     * @param orientation (Orientation): initial orientation, not null
     * @param position    (DiscreteCoordinates): initial position, not null
     * @param fragmentType (FragmentType): type of the thrown fragment, not null
     */
    public FragmentProjectile(Area area, Orientation orientation, DiscreteCoordinates position,
                              FragmentType fragmentType) {
        super(area, orientation, position);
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
     * @return (boolean): false for now
     */
    @Override
    public boolean takeCellSpace() {
        return false;
    }

    /**
     * Indicates whether the projectile accepts contact interactions.
     *
     * @return (boolean): false for now
     */
    @Override
    public boolean isCellInteractable() {
        return false;
    }

    /**
     * Indicates whether the projectile accepts distance interactions.
     *
     * @return (boolean): false for now
     */
    @Override
    public boolean isViewInteractable() {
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
