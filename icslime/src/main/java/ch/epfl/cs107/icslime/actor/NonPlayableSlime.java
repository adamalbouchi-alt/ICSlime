package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.engine.actor.OrientedAnimation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

import java.util.Collections;
import java.util.List;

/**
 * A slime which is not controlled by the player. It stays at rest on one cell, which it does not
 * let other entities enter, and is drawn with the idle animation of its category.
 */
public abstract class NonPlayableSlime extends AreaEntity {

    /** Duration of each image of the idle animation, in frames. */
    private static final int ANIMATION_DURATION = 4;

    /** Number of images of the idle animation in each direction. */
    private static final int IDLE_FRAMES = 6;

    /** Animation of the slime at rest. */
    private final OrientedAnimation idleAnimation;

    /**
     * NonPlayableSlime constructor
     *
     * @param area      (Area): owner area, not null
     * @param position  (DiscreteCoordinates): position of the slime, not null
     * @param slimeType (SlimeType): category of the slime, which decides its images, not null
     * @param size      (float): size of the drawing of the slime, in cells, positive
     */
    protected NonPlayableSlime(Area area, DiscreteCoordinates position, SlimeType slimeType, float size) {
        super(area, Orientation.DOWN, position);
        // The drawing is centred on the cell of the slime
        float anchor = -(size - 1) / 2;
        idleAnimation = new OrientedAnimation("icslime/slime/" + slimeType.folderName + "Idle",
                ANIMATION_DURATION, this, new Vector(anchor, anchor), slimeType.order(true), IDLE_FRAMES,
                size, size, slimeType.regionSize, slimeType.regionSize, true);
    }

    /**
     * Draws the slime.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        idleAnimation.draw(canvas);
    }

    /**
     * Updates the slime: its animation goes on.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        idleAnimation.update(deltaTime);
    }

    /**
     * Gives the cells occupied by the slime: only its main cell.
     *
     * @return (List of DiscreteCoordinates): the occupied cells
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    /**
     * Indicates whether the slime prevents other entities from entering its cell.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean takeCellSpace() {
        return true;
    }

    /**
     * Indicates whether the slime accepts contact interactions.
     *
     * @return (boolean): always false
     */
    @Override
    public boolean isCellInteractable() {
        return false;
    }
}
