package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A character made of a collection of fragments, counted by type.
 */
public abstract class FragmentedCharacter extends ICSlimeCharacter implements SoftBody {

    /** Number of red fragments of a character when none is specified. */
    private static final int DEFAULT_RED_FRAGMENTS_AMOUNT = 25;

    /** Number of fragments of each type owned by the character. */
    private final Map<FragmentType, Integer> fragmentCollection = new HashMap<>();

    /** Current width of the character, in cells. */
    private int currentWidth = 1;

    /** Current length of the character, in cells. */
    private int currentLength = 1;

    /**
     * Creates a character with one blue fragment, one green fragment and the given number of red ones.
     *
     * @param area        (Area): owner area, not null
     * @param orientation (Orientation): initial orientation, not null
     * @param position    (DiscreteCoordinates): initial position, not null
     * @param redFragments (int): initial number of red fragments, positive
     */
    protected FragmentedCharacter(Area area, Orientation orientation, DiscreteCoordinates position,
                                  int redFragments) {
        super(area, orientation, position);
        fragmentCollection.put(FragmentType.RED, redFragments);
        fragmentCollection.put(FragmentType.BLUE, 1);
        fragmentCollection.put(FragmentType.GREEN, 1);
    }

    /**
     * Creates a character with the default number of red fragments.
     *
     * @param area        (Area): owner area, not null
     * @param orientation (Orientation): initial orientation, not null
     * @param position    (DiscreteCoordinates): initial position, not null
     */
    protected FragmentedCharacter(Area area, Orientation orientation, DiscreteCoordinates position) {
        this(area, orientation, position, DEFAULT_RED_FRAGMENTS_AMOUNT);
    }

    /**
     * Adds one fragment to the collection.
     *
     * @param type (FragmentType): type of the fragment, not null
     */
    public void addFragment(FragmentType type) {
        fragmentCollection.put(type, getFragmentsCount(type) + 1);
    }

    /**
     * Removes one fragment, as long as at least one fragment of this type remains afterwards.
     *
     * @param type (FragmentType): type of the fragment, not null
     * @return (boolean): true if a fragment has been removed
     */
    public boolean removeFragment(FragmentType type) {
        if (getFragmentsCount(type) > 1) {
            fragmentCollection.put(type, getFragmentsCount(type) - 1);
            return true;
        }
        return false;
    }

    /**
     * Removes one fragment, even the last one of its type.
     *
     * @param type (FragmentType): type of the fragment, not null
     */
    private void removeFragmentNoLimit(FragmentType type) {
        if (getFragmentsCount(type) >= 1) {
            fragmentCollection.put(type, getFragmentsCount(type) - 1);
        }
    }

    /**
     * Gives the number of fragments of a type.
     *
     * @param type (FragmentType): type of the fragments, not null
     * @return (int): number of fragments of this type
     */
    public int getFragmentsCount(FragmentType type) {
        return fragmentCollection.get(type);
    }

    /**
     * Gives the cells occupied by the character: a rectangle of currentWidth x currentLength
     * cells whose bottom-left corner is the main cell.
     *
     * @return (List of DiscreteCoordinates): the occupied cells
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        List<DiscreteCoordinates> cells = new ArrayList<>();
        for (int w = 0; w < currentWidth; w++) {
            for (int h = 0; h < currentLength; h++) {
                cells.add(getCurrentMainCellCoordinates().jump(w, h));
            }
        }
        return cells;
    }

    /**
     * Tries to occupy additional cells.
     *
     * @param newCells (List of DiscreteCoordinates): the cells to enter, not null
     * @return (boolean): true if the character has entered all these cells
     */
    private boolean tryEnter(List<DiscreteCoordinates> newCells) {
        if (!getOwnerArea().canEnterAreaCells(this, newCells)) {
            return false;
        }
        getOwnerArea().enterAreaCells(this, newCells);
        return true;
    }

    /**
     * Tries to grow the character by one column on its right.
     *
     * @return (boolean): true if the character has grown, false if the new cells cannot be entered
     */
    private boolean tryGrowWidth() {
        List<DiscreteCoordinates> newCells = new ArrayList<>();
        for (int h = 0; h < currentLength; h++) {
            newCells.add(getCurrentMainCellCoordinates().jump(currentWidth, h));
        }
        if (!tryEnter(newCells)) {
            return false;
        }
        currentWidth++;
        return true;
    }

    /**
     * Tries to grow the character by one row above it.
     *
     * @return (boolean): true if the character has grown, false if the new cells cannot be entered
     */
    private boolean tryGrowLength() {
        List<DiscreteCoordinates> newCells = new ArrayList<>();
        for (int w = 0; w < currentWidth; w++) {
            newCells.add(getCurrentMainCellCoordinates().jump(w, currentLength));
        }
        if (!tryEnter(newCells)) {
            return false;
        }
        currentLength++;
        return true;
    }

    /**
     * Updates the size of the character according to its green and blue fragments.
     * If one of its dimensions exceeds the matching number of fragments, the character shrinks.
     * Otherwise it grows by at most one column or one row at each call.
     */
    protected void updateSize() {
        int widthGap = getFragmentsCount(FragmentType.GREEN) - currentWidth;
        int lengthGap = getFragmentsCount(FragmentType.BLUE) - currentLength;
        if (widthGap < 0 || lengthGap < 0) {
            shrink();
        } else {
            if (lengthGap >= widthGap) {
                if (lengthGap > 0) {
                    if (!tryGrowLength() && widthGap > 0) {
                        tryGrowWidth();
                    }
                }
            } else {
                if (!tryGrowWidth() && lengthGap > 0) {
                    tryGrowLength();
                }
            }
        }
        updateVisual();
    }

    /**
     * Frees the cells which exceed the size allowed by the green and blue fragments.
     * The size does not change if the area does not let the character leave these cells.
     */
    private void shrink() {
        List<DiscreteCoordinates> cellsToLeave = getCurrentCells();
        int newWidth = Math.min(currentWidth, getFragmentsCount(FragmentType.GREEN));
        int newLength = Math.min(currentLength, getFragmentsCount(FragmentType.BLUE));
        for (int w = 0; w < newWidth; w++) {
            for (int h = 0; h < newLength; h++) {
                cellsToLeave.remove(getCurrentMainCellCoordinates().jump(w, h));
            }
        }
        if (getOwnerArea().canLeaveAreaCells(this, cellsToLeave)) {
            getOwnerArea().leaveAreaCells(this, cellsToLeave);
            currentLength = newLength;
            currentWidth = newWidth;
        }
    }

    /**
     * Adapts the drawing of the character to its current size.
     */
    protected abstract void updateVisual();

    /**
     * Gives the current length of the character.
     *
     * @return (int): the length, in cells
     */
    protected int getCurrentLength() {
        return currentLength;
    }

    /**
     * Gives the current width of the character.
     *
     * @return (int): the width, in cells
     */
    protected int getCurrentWidth() {
        return currentWidth;
    }

    /**
     * Makes the character lose one red fragment, and die if it has none left.
     *
     * @param effect (StatusEffect): effect of the damage, not null
     */
    @Override
    protected void applyDamage(StatusEffect effect) {
        removeFragmentNoLimit(FragmentType.RED);
        if (getFragmentsCount(FragmentType.RED) <= 0) {
            die();
        }
    }

    /**
     * Called when the character has no red fragment left. Does nothing by default.
     */
    protected void die() {
    }
}
