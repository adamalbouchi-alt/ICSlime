package ch.epfl.cs107.icslime.area.maps;

import ch.epfl.cs107.icslime.actor.MonsterWave;
import ch.epfl.cs107.icslime.actor.PressurePlate;
import ch.epfl.cs107.icslime.actor.Teleporter;
import ch.epfl.cs107.icslime.actor.logic.PersistentSignal;
import ch.epfl.cs107.icslime.area.BehaviorFactory;
import ch.epfl.cs107.icslime.area.ICSlimeArea;
import ch.epfl.cs107.icslime.area.ICSlimeBehavior;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.signal.logic.And;
import ch.epfl.cs107.play.signal.logic.Not;

/**
 * An area where the player must defeat two waves of monsters to reach the paradise.
 */
public final class BattleField extends ICSlimeArea {

    /** Radius, in cells, of the zones where the monsters of the waves appear. */
    private static final int WAVE_RADIUS = 2;

    /**
     * BattleField constructor: its grid is a square of desert surrounded by magma,
     * its structural obstacles, fragments and the position of the player come from the file example4.json.
     */
    public BattleField() {
        super(BehaviorFactory.Square(ICSlimeBehavior.ICSlimeCellType.MAGMA, ICSlimeBehavior.ICSlimeCellType.DESERT,
                32, 32, 28f), "example4");
    }

    /**
     * Registers the actors of the area which are not described by the configuration file.
     */
    @Override
    protected void createArea() {
        PressurePlate plate1 = new PressurePlate(this, new DiscreteCoordinates(5, 9), 1, 1, true);
        registerActor(plate1);
        MonsterWave firstWave = new MonsterWave(this, new DiscreteCoordinates(5, 11), plate1,
                MonsterWave.Difficulty.EASY, WAVE_RADIUS);
        registerActor(firstWave);

        PressurePlate plate2 = new PressurePlate(this, new DiscreteCoordinates(15, 20), 2, 2, true);
        registerActor(plate2);
        // A wave is on until it has been triggered and defeated: Not(wave) turns on once it is defeated
        MonsterWave secondWave = new MonsterWave(this, new DiscreteCoordinates(15, 21),
                new And(new PersistentSignal(plate2), new Not(firstWave)),
                MonsterWave.Difficulty.HARD, WAVE_RADIUS);
        registerActor(secondWave);
        registerActor(new Teleporter(this, "Paradise", new DiscreteCoordinates(15, 15), new Not(secondWave),
                new DiscreteCoordinates(11, 19), 2, 2));
    }

    /**
     * Gives the title of the area.
     *
     * @return (String): the title of the area
     */
    @Override
    public String getTitle() {
        return "BattleField";
    }
}
