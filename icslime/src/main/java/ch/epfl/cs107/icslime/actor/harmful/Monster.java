package ch.epfl.cs107.icslime.actor.harmful;

import ch.epfl.cs107.icslime.actor.ICSlimeCharacter;
import ch.epfl.cs107.icslime.actor.ICSlimePlayer;
import ch.epfl.cs107.icslime.actor.StatusEffect;
import ch.epfl.cs107.icslime.actor.collectable.Coin;
import ch.epfl.cs107.icslime.actor.util.Cooldown;
import ch.epfl.cs107.icslime.actor.util.Health;
import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.OrientedAnimation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Transform;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.RANDOM;
import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.randomEnumValue;
import static ch.epfl.cs107.play.math.DiscreteCoordinates.distanceBetween;

/**
 * A hostile character of ICSlime, characterized by its type and its strength.
 */
public class Monster extends ICSlimeCharacter implements Interactor {

    /**
     * Detection range of a weak monster, multiplied by the level of the strength of the others.
     */
    private static final int DEFAULT_DETECTION_RANGE = 2;

    /**
     * Duration of the animations, in frames.
     */
    private static final int ANIMATION_DURATION = 4;

    /**
     * Width and height of the animations, in cells.
     */
    private static final float ANIMATION_SIZE = 3f;

    /**
     * Anchor of the animations.
     */
    private static final Vector ANIMATION_ANCHOR = new Vector(-1f, -1f);

    /**
     * Order of the orientations in the images of the animations.
     */
    private static final Orientation[] ANIMATION_ORDER = {
            Orientation.DOWN, Orientation.UP, Orientation.LEFT, Orientation.RIGHT};

    /**
     * Number of frames taken by a move of one cell while the monster is resting.
     */
    private static final int MOVE_DURATION = 10;

    /**
     * Shortest wait between two moves of a resting monster, in seconds.
     */
    private static final float MIN_WAIT = 1f;

    /**
     * Longest wait between two moves of a resting monster, in seconds.
     */
    private static final float MAX_WAIT = 3f;

    /**
     * Distance below which a monster close enough to its target attacks it, in cells.
     */
    private static final int ATTACK_RANGE = 1;

    /**
     * Number of frames taken by a move of one cell while the monster is chasing its target.
     */
    private static final int RUN_DURATION = 6;

    /**
     * Duration of a status effect, in seconds.
     */
    private static final float EFFECT_DURATION = 4.f;

    /**
     * Shift of the health bar relative to the monster, in cells.
     */
    private static final Vector HEALTH_BAR_OFFSET = new Vector(0, 1.1f);

    /**
     * Health points lost at each hit.
     */
    private static final int DAMAGE = 1;

    /**
     * Factor by which the duration of a move is multiplied while the monster is slowed down.
     */
    private static final int SLOW_FACTOR = 2;

    /**
     * Strength level of the monster.
     */
    private final Strength strength;

    /**
     * Type of the monster.
     */
    private final MonsterType type;

    /**
     * Timer of the wait before the next move of a resting monster.
     */
    private Cooldown waitCooldown;

    /**
     * Indicates whether the burn of the current effect has already hurt the monster.
     */
    private boolean hasBurnDamageHappened = false;

    /**
     * Current state of the monster.
     */
    private State currentState = State.RESTING;

    /**
     * Animation used when the monster waits.
     */
    private final OrientedAnimation idle;

    /**
     * Animation used when the monster walks.
     */
    private final OrientedAnimation walk;

    /**
     * Animation used when the monster runs.
     */
    private final OrientedAnimation run;

    /**
     * Animation used when the monster attacks, played only once.
     */
    private final OrientedAnimation attack;

    /**
     * Animation used when the monster dies, played only once.
     */
    private final OrientedAnimation death;

    /**
     * Handler of the interactions of the monster.
     */
    private final MonsterInteractionHandler handler = new MonsterInteractionHandler();

    /**
     * Player which the monster has spotted, null if there is none.
     */
    private ICSlimePlayer target;

    /**
     * Indicates whether the monster has died and left its area.
     */
    private boolean dead = false;

