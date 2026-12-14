package ch.epfl.cs107.icslime.actor;

import ch.epfl.cs107.icslime.area.ICSlimeBehavior;
import ch.epfl.cs107.play.engine.actor.Entity;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

/**
 * Graphical actor which draws the image of one cell of a generated grid.
 */
public final class Tile extends Entity {

    /** Drawing depth of the tiles: lower values are drawn first, so the ground stays under the other actors. */
    private static final int DEPTH = -2;

    /**
     * Width and height of the image of a tile, in cells: a little more than one cell,
     * so that no line appears between two tiles.
     */
    private static final float SIZE = 1.1f;

    /** Image of the tile. */
    private final Sprite sprite;

    /**
     * Tile constructor
     *
     * @param cell (ICSlimeBehavior.ICSlimeCell): cell drawn by the tile, not null
     */
    public Tile(ICSlimeBehavior.ICSlimeCell cell) {
        super(cell.getCurrentCells().getFirst().toVector());
        sprite = new Sprite(cell.getSpriteName(), SIZE, SIZE, this,
                null, Vector.ZERO, 1f, DEPTH);
    }

    /**
     * Draws the tile.
     *
     * @param canvas (Canvas): drawing target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        sprite.draw(canvas);
    }
}
