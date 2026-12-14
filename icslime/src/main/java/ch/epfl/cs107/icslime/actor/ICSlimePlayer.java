package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.KeyBindings;
import ch.epfl.cs107.icslime.actor.collectable.Coin;
import ch.epfl.cs107.icslime.actor.collectable.Fragment;
import ch.epfl.cs107.icslime.actor.harmful.Monster;
import ch.epfl.cs107.icslime.actor.obstacles.Block;
import ch.epfl.cs107.icslime.actor.obstacles.Stone;
import ch.epfl.cs107.icslime.handler.ICSlimeInteractionHandler;
import ch.epfl.cs107.icslime.handler.ICSlimePlayerHUD;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.OrientedAnimation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Button;
import ch.epfl.cs107.play.window.Canvas;
import ch.epfl.cs107.play.window.Keyboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static ch.epfl.cs107.icslime.actor.util.RandomGenerator.randomEnumValue;

/**
 * The main character of the ICSlime game: a slime controlled with the keyboard.
 */
public class ICSlimePlayer extends FragmentedCharacter implements Interactor {

    /** Number of frames taken by a move of one cell. */
    private static final int MOVE_DURATION = 6;

    /** Duration of the animations of the player. */
    private static final int ANIMATION_DURATION = 4;

    /** Number of images of the idle animation. */
    private static final int IDLE_FRAMES = 6;

    /** Number of images of the walking animation. */
    private static final int WALK_FRAMES = 8;

    /** Width and height of the drawing of a slime of one cell. */
    private static final float SIZE = 4f;

    /** Anchor of the drawing of a slime of one cell. */
    private static final Vector ANCHOR = new Vector(-1.5f, -1.5f);

    /** Maximal wealth of a player. */
    public static final int MAX_MONEY = 150;

    /** Time a key has to be held to push a stone, in seconds. */
    private static final float STONE_HOLD_THRESHOLD = 0.5f;

    /** Time for which a direction key has to be held down to push a block, in seconds. */
    private static final float BLOCK_HOLD_THRESHOLD = 0.5f;

    /** Time for which a direction key has to be held down to switch a lever, in seconds. */
    private static final float LEVER_HOLD_THRESHOLD = 0.5f;

    /** Possible states of the player. */
    private enum PlayerState {
        IDLE, WALK, ATTACK, DEATH
    }

    /** Category of the slime. */
    private SlimeType slimeType;

    /** Current state of the player. */
    private PlayerState playerState = PlayerState.IDLE;

    /** Keys which control the player. */
    private final KeyBindings.PlayerKeyBindings keyBindings = KeyBindings.PLAYER_AZERTY;

    /** Animation used when the player does not move. */
    private OrientedAnimation idleAnimation;

    /** Animation used when the player walks. */
    private OrientedAnimation walkAnimation;

    /** Animation used when the player attacks, played only once. */
    private OrientedAnimation attackAnimation;

    /** Animation used when the player dies, played only once. */
    private OrientedAnimation deathAnimation;

    /** Display of the fragments and the wealth of the player. */
    private final ICSlimePlayerHUD hud;

    /** Wealth of the player: the total value of its collected coins, capped. */
    private int money;

    /** Indicates whether the player has met the friendly slime, which wins the game. */
    private boolean hasWon = false;

    /** Handler of the interactions of the player. */
    private final InteractionHandler handler = new InteractionHandler();

    /** For each orientation, time for which its key has been held down, in seconds. */
    private final Map<Orientation, Float> orientationDownFor = new HashMap<>();

    /** For each orientation, whether its timer has to be reset at the next update. */
    private final Map<Orientation, Boolean> resetOrientationDownFor = new HashMap<>();

    /** Door which the player is going through, null if there is none. */
    private Door passedDoor;

    /**
     * ICSlimePlayer constructor with a given slime type
     *
     * @param area        (Area): owner area, not null
     * @param orientation (Orientation): initial orientation, not null
     * @param position    (DiscreteCoordinates): initial position, not null
     * @param slimeType   (SlimeType): category of the slime, not null
     */
    public ICSlimePlayer(Area area, Orientation orientation, DiscreteCoordinates position, SlimeType slimeType) {
        super(area, orientation, position);
        this.slimeType = slimeType;

        for (Orientation direction : Orientation.values()) {
            orientationDownFor.put(direction, 0f);
            resetOrientationDownFor.put(direction, false);
        }
        createAnimations();
        hud = new ICSlimePlayerHUD(this);
    }

