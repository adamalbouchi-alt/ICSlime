package ch.epfl.cs107.icslime.area.maps;

import ch.epfl.cs107.icslime.area.ICSlimeArea;
import ch.epfl.cs107.play.engine.actor.Background;
import ch.epfl.cs107.play.engine.actor.Foreground;
import ch.epfl.cs107.play.math.DiscreteCoordinates;

/**
 * A specific ICSlime area
 */
public final class DarkAnteroom extends ICSlimeArea {

    /**
     * Gives the position where the player appears in this area.
     *
     * @return (DiscreteCoordinates): the spawn position of the player
     */
    @Override
    public DiscreteCoordinates getPlayerSpawnPosition() {
        return new DiscreteCoordinates(6, 3);
    }

    /**
     * Registers the actors of the area.
     */
    @Override
    protected void createArea() {
        registerActor(new Background(this));
        registerActor(new Foreground(this));
    }

    /**
     * Gives the title of the area, also used to load its images.
     *
     * @return (String): the title of the area
     */
    @Override
    public String getTitle() {
        return "DarkAnteroom";
    }
}
