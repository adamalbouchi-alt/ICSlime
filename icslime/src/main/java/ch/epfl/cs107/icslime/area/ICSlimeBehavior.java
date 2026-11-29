package ch.epfl.cs107.icslime.area;

import ch.epfl.cs107.icslime.actor.SoftBody;
import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.actor.Interactable;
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
     * Types of the ICSlime cells, each one identified by a color of the behavior image.
     */
    public enum ICSlimeCellType {

        NONE(0, false),
        GROUND(0xFF000000, true),
        WALL(-14112955, false),
        HOLE(0xFFFF0000, true),
        ;

        /** Color of the cell type in the behavior image. */
        private final int type;

        /** Indicates whether an entity can walk on this type of cell. */
        private final boolean isWalkable;

        /**
         * ICSlimeCellType constructor
         *
         * @param type       (int): RGB value of the cell type
         * @param isWalkable (boolean): true if the cell can be walked on
         */
        ICSlimeCellType(int type, boolean isWalkable) {
            this.type = type;
            this.isWalkable = isWalkable;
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