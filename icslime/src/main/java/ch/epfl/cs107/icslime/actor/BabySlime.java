package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;

/**
 * A baby slime, which appears next to the friendly slime when the player meets it.
 * It is half the size of an adult slime and accepts no interaction.
 */
public final class BabySlime extends NonPlayableSlime {

    /** Size of the drawing of a baby slime, in cells: half the size of an adult slime. */
    private static final float SIZE = 2f;

    /**
     * BabySlime constructor
     *
     * @param area      (Area): owner area, not null
     * @param position  (DiscreteCoordinates): position of the baby slime, not null
     * @param slimeType (SlimeType): category of the baby slime, which decides its images, not null
     */
    public BabySlime(Area area, DiscreteCoordinates position, SlimeType slimeType) {
        super(area, position, slimeType, SIZE);
    }

    /**
     * Indicates whether the baby slime accepts distance interactions.
     *
     * @return (boolean): always false
     */
    @Override
    public boolean isViewInteractable() {
        return false;
    }

    /**
     * Accepts no interaction.
     *
     * @param v                 (AreaInteractionVisitor): the visitor, not used
     * @param isCellInteraction (boolean): true for a contact interaction, not used
     */
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
    }
}
