package ch.epfl.cs107.icslime.area;

import ch.epfl.cs107.icslime.actor.SoftBody;
import ch.epfl.cs107.icslime.actor.Tile;
import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.area.AreaBehavior;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.window.Window;

/**
 * Grid behavior of the ICSlime areas.
 */
public final class ICSlimeBehavior extends AreaBehavior {

    /**
     * Default ICSlimeBehavior Constructor
     *
     * @param window (Window), not null
     * @param name   (String): Name of the Behavior, not null
     */
    public ICSlimeBehavior(Window window, String name) {
        super(window, name);
        int height = getHeight();
        int width = getWidth();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // The rows of an image are numbered from top to bottom, unlike the y axis of the grid
                ICSlimeCellType cellType = ICSlimeCellType.toType(getRGB(height - 1 - y, x));
                setCell(x, y, new ICSlimeCell(x, y, cellType));
            }
        }
    }

    /**
     * ICSlimeBehavior constructor from the types of its cells.
     *
     * @param cellTypes (ICSlimeCellType[][]): types of the cells, indexed as [x][y], not null and not empty,
     *                  with columns of the same height
     */
    public ICSlimeBehavior(ICSlimeCellType[][] cellTypes) {
        super(null, cellTypes.length, cellTypes[0].length);
        int height = getHeight();
        int width = getWidth();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                ICSlimeCellType cellType = cellTypes[x][y];
                setCell(x, y, new ICSlimeCell(x, y, cellType));
            }
        }
        ICSlimeBehaviorGraphicUtility.setMasks(getCells(), getWidth(), getHeight());
    }

    /**
     * Registers in an area the actors of the cells: one tile per cell.
     * Only meant for a grid built from the types of its cells.
     *
     * @param area (Area): area which owns this grid, not null
     */
    void registerActors(Area area) {
        for (int y = 0; y < getHeight(); y++) {
            for (int x = 0; x < getWidth(); x++) {
                ICSlimeCell cell = (ICSlimeCell) getCell(x, y);
                area.registerActor(new Tile(cell));
            }
        }
    }

    /**
     * Types of the ICSlime cells, each one identified by a color of the behavior image.
     */
    public enum ICSlimeCellType {

        NONE(0, false, ""),
        GROUND(0xFF000000, true, ""),
        WALL(-14112955, false, ""),
        HOLE(0xFFFF0000, true, ""),
        DESERT(0xFFD1851E, true, "desert"),
        WASTE(0xFFA7ACBA, true, "waste"),
        GROVE(0xFF427F3A, true, "grove"),
        ICE(0xFF9BF0FC, false, "ice"),
        MAGMA(0xFFD01946, false, "magma"),
        MEADOW(0xFF80A53E, true, "meadow"),
        PLAIN(0xFF8A961E, true, "plain"),
        SNOW(0xFFCAE6F4, true, "snow"),
        WATER(0xFF62ABD4, false, "water"),
        ;

        /** Color of the cell type in the behavior image. */
        private final int type;

        /** Indicates whether an entity can walk on this type of cell. */
        private final boolean isWalkable;

        /** Name of the folder of the tile images of this type, empty for the types of the behavior images. */
        private final String spriteFolder;

        /**
         * ICSlimeCellType constructor
         *
         * @param type         (int): RGB value of the cell type
         * @param isWalkable   (boolean): true if the cell can be walked on
         * @param spriteFolder (String): name of the folder of the tile images, not null
         */
        ICSlimeCellType(int type, boolean isWalkable, String spriteFolder) {
            this.type = type;
            this.isWalkable = isWalkable;
            this.spriteFolder = spriteFolder;
        }

        /**
         * Indicates whether this type of cell is solid, meaning that it can be walked on.
         *
         * @return (boolean): true if the type is solid, false if it is a fluid or an obstacle
         */
        public boolean isSolid() {
            return isWalkable;
        }

        /**
         * Gives the cell type associated with a color.
         *
         * @param type (int): RGB value of a pixel of the behavior image
         * @return (ICSlimeCellType): the matching cell type, NONE if there is none
         */
        public static ICSlimeCellType toType(int type) {
            for (ICSlimeCellType cellType : ICSlimeCellType.values()) {
                if (cellType.type == type)
                    return cellType;
            }
            // When you add a new color, you can print the int value here before assign it to a type
            System.out.println(type);
            return NONE;
        }
    }

    /**
     * Cell adapted to the ICSlime game
     */
    public class ICSlimeCell extends Cell {
        /// Type of the cell following the enum
        private final ICSlimeCellType type;

        /** Index of the image used to draw the cell, which depends on the surrounding cells. */
        private int mask;

        /**
         * Default ICSlimeCell Constructor
         *
         * @param x    (int): x coordinate of the cell
         * @param y    (int): y coordinate of the cell
         * @param type (ICSlimeCellType), not null
         */
        private ICSlimeCell(int x, int y, ICSlimeCellType type) {
            super(x, y);
            this.type = type;
        }

        /**
         * Sets the index of the image used to draw the cell.
         *
         * @param mask (int): index of the image, between 0 and 15
         */
        void setMask(int mask) {
            this.mask = mask;
        }

        /**
         * Indicates whether the cell is solid.
         *
         * @return (boolean): true if the type of the cell is solid
         */
        public boolean isSolid() {
            return type.isSolid();
        }

        /**
         * Gives the name of the image of the tile drawn on this cell.
         *
         * @return (String): name of the sprite, which depends on the type and on the mask of the cell
         */
        public String getSpriteName() {
            return "icslime/tile/" + type.spriteFolder + "/" + mask;
        }

        /**
         * Indicates whether an entity can leave this cell.
         *
         * @param entity (Interactable): the entity which wants to leave, not null
         * @return (boolean): always true
         */
        @Override
        protected boolean canLeave(Interactable entity) {
            return true;
        }

        /**
         * Indicates whether an entity can enter this cell: the cell must be walkable,
         * and two entities taking cell space cannot share it, unless both are soft bodies.
         *
         * @param entity (Interactable): the entity which wants to enter, not null
         * @return (boolean): true if the entity can enter
         */
        @Override
        protected boolean canEnter(Interactable entity) {
            boolean isOccupied = false;
            for (Interactable occupant : entities) {
                boolean bothSoft = entity instanceof SoftBody && occupant instanceof SoftBody;
                if (occupant.takeCellSpace() && !bothSoft) {
                    isOccupied = true;
                }
            }
            return type.isWalkable && !(isOccupied && entity.takeCellSpace());
        }

        /**
         * Indicates whether this cell accepts contact interactions.
         *
         * @return (boolean): always true
         */
        @Override
        public boolean isCellInteractable() {
            return true;
        }

        /**
         * Indicates whether this cell accepts distance interactions.
         *
         * @return (boolean): always false
         */
        @Override
        public boolean isViewInteractable() {
            return false;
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
}