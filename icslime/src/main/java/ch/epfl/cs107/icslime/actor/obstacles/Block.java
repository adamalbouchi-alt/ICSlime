package ch.epfl.cs107.icslime.actor.obstacles;

import ch.epfl.cs107.icslime.actor.PressurePlate;
import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.window.Canvas;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A block: an obstacle of one cell which is meant to be pushed.
 */
public class Block extends Obstacle implements Interactor {
    /**
     * Image of the block.
     */
    private final Sprite sprite = new Sprite("icslime/block", 1f, 1f, this);

    /**
     * Handler of the interactions of the block.
     */
    private final InteractionHandler handler = new InteractionHandler();

    /**
     * Known neighbouring blocks, by their direction from this block.
     */
    private final Map<Orientation, Block> neighbours = new HashMap<>();

    /**
     * Block constructor
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the block, not null
     */
    public Block(Area area, DiscreteCoordinates position) {
        super(area, position, 1, 1);
    }

    /**
     * Tries to push this block, and the blocks aligned in front of it, by one cell.
     * Only this block moves: it goes to the cell following the last block of the chain.
     *
     * @param orientation (Orientation): direction of the push, not null
     * @param force       (int): maximal number of blocks which can be pushed
     * @return (boolean): true if the push succeeded
     */
    public boolean push(Orientation orientation, int force) {
        Block last = this;
        int count = 1;

        while (last.neighbours.get(orientation) != null) {
            last = last.neighbours.get(orientation);
            ++count;
        }

        DiscreteCoordinates target = last.getCurrentMainCellCoordinates().jump(orientation.toVector());
        if (force < count || !getOwnerArea().canEnterAreaCells(this, List.of(target))) {
            return false;
        }

        getOwnerArea().leaveAreaCells(this, List.of(getCurrentMainCellCoordinates()));
        setCurrentPosition(target.toVector());
        getOwnerArea().enterAreaCells(this, List.of(getCurrentMainCellCoordinates()));

        for (Orientation direction : Orientation.values()) {
            Block neighbour = neighbours.get(direction);
            if (neighbour != null) {
                neighbour.neighbours.remove(direction.opposite());
                neighbours.remove(direction);
            }
        }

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

    /**
     * Draws the block.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        sprite.draw(canvas);
    }

    /**
     * Indicates whether the block wants contact interactions.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean wantsCellInteraction() {
        return true;
    }

    /**
     * Indicates whether the block wants distance interactions.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean wantsViewInteraction() {
        return true;
    }

    /**
     * Gives the cells observed by the block: its four adjacent cells.
     *
     * @return (List of DiscreteCoordinates): the cells above, below, left and right
     */
    @Override
    public List<DiscreteCoordinates> getFieldOfViewCells() {
        DiscreteCoordinates cell = getCurrentMainCellCoordinates();
        return List.of(
                cell.jump(Orientation.UP.toVector()),
                cell.jump(Orientation.DOWN.toVector()),
                cell.jump(Orientation.LEFT.toVector()),
                cell.jump(Orientation.RIGHT.toVector()));
    }

    /**
     * Interacts with an interactable by letting the handler of the block manage it.
     *
     * @param other             (Interactable): the interactable, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(handler, isCellInteraction);
    }

    /**
     * Specific handler of the interactions of the block.
     */
    private class InteractionHandler implements ICSlimeInteractionHandler {

        /**
         * Records another block as a neighbour.
         *
         * @param block             (Block): the block, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(Block block, boolean isCellInteraction) {
            if (block != Block.this) {
                Orientation orientation = Orientation.fromVector(block.getPosition().sub(getPosition()));
                neighbours.put(orientation, block);
            }
        }

        /**
         * Registers the block as an activator of a pressure plate which it touches.
         *
         * @param plate             (PressurePlate): the pressure plate, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(PressurePlate plate, boolean isCellInteraction) {
            if (isCellInteraction) {
                plate.addActivator(Block.this);
            }
        }
    }
}
