package ch.epfl.cs107.icslime.area;

import ch.epfl.cs107.play.window.Window;

/**
 * A way of generating the grid of an area.
 */
public interface GenerationMode {

    /**
     * Builds the grid of an area.
     *
     * @param window    (Window): display context, not null
     * @param areaTitle (String): title of the area, not null
     * @return (ICSlimeBehavior): the new grid, not null
     */
    ICSlimeBehavior buildBehavior(Window window, String areaTitle);
}
