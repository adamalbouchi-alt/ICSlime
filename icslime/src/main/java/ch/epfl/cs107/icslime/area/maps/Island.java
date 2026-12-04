package ch.epfl.cs107.icslime.area.maps;

import ch.epfl.cs107.icslime.actor.PressurePlate;
import ch.epfl.cs107.icslime.actor.Teleporter;
import ch.epfl.cs107.icslime.actor.logic.PersistentSignal;
import ch.epfl.cs107.icslime.area.BehaviorFactory;
import ch.epfl.cs107.icslime.area.ICSlimeArea;
import ch.epfl.cs107.icslime.area.ICSlimeBehavior;
import ch.epfl.cs107.play.math.DiscreteCoordinates;

/**
 * An island whose grid is generated procedurally and whose actors are described by a configuration file.
 */
public final class Island extends ICSlimeArea {

    /**
     * Island constructor: its grid is an island of snow surrounded by water,
     * its actors and the position of the player come from the file example3.json.
     */
    public Island() {
        super(BehaviorFactory.Island(
                ICSlimeBehavior.ICSlimeCellType.WATER,
                ICSlimeBehavior.ICSlimeCellType.SNOW),
                "example3");
    }

    /**
     * Registers the actors of the area which are not described by the configuration file.
     */
    @Override
    protected void createArea() {
        PressurePlate plate = new PressurePlate(this, new DiscreteCoordinates(11, 9), 2, 2, true);
        registerActor(plate);
        // The teleporter stays open once the plate has been activated, so that the player can leave the plate
        registerActor(new Teleporter(this, "BattleField", new DiscreteCoordinates(15, 8),
                new PersistentSignal(plate), new DiscreteCoordinates(14, 15), 2, 2));
    }

    /**
     * Gives the title of the area.
     *
     * @return (String): the title of the area
     */
    @Override
    public String getTitle() {
        return "Island";
    }
}
