package ch.epfl.cs107.icslime;

import ch.epfl.cs107.icslime.actor.ICSlimePlayer;
import ch.epfl.cs107.icslime.actor.collectable.Coin;
import ch.epfl.cs107.icslime.area.ICSlimeArea;
import ch.epfl.cs107.icslime.area.maps.DarkAnteroom;
import ch.epfl.cs107.play.areagame.AreaGame;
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

    /** The main character of the game. */
    private ICSlimePlayer player;
    private Coin coin1;
    private Coin coin2;
    private Coin coin3;
    private Coin coin4;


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
     * Initializes the game: creates the areas, then the player in the starting area.
     *
     * @param window     (Window): display context, not null
     * @param fileSystem (FileSystem): given file system, not null
     * @return (boolean): true if the game begins properly
     */
    @Override
    public boolean begin(Window window, FileSystem fileSystem) {
        if (super.begin(window, fileSystem)) {
            createAreas();
            initArea(STARTING_AREA);
            return true;
        }
        return false;
    }

    /**
     * Updates the game, and therefore its current area.
     *
     * @param deltaTime (float): elapsed time since the last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        Keyboard keyboard = getWindow().getKeyboard();

        // TODO: reset of the game (section 2.6)
    }

    /**
     * Adds all the areas of the game.
     */
    private void createAreas() {
        addArea(new DarkAnteroom());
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
        player.centerCamera();
         coin1 = new Coin(area, new DiscreteCoordinates(5, 5));
         coin1.enterArea(area);
         coin2 = new Coin(area, new DiscreteCoordinates(5, 6));
        coin2.enterArea(area);
         coin3 = new Coin(area, new DiscreteCoordinates(6, 5));
        coin3.enterArea(area);
         coin4 = new Coin(area, new DiscreteCoordinates(6, 6));
        coin4.enterArea(area);
    }
}