    /**
     * Status effect which the monster is under, NONE if there is none.
     */
    private StatusEffect currentEffect = StatusEffect.NONE;

    /**
     * Timer of the current status effect.
     */
    private final Cooldown currentEffectCooldown = new Cooldown(EFFECT_DURATION);

    /**
     * Health bar of the monster: it holds its remaining health points.
     */
    private final Health healthBar;

    /**
     * Strength levels of a monster: each one decides the health points, the detection range
     * and the coin dropped at death.
     */
    public enum Strength {
        WEAK(1, 1, DEFAULT_DETECTION_RANGE, Coin.CoinType.BRONZE),
        MEDIUM(2, 2, DEFAULT_DETECTION_RANGE * 2, Coin.CoinType.SILVER),
        STRONG(3, 3, DEFAULT_DETECTION_RANGE * 3, Coin.CoinType.GOLD);

        /**
         * Level of the strength, from 1 to 3: it also gives the folder of the images of the monster.
         */
        private final int level;

        /**
         * Initial health points.
         */
        private final int healthPoints;

        /**
         * Detection range, in cells.
         */
        private final int detectionRange;

        /**
         * Type of the coin dropped when the monster dies.
         */
        private final Coin.CoinType coinDropped;

        /**
         * Strength constructor
         *
         * @param level          (int): level of the strength, from 1 to 3
         * @param hp             (int): initial health points, positive
         * @param detectionRange (int): detection range in cells, positive
         * @param coin           (Coin.CoinType): type of the coin dropped at death, not null
         */
        Strength(int level, int hp, int detectionRange, Coin.CoinType coin) {
            this.level = level;
            healthPoints = hp;
            this.detectionRange = detectionRange;
            coinDropped = coin;
        }

        /**
         * Gives the detection range.
         *
         * @return (int): the detection range, in cells
         */
        public int getDetectionRange() {
            return detectionRange;
        }

        /**
         * Gives the initial health points.
         *
         * @return (int): the initial health points
         */
        public int getHealthPoints() {
            return healthPoints;
        }

        /**
         * Gives the type of the coin dropped when the monster dies.
         *
         * @return (Coin.CoinType): the type of the coin
         */
        public Coin.CoinType getCoinDropped() {
            return coinDropped;
        }

        /**
         * Gives the level of the strength.
         *
         * @return (int): the level, from 1 to 3
         */
        public int getLevel() {
            return level;
        }
    }

    /**
     * States of a monster.
     */
    private enum State {
        RESTING, CHASING, ATTACKING, FLEEING, DYING
    }

    /**
     * Monster constructor
     *
     * @param area        (Area): owner area, not null
     * @param orientation (Orientation): initial orientation, not null
     * @param position    (DiscreteCoordinates): initial position, not null
     * @param type        (MonsterType): type of the monster, not null
     * @param strength    (Strength): strength level of the monster, not null
     */
    public Monster(Area area, Orientation orientation, DiscreteCoordinates position,
                   MonsterType type, Strength strength) {
        super(area, orientation, position);
        this.strength = strength;
        this.type = type;

        String path = "icslime/monster/" + type.folderName + strength.getLevel() + "/";
        idle = createAnimation(path + "Idle", type.idleFrames, true);
        walk = createAnimation(path + "Walk", type.walkFrames, true);
        run = createAnimation(path + "Run", type.runFrames, true);
        attack = createAnimation(path + "Attack", type.attackFrames, false);
        death = createAnimation(path + "Death", type.deathFrames, false);
        waitCooldown = generateCooldown();
        healthBar = new Health(this, Transform.I.translated(HEALTH_BAR_OFFSET), strength.getHealthPoints(),
                false, strength == Strength.STRONG);
    }

    /**
     * Monster constructor with a random orientation and a random type
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): initial position, not null
     * @param strength (Strength): strength level of the monster, not null
     */
    public Monster(Area area, DiscreteCoordinates position, Strength strength) {
        this(area, randomEnumValue(Orientation.class), position, randomEnumValue(MonsterType.class), strength);
    }

