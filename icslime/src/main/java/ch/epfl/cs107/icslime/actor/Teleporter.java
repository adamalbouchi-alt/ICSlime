package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.window.Canvas;

import java.util.ArrayList;
import java.util.List;

/**
 * A door covering a rectangle of cells.
 */
public class Teleporter extends Door {

    /** Animation of the teleporter. */
    private final Animation animation;

    /**
     * Teleporter constructor
     *
     * @param area        (Area): owner area, not null
     * @param destination (String): title of the destination area, not null
     * @param arrival     (DiscreteCoordinates): arrival position in the destination area, not null
     * @param signal      (Logic): signal which opens the teleporter, not null
     * @param position    (DiscreteCoordinates): position of the bottom-left cell, not null
     * @param width       (int): width in cells, positive
     * @param height      (int): height in cells, positive
     */
    public Teleporter(Area area, String destination, DiscreteCoordinates arrival, Logic signal,
                      DiscreteCoordinates position, int width, int height) {
        super(area, destination, arrival, signal, position, cellsRectangle(position, width, height));
        animation = new Animation("icslime/portal", 8, width, height, this, 32, 32, 4, true);
    }

    /**
     * Gives the cells of a rectangle, except its bottom-left one.
     *
     * @param position (DiscreteCoordinates): bottom-left cell of the rectangle, not null
     * @param width    (int): width in cells, positive
     * @param height   (int): height in cells, positive
     * @return (DiscreteCoordinates[]): the other cells, empty for a 1x1 rectangle
     */
    private static DiscreteCoordinates[] cellsRectangle(DiscreteCoordinates position, int width, int height) {
        List<DiscreteCoordinates> rectangle = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (!(i == 0 && j == 0)) {
                    rectangle.add(position.jump(i, j));
                }
            }
        }
        return rectangle.toArray(new DiscreteCoordinates[0]);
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
     * Draws the teleporter, only if it is open.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        if (isOpen()) {
            animation.draw(canvas);
        }
    }

    /**
     * Updates the teleporter and its animation.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        animation.update(deltaTime);
    }
}
