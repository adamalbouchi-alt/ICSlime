package ch.epfl.cs107.icslime.area;

import ch.epfl.cs107.play.window.Window;

/**
 * Factory of grids built from the types of their cells.
 */
public final class BehaviorFactory implements GenerationMode {

    /** Number of columns and of rows of the grid of an island. */
    private static final int ISLAND_SIZE = 32;

    /** Disks which form an island, as {x of the centre, y of the centre, radius}. */
    private static final float[][] ISLAND_DISKS = {
            {15.5f, 15.5f, 14f},
            {0f, 0f, 7f},
            {0f, 31f, 7f},
            {31f, 0f, 7f},
            {31f, 31f, 7f}
    };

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

    /**
     * Gives a factory of grids shaped as a square: a cell is solid if it is close enough to the centre
     * according to the Chebyshev distance.
     *
     * @param fluid      (ICSlimeBehavior.ICSlimeCellType): type of the cells outside the square, not null
     * @param solid      (ICSlimeBehavior.ICSlimeCellType): type of the cells inside the square, not null
     * @param width      (int): number of columns of the grid, positive
     * @param height     (int): number of rows of the grid, positive
     * @param cx         (float): x coordinate of the centre of the square
     * @param cy         (float): y coordinate of the centre of the square
     * @param sideLength (float): length of the side of the square, positive
     * @return (BehaviorFactory): the new factory, not null
     */
    public static BehaviorFactory Square(ICSlimeBehavior.ICSlimeCellType fluid,
                                         ICSlimeBehavior.ICSlimeCellType solid, int width, int height,
                                         float cx, float cy, float sideLength) {
        ICSlimeBehavior.ICSlimeCellType[][] types = new ICSlimeBehavior.ICSlimeCellType[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                float dx = Math.abs(x - cx);
                float dy = Math.abs(y - cy);
                if (dx <= sideLength / 2 && dy <= sideLength / 2) {
                    types[x][y] = solid;
                } else {
                    types[x][y] = fluid;
                }
            }
        }
        return new BehaviorFactory(types);
    }

    /**
     * Gives a factory of grids shaped as a square centred in the grid.
     *
     * @param fluid      (ICSlimeBehavior.ICSlimeCellType): type of the cells outside the square, not null
     * @param solid      (ICSlimeBehavior.ICSlimeCellType): type of the cells inside the square, not null
     * @param width      (int): number of columns of the grid, positive
     * @param height     (int): number of rows of the grid, positive
     * @param sideLength (float): length of the side of the square, positive
     * @return (BehaviorFactory): the new factory, not null
     */
    public static BehaviorFactory Square(ICSlimeBehavior.ICSlimeCellType fluid,
                                         ICSlimeBehavior.ICSlimeCellType solid, int width, int height,
                                         float sideLength) {
        return Square(fluid, solid, width, height, (width - 1) / 2f, (height - 1) / 2f, sideLength);
    }

    /**
     * Gives a factory of grids shaped as a square centred in the grid, whose side is half
     * of the smallest dimension of the grid.
     *
     * @param fluid  (ICSlimeBehavior.ICSlimeCellType): type of the cells outside the square, not null
     * @param solid  (ICSlimeBehavior.ICSlimeCellType): type of the cells inside the square, not null
     * @param width  (int): number of columns of the grid, positive
     * @param height (int): number of rows of the grid, positive
     * @return (BehaviorFactory): the new factory, not null
     */
    public static BehaviorFactory Square(ICSlimeBehavior.ICSlimeCellType fluid,
                                         ICSlimeBehavior.ICSlimeCellType solid, int width, int height) {
        return Square(fluid, solid, width, height, Math.min(width, height) / 2f);
    }

    /**
     * Gives a factory of grids shaped as an island: the union of a big disk in the centre
     * of a 32x32 grid and of four small disks centred on its corners.
     *
     * @param fluid (ICSlimeBehavior.ICSlimeCellType): type of the cells outside the disks, not null
     * @param solid (ICSlimeBehavior.ICSlimeCellType): type of the cells inside at least one disk, not null
     * @return (BehaviorFactory): the new factory, not null
     */
    public static BehaviorFactory Island(ICSlimeBehavior.ICSlimeCellType fluid,
                                         ICSlimeBehavior.ICSlimeCellType solid) {
        ICSlimeBehavior.ICSlimeCellType[][] types = new ICSlimeBehavior.ICSlimeCellType[ISLAND_SIZE][ISLAND_SIZE];
        for (int x = 0; x < ISLAND_SIZE; x++) {
            for (int y = 0; y < ISLAND_SIZE; y++) {
                for (float[] disk : ISLAND_DISKS) {
                    float cx = disk[0];
                    float cy = disk[1];
                    float r = disk[2];
                    if ((x - cx) * (x - cx) + (y - cy) * (y - cy) <= r * r) {
                        types[x][y] = solid;
                    }
                }
                if (types[x][y] == null) {
                    types[x][y] = fluid;
                }
            }
        }
        return new BehaviorFactory(types);
    }
}