    /**
     * Monster constructor with a random orientation
     *
     * @param area     (Area): owner area, not null
     * @param position (DiscreteCoordinates): initial position, not null
     * @param type     (MonsterType): type of the monster, not null
     * @param strength (Strength): strength level of the monster, not null
     */
    public Monster(Area area, DiscreteCoordinates position, MonsterType type, Strength strength) {
        this(area, randomEnumValue(Orientation.class), position, type, strength);
    }

    /**
     * Monster constructor with a random type
     *
     * @param area        (Area): owner area, not null
     * @param orientation (Orientation): initial orientation, not null
     * @param position    (DiscreteCoordinates): initial position, not null
     * @param strength    (Strength): strength level of the monster, not null
     */
    public Monster(Area area, Orientation orientation, DiscreteCoordinates position, Strength strength) {
        this(area, orientation, position, randomEnumValue(MonsterType.class), strength);
    }

    /**
     * Creates an animation of the monster, with the common settings of all its animations.
     *
     * @param name     (String): name of the image of the animation, not null
     * @param nbFrames (int): number of frames of the animation in each direction, positive
     * @param repeat   (boolean): true if the animation must be repeated
     * @return (OrientedAnimation): the new animation, not null
     */
    private OrientedAnimation createAnimation(String name, int nbFrames, boolean repeat) {
        return new OrientedAnimation(name, ANIMATION_DURATION, this, ANIMATION_ANCHOR, ANIMATION_ORDER,
                nbFrames, ANIMATION_SIZE, ANIMATION_SIZE, type.regionSize, type.regionSize, repeat);
    }

    /**
     * Gives the animation matching the current activity of the monster.
     *
     * @return (OrientedAnimation): the animation to update and draw, not null
     */
    private OrientedAnimation getCurrentAnimation() {
        if (currentState == State.DYING) {
            return death;
        } else if (currentState == State.ATTACKING) {
            return attack;
        } else if (!isDisplacementOccurs()) {
            return idle;
        } else if (currentState == State.CHASING || currentState == State.FLEEING) {
            return run;
        } else {
            return walk;
        }
    }

    /**
     * Creates a timer lasting a random time between MIN_WAIT and MAX_WAIT.
     *
     * @return (Cooldown): the new timer, not null
     */
    private Cooldown generateCooldown() {
        return new Cooldown(RANDOM.nextFloat() * (MAX_WAIT - MIN_WAIT) + MIN_WAIT);
    }

    /**
     * Draws the monster with its current animation, which blinks while the monster is immune unless it is
     * dying, then its health bar.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        if (isVisible() || currentState == State.DYING) {
            getCurrentAnimation().draw(canvas);
        }
        healthBar.draw(canvas);
    }

    /**
     * Makes the monster lose health points, and start dying if it has none left.
     * A dying monster is not hurt any more.
     *
     * @param effect (StatusEffect): effect of the damage, not null
     */
    @Override
    protected void applyDamage(StatusEffect effect) {
        if (currentState != State.DYING && currentEffect == StatusEffect.NONE && effect != StatusEffect.NONE) {
            hasBurnDamageHappened = false;
            currentEffect = effect;
            currentEffectCooldown.reset();
            if (effect == StatusEffect.FEAR) {
                currentState = State.FLEEING;
            }
        }
        loseHealth();
    }

