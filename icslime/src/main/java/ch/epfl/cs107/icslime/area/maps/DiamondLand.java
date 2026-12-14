package ch.epfl.cs107.icslime.area.maps;

import ch.epfl.cs107.icslime.actor.Lever;
import ch.epfl.cs107.icslime.actor.MonsterWave;
import ch.epfl.cs107.icslime.actor.Teleporter;
import ch.epfl.cs107.icslime.actor.harmful.Monster;
import ch.epfl.cs107.icslime.actor.obstacles.StructuralObstacle;
import ch.epfl.cs107.icslime.area.BehaviorFactory;
import ch.epfl.cs107.icslime.area.ICSlimeArea;
import ch.epfl.cs107.icslime.area.ICSlimeBehavior;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.signal.logic.MultipleAnd;
import ch.epfl.cs107.play.signal.logic.Not;
import ch.epfl.cs107.play.window.Keyboard;

import java.util.Collections;

import static ch.epfl.cs107.icslime.KeyBindings.SPAWN_MONSTER;
import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.RANDOM;
import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.randomEnumValue;

/**
 * An area whose grid is generated in the shape of a diamond.
 */
public final class DiamondLand extends ICSlimeArea {

    /** Maximum number of attempts to find a free position for a monster added with the key SPAWN_MONSTER. */
    private static final int MAX_SPAWN_ATTEMPTS = 100;

    /** Radius, in cells, of the zone where the monsters of the trap wave appear. */
    private static final int WAVE_RADIUS = 2;

    /**
     * DiamondLand constructor: its grid is a diamond of meadow surrounded by water.
     */
    public DiamondLand() {
        super(BehaviorFactory.Diamond(
                ICSlimeBehavior.ICSlimeCellType.WATER,
                ICSlimeBehavior.ICSlimeCellType.SNOW,
                20, 20));
    }

    /**
     * Gives the position where the player appears in this area.
     *
     * @return (DiscreteCoordinates): the spawn position of the player
     */
    @Override
    public DiscreteCoordinates getPlayerSpawnPosition() {
        return new DiscreteCoordinates(10, 10);
    }

    /**
     * Registers the actors of the area.
     */
    @Override
    protected void createArea() {
        registerActor(new Teleporter(this, "DarkAnteroom", new DiscreteCoordinates(6, 3), Logic.TRUE,
                new DiscreteCoordinates(10, 6), 1, 1));
        registerActor(new StructuralObstacle(this, new DiscreteCoordinates(10, 12), StructuralObstacle.Type.TREE));
        registerActor(new StructuralObstacle(this, new DiscreteCoordinates(12, 12), StructuralObstacle.Type.ROCK));
        registerActor(new StructuralObstacle(this, new DiscreteCoordinates(5, 8), StructuralObstacle.Type.IGLOO, 0));
        registerLeverPuzzle();
    }

    /**
     * Registers a puzzle of three levers, which are up at the start. The code down, up, down opens
     * a teleporter to Island; the trap down, down, down triggers a hard wave of monsters, only once.
     */
    private void registerLeverPuzzle() {
        Lever leftLever = new Lever(this, new DiscreteCoordinates(13, 8));
        Lever middleLever = new Lever(this, new DiscreteCoordinates(14, 8));
        Lever rightLever = new Lever(this, new DiscreteCoordinates(15, 8));
        registerActor(leftLever);
        registerActor(middleLever);
        registerActor(rightLever);
        registerActor(new Teleporter(this, "Island", new DiscreteCoordinates(15, 16),
                new MultipleAnd(leftLever, new Not(middleLever), rightLever),
                new DiscreteCoordinates(8, 14), 1, 1));
        registerActor(new MonsterWave(this, new DiscreteCoordinates(14, 11),
                new MultipleAnd(leftLever, middleLever, rightLever), MonsterWave.Difficulty.HARD, WAVE_RADIUS));
    }

    /**
     * Gives the title of the area.
     *
     * @return (String): the title of the area
     */
    @Override
    public String getTitle() {
        return "DiamondLand";
    }

    /**
     * Updates the area, and adds a random monster at a random position when the key SPAWN_MONSTER is pressed.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        boolean created = false;
        int count = 0;
        super.update(deltaTime);
        Keyboard keyboard = getKeyboard();
        if (keyboard.get(SPAWN_MONSTER).isPressed()) {
            while (!created && count < MAX_SPAWN_ATTEMPTS) {
                count++;
                int randomX = RANDOM.nextInt(getWidth());
                int randomY = RANDOM.nextInt(getHeight());
                DiscreteCoordinates position = new DiscreteCoordinates(randomX, randomY);
                Monster monster = new Monster(this, position, randomEnumValue(Monster.Strength.class));
                if (canEnterAreaCells(monster, Collections.singletonList(position))) {
                    registerActor(monster);
                    created = true;
                }
            }
        }
    }
}
