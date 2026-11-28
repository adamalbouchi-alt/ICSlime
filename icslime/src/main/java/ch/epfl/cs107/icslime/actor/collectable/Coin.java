package ch.epfl.cs107.icslime.actor.collectable;

import ch.epfl.cs107.icslime.actor.util.Cooldown;
import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.actor.CollectableAreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

import java.util.Collections;
import java.util.List;

import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.randomEnumValue;

/**
 * A coin which can be collected.
 */
public class Coin extends CollectableAreaEntity {

    /** Duration of the animation of a coin. */
    private final static int ANIMATION_DURATION = 3;

    /** Time during which a coin exists, in seconds. */
    private final static float LIFE_TIME = 20f;

    /** Remaining time, in seconds, under which a coin blinks. */
    private final static float BLINK_THRESHOLD = LIFE_TIME / 5;

    /** Time between two changes of visibility when blinking, in seconds. */
    private final static float BLINK_DURATION = 0.125f;

    /**
     * Categories of coins.
     */
    public enum CoinType {
        GOLD("gold", 30),
        SILVER("silver", 20),
        BRONZE("bronze", 10),
        ;

        /** Name of the image of the category. */
        private final String spriteName;

        /** Value of a coin of the category. */
        private final int value;

        /**
         * CoinType constructor
         *
         * @param spriteName (String): name of the image, not null
         * @param value      (int): value of a coin, positive
         */
        CoinType(String spriteName, int value) {
            this.spriteName = spriteName;
            this.value = value;
        }
    }

    /** Category of the coin. */
    private final CoinType coinType;

    /** Graphical representation of the coin. */
    private final Animation animation;

    /** Timer giving the rhythm of the blinking. */
    private final Cooldown blinkCooldown = new Cooldown(BLINK_DURATION);

    /** Time left before the coin disappears, in seconds. */
    private float timeRemaining = LIFE_TIME;

    /** Indicates whether the coin has to be drawn. */
    private boolean isVisible = true;

    /**
     * Coin constructor with a given category
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the coin, not null
     * @param coinType (CoinType): category of the coin, not null
     */
    public Coin(Area area, DiscreteCoordinates position, CoinType coinType) {
        super(area, Orientation.DOWN, position);
        this.coinType = coinType;
        animation = new Animation("icslime/coin/" + coinType.spriteName, 10, 0.6f, 0.6f,
                this, 564, 564, new Vector(0.2f, 0.5f),
                ANIMATION_DURATION, true);
    }

    /**
     * Coin constructor with a random category
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the coin, not null
     */
    public Coin(Area area, DiscreteCoordinates position) {
        this(area, position, randomEnumValue(CoinType.class));
    }

    /**
     * Updates the remaining time, the animation and the blinking of the coin,
     * and removes it from its area once its time is over.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        animation.update(deltaTime);
        timeRemaining -= deltaTime;

        if (isAboutToDisappear() && blinkCooldown.ready(deltaTime)) {
            isVisible = !isVisible;
        }
        if (timeRemaining <= 0) {
            getOwnerArea().unregisterActor(this);
        }
    }

    /**
     * Draws the coin, except between two blinks.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        if (isVisible) {
            animation.draw(canvas);
        }
    }

    /**
     * Gives the cells occupied by the coin.
     *
     * @return (List of DiscreteCoordinates): only the main cell of the coin
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    /**
     * Indicates whether the coin takes up the space of its cell.
     *
     * @return (boolean): false, as a coin can be walked on
     */
    @Override
    public boolean takeCellSpace() {
        return false;
    }

    /**
     * Indicates whether the coin accepts contact interactions.
     *
     * @return (boolean): true
     */
    @Override
    public boolean isCellInteractable() {
        return true;
    }

    /**
     * Indicates whether the coin accepts distance interactions.
     *
     * @return (boolean): false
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
     * Collects the coin, which removes it from its area.
     */
    @Override
    public void collect() {
        super.collect();
        getOwnerArea().unregisterActor(this);
    }

    /**
     * Gives the value of the coin.
     *
     * @return (int): the value of the category of the coin
     */
    public int getCoinValue() {
        return coinType.value;
    }

    /**
     * Indicates whether the remaining time is low enough for the coin to blink.
     *
     * @return (boolean): true if the coin has to blink
     */
    private boolean isAboutToDisappear() {
        return timeRemaining <= BLINK_THRESHOLD;
    }
}