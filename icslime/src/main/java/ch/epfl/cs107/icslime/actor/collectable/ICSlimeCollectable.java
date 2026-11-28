package ch.epfl.cs107.icslime.actor.collectable;

import ch.epfl.cs107.play.areagame.actor.CollectableAreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

import java.util.Collections;
import java.util.List;

/**
 * An object of the ICSlime game which can be collected: it occupies one cell, can be walked on,
 * only accepts contact interactions, and leaves its area once collected.
 */
public abstract class ICSlimeCollectable extends CollectableAreaEntity {

    /**
     * ICSlimeCollectable constructor
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the object, not null
     */
    protected ICSlimeCollectable(Area area, DiscreteCoordinates position) {
        super(area, Orientation.DOWN, position);
    }

    /**
     * Collects the object, which removes it from its area.
     */
    @Override
    public void collect() {
        super.collect();
        getOwnerArea().unregisterActor(this);
    }

    /**
     * Gives the cells occupied by the object.
     *
     * @return (List of DiscreteCoordinates): only the main cell of the object
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    /**
     * Indicates whether the object takes up the space of its cell.
     *
     * @return (boolean): false, as the object can be walked on
     */
    @Override
    public boolean takeCellSpace() {
        return false;
    }

    /**
     * Indicates whether the object accepts contact interactions.
     *
     * @return (boolean): true
     */
    @Override
    public boolean isCellInteractable() {
        return true;
    }

    /**
     * Indicates whether the object accepts distance interactions.
     *
     * @return (boolean): false
     */
    @Override
    public boolean isViewInteractable() {
        return false;
    }
}