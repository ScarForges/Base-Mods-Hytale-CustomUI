package com.scarforges.uigallery;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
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

/**
 * Comando: /uigallery
 *
 * Abre la galería de UI a pantalla completa.
 * Esta página muestra ejemplos visuales de todos los elementos
 * del Custom UI de Hytale: botones, layout, textos, controles y scroll.
 *
 * Aliases: /gallery
 */
public class GalleryCommand extends AbstractAsyncCommand {

    public GalleryCommand() {
        // Primer parámetro: nombre del comando (sin la /)
        // Segundo parámetro: descripción (se muestra en /help)
        super("uigallery", "Abre la galeria de ejemplos de Custom UI - ScarForges");

        // Aliases: nombres alternativos para el mismo comando
        this.addAliases("gallery");
    }

    @NonNullDecl
    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        CommandSender sender = context.sender();

        // Solo los jugadores pueden usar este comando (no la consola)
        if (sender instanceof Player player) {
            // Obtener la referencia al jugador para abrir la página
            Ref<EntityStore> ref = context.senderAsPlayerRef();
            if (ref != null && ref.isValid()) {
                Store<EntityStore> store = ref.getStore();
                World world = store.getExternalData().getWorld();

                // Ejecutar en el hilo del mundo (obligatorio para operaciones de UI)
                return CompletableFuture.runAsync(() -> {
                    PlayerRef playerRef = store.getComponent(ref, PlayerRef.getComponentType());
                    if (playerRef != null) {
                        // Crear y abrir la página de galería
                        GalleryPage page = new GalleryPage(playerRef);
                        player.getPageManager().openCustomPage(ref, store, page);

                        // Enviar mensaje de confirmación al chat del jugador
                        player.sendMessage(
                            Message.raw("[UI Gallery] Abriendo galeria... Pulsa ESC para cerrar.")
                                   .color(Color.GREEN)
                        );
                    }
                }, world);
            }
        } else {
            // Si lo ejecuta la consola, avisar que solo funciona para jugadores
            context.sendMessage(Message.raw("Este comando solo puede usarlo un jugador."));
        }

        return CompletableFuture.completedFuture(null);
    }
}
