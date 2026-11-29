package ch.epfl.cs107.icslime.handler;

import ch.epfl.cs107.icslime.actor.FragmentProjectile;
import ch.epfl.cs107.icslime.actor.ICSlimePlayer;
import ch.epfl.cs107.icslime.actor.collectable.Coin;
import ch.epfl.cs107.icslime.actor.collectable.Fragment;
import ch.epfl.cs107.icslime.actor.obstacles.Block;
import ch.epfl.cs107.icslime.actor.obstacles.Stone;
import ch.epfl.cs107.icslime.area.ICSlimeBehavior;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;

/**
 * Handler of the interactions of the ICSlime game. By default, an interaction does nothing.
 */
public interface ICSlimeInteractionHandler extends AreaInteractionVisitor {

    /**
     * Handles an interaction with a coin.
     *
     * @param coin              (Coin): the coin, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    default void interactWith(Coin coin, boolean isCellInteraction) {
    }

    /**
     * Handles an interaction with a cell of the game.
     *
     * @param cell              (ICSlimeCell): the cell, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    default void interactWith(ICSlimeBehavior.ICSlimeCell cell, boolean isCellInteraction) {
    }

    /**
     * Handles an interaction with a player.
     *
     * @param player            (ICSlimePlayer): the player, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    default void interactWith(ICSlimePlayer player, boolean isCellInteraction) {
    }

    /**
     * Handles an interaction with a stone.
     *
     * @param stone             (Stone): the stone, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    default void interactWith(Stone stone, boolean isCellInteraction) {
    }

    /**
     * Handles an interaction with a fragment.
     *
     * @param fragment          (Fragment): the fragment, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    default void interactWith(Fragment fragment, boolean isCellInteraction) {
    }

    /**
     * Handles an interaction with a block.
     *
     * @param block             (Block): the block, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    default void interactWith(Block block, boolean isCellInteraction) {
    }

    /**
     * Handles an interaction with a fragment projectile.
     *
     * @param projectile        (FragmentProjectile): the projectile, not null
     * @param isCellInteraction (boolean): true for a contact interaction
     */
    default void interactWith(FragmentProjectile projectile, boolean isCellInteraction) {
    }
}