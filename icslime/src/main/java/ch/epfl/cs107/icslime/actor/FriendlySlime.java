package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.randomEnumValue;

/**
 * A friendly, non-playable slime: the soul mate that the player looks for during its quest.
 * Meeting it makes a heart appear above it and baby slimes appear next to it, and ends the game with a victory.
 */
public final class FriendlySlime extends NonPlayableSlime {

    /** Category of the friendly slime, which decides its images. */
    private static final SlimeType SLIME_TYPE = SlimeType.AMETHYST;

    /** Size of the drawing of the slime, in cells: the same as the player. */
    private static final float SIZE = 4f;

    /** Number of images of the heart animation. */
    private static final int HEART_FRAMES = 4;

    /** Size of one image of the heart animation in its file, in pixels. */
    private static final int HEART_REGION_SIZE = 16;

    /** Size of the drawing of the heart, in cells. */
    private static final float HEART_SIZE = 1f;

    /** Anchor of the drawing of the heart, relative to the cell of the slime: above the slime. */
    private static final Vector HEART_ANCHOR = new Vector(0f, 1f);

    /** Duration of each image of the heart animation, in frames. */
    private static final int HEART_DURATION = 4;

    /** Positions of the baby slimes, relative to the friendly slime, as {dx, dy}: on its left and on its right. */
    private static final int[][] BABY_OFFSETS = {{-1, 0}, {1, 0}};

    /** Animation of the heart which appears above the slime once it has met the player. */
    private final Animation heartAnimation;

    /** Indicates whether the slime has met the player. */
    private boolean haveMet = false;

    /**
     * FriendlySlime constructor
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the slime, not null
     */
    public FriendlySlime(Area area, DiscreteCoordinates position) {
        super(area, position, SLIME_TYPE, SIZE);
        heartAnimation = new Animation("misc/heart", HEART_FRAMES, HEART_SIZE, HEART_SIZE, this,
                HEART_REGION_SIZE, HEART_REGION_SIZE, HEART_ANCHOR, HEART_DURATION, true);
    }

    /**
     * Makes the slime meet the player: a heart appears above it, and baby slimes appear next to it.
     * Meeting the player again has no effect.
     */
    public void meet() {
        if (!haveMet) {
            haveMet = true;
            registerBabies();
        }
    }

    /**
     * Registers a baby slime of a random category on each free cell among the positions of the babies.
     */
    private void registerBabies() {
        for (int[] offset : BABY_OFFSETS) {
            DiscreteCoordinates position = getCurrentMainCellCoordinates().jump(offset[0], offset[1]);
            BabySlime baby = new BabySlime(getOwnerArea(), position, randomEnumValue(SlimeType.class));
            if (getOwnerArea().canEnterAreaCells(baby, baby.getCurrentCells())) {
                getOwnerArea().registerActor(baby);
            }
        }
    }

    /**
     * Draws the slime, and its heart once it has met the player.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        if (haveMet) {
            heartAnimation.draw(canvas);
        }
    }

    /**
     * Updates the slime: its animation goes on, and so does its heart once it has met the player.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (haveMet) {
            heartAnimation.update(deltaTime);
        }
    }

    /**
     * Indicates whether the slime accepts distance interactions: the player meets it by facing it.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean isViewInteractable() {
        return true;
    }

    /**
     * Accepts to have its interactions handled by a visitor.
     *
     * @param v                 (AreaInteractionVisitor): the visitor, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICSlimeInteractionHandler) v).interactWith(this, isCellInteraction);
    }
}