    /**
     * Updates the monster: a resting monster waits a random time, then moves one cell
     * in a random direction; a chasing monster runs towards its target; an attacking monster faces
     * its target until its attack is over; a fleeing monster runs away from its target; a dying monster
     * leaves its area once its death animation is over; its animation is updated too.
     * A monster forgets its target if this target is dead.
     * A stunned monster does nothing but die; a burning monster is hurt once in the middle of the effect.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        getCurrentAnimation().update(deltaTime);
        if (target != null && target.isDead()) {
            target = null;
        }
        if (currentEffect != StatusEffect.NONE && currentEffectCooldown.ready(deltaTime)) {
            if (currentEffect == StatusEffect.FEAR && currentState != State.DYING) {
                currentState = State.RESTING;
                target = null;
            }
            currentEffect = StatusEffect.NONE;
        }
        if (currentEffect == StatusEffect.BURN && !hasBurnDamageHappened
                && currentEffectCooldown.getTime() >= EFFECT_DURATION / 2) {
            loseHealth();
            hasBurnDamageHappened = true;
        }
        if (currentEffect == StatusEffect.STUN && currentState != State.DYING) {
            return;
        }
        if (currentState == State.RESTING && !isDisplacementOccurs() && waitCooldown.ready(deltaTime)) {
            orientate(randomEnumValue(Orientation.class));
            move(moveDuration(MOVE_DURATION));
            waitCooldown = generateCooldown();
        }
        if (currentState == State.CHASING) {
            updateChasing();
        } else if (currentState == State.ATTACKING) {
            updateAttacking();
        } else if (currentState == State.FLEEING) {
            updateFleeing();
        } else if (currentState == State.DYING) {
            updateDying();
        }
    }

    /**
     * Updates a monster which is chasing its target: it gives up if the target is gone or too far,
     * attacks if the target is close enough, otherwise turns towards it and runs one cell.
     */
    private void updateChasing() {
        if (target == null) {
            currentState = State.RESTING;
            return;
        }
        float distance = distanceBetween(closestTargetCell(), getCurrentMainCellCoordinates());
        if (distance > strength.getDetectionRange()) {
            target = null;
            currentState = State.RESTING;
        } else if (distance <= ATTACK_RANGE) {
            attack.reset();
            currentState = State.ATTACKING;
        } else if (!isDisplacementOccurs()) {
            orientateTowardsTarget();
            move(moveDuration(RUN_DURATION));
        }
    }

    /**
     * Gives the cell of the target which is the closest to the main cell of the monster.
     *
     * @return (DiscreteCoordinates): the closest cell of the target, not null if there is a target
     */
    private DiscreteCoordinates closestTargetCell() {
        DiscreteCoordinates closest = null;
        float minDistance = Float.MAX_VALUE;
        for (DiscreteCoordinates cell : target.getCurrentCells()) {
            float distance = distanceBetween(cell, getCurrentMainCellCoordinates());
            if (distance < minDistance) {
                minDistance = distance;
                closest = cell;
            }
        }
        return closest;
    }

    /**
     * Indicates whether the monster has disappeared from its area.
     *
     * @return (boolean): true if the monster is dead
     */
    public boolean isDead() {
        return dead;
    }

    /**
     * Makes the monster lose health points, and start dying if it has none left.
     * A dying monster does not lose any.
     */
    private void loseHealth() {
        if (currentState != State.DYING) {
            healthBar.decrease(DAMAGE);
            if (healthBar.isOff()) {
                startDying();
            }
        }
    }

    /**
     * Gives the cells occupied by the monster: only its main cell.
     *
     * @return (List of DiscreteCoordinates): the occupied cells
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    /**
     * Gives the cells which the monster sees: all the cells around it within its detection range
     * when it is resting, otherwise only the cell it is facing.
     *
     * @return (List of DiscreteCoordinates): the cells of the field of view
     */
    @Override
    public List<DiscreteCoordinates> getFieldOfViewCells() {
        List<DiscreteCoordinates> cells = new ArrayList<>();
        if (currentState == State.RESTING) {
            int range = strength.getDetectionRange();
            for (int i = -range; i <= range; i++) {
                for (int j = -range; j <= range; j++) {
                    cells.add(getCurrentMainCellCoordinates().jump(i, j));
                }
            }
        } else {
            cells.add(getCurrentMainCellCoordinates().jump(getOrientation().toVector()));
        }
        return cells;
    }

    /**
     * Turns the monster towards its target, along the axis where they are the furthest apart.
     */
    private void orientateTowardsTarget() {
        orientateAlongDominantAxis(calculateDelta());
    }

    /**
     * Turns the monster away from its target, along the axis where they are the furthest apart.
     */
    private void orientateAwayFromTarget() {
        orientateAlongDominantAxis(Vector.ZERO.sub(calculateDelta()));
    }

    /**
     * Gives the vector going from the main cell of the monster to the closest cell of its target.
     *
     * @return (Vector): the vector towards the target
     */
    private Vector calculateDelta() {
        return closestTargetCell().toVector().sub(getCurrentMainCellCoordinates().toVector());
    }

