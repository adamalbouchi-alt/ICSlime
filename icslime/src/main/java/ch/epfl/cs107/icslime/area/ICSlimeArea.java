package ch.epfl.cs107.icslime.area;

import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.io.FileSystem;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.window.Window;

/**
 * Base class for all the areas of ICSlime.
 */
public abstract class ICSlimeArea extends Area {

    /** Default scale factor of the camera. */
    public final static float DEFAULT_SCALE_FACTOR = 26.f;

    /** Scale factor of the camera used by this area. */
    private float cameraScaleFactor = DEFAULT_SCALE_FACTOR;

    /** Way of generating the grid of the area, null if the grid comes from an image. */
    private final GenerationMode mode;

    /**
     * Creates an area whose grid is built from its behavior image.
     */
    protected ICSlimeArea() {
        this(null);
    }

    /**
     * Creates an area with a given way of generating its grid.
     *
     * @param mode (GenerationMode): generation mode, null to build the grid from the behavior image
     */
    protected ICSlimeArea(GenerationMode mode) {
        this.mode = mode;
    }

    /**
     * Area specific callback to register the actors of the area.
     */
    protected abstract void createArea();

    /**
     * Gives the position where the player appears in this area.
     *
     * @return (DiscreteCoordinates): the spawn position of the player
     */
    public abstract DiscreteCoordinates getPlayerSpawnPosition();

    /**
     * Initializes the area: builds its grid, then registers its actors.
     *
     * @param window     (Window): display context, not null
     * @param fileSystem (FileSystem): given file system, not null
     * @return (boolean): true if the area is instantiated correctly
     */
    @Override
    public boolean begin(Window window, FileSystem fileSystem) {
        if (super.begin(window, fileSystem)) {
            if (mode != null) {
                ICSlimeBehavior behavior = mode.buildBehavior(window, getTitle());
                setBehavior(behavior);
                behavior.registerActors(this);
            } else {
                setBehavior(new ICSlimeBehavior(window, getTitle()));
            }
            createArea();
            return true;
        }
        return false;
    }

    /**
     * Gives the scale factor of the camera.
     *
     * @return (float): the scale factor of the camera in this area
     */
    @Override
    public final float getCameraScaleFactor() {
        return cameraScaleFactor;
    }

    /**
     * Indicates whether the camera follows its view candidate.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean isViewCentered() {
        return true;
    }
}