package ch.epfl.cs107.icslime.actor.collectable;

import ch.epfl.cs107.icslime.actor.util.Cooldown;
import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.randomEnumValue;

/**
 * A coin which can be collected.
 */
public class Coin extends ICSlimeCollectable {

    /** Duration of the animation of a coin. */
    private static final int ANIMATION_DURATION = 3;

    /** Time during which a coin exists, in seconds. */
    private static final float LIFE_TIME = 20f;

    /** Remaining time, in seconds, under which a coin blinks. */
    private static final float BLINK_THRESHOLD = LIFE_TIME / 5;

    /** Time between two changes of visibility when blinking, in seconds. */
    private static final float BLINK_DURATION = 0.125f;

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
        super(area, position);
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
        if (isExpired()) {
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
     * Indicates whether the coin accepts contact interactions: an expired coin, which is
     * about to leave its area, can no longer be collected.
     *
     * @return (boolean): true as long as the time of the coin is not over
     */
    @Override
    public boolean isCellInteractable() {
        return !isExpired() && super.isCellInteractable();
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
     * Gives the value of the coin.
     *
     * @return (int): the value of the category of the coin
     */
    public int getCoinValue() {
        return coinType.value;
    }

    /**
     * Indicates whether the time of the coin is over.
     *
     * @return (boolean): true if there is no time left
     */
    private boolean isExpired() {
        return timeRemaining <= 0;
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