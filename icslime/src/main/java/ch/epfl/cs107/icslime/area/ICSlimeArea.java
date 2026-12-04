package ch.epfl.cs107.icslime.area;

import ch.epfl.cs107.icslime.actor.FragmentType;
import ch.epfl.cs107.icslime.actor.collectable.Coin;
import ch.epfl.cs107.icslime.actor.collectable.Fragment;
import ch.epfl.cs107.icslime.actor.obstacles.Block;
import ch.epfl.cs107.icslime.actor.obstacles.Stone;
import ch.epfl.cs107.icslime.actor.obstacles.StructuralObstacle;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.data.json.JSONArray;
import ch.epfl.cs107.play.data.json.JSONObject;
import ch.epfl.cs107.play.data.json.JSONParser;
import ch.epfl.cs107.play.engine.actor.Actor;
import ch.epfl.cs107.play.io.FileSystem;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.window.Window;

/**
 * Base class for all the areas of ICSlime.
 */
public abstract class ICSlimeArea extends Area {

    /** Default scale factor of the camera. */
    public final static float DEFAULT_SCALE_FACTOR = 26.f;

    /** Folder which contains the configuration files. */
    private static final String CONFIG_FOLDER = "icslime/src/main/resources/configs/";

    /** Prefix of the legend values which describe a rock, followed by the number of its sprite (e.g. rock_42). */
    private static final String ROCK_PREFIX = "rock_";

    /** Scale factor of the camera used by this area. */
    private float cameraScaleFactor = DEFAULT_SCALE_FACTOR;

    /** Way of generating the grid of the area, null if the grid comes from an image. */
    private final GenerationMode mode;

    /** Name of the configuration file (.json) which describes the actors of the area, null if there is none. */
    private final String configFile;

    /** Position where the player appears, as dictated by the configuration file, null if there is none. */
    private DiscreteCoordinates configPlayerSpawn;

    /**
     * Creates an area whose grid is built from its behavior image.
     */
    protected ICSlimeArea() {
        this(null);
    }

    /**
     * Creates an area with a given way of generating its grid.
     *
     * @param mode (GenerationMode): generation mode, null to build the grid from the behavior image
     */
    protected ICSlimeArea(GenerationMode mode) {
        this(mode, null);
    }

    /**
     * Creates an area with a given way of generating its grid and a configuration file for its actors.
     *
     * @param mode       (GenerationMode): generation mode, null to build the grid from the behavior image
     * @param configFile (String): name of the configuration file (.json), null if there is none
     */
    protected ICSlimeArea(GenerationMode mode, String configFile) {
        this.mode = mode;
        this.configFile = configFile;
    }

    /**
     * Area specific callback to register the actors of the area.
     */
    protected abstract void createArea();

    /**
     * Gives the position where the player appears in this area.
     * By default it is the position dictated by the configuration file: an area without
     * configuration file must redefine this method.
     *
     * @return (DiscreteCoordinates): the spawn position of the player
     */
    public DiscreteCoordinates getPlayerSpawnPosition() {
        return configPlayerSpawn;
    }

    /**
     * Initializes the area: builds its grid, then registers its actors.
     *
     * @param window     (Window): display context, not null
     * @param fileSystem (FileSystem): given file system, not null
     * @return (boolean): true if the area is instantiated correctly
     */
    @Override
    public boolean begin(Window window, FileSystem fileSystem) {
        if (super.begin(window, fileSystem)) {
            if (mode != null) {
                ICSlimeBehavior behavior = mode.buildBehavior(window, getTitle());
                setBehavior(behavior);
                behavior.registerActors(this);
            } else {
                setBehavior(new ICSlimeBehavior(window, getTitle()));
            }
            if (configFile != null) {
                registerActorsFromConfig();
            }
            createArea();
            return true;
        }
        return false;
    }

    /**
     * Reads the configuration file of the area, registers the actors it describes
     * and memorizes the position where the player appears.
     */
    private void registerActorsFromConfig() {
        JSONObject config = (JSONObject) JSONParser.readJSONFromFile(CONFIG_FOLDER + configFile + ".json");

        // Position (bottom left corner) from which the actors of the terrain are created
        JSONObject terrainSpawnCoords = config.getObject("terrain_spawn");
        DiscreteCoordinates terrainSpawnPosition = new DiscreteCoordinates(
                terrainSpawnCoords.getInt("x"), terrainSpawnCoords.getInt("y"));

        // Position of the player, relative to the terrain
        JSONObject playerSpawnCoords = config.getObject("player_spawn");
        configPlayerSpawn = terrainSpawnPosition.jump(playerSpawnCoords.getInt("x"), playerSpawnCoords.getInt("y"));

        JSONArray terrain = config.getArray("terrain");
        JSONObject legend = config.getObject("legend");

        // The lines are read in reverse order: the last one is the bottom of the area
        for (int y = 0; y < terrain.size(); ++y) {
            String line = terrain.getString(terrain.size() - 1 - y);
            for (int x = 0; x < line.length(); ++x) {
                String legendOfActor = legend.getString(Character.toString(line.charAt(x)));
                Actor actor = createActor(legendOfActor, terrainSpawnPosition.jump(x, y));
                if (actor != null) {
                    registerActor(actor);
                }
            }
        }
    }

    /**
     * Creates the actor described by a value of the legend of a configuration file.
     *
     * @param description (String): value of the legend, not null
     * @param position    (DiscreteCoordinates): position of the actor, not null
     * @return (Actor): the created actor, null if the description does not correspond to any actor
     * @throws IllegalArgumentException if the description is unknown
     */
    private Actor createActor(String description, DiscreteCoordinates position) {
        if (description.startsWith(ROCK_PREFIX)) {
            // The number of the sprite starts at 1 whereas the variants start at 0
            int variantIndex = Integer.parseInt(description.substring(ROCK_PREFIX.length())) - 1;
            return new StructuralObstacle(this, position, StructuralObstacle.Type.ROCK, variantIndex);
        }
        switch (description) {
            case "floor":
                return null;
            case "stone":
                return new Stone(this, position);
            case "block":
                return new Block(this, position);
            case "coin":
                return new Coin(this, position);
            case "blue":
            case "green":
            case "red":
                return new Fragment(this, position, FragmentType.valueOf(description.toUpperCase()));
            default:
                throw new IllegalArgumentException("Unknown actor in configuration file: " + description);
        }
    }

    /**
     * Gives the scale factor of the camera.
     *
     * @return (float): the scale factor of the camera in this area
     */
    @Override
    public final float getCameraScaleFactor() {
        return cameraScaleFactor;
    }

    /**
     * Indicates whether the camera follows its view candidate.
     *
     * @return (boolean): always true
     */
    @Override
    public boolean isViewCentered() {
        return true;
    }
}