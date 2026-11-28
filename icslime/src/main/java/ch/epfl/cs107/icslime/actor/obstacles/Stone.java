package ch.epfl.cs107.icslime.actor.obstacles;

import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

/**
 * A stone: an obstacle of one cell which can be destroyed.
 */
public final class Stone extends Obstacle {

    /** Image of the intact stone. */
    private final Sprite sprite = new Sprite("icslime/stone", 1f, 1f, this);

    /** Animation of the explosion of the stone. */
    private final Animation explosionAnimation = new Animation("icslime/explosion/2", 9, 3, 3,
            this, 306, 306, new Vector(-1f, -1f), 3, false);

    /** Indicates whether the stone has been destroyed. */
    private boolean isDemolished = false;

    /**
     * Stone constructor
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the stone, not null
     */
    public Stone(Area area, DiscreteCoordinates position) {
        super(area, position, 1, 1);
    }

    /**
     * Destroys the stone, which starts its explosion.
     */
    public void destroy() {
        isDemolished = true;
    }

    /**
     * Plays the explosion of a destroyed stone, then removes it from its area.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (isDemolished) {
            explosionAnimation.update(deltaTime);
            if (explosionAnimation.isCompleted()) {
                getOwnerArea().unregisterActor(this);
            }
        }
    }

    /**
     * Draws the intact stone or its explosion.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        if (isDemolished) {
            explosionAnimation.draw(canvas);
        } else {
            sprite.draw(canvas);
        }
    }

    /**
     * Indicates whether the stone takes up the space of its cell.
     *
     * @return (boolean): true as long as the stone is not destroyed
     */
    @Override
    public boolean takeCellSpace() {
        return !isDemolished && super.takeCellSpace();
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