package ch.epfl.cs107.icslime.actor.collectable;

import ch.epfl.cs107.icslime.actor.FragmentType;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;

import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.randomEnumValue;

/**
 * A fragment which can be collected.
 */
public class Fragment extends ICSlimeCollectable {

    /**
     * Creates a fragment of a random type.
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the fragment, not null
     */
    public Fragment(Area area, DiscreteCoordinates position){
        this(area, position, randomEnumValue(FragmentType.class));
    }

    /**
     * Creates a fragment of a given type. Provisional: the type is not stored yet.
     *
     * @param area         (Area): owner area, not null
     * @param position     (DiscreteCoordinates): position of the fragment, not null
     * @param fragmentType (FragmentType): type of the fragment, not null
     */
    public Fragment(Area area, DiscreteCoordinates position, FragmentType fragmentType){
        super(area, position);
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
