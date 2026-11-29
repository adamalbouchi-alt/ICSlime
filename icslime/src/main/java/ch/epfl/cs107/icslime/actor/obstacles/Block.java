package ch.epfl.cs107.icslime.actor.obstacles;

import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

public class Block extends Obstacle {
    public Block(Area area, DiscreteCoordinates position) {
        super(area, position, 1, 1);
    }

    public boolean push(Orientation orientation, int force) {
        return false;
    }

    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
    }
}
