package ch.epfl.cs107.icslime.area.maps;

import ch.epfl.cs107.icslime.area.ICSlimeArea;
import ch.epfl.cs107.play.math.DiscreteCoordinates;

/**
 * An area whose grid is generated in the shape of a diamond.
 */
public final class DiamondLand extends ICSlimeArea {

    // Provisional version: the grid is not generated yet, so this area must not be entered.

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
        // Provisional version: no actor yet.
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