    /**
     * Turns the monster along the axis on which a vector is the longest, in the direction of the vector.
     *
     * @param delta (Vector): the vector to follow, not null
     */
    private void orientateAlongDominantAxis(Vector delta) {
        if (Math.abs(delta.x) > Math.abs(delta.y)) {
            if (delta.x > 0) {
                orientate(Orientation.RIGHT);
            } else {
                orientate(Orientation.LEFT);
            }
        } else if (delta.y > 0) {
            orientate(Orientation.UP);
        } else {
            orientate(Orientation.DOWN);
        }
    }

    /**
     * Updates a monster which is fleeing: once its previous move is over, it turns away from its target,
     * or in a random direction if it has none, then runs one cell.
     */
    private void updateFleeing() {
        if (!isDisplacementOccurs()) {
            if (target == null) {
                orientate(randomEnumValue(Orientation.class));
            } else {
                orientateAwayFromTarget();
            }
            move(moveDuration(RUN_DURATION));
        }
    }

    /**
     * Gives the duration of a move of one cell, longer if the monster is slowed down.
     *
     * @param normalDuration (int): duration of the move without effect, in frames, positive
     * @return (int): the duration to use, in frames
     */
    private int moveDuration(int normalDuration) {
        if (currentEffect == StatusEffect.SLOW) {
            return normalDuration * SLOW_FACTOR;
        }
        return normalDuration;
    }

    /**
     * Indicates whether the monster wants contact interactions.
     *
     * @return (boolean): always false
     */
    @Override
    public boolean wantsCellInteraction() {
        return false;
    }

    /**
     * Indicates whether the monster wants distance interactions.
     *
     * @return (boolean): true unless the monster is fleeing or dying
     */
    @Override
    public boolean wantsViewInteraction() {
        return currentState != State.DYING && currentState != State.FLEEING;
    }

    /**
     * Interacts with an interactable by letting the handler of the monster manage it.
     *
     * @param other             (Interactable): the interactable, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(handler, isCellInteraction);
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
     * Updates a monster which is attacking: it gives up if it has no target, otherwise it faces
     * its target and goes back to chasing it once its attack animation is over.
     */
    private void updateAttacking() {
        if (target == null) {
            currentState = State.RESTING;
            return;
        }
        if (!isDisplacementOccurs()) {
            orientateTowardsTarget();
        }
        if (attack.isCompleted()) {
            currentState = State.CHASING;
        }
    }

    /**
     * Makes the monster start dying: its death animation begins and it forgets its target.
     */
    private void startDying() {
        currentState = State.DYING;
        death.reset();
        target = null;
    }

    /**
     * Updates a dying monster: once its death animation is over, it leaves its area
     * and drops a coin matching its strength on its cell.
     */
    private void updateDying() {
        if (death.isCompleted()) {
            DiscreteCoordinates deathPosition = getCurrentMainCellCoordinates();
            Area area = getOwnerArea();
            area.unregisterActor(this);
            dead = true;
            area.registerActor(new Coin(area, deathPosition, this.strength.getCoinDropped()));
        }
    }

    /**
     * Kills the monster at once, whatever its health points and its immunity: its health bar is emptied
     * and it starts dying. Nothing happens if it is already dying.
     */
    public void kill() {
        if (currentState != State.DYING) {
            healthBar.clear();
            startDying();
        }
    }

    /**
     * Specific handler of the interactions of the monster.
     */
    private class MonsterInteractionHandler implements ICSlimeInteractionHandler {

        /**
         * Spots the player when the monster is resting and sees it from a distance:
         * the player becomes the target and the monster starts chasing it. If the monster
         * is attacking and sees the player from a distance, it hurts it with a standard damage.
         * A dead player is neither spotted nor hurt.
         *
         * @param player            (ICSlimePlayer): the player, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(ICSlimePlayer player, boolean isCellInteraction) {
            if (!isCellInteraction && currentState == State.RESTING && !player.isDead()) {
                target = player;
                currentState = State.CHASING;
            } else if (!isCellInteraction && currentState == State.ATTACKING && !player.isDead()) {
                player.damage(StatusEffect.NONE);
            }
        }
    }
}
