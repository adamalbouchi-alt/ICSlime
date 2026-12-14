package ch.epfl.cs107.icslime.area.maps;

import ch.epfl.cs107.icslime.actor.FragmentType;
import ch.epfl.cs107.icslime.actor.PressurePlate;
import ch.epfl.cs107.icslime.actor.Teleporter;
import ch.epfl.cs107.icslime.actor.collectable.Coin;
import ch.epfl.cs107.icslime.actor.collectable.Fragment;
import ch.epfl.cs107.icslime.actor.logic.PersistentSignal;
import ch.epfl.cs107.icslime.actor.obstacles.Block;
import ch.epfl.cs107.icslime.actor.obstacles.Stone;
import ch.epfl.cs107.icslime.area.ICSlimeArea;
import ch.epfl.cs107.play.engine.actor.Background;
import ch.epfl.cs107.play.engine.actor.Foreground;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.signal.logic.And;
import ch.epfl.cs107.play.signal.logic.Logic;

/**
 * The starting area of the game, whose grid comes from an image. It holds coins, stones, fragments and blocks,
 * a teleporter to DiamondLand, and two pressure plates which open a teleporter to Island once both are activated.
 */
public final class DarkAnteroom extends ICSlimeArea {

    /**
     * Gives the position where the player appears in this area.
     *
     * @return (DiscreteCoordinates): the spawn position of the player
     */
    @Override
    public DiscreteCoordinates getPlayerSpawnPosition() {
        return new DiscreteCoordinates(6, 3);
    }

    /**
     * Registers the actors of the area.
     */
    @Override
    protected void createArea() {
        registerActor(new Background(this));
        registerActor(new Foreground(this));

        registerActor(new Coin(this, new DiscreteCoordinates(5, 5)));
        registerActor(new Coin(this, new DiscreteCoordinates(6, 5), Coin.CoinType.GOLD));
        registerActor(new Coin(this, new DiscreteCoordinates(5, 6), Coin.CoinType.SILVER));
        registerActor(new Coin(this, new DiscreteCoordinates(6, 6), Coin.CoinType.BRONZE));
        registerActor(new Stone(this, new DiscreteCoordinates(8, 5)));
        registerActor(new Stone(this, new DiscreteCoordinates(8, 6)));
        registerActor(new Stone(this, new DiscreteCoordinates(9, 5)));
        registerActor(new Stone(this, new DiscreteCoordinates(9, 6)));
        registerActor(new Fragment(this, new DiscreteCoordinates(6, 15), FragmentType.GREEN));
        registerActor(new Fragment(this, new DiscreteCoordinates(14, 4), FragmentType.BLUE));
        registerActor(new Fragment(this, new DiscreteCoordinates(12, 2), FragmentType.BLUE));
        registerActor(new Block(this, new DiscreteCoordinates(3, 6)));
        registerActor(new Block(this, new DiscreteCoordinates(3, 7)));
        registerActor(new Block(this, new DiscreteCoordinates(3, 8)));
        registerActor(new Block(this, new DiscreteCoordinates(8, 12)));
        registerActor(new Block(this, new DiscreteCoordinates(9, 12)));

        // The second teleporter opens once both plates have been activated at the same time
        PressurePlate blockPlate = new PressurePlate(this, new DiscreteCoordinates(4, 10), 1, 1, false);
        PressurePlate slimePlate = new PressurePlate(this, new DiscreteCoordinates(7, 11), 1, 1, true);
        Logic both = new And(blockPlate, slimePlate);
        Logic puzzleSignal = new PersistentSignal(both);
        registerActor(slimePlate);
        registerActor(blockPlate);

        registerActor(new Teleporter(this, "DiamondLand", new DiscreteCoordinates(5, 5), Logic.TRUE,
                new DiscreteCoordinates(2, 2), 1, 1));
        registerActor(new Teleporter(this, "Island", new DiscreteCoordinates(15, 16), puzzleSignal,
                new DiscreteCoordinates(14, 14), 2, 2));
    }

    /**
     * Gives the title of the area, also used to load its images.
     *
     * @return (String): the title of the area
     */
    @Override
    public String getTitle() {
        return "DarkAnteroom";
    }
}
