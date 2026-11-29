package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

import java.util.HashMap;
import java.util.Map;

public abstract class FragmentedCharacter extends ICSlimeCharacter implements SoftBody {
    private final Map<FragmentType, Integer> fragmentCollection = new HashMap<>();
    private static final int DEFAULT_RED_FRAGMENTS_AMOUNT = 25;

    protected FragmentedCharacter(Area area, Orientation orientation, DiscreteCoordinates position, int redFragments){
        super(area, orientation, position);
        fragmentCollection.put(FragmentType.RED, redFragments);
        fragmentCollection.put(FragmentType.BLUE, 1);
        fragmentCollection.put(FragmentType.GREEN, 1);
    }
    protected FragmentedCharacter(Area area, Orientation orientation, DiscreteCoordinates position){
        this(area, orientation, position, DEFAULT_RED_FRAGMENTS_AMOUNT);
    }
    public void addFragment(FragmentType type){
        fragmentCollection.put(type, getFragmentsCount(type) + 1);

    }
    public boolean removeFragment(FragmentType type){
        if (getFragmentsCount(type) > 1){
            fragmentCollection.put(type, getFragmentsCount(type) - 1);
            return true;
        }
        else return false;
    }
    public int getFragmentsCount(FragmentType type){
        return fragmentCollection.get(type);
    }
}
