package ch.epfl.cs107.icslime.handler;

import ch.epfl.cs107.icslime.KeyBindings;
import ch.epfl.cs107.play.engine.PauseMenu;
import ch.epfl.cs107.play.engine.actor.TextGraphics;
import ch.epfl.cs107.play.math.TextAlign;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

import java.awt.Color;

/**
 * A menu of the game which displays a single text in the middle of the screen,
 * for example the pause, the end of the game after a defeat, or after a victory.
 */
public class ICSlimeMenu extends PauseMenu {

    /** Size of the text, in cells of the screen of the menu. */
    private static final float FONT_SIZE = 1.5f;

    /** Position of the text: the middle of the screen of the menu, which is 13 cells wide and high. */
    private static final Vector TEXT_ANCHOR = new Vector(6.5f, 6.5f);

    /** Text displayed by the menu. */
    private final TextGraphics menuGraphics;

    /** Whether the pause key closes the menu: true for the pause, false for the end of the game. */
    private final boolean closable;

    /**
     * Creates a menu which displays a text in the middle of the screen.
     *
     * @param text     (String): the text to display in the middle of the screen, not null
     * @param closable (boolean): true if the pause key closes the menu, false otherwise
     */
    public ICSlimeMenu(String text, boolean closable) {
        menuGraphics = new TextGraphics(text, FONT_SIZE, Color.WHITE, null, 0f, false, false,
                TEXT_ANCHOR, TextAlign.Horizontal.CENTER, TextAlign.Vertical.MIDDLE, 1.0f, 0f);
        this.closable = closable;
    }

    /**
     * Draws the text of the menu.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    protected void drawMenu(Canvas canvas) {
        menuGraphics.draw(canvas);
    }

    /**
     * Updates the menu: draws it, and resumes the game when the pause key is pressed
     * and the menu is closable.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (getKeyboard().get(KeyBindings.PAUSE_GAME).isPressed() && isClosable()) {
            getOwner().requestResume();
        }
    }

    /**
     * Tells whether the pause key closes the menu.
     *
     * @return (boolean): true if the menu can be closed with the pause key
     */
    private boolean isClosable() {
        return closable;
    }
}
