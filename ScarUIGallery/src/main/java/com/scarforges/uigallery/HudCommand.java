package com.scarforges.uigallery;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.CommandSender;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

import java.awt.Color;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Comando: /uihud
 *
 * Activa o desactiva el HUD persistente de la galeria.
 * El HUD es un pequeño overlay que se muestra siempre en pantalla.
 *
 * Compatible con MultiHUD (buuz135) y AutoMultiHud (dairymoose)
 * para no interferir con HUDs de otros mods.
 *
 * Aliases: /galleryhud
 */
public class HudCommand extends AbstractAsyncCommand {

    public HudCommand() {
        super("uihud", "Activa/desactiva el HUD de UI Gallery - ScarForges");
        this.addAliases("galleryhud");
    }

    @NonNullDecl
    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        CommandSender sender = context.sender();

        if (sender instanceof Player player) {
            Ref<EntityStore> ref = player.getReference();
            if (ref != null && ref.isValid()) {
                Store<EntityStore> store = ref.getStore();
                World world = store.getExternalData().getWorld();

                // Despachar al hilo del mundo (WorldThread) para acceder al ECS
                return CompletableFuture.runAsync(() -> {
                    if (!ref.isValid()) return;

                    PlayerRef playerRef = store.getComponent(ref, PlayerRef.getComponentType());
                    if (playerRef == null) return;

                    GalleryHudManager hudManager = UIGalleryPlugin.getInstance().getHudManager();
                    boolean ahoraVisible = hudManager.toggleHud(playerRef);

                    if (ahoraVisible) {
                        player.sendMessage(
                            Message.raw("[UI Gallery] HUD activado.")
                                   .color(Color.GREEN)
                        );
                    } else {
                        player.sendMessage(
                            Message.raw("[UI Gallery] HUD desactivado.")
                                   .color(Color.YELLOW)
                        );
                    }
                }, (Executor) world);
            }
        } else {
            context.sendMessage(Message.raw("Este comando solo puede usarlo un jugador."));
        }

        return CompletableFuture.completedFuture(null);
    }
}
