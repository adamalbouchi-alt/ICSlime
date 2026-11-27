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
            // The grid must be set before the actors are registered
            setBehavior(new ICSlimeBehavior(window, getTitle()));
            createArea();
            return true;
        }
        return false;
    }

    /**
     * Gives the scale factor of the camera.
     *
     * @return (float): scale factor, in both the x and y directions
     */
    @Override
    public final float getCameraScaleFactor() {
        return cameraScaleFactor;
    }

    /**
     * Indicates how the camera frames the area.
     *
     * @return (boolean): always true, as ICSlime uses a centered view
     */
    @Override
    public boolean isViewCentered() {
        return true;
    }
}




