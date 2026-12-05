package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.actor.util.Cooldown;
import ch.epfl.cs107.play.areagame.actor.MovableAreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

/**
 * Base class for all the characters of ICSlime: it manages the damage they take,
 * the immunity which follows a hit and the blinking which shows this immunity.
 */
public abstract class ICSlimeCharacter extends MovableAreaEntity {

    /** Duration of the immunity following a hit, in seconds. */
    private static final float IMMUNITY_DURATION = 1.f;

    /** Duration of each phase (visible or hidden) of the blinking, in seconds. */
    private static final float BLINK_DURATION = 0.125f;

    /** Timer of the immunity. */
    private final Cooldown immuneCooldown = new Cooldown(IMMUNITY_DURATION);

    /** Timer of the blinking. */
    private final Cooldown blinkCooldown = new Cooldown(BLINK_DURATION);

    /** Indicates whether the character is immune to damage. */
    private boolean isImmune = false;

    /** Indicates whether the character has to be drawn at this moment. */
    private boolean isVisible = true;

    /**
     * Default ICSlimeCharacter constructor
     *
     * @param area        (Area): owner area, not null
     * @param orientation (Orientation): initial orientation, not null
     * @param position    (DiscreteCoordinates): initial position, not null
     */
    protected ICSlimeCharacter(Area area, Orientation orientation, DiscreteCoordinates position) {
        super(area, orientation, position);
    }

    /**
     * Indicates whether the character takes up the space of its cells.
     *
     * @return (boolean): true by default
     */
    @Override
    public boolean takeCellSpace() {
        return true;
    }

    /**
     * Indicates whether the character accepts contact interactions.
     *
     * @return (boolean): true
     */
    @Override
    public boolean isCellInteractable() {
        return true;
    }

    /**
     * Indicates whether the character accepts distance interactions.
     *
     * @return (boolean): true
     */
    @Override
    public boolean isViewInteractable() {
        return true;
    }

    /**
     * Inflicts damage to the character, unless it is immune. A hit makes the character
     * immune for a short time, during which it blinks.
     *
     * @param effect (StatusEffect): effect of the damage, not null
     */
    public void damage(StatusEffect effect) {
        if (!isImmune) {
            applyDamage(effect);
            immuneCooldown.reset();
            blinkCooldown.reset();
            isImmune = true;
        }
    }

    /**
     * Applies the consequences of a hit which is not blocked by the immunity.
     *
     * @param effect (StatusEffect): effect of the damage, not null
     */
    protected abstract void applyDamage(StatusEffect effect);

    /**
     * Updates the immunity and the blinking of the character.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (isImmune) {
            if (immuneCooldown.ready(deltaTime)) {
                isImmune = false;
                isVisible = true;
            } else if (blinkCooldown.ready(deltaTime)) {
                isVisible = !isVisible;
            }
        }
    }

    /**
     * Indicates whether the character is immune to damage.
     *
     * @return (boolean): true if the character is immune
     */
    public boolean isImmune() {
        return isImmune;
    }

    /**
     * Indicates whether the character has to be drawn at this moment.
     *
     * @return (boolean): false during the hidden phases of the blinking
     */
    protected boolean isVisible() {
        return isVisible;
    }
}
