package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.signal.logic.Logic;

import java.util.Collections;
import java.util.List;

/**
 * A non-drawable actor which creates a wave of monsters around its position when its signal turns on.
 */
public class MonsterWave extends AreaEntity {

    /** Difficulty of the wave. */
    private final Difficulty level;

    /** Radius, in cells, of the square zone around the wave where the monsters can appear. */
    private final int radius;

    /** Signal which triggers the wave. */
    private final Logic signal;

    /**
     * Creates a wave of monsters.
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): position of the wave, not null
     * @param signal   (Logic): signal which triggers the wave, not null
     * @param level    (Difficulty): difficulty of the wave, not null
     * @param radius   (int): radius, in cells, of the zone where the monsters can appear, positive
     */
    public MonsterWave(Area area, DiscreteCoordinates position, Logic signal, Difficulty level, int radius) {
        super(area, Orientation.DOWN, position);
        this.signal = signal;
        this.level = level;
        this.radius = radius;
    }

    /**
     * Difficulty levels of a wave: each one gives the number of monsters of each strength to create.
     */
    public enum Difficulty {
        EASY(2, 1, 0),
        MEDIUM(1, 2, 0),
        HARD(0, 2, 2);

        /** Number of weak monsters of the wave. */
        public final int weakMonsters;

        /** Number of monsters of medium strength of the wave. */
        public final int mediumMonsters;

        /** Number of strong monsters of the wave. */
        public final int strongMonsters;

        /**
         * Creates a difficulty level.
         *
         * @param weakMonsters   (int): number of weak monsters, not negative
         * @param mediumMonsters (int): number of monsters of medium strength, not negative
         * @param strongMonsters (int): number of strong monsters, not negative
         */
        Difficulty(int weakMonsters, int mediumMonsters, int strongMonsters) {
            this.weakMonsters = weakMonsters;
            this.mediumMonsters = mediumMonsters;
            this.strongMonsters = strongMonsters;
        }
    }

    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    @Override
    public boolean takeCellSpace() {
        return false;
    }

    @Override
    public boolean isCellInteractable() {
        return false;
    }

    @Override
    public boolean isViewInteractable() {
        return false;
    }

    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
    }
}
