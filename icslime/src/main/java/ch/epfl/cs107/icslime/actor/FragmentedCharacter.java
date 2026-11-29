package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

public abstract class FragmentedCharacter extends ICSlimeCharacter implements SoftBody {
    protected FragmentedCharacter(Area area, Orientation orientation, DiscreteCoordinates position){
        super(area, orientation, position);
    }
    public void addFragment(FragmentType type){

    }
    public boolean removeFragment(FragmentType type){
        return false;
    }
    public int getFragmentsCount(FragmentType type){
        return 1;
    }
}
