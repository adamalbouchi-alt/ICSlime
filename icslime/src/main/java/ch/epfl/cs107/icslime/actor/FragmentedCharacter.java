package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

import java.util.HashMap;
import java.util.Map;

/**
 * A character made of a collection of fragments, counted by type.
 */
public abstract class FragmentedCharacter extends ICSlimeCharacter implements SoftBody {

    /** Number of red fragments of a character when none is specified. */
    private static final int DEFAULT_RED_FRAGMENTS_AMOUNT = 25;

    /** Number of fragments of each type owned by the character. */
    private final Map<FragmentType, Integer> fragmentCollection = new HashMap<>();

    /**
     * Creates a character with one blue fragment, one green fragment and the given number of red ones.
     *
     * @param area        (Area): owner area, not null
     * @param orientation (Orientation): initial orientation, not null
     * @param position    (DiscreteCoordinates): initial position, not null
     * @param redFragments (int): initial number of red fragments, positive
     */
    protected FragmentedCharacter(Area area, Orientation orientation, DiscreteCoordinates position,
                                  int redFragments) {
        super(area, orientation, position);
        fragmentCollection.put(FragmentType.RED, redFragments);
        fragmentCollection.put(FragmentType.BLUE, 1);
        fragmentCollection.put(FragmentType.GREEN, 1);
    }

    /**
     * Creates a character with the default number of red fragments.
     *
     * @param area        (Area): owner area, not null
     * @param orientation (Orientation): initial orientation, not null
     * @param position    (DiscreteCoordinates): initial position, not null
     */
    protected FragmentedCharacter(Area area, Orientation orientation, DiscreteCoordinates position) {
        this(area, orientation, position, DEFAULT_RED_FRAGMENTS_AMOUNT);
    }

    /**
     * Adds one fragment to the collection.
     *
     * @param type (FragmentType): type of the fragment, not null
     */
    public void addFragment(FragmentType type) {
        fragmentCollection.put(type, getFragmentsCount(type) + 1);
    }

    /**
     * Removes one fragment, as long as at least one fragment of this type remains afterwards.
     *
     * @param type (FragmentType): type of the fragment, not null
     * @return (boolean): true if a fragment has been removed
     */
    public boolean removeFragment(FragmentType type) {
        if (getFragmentsCount(type) > 1) {
            fragmentCollection.put(type, getFragmentsCount(type) - 1);
            return true;
        }
        return false;
    }

    /**
     * Gives the number of fragments of a type.
     *
     * @param type (FragmentType): type of the fragments, not null
     * @return (int): number of fragments of this type
     */
    public int getFragmentsCount(FragmentType type) {
        return fragmentCollection.get(type);
    }
}
