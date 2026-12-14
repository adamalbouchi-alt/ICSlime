package ch.epfl.cs107.icslime.area.maps;

import ch.epfl.cs107.icslime.actor.FriendlySlime;
import ch.epfl.cs107.icslime.actor.collectable.Coin;
import ch.epfl.cs107.icslime.actor.obstacles.StructuralObstacle;
import ch.epfl.cs107.icslime.area.BehaviorFactory;
import ch.epfl.cs107.icslime.area.ICSlimeArea;
import ch.epfl.cs107.icslime.area.ICSlimeBehavior;
import ch.epfl.cs107.play.math.DiscreteCoordinates;

/**
 * The last area of the game, where the player finds its reward.
 */
public final class Paradise extends ICSlimeArea {

    /** Positions of the trees, which line the shores of the paradise. */
    private static final int[][] TREES = {
            {4, 6}, {4, 11}, {4, 16}, {4, 21}, {4, 26},
            {27, 6}, {27, 11}, {27, 16}, {27, 21}, {27, 26},
            {9, 26}, {15, 26}, {21, 26},
            {9, 4}, {21, 4}
    };

    /** Positions of the crystals, which surround the reward. */
    private static final int[][] CRYSTALS = {
            {12, 18}, {18, 18}, {13, 20}, {15, 21}, {17, 20}
    };

    /** Positions of the bushes, scattered in the meadow. */
    private static final int[][] BUSHES = {
            {8, 9}, {22, 9}, {8, 21}, {22, 21}, {11, 13}, {19, 13}
    };

    /**
     * Paradise constructor: its grid is a square of meadow surrounded by water.
     */
    public Paradise() {
        super(BehaviorFactory.Square(ICSlimeBehavior.ICSlimeCellType.WATER, ICSlimeBehavior.ICSlimeCellType.MEADOW,
                32, 32, 28f));
    }

    /**
     * Gives the position where the player appears in this area.
     *
     * @return (DiscreteCoordinates): the spawn position of the player
     */
    @Override
    public DiscreteCoordinates getPlayerSpawnPosition() {
        return new DiscreteCoordinates(15, 15);
    }

    /**
     * Registers the actors of the area: its decorations and the reward of the player.
     */
    @Override
    protected void createArea() {
        registerObstacles(StructuralObstacle.Type.TREE, TREES);
        registerObstacles(StructuralObstacle.Type.CRYSTAL, CRYSTALS);
        registerObstacles(StructuralObstacle.Type.BUSH, BUSHES);
        registerActor(new Coin(this, new DiscreteCoordinates(14, 16), Coin.CoinType.GOLD));
        registerActor(new Coin(this, new DiscreteCoordinates(15, 16), Coin.CoinType.GOLD));
        registerActor(new Coin(this, new DiscreteCoordinates(16, 16), Coin.CoinType.GOLD));
        registerActor(new FriendlySlime(this, new DiscreteCoordinates(15, 19)));
    }

    /**
     * Registers structural obstacles of a given type, each one with a random variant.
     *
     * @param type      (StructuralObstacle.Type): type of the obstacles, not null
     * @param positions (int[][]): positions of the obstacles, as {x, y}, not null
     */
    private void registerObstacles(StructuralObstacle.Type type, int[][] positions) {
        for (int[] position : positions) {
            registerActor(new StructuralObstacle(this, new DiscreteCoordinates(position[0], position[1]), type));
        }
    }

    /**
     * Gives the title of the area.
     *
     * @return (String): the title of the area
     */
    @Override
    public String getTitle() {
        return "Paradise";
    }
}
