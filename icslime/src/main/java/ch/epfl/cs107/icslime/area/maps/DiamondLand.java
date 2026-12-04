package ch.epfl.cs107.icslime.area.maps;

import ch.epfl.cs107.icslime.actor.Teleporter;
import ch.epfl.cs107.icslime.actor.obstacles.StructuralObstacle;
import ch.epfl.cs107.icslime.area.BehaviorFactory;
import ch.epfl.cs107.icslime.area.ICSlimeArea;
import ch.epfl.cs107.icslime.area.ICSlimeBehavior;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.signal.logic.Logic;

/**
 * An area whose grid is generated in the shape of a diamond.
 */
public final class DiamondLand extends ICSlimeArea {

    /**
     * DiamondLand constructor: its grid is a diamond of meadow surrounded by water.
     */
    public DiamondLand() {
        super(BehaviorFactory.Diamond(
                ICSlimeBehavior.ICSlimeCellType.WATER,
                ICSlimeBehavior.ICSlimeCellType.SNOW,
                20, 20));
    }

    /**
     * Gives the position where the player appears in this area.
     *
     * @return (DiscreteCoordinates): the spawn position of the player
     */
    @Override
    public DiscreteCoordinates getPlayerSpawnPosition() {
        return new DiscreteCoordinates(10, 10);
    }

    /**
     * Registers the actors of the area.
     */
    @Override
    protected void createArea() {
        registerActor(new Teleporter(this, "DarkAnteroom", new DiscreteCoordinates(6, 3), Logic.TRUE,
                new DiscreteCoordinates(10, 6), 1, 1));
        registerActor(new StructuralObstacle(this, new DiscreteCoordinates(10, 12), StructuralObstacle.Type.TREE));
        registerActor(new StructuralObstacle(this, new DiscreteCoordinates(12, 12), StructuralObstacle.Type.ROCK));
        registerActor(new StructuralObstacle(this, new DiscreteCoordinates(5, 8), StructuralObstacle.Type.IGLOO,0));
    }

    /**
     * Gives the title of the area.
     *
     * @return (String): the title of the area
     */
    @Override
    public String getTitle() {
        return "DiamondLand";
    }
}
