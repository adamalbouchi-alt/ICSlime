package ch.epfl.cs107.icslime.actor.collectable;

import ch.epfl.cs107.icslime.actor.FragmentType;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;

import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.randomEnumValue;

public class Fragment extends ICSlimeCollectable{
    public Fragment(Area area, DiscreteCoordinates position){
        this(area, position, randomEnumValue(FragmentType.class));
    }
    public Fragment(Area area, DiscreteCoordinates position, FragmentType fragmentType){
        super(area, position);
    }

    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        
    }
}