    /**
     * ICSlimePlayer constructor with a random slime type
     *
     * @param area        (Area): owner area, not null
     * @param orientation (Orientation): initial orientation, not null
     * @param position    (DiscreteCoordinates): initial position, not null
     */
    public ICSlimePlayer(Area area, Orientation orientation, DiscreteCoordinates position) {
        this(area, orientation, position, randomEnumValue(SlimeType.class));
    }

    /**
     * Moves the player according to the pressed keys, then updates its push timers,
     * its state and its animation. A player who is attacking or dead can neither move nor throw
     * fragments; it can start an attack with the attack key, and goes back to rest once the
     * attack animation is over. The cheat key NEXT_SLIME_TYPE makes it switch to the next category of slime.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        if (!isDisplacementOccurs() && !isDead()) {
            updateSize();
        }
        if (isFree()) {
            Keyboard keyboard = getOwnerArea().getKeyboard();
            for (Orientation orientation : Orientation.values()) {
                moveIfPressed(orientation, keyboard.get(keyBindings.moveKey(orientation)));
            }
            updatePushTimers(keyboard, deltaTime);

            if (isDisplacementOccurs()) {
                playerState = PlayerState.WALK;
            } else {
                playerState = PlayerState.IDLE;
            }

            for (FragmentType type : FragmentType.values()) {
                if (keyboard.get(keyBindings.throwKey(type)).isPressed()) {
                    throwFragment(type);
                }
            }
            if (keyboard.get(KeyBindings.NEXT_SLIME_TYPE).isPressed()) {
                setSlimeType(getNextSlimeType());
            }
            if (keyboard.get(keyBindings.attack()).isPressed()) {
                playerState = PlayerState.ATTACK;
                attackAnimation.reset();
            }
        }
        getCurrentAnimation().update(deltaTime);
        if (playerState == PlayerState.ATTACK && attackAnimation.isCompleted()) {
            playerState = PlayerState.IDLE;
        }
        super.update(deltaTime);
    }

    /**
     * Draws the animation matching the current state of the player. The player blinks while it is immune,
     * unless it is dead; its fragments and its wealth are always displayed.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        if (isVisible() || isDead()) {
            getCurrentAnimation().draw(canvas);
        }
        hud.draw(canvas);
    }

    /**
     * Gives the cells the player is looking at. Outside an attack, these are the cells which face it.
     * During an attack, they depend on the attack range of its type: a copy of the player in front of it
     * for FRONT, the copies of the player all around it for ALL_AROUND.
     *
     * @return (List of DiscreteCoordinates): the cells in the field of view of the player
     */
    @Override
    public List<DiscreteCoordinates> getFieldOfViewCells() {
        if (playerState != PlayerState.ATTACK) {
            return getFacingCells();
        } else if (slimeType.attackRange == SlimeType.AttackRange.ALL_AROUND) {
            return getNeighbouringCells();
        } else {
            return getFrontCells();
        }
    }

    /**
     * Gives the neighbours of the cells of the player in the direction of its orientation,
     * which it does not already occupy.
     *
     * @return (List of DiscreteCoordinates): the cells which face the player
     */
    private List<DiscreteCoordinates> getFacingCells() {
        List<DiscreteCoordinates> fieldOfViewCells = new ArrayList<>();
        List<DiscreteCoordinates> currentCells = getCurrentCells();
        for (DiscreteCoordinates cell : currentCells) {
            DiscreteCoordinates neighbour = cell.jump(getOrientation().toVector());
            if (!currentCells.contains(neighbour) && !fieldOfViewCells.contains(neighbour)) {
                fieldOfViewCells.add(neighbour);
            }
        }
        return fieldOfViewCells;
    }

    /**
     * Gives the cells of a copy of the player placed in front of it: its cells shifted by its own
     * length (facing up or down) or its own width (facing left or right).
     *
     * @return (List of DiscreteCoordinates): the cells of the copy
     */
    private List<DiscreteCoordinates> getFrontCells() {
        List<DiscreteCoordinates> fieldOfViewCells = new ArrayList<>();
        List<DiscreteCoordinates> currentCells = getCurrentCells();
        for (DiscreteCoordinates cell : currentCells) {
            DiscreteCoordinates neighbour;
            if (getOrientation() == Orientation.UP || getOrientation() == Orientation.DOWN) {
                neighbour = cell.jump(getOrientation().toVector().mul(getCurrentLength()));
            } else {
                neighbour = cell.jump(getOrientation().toVector().mul(getCurrentWidth()));
            }
            if (!currentCells.contains(neighbour) && !fieldOfViewCells.contains(neighbour)) {
                fieldOfViewCells.add(neighbour);
            }
        }
        return fieldOfViewCells;
    }

