package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.play.areagame.actor.MovableAreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

/**
 * Base class for all the characters of ICSlime.
 */
public abstract class ICSlimeCharacter extends MovableAreaEntity {

    /**
     * Default ICSlimeCharacter constructor
     *
     * @param area        (Area): owner area, not null
     * @param orientation (Orientation): initial orientation, not null
     * @param position    (DiscreteCoordinates): initial position, not null
     */
    protected ICSlimeCharacter(Area area, Orientation orientation, DiscreteCoordinates position) {
        super(area, orientation, position);
    }

    /**
     * Indicates whether the character takes up the space of its cells.
     *
     * @return (boolean): true by default
     */
    @Override
    public boolean takeCellSpace() {
        return true;
    }

    /**
     * Indicates whether the character accepts contact interactions.
     *
     * @return (boolean): true
     */
    @Override
    public boolean isCellInteractable() {
        return true;
    }

    /**
     * Indicates whether the character accepts distance interactions.
     *
     * @return (boolean): true
     */
    @Override
    public boolean isViewInteractable() {
        return true;
    }

}