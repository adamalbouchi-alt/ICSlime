package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.actor.harmful.Monster;
import ch.epfl.cs107.icslime.actor.util.CellUtils;
import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.signal.logic.Logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.RANDOM;

/**
 * A non-drawable actor which creates a wave of monsters around its position when its signal turns on.
 * The wave is itself a signal: it is on until it has been triggered and defeated (all its monsters are dead).
 */
public class MonsterWave extends AreaEntity implements Logic {

    /** Difficulty of the wave. */
    private final Difficulty difficulty;

    /** Radius, in cells, of the square zone around the wave where the monsters can appear. */
    private final int radius;

    /** Signal which triggers the wave. */
    private final Logic signal;

    /** Indicates whether the wave has already been triggered: a wave can only be triggered once. */
    private boolean triggered = false;

    /** Monsters created by the wave. */
    private final List<Monster> monsters = new ArrayList<>();

    /**
     * Creates a wave of monsters.
     *
     * @param area       (Area): owner area, not null
     * @param position   (DiscreteCoordinates): position of the wave, not null
     * @param signal     (Logic): signal which triggers the wave, not null
     * @param difficulty (Difficulty): difficulty of the wave, not null
     * @param radius     (int): radius, in cells, of the zone where the monsters can appear, positive
     */
    public MonsterWave(Area area, DiscreteCoordinates position, Logic signal, Difficulty difficulty, int radius) {
        super(area, Orientation.DOWN, position);
        this.signal = signal;
        this.difficulty = difficulty;
        this.radius = radius;
    }

    /**
     * Indicates whether the wave is on.
     *
     * @return (boolean): the opposite of isOff
     */
    @Override
    public boolean isOn() {
        return !isOff();
    }

    /**
     * Indicates whether the wave is off: it turns off once it has been triggered and defeated.
     *
     * @return (boolean): true if the wave has been triggered and all its monsters are dead
     */
    @Override
    public boolean isOff() {
        return triggered && isDefeated();
    }

    /**
     * Difficulty levels of a wave: each one gives the number of monsters of each strength to create.
     */
    public enum Difficulty {
        EASY(2, 1, 0),
        MEDIUM(1, 2, 0),
        HARD(0, 2, 2);

        /** Number of weak monsters of the wave. */
        private final int weakMonsters;

        /** Number of monsters of medium strength of the wave. */
        private final int mediumMonsters;

        /** Number of strong monsters of the wave. */
        private final int strongMonsters;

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

        /**
         * Gives the number of weak monsters of the wave.
         *
         * @return (int): the number of weak monsters, not negative
         */
        public int getWeakMonsters() {
            return weakMonsters;
        }

        /**
         * Gives the number of monsters of medium strength of the wave.
         *
         * @return (int): the number of monsters of medium strength, not negative
         */
        public int getMediumMonsters() {
            return mediumMonsters;
        }

        /**
         * Gives the number of strong monsters of the wave.
         *
         * @return (int): the number of strong monsters, not negative
         */
        public int getStrongMonsters() {
            return strongMonsters;
        }
    }

    /**
     * Gives the cells occupied by the wave: only its main cell.
     *
     * @return (List of DiscreteCoordinates): the occupied cells
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    /**
     * Indicates whether the wave prevents other entities from entering its cell.
     *
     * @return (boolean): always false, the wave can be walked through
     */
    @Override
    public boolean takeCellSpace() {
        return false;
    }

    /**
     * Indicates whether the wave accepts contact interactions.
     *
     * @return (boolean): always false
     */
    @Override
    public boolean isCellInteractable() {
        return false;
    }

    /**
     * Indicates whether the wave accepts distance interactions.
     *
     * @return (boolean): always false
     */
    @Override
    public boolean isViewInteractable() {
        return false;
    }

    /**
     * Accepts no interaction.
     *
     * @param v                 (AreaInteractionVisitor): the visitor, not used
     * @param isCellInteraction (boolean): true for a contact interaction, not used
     */
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
    }

    /**
     * Indicates whether all the monsters created by the wave are dead.
     *
     * @return (boolean): true if no monster is alive, in particular if the wave has no monster
     */
    private boolean isDefeated() {
        for (Monster monster : monsters) {
            if (!monster.isDead()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Triggers the wave if its signal is on and if it has not been triggered yet.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (!triggered && signal.isOn()) {
            triggered = true;
            createMonsters();
        }
    }

    /**
     * Creates the monsters of the wave, from the weakest to the strongest, on cells chosen at random
     * in the square zone around the wave.
     */
    private void createMonsters() {
        // The cells which are not free, or already taken by a monster of the wave, are no longer candidates
        List<DiscreteCoordinates> candidates = CellUtils.rectangle(
                getCurrentMainCellCoordinates().jump(-radius, -radius), 2 * radius + 1, 2 * radius + 1);
        spawn(Monster.Strength.WEAK, difficulty.getWeakMonsters(), candidates);
        spawn(Monster.Strength.MEDIUM, difficulty.getMediumMonsters(), candidates);
        spawn(Monster.Strength.STRONG, difficulty.getStrongMonsters(), candidates);
    }

    /**
     * Creates monsters of a given strength on random candidate cells and registers them in the area.
     * A candidate cell is removed once it has been tried. If there are not enough free cells,
     * fewer monsters than requested are created.
     *
     * @param strength   (Monster.Strength): strength of the monsters, not null
     * @param count      (int): number of monsters to create, not negative
     * @param candidates (List of DiscreteCoordinates): cells where a monster may be created, not null
     */
    private void spawn(Monster.Strength strength, int count, List<DiscreteCoordinates> candidates) {
        for (int i = 0; i < count; ++i) {
            boolean created = false;
            while (!created && !candidates.isEmpty()) {
                DiscreteCoordinates cell = candidates.remove(RANDOM.nextInt(candidates.size()));
                Monster monster = new Monster(getOwnerArea(), cell, strength);
                if (getOwnerArea().canEnterAreaCells(monster, Collections.singletonList(cell))) {
                    getOwnerArea().registerActor(monster);
                    monsters.add(monster);
                    created = true;
                }
            }
        }
    }
}
