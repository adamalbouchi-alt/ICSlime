package ch.epfl.cs107.icslime.actor.collectable;

import ch.epfl.cs107.icslime.area.ICSlimeArea;
import ch.epfl.cs107.play.areagame.actor.CollectableAreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.engine.actor.OrientedAnimation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;

import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.randomEnumValue;

public class Coin extends CollectableAreaEntity {
    private final static int ANIMATION_DURATION = 3;
    private String spriteName;
    private Animation coinAnimation;
    private enum CoinType{
        GOLD("gold", 30),
        SILVER("silver", 20),
        BRONZE("bronze", 10),
        ;
        final String coinType;
        final int coinValue;

        CoinType(String coinType, int coinValue) {
            this.coinType = coinType;
            this.coinValue = coinValue;
        }
    }
    private CoinType coinType;

    Coin(Area area, Orientation orientation, DiscreteCoordinates position, CoinType coinType){
        super(area, orientation, position);
        this.coinType = coinType;
        this.spriteName = coinType.coinType;
        coinAnimation = new Animation("icslime/coin"+spriteName , 10, 0.6f, 0.6f,
                this , 564, 564, new Vector(0.2f, 0.5f),
                ANIMATION_DURATION , true);
    }
    Coin(Area area, Orientation orientation, DiscreteCoordinates position){
        this(area, orientation,position, randomEnumValue(CoinType.class));

    }


}
