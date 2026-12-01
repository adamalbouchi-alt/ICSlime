package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.actor.obstacles.Block;
import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.window.Canvas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A pressure plate, which is also a logic signal.
 */
public class PressurePlate extends AreaEntity implements Logic {

    /** Cells covered by the plate. */
    private final List<DiscreteCoordinates> cells;

    /** Indicates whether only slimes can activate the plate. */
    private final boolean slimeOnly;

    /** Image of the plate. */
    private final Sprite sprite;

    /** Slimes and blocks currently touching the plate which can activate it. */
    private final Set<Interactable> activators = new HashSet<>();

    /**
     * PressurePlate constructor
     *
     * @param area      (Area): owner area, not null
     * @param position  (DiscreteCoordinates): position of the bottom-left cell, not null
     * @param width     (int): width in cells, positive
     * @param height    (int): height in cells, positive
     * @param slimeOnly (boolean): true if only slimes can activate the plate
     */
    public PressurePlate(Area area, DiscreteCoordinates position, int width, int height, boolean slimeOnly) {
        super(area, Orientation.DOWN, position);
        this.slimeOnly = slimeOnly;
        cells = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                cells.add(position.jump(i, j));
            }
        }
        if (slimeOnly) {
            sprite = new Sprite("icslime/slime_only_pressure_plate", width, height, this, null, Vector.ZERO, 1f, -1);
        } else {
            sprite = new Sprite("icslime/pressure_plate", width, height, this, null, Vector.ZERO, 1f, -1);
        }
    }

    /**
     * Indicates whether the plate is activated.
     *
     * @return (boolean): true if activators cover the whole plate
     */
    @Override
    public boolean isOn() {
        Set<DiscreteCoordinates> uncovered = new HashSet<>(getCurrentCells());
        for (Interactable activator : activators) {
            uncovered.removeAll(activator.getCurrentCells());
        }
        return uncovered.isEmpty();
    }

    /**
     * Indicates whether the plate is not activated.
     *
     * @return (boolean): the opposite of isOn
     */
    @Override
    public boolean isOff() {
        return !isOn();
    }

    /**
     * Gives the cells occupied by the pressure plate.
     *
     * @return (List of DiscreteCoordinates): the occupied cells
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.unmodifiableList(cells);
    }

    /**
     * Indicates whether the pressure plate takes up the space of its cells.
     *
     * @return (boolean): false, as it can be walked on
     */
    @Override
    public boolean takeCellSpace() {
        return false;
    }

    /**
     * Indicates whether the pressure plate accepts contact interactions.
     *
     * @return (boolean): true if it accepts them
     */
    @Override
    public boolean isCellInteractable() {
        return true;
    }

    /**
     * Indicates whether the pressure plate accepts distance interactions.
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

    /**
     * Draws the plate.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        sprite.draw(canvas);
    }

    /**
     * Records a slime touching the plate.
     *
     * @param player (ICSlimePlayer): the slime, not null
     */
    public void addActivator(ICSlimePlayer player) {
        activators.add(player);
    }

    /**
     * Records a block touching the plate, unless only slimes can activate it.
     *
     * @param block (Block): the block, not null
     */
    public void addActivator(Block block) {
        if (!slimeOnly) {
            activators.add(block);
        }
    }

    /**
     * Updates the plate: forgets the activators which have left it.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        activators.removeIf(activator ->
                Collections.disjoint(getCurrentCells(), activator.getCurrentCells()));
    }
}
