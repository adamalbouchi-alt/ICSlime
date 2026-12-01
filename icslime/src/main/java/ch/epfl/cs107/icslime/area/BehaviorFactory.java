package ch.epfl.cs107.icslime.area;

import ch.epfl.cs107.play.window.Window;

/**
 * Factory of grids built from the types of their cells.
 */
public final class BehaviorFactory implements GenerationMode {

    /** Types of the cells of the grids to build, indexed as [x][y]. */
    private final ICSlimeBehavior.ICSlimeCellType[][] cellTypes;

    /**
     * BehaviorFactory constructor, only used by the static methods of this class.
     *
     * @param cellTypes (ICSlimeBehavior.ICSlimeCellType[][]): types of the cells, indexed as [x][y],
     *                  not null and not empty
     */
    private BehaviorFactory(ICSlimeBehavior.ICSlimeCellType[][] cellTypes) {
        this.cellTypes = cellTypes;
    }

    /**
     * Builds a grid from the stored cell types.
     *
     * @param window    (Window): display context, not used by this factory
     * @param areaTitle (String): title of the area, not used by this factory
     * @return (ICSlimeBehavior): the new grid, not null
     */
    @Override
    public ICSlimeBehavior buildBehavior(Window window, String areaTitle) {
        return new ICSlimeBehavior(cellTypes);
    }

    /**
     * Gives a factory of grids shaped as a diamond centred in the grid.
     *
     * @param fluid  (ICSlimeBehavior.ICSlimeCellType): type of the cells outside the diamond, not null
     * @param solid  (ICSlimeBehavior.ICSlimeCellType): type of the cells inside the diamond, not null
     * @param width  (int): number of columns of the grid, positive
     * @param height (int): number of rows of the grid, positive
     * @return (BehaviorFactory): the new factory, not null
     */
    public static BehaviorFactory Diamond(ICSlimeBehavior.ICSlimeCellType fluid,
                                          ICSlimeBehavior.ICSlimeCellType solid, int width, int height) {
        ICSlimeBehavior.ICSlimeCellType[][] types = new ICSlimeBehavior.ICSlimeCellType[width][height];
        float cx = (width - 1) / 2f;
        float cy = (height - 1) / 2f;
        float r = Math.min(width, height) / 2f;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (Math.abs(x - cx) + Math.abs(y - cy) <= r) {
                    types[x][y] = solid;
                } else {
                    types[x][y] = fluid;
                }
            }
        }
        return new BehaviorFactory(types);
    }
}
