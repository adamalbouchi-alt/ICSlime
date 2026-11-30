package ch.epfl.cs107.icslime.actor.collectable;

import ch.epfl.cs107.icslime.actor.FragmentType;
import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.randomEnumValue;

/**
 * A fragment which the slime can collect by walking on it.
 */
public class Fragment extends ICSlimeCollectable {

    /** Type of the fragment. */
    private final FragmentType type;

    /** Graphical representation of the fragment. */
    private final Animation animation;

    /**
     * Fragment constructor, with a random type
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the fragment, not null
     */
    public Fragment(Area area, DiscreteCoordinates position) {
        this(area, position, randomEnumValue(FragmentType.class));
    }

    /**
     * Fragment constructor
     *
     * @param area         (Area): owner area, not null
     * @param position     (DiscreteCoordinates): position of the fragment, not null
     * @param fragmentType (FragmentType): type of the fragment, not null
     */
    public Fragment(Area area, DiscreteCoordinates position, FragmentType fragmentType) {
        super(area, position);
        this.type = fragmentType;
        animation = new Animation(FragmentType.PATH + type.spriteName, 13, 1.6f, 1.6f,
                this, 128, 128, new Vector(-0.3f, 0.15f), 3, true);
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
     * Updates the fragment and its animation.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        animation.update(deltaTime);
    }

    /**
     * Draws the animation of the fragment.
     *
     * @param canvas (Canvas): the canvas to draw on, not null
     */
    @Override
    public void draw(Canvas canvas) {
        animation.draw(canvas);
    }

    /**
     * Gives the type of the fragment.
     *
     * @return (FragmentType): the type, not null
     */
    public FragmentType getType() {
        return type;
    }
}
