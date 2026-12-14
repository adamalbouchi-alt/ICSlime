package ch.epfl.cs107.icslime;

import ch.epfl.cs107.icslime.actor.ICSlimePlayer;
import ch.epfl.cs107.icslime.actor.util.Cooldown;
import ch.epfl.cs107.icslime.area.ICSlimeArea;
import ch.epfl.cs107.icslime.area.maps.BattleField;
import ch.epfl.cs107.icslime.area.maps.DarkAnteroom;
import ch.epfl.cs107.icslime.area.maps.DiamondLand;
import ch.epfl.cs107.icslime.area.maps.Island;
import ch.epfl.cs107.icslime.area.maps.Paradise;
import ch.epfl.cs107.icslime.handler.ICSlimeMenu;
import ch.epfl.cs107.play.areagame.AreaGame;
import ch.epfl.cs107.play.engine.actor.Dialog;
import ch.epfl.cs107.play.io.FileSystem;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.window.Keyboard;
import ch.epfl.cs107.play.window.Window;

import static ch.epfl.cs107.icslime.KeyBindings.*;
import static ch.epfl.cs107.play.math.Orientation.DOWN;

/**
 * The ICSlime game: a grid-based game made of several areas.
 */
public final class ICSlime extends AreaGame {

    /** Title of the area in which the game starts. */
    private static final String STARTING_AREA = "DarkAnteroom";

    /** Time between the end of the game (death or victory) and the display of its menu, in seconds. */
    private static final float END_DELAY = 3f;

    /** The main character of the game. */
    private ICSlimePlayer player;

    /** Whether the game is over, that is whether the player is dead or has won. */
    private boolean gameOver;

    /** Whether the dialog of the reunion with the friendly slime has already been displayed. */
    private boolean reunionShown;

    /** The dialog which is currently displayed, null if there is none. */
    private Dialog dialog = null;

    /** Delay before the end menu is displayed, so that the end of the game can be seen. */
    private final Cooldown endDelay = new Cooldown(END_DELAY);

    /**
     * Gives the title of the game.
     *
     * @return (String): the title of the game
     */
    @Override
    public String getTitle() {
        return "ICSlime";
    }

    /**
     * Initializes the game: starts the welcome dialog, creates the areas, then the player
     * in the starting area.
     *
     * @param window     (Window): display context, not null
     * @param fileSystem (FileSystem): given file system, not null
     * @return (boolean): true if the game begins properly
     */
    @Override
    public boolean begin(Window window, FileSystem fileSystem) {
        if (super.begin(window, fileSystem)) {
            dialog = new Dialog("welcome");
            requestResume();
            gameOver = false;
            reunionShown = false;
            endDelay.reset();
            setPauseMenu(new ICSlimeMenu("PAUSE", true));
            createAreas();
            initArea(STARTING_AREA);
            return true;
        }
        return false;
    }

    /**
     * Makes the current dialog go on when the corresponding key is pressed and removes it when it
     * is completed or skipped. Then updates the game, and therefore its current area, ends the game if the
     * player is dead or has won, pauses it if requested, resets it if requested and changes the
     * area if the player is going through a door.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        Keyboard keyboard = getWindow().getKeyboard();
        if (dialog != null) {
            if (keyboard.get(NEXT_DIALOG).isPressed()) {
                dialog.update(0);
            }
            if (dialog.isCompleted() || keyboard.get(SKIP_DIALOG).isPressed()) {
                dialog = null;
            }
            return;
        }
        super.update(deltaTime);
        endGameIfOver(deltaTime);
        pauseIfPressed(keyboard);
        resetIfPressed(keyboard);
        if (player.isPassingDoor()) {
            switchArea();
        }
    }

    /**
     * Adds all the areas of the game.
     */
    private void createAreas() {
        addArea(new DarkAnteroom());
        addArea(new DiamondLand());
        addArea(new Island());
        addArea(new BattleField());
        addArea(new Paradise());
    }

    /**
     * Starts an area and creates the player in it.
     *
     * @param areaKey (String): title of the area, not null
     */
    private void initArea(String areaKey) {
        ICSlimeArea area = (ICSlimeArea) setCurrentArea(areaKey, true);
        DiscreteCoordinates coords = area.getPlayerSpawnPosition();
        player = new ICSlimePlayer(area, DOWN, coords);
        player.enterArea(area, coords);
    }

    /**
     * Moves the player to the destination of the door it is going through.
     * An area which has already been visited keeps its state.
     */
    private void switchArea() {
        String destination = player.getDoorDestination();
        DiscreteCoordinates arrival = player.getDoorArrival();
        player.leaveArea();
        ICSlimeArea area = (ICSlimeArea) setCurrentArea(destination, false);
        player.enterArea(area, arrival);
        player.resetPassedDoor();
    }

    /**
     * Restarts the game, as at its first launch, when the reset key is pressed and the game
     * is not paused, or is over.
     *
     * @param keyboard (Keyboard): keyboard of the game, not null
     */
    private void resetIfPressed(Keyboard keyboard) {
        if (keyboard.get(RESET_GAME).isPressed() && (!isPaused() || gameOver)) {
            begin(getWindow(), getFileSystem());
        }
    }

    /**
     * Pauses the game when the pause key is pressed and the game is not already paused.
     * Resuming is done by the pause menu itself.
     *
     * @param keyboard (Keyboard): keyboard of the game, not null
     */
    private void pauseIfPressed(Keyboard keyboard) {
        if (keyboard.get(PAUSE_GAME).isPressed() && !isPaused()) {
            requestPause();
        }
    }

    /**
     * Ends the game when the player dies or wins: once the end delay is over, displays the corresponding
     * menu, which cannot be closed with the pause key, and pauses the game. When the player wins, the
     * dialog of the reunion is displayed first, and the menu of the victory once it is completed.
     * Does nothing if the game is already over.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    private void endGameIfOver(float deltaTime) {
        if (gameOver) {
            return;
        }
        if ((player.isDead() || player.hasWon()) && !endDelay.ready(deltaTime)) {
            return;
        }
        if (player.isDead()) {
            gameOver = true;
            setPauseMenu(new ICSlimeMenu("GAME OVER", false));
            requestPause();
        } else if (player.hasWon()) {
            if (!reunionShown) {
                reunionShown = true;
                dialog = new Dialog("reunion");
            } else {
                gameOver = true;
                setPauseMenu(new ICSlimeMenu("VICTORY", false));
                requestPause();
            }
        }
    }

    /**
     * Draws the current area, then the current dialog above it if there is one.
     */
    @Override
    public void draw() {
        super.draw();
        if (dialog != null) {
            dialog.draw(getWindow());
        }
    }
}
