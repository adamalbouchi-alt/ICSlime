package ch.epfl.cs107.icslime.actor.collectable;

import ch.epfl.cs107.icslime.actor.util.Cooldown;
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
    private final static float LIFE_TIME =20f;
    private float timeRemaining=LIFE_TIME;
    private float soonDeathCoin = LIFE_TIME/5;
    private int compteur = 0;
    private static float BLINK_DURATION = 0.125f;
    private Cooldown cooldown = new Cooldown(BLINK_DURATION);


    /**
     * Categories of coins.
     */
    public enum CoinType {
        GOLD("gold", 30),
        SILVER("silver", 20),
        BRONZE("bronze", 10),
        ;

        private final String spriteName;
        private final int value;

        CoinType(String spriteName, int value) {
            this.spriteName = spriteName;
            this.value = value;
        }
    }

    /** Category of the coin. */
    private final CoinType coinType;

    /** Graphical representation of the coin. */
    private final Animation animation;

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

    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        coinLife(deltaTime);
        animation.update(deltaTime);
        if (cooldown.ready(deltaTime)){compteur++;}
        killCoin();

    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        if (isCoinWeak()){
            if (compteur%2==0){animation.draw(canvas);}
        }
        else animation.draw(canvas);

    }

    private void coinLife(float deltaTime){
        timeRemaining-=deltaTime;
    }
    private boolean isCoinWeak(){
        return timeRemaining<=soonDeathCoin;
    }
    private void killCoin(){
        if (timeRemaining <= 0){
            this.getOwnerArea().unregisterActor(this);
        }
    }
    public void enterArea(Area area){
        area.registerActor(this);
        setOwnerArea(area);
        setCurrentPosition(getPosition());


    }

}