    /**
     * Gives the cells of the eight copies of the player placed all around it: its cells shifted
     * by its own width and length.
     *
     * @return (List of DiscreteCoordinates): the cells of the copies
     */
    private List<DiscreteCoordinates> getNeighbouringCells() {
        List<DiscreteCoordinates> cells = new ArrayList<>();
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i != 0 || j != 0) {
                    for (DiscreteCoordinates cell : getCurrentCells()) {
                        cells.add(cell.jump(i * getCurrentWidth(), j * getCurrentLength()));
                    }
                }
            }
        }
        return cells;
    }

    /**
     * Creates the animations of the player according to its category of slime.
     */
    private void createAnimations() {
        idleAnimation = createAnimation("Idle", IDLE_FRAMES, true, true);
        walkAnimation = createAnimation("Walk", WALK_FRAMES, false, true);
        attackAnimation = createAnimation("Attack", slimeType.attackFrames, false, false);
        deathAnimation = createAnimation("Death", slimeType.deathFrames, false, false);
    }

    /**
     * Creates one animation of the player for its current category of slime.
     *
     * @param state    (String): name of the state drawn by the animation, as in the name of its images, not null
     * @param nbFrames (int): number of images of the animation in each direction, positive
     * @param isIdle   (boolean): true for the idle animation, whose images are ordered differently
     * @param repeat   (boolean): true if the animation must be repeated
     * @return (OrientedAnimation): the new animation, not null
     */
    private OrientedAnimation createAnimation(String state, int nbFrames, boolean isIdle, boolean repeat) {
        return new OrientedAnimation("icslime/slime/" + slimeType.folderName + state, ANIMATION_DURATION, this,
                ANCHOR, slimeType.order(isIdle), nbFrames, SIZE, SIZE,
                slimeType.regionSize, slimeType.regionSize, repeat);
    }

    /**
     * Indicates whether the player wants contact interactions.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean wantsCellInteraction() {
        return true;
    }

    /**
     * Indicates whether the player wants distance interactions.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean wantsViewInteraction() {
        return true;
    }

    /**
     * Changes the category of the slime: its animations are created again for the new category
     * and adapted to its current size.
     *
     * @param slimeType (SlimeType): the new category of the slime, not null
     */
    private void setSlimeType(SlimeType slimeType) {
        this.slimeType = slimeType;
        createAnimations();
        updateVisual();
    }

    /**
     * Gives the category which follows the current one, going back to the first one after the last.
     *
     * @return (SlimeType): the next category of slime, not null
     */
    private SlimeType getNextSlimeType() {
        return SlimeType.values()[(slimeType.ordinal() + 1) % SlimeType.values().length];
    }

    /**
     * Interacts with an interactable by letting the handler of the player manage it.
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
     * Makes the player enter an area, and makes the camera follow it.
     *
     * @param area     (Area): the area to enter, not null
     * @param position (DiscreteCoordinates): position of the player in this area, not null
     */
    public void enterArea(Area area, DiscreteCoordinates position) {
        area.registerActor(this);
        area.setViewCandidate(this);
        setOwnerArea(area);
        setCurrentPosition(position.toVector());
        resetMotion();
    }

    /**
     * Orientates and moves the player in the given orientation if the given button is down.
     *
     * @param orientation (Orientation): given orientation, not null
     * @param b           (Button): button corresponding to the given orientation, not null
     */
    private void moveIfPressed(Orientation orientation, Button b) {
        if (b.isDown()) {
            if (!isDisplacementOccurs()) {
                orientate(orientation);
                move(MOVE_DURATION);
            }
        }
    }

    /**
     * Gives the animation matching the current state of the player.
     *
     * @return (OrientedAnimation): the animation to update and draw, not null
     */
    private OrientedAnimation getCurrentAnimation() {
        switch (playerState) {
            case IDLE:
                return idleAnimation;
            case WALK:
                return walkAnimation;
            case ATTACK:
                return attackAnimation;
            default:
                return deathAnimation;
        }
    }

    /**
     * Updates, for each orientation, the time for which its key has been held down,
     * after applying the pending reset requests.
     *
     * @param keyboard  (Keyboard): keyboard of the game, not null
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    private void updatePushTimers(Keyboard keyboard, float deltaTime) {
        for (Orientation orientation : Orientation.values()) {
            if (resetOrientationDownFor.get(orientation)) {
                orientationDownFor.put(orientation, 0f);
                resetOrientationDownFor.put(orientation, false);
            }
            if (keyboard.get(keyBindings.moveKey(orientation)).isDown()) {
                orientationDownFor.put(orientation, orientationDownFor.get(orientation) + deltaTime);
            } else {
                orientationDownFor.put(orientation, 0f);
            }
        }
    }

    /**
     * Gives the orientation in which the player has to push to reach a target,
     * computed from the cell of the player which is the closest to this target.
     *
     * @param target (Vector): position of the target, not null
     * @return (Orientation): the push orientation, or null if the target is not aligned with this cell
     */
    private Orientation pushOrientation(Vector target) {
        Vector shortestPath = null;
        for (DiscreteCoordinates cell : getCurrentCells()) {
            Vector path = target.sub(cell.toVector());
            if (shortestPath == null || path.getLength() < shortestPath.getLength()) {
                shortestPath = path;
            }
        }
        return Orientation.fromVector(shortestPath);
    }

    /**
     * Consumes a push which has lasted long enough: gives its direction and asks for
     * the timer of this direction to be reset at the next update.
     *
     * @param target    (Vector): position of the pushed target, not null
     * @param threshold (float): time the key has to be held down, in seconds
     * @return (Orientation): the push direction, or null if the target is not pushed long enough,
     *         if it is not aligned with the player, or if the player is attacking or dead
     */
    private Orientation consumePush(Vector target, float threshold) {
        Orientation orientation = pushOrientation(target);
        if (!isFree() || orientation == null || orientationDownFor.get(orientation) < threshold) {
            return null;
        }
        resetOrientationDownFor.put(orientation, true);
        return orientation;
    }

    /**
     * Gives the wealth of the player.
     *
     * @return (int): the wealth, between 0 and MAX_MONEY
     */
    public int getMoney() {
        return money;
    }

    /**
     * Indicates whether the player can move, throw fragments and start an attack.
     *
     * @return (boolean): false if the player is attacking or dead
     */
    private boolean isFree() {
        return playerState != PlayerState.ATTACK && playerState != PlayerState.DEATH;
    }

    /**
     * Resizes and shifts the animations of the player according to its current size.
     */
    @Override
    protected void updateVisual() {
        float imageWidth = getCurrentWidth() * SIZE;
        float imageLength = getCurrentLength() * SIZE;
        Vector anchor = ANCHOR.mul(getCurrentWidth(), getCurrentLength());
        for (OrientedAnimation animation : List.of(idleAnimation, walkAnimation, attackAnimation, deathAnimation)) {
            animation.setAnchor(anchor);
            animation.setWidth(imageWidth);
            animation.setHeight(imageLength);
        }
    }

    /**
     * Gives the strength with which the player pushes in a direction:
     * its number of green fragments horizontally, of blue fragments vertically.
     *
     * @param orientation (Orientation): direction of the push, not null
     * @return (int): the strength of the push
     */
    private int pushForce(Orientation orientation) {
        if (orientation.toVector().y == 0) {
            return getFragmentsCount(FragmentType.GREEN);
        } else {
            return getFragmentsCount(FragmentType.BLUE);
        }
    }

    /**
     * Throws a fragment of the given type from the first cell of the field of view which the projectile
     * can enter. Nothing happens if there is no such cell, or if only one fragment of this type remains.
     *
     * @param type (FragmentType): type of the fragment to throw, not null
     */
    private void throwFragment(FragmentType type) {
        for (DiscreteCoordinates cell : getFieldOfViewCells()) {
            FragmentProjectile projectile = new FragmentProjectile(getOwnerArea(), getOrientation(), cell, type);
            if (getOwnerArea().canEnterAreaCells(projectile, Collections.singletonList(cell))) {
                if (removeFragment(type)) {
                    getOwnerArea().registerActor(projectile);
                }
                return;
            }
        }
    }

    /**
     * Indicates whether the player is going through a door.
     *
     * @return (boolean): true if the player is going through a door
     */
    public boolean isPassingDoor() {
        return passedDoor != null;
    }

    /**
     * Gives the title of the destination area of the door which the player is going through.
     * Only meaningful if isPassingDoor() is true.
     *
     * @return (String): the title of the destination area, not null
     */
    public String getDoorDestination() {
        return passedDoor.getDestination();
    }

    /**
     * Gives the arrival position of the door which the player is going through.
     * Only meaningful if isPassingDoor() is true.
     *
     * @return (DiscreteCoordinates): the arrival position in the destination area, not null
     */
    public DiscreteCoordinates getDoorArrival() {
        return passedDoor.getArrival();
    }

    /**
     * Forgets the door which the player went through.
     */
    public void resetPassedDoor() {
        passedDoor = null;
    }

    /**
     * Makes the player leave its current area.
     */
    public void leaveArea() {
        getOwnerArea().unregisterActor(this);
    }

    /**
     * Makes the player die: its death animation starts, and it no longer does anything.
     */
    @Override
    protected void die() {
        playerState = PlayerState.DEATH;
        deathAnimation.reset();
    }

    /**
     * Indicates whether the player is dead.
     *
     * @return (boolean): true if the player is dead
     */
    public boolean isDead() {
        return playerState == PlayerState.DEATH;
    }

    /**
     * Indicates whether the player has won the game, by meeting the friendly slime.
     *
     * @return (boolean): true if the player has met the friendly slime
     */
    public boolean hasWon() {
        return hasWon;
    }

    /**
     * Specific handler of the interactions of the player.
     */
    private class InteractionHandler implements ICSlimeInteractionHandler {

        /**
         * Collects a coin touched by the player and increases its wealth.
         *
         * @param coin              (Coin): the coin, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(Coin coin, boolean isCellInteraction) {
            if (isCellInteraction) {
                money = Math.min(money + coin.getCoinValue(), MAX_MONEY);
                coin.collect();
            }
        }

        /**
         * Destroys a stone which the player has pushed long enough, from a distance.
         *
         * @param stone             (Stone): the stone, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(Stone stone, boolean isCellInteraction) {
            if (!isCellInteraction && consumePush(stone.getPosition(), STONE_HOLD_THRESHOLD) != null) {
                stone.destroy();
            }
        }

        /**
         * Collects a fragment touched by the player.
         *
         * @param fragment          (Fragment): the fragment, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(Fragment fragment, boolean isCellInteraction) {
            if (isCellInteraction) {
                fragment.collect();
                addFragment(fragment.getType());
            }
        }

        /**
         * Pushes a block which the player has pushed long enough, from a distance.
         *
         * @param block             (Block): the block, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(Block block, boolean isCellInteraction) {
            if (!isCellInteraction) {
                Orientation orientation = consumePush(block.getPosition(), BLOCK_HOLD_THRESHOLD);
                if (orientation != null) {
                    block.push(orientation, pushForce(orientation));
                }
            }
        }

        /**
         * Meets the friendly slime which the player is facing, which wins the game.
         *
         * @param friendlySlime     (FriendlySlime): the friendly slime, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(FriendlySlime friendlySlime, boolean isCellInteraction) {
            if (!isCellInteraction && !hasWon) {
                friendlySlime.meet();
                hasWon = true;
            }
        }

        /**
         * Switches a lever which the player has pushed long enough.
         *
         * @param lever             (Lever): the lever, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(Lever lever, boolean isCellInteraction) {
            if (!isCellInteraction && consumePush(lever.getPosition(), LEVER_HOLD_THRESHOLD) != null) {
                lever.toggle();
            }
        }

        /**
         * Records a teleporter which the player is going through: a contact with a teleporter
         * covering all the cells of the player.
         *
         * @param teleporter        (Teleporter): the teleporter, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(Teleporter teleporter, boolean isCellInteraction) {
            if (isCellInteraction && teleporter.getCurrentCells().containsAll(getCurrentCells())) {
                passedDoor = teleporter;
            }
        }

        /**
         * Registers the player as an activator of a pressure plate which it touches.
         *
         * @param pressurePlate     (PressurePlate): the pressure plate, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(PressurePlate pressurePlate, boolean isCellInteraction) {
            if (isCellInteraction) {
                pressurePlate.addActivator(ICSlimePlayer.this);
            }
        }

        /**
         * Hurts a monster which the player sees from a distance while it is attacking,
         * with the effect of its type of slime.
         *
         * @param monster           (Monster): the monster, not null
         * @param isCellInteraction (boolean): true for a contact interaction
         */
        @Override
        public void interactWith(Monster monster, boolean isCellInteraction) {
            if (playerState == PlayerState.ATTACK && !isCellInteraction) {
                monster.damage(slimeType.statusEffect);
            }
        }
    }
}
