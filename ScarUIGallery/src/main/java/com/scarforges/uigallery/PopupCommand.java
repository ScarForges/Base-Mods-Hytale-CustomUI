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

/**
 * Comando: /uipopup
 *
 * Abre un popup centrado que NO ocupa toda la pantalla.
 * Es el mismo sistema de CustomPage pero visualmente se ve
 * como una ventana flotante gracias al diseño del .ui.
 *
 * Incluye un boton que envia un mensaje al chat de interaccion.
 *
 * Aliases: /popup
 */
public class PopupCommand extends AbstractAsyncCommand {

    public PopupCommand() {
        super("uipopup", "Abre un popup de ejemplo - ScarForges UI Gallery");
        this.addAliases("popup");
    }

    @NonNullDecl
    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        CommandSender sender = context.sender();

        if (sender instanceof Player player) {
            Ref<EntityStore> ref = context.senderAsPlayerRef();
            if (ref != null && ref.isValid()) {
                Store<EntityStore> store = ref.getStore();
                World world = store.getExternalData().getWorld();

                return CompletableFuture.runAsync(() -> {
                    PlayerRef playerRef = store.getComponent(ref, PlayerRef.getComponentType());
                    if (playerRef != null) {
                        // Crear y abrir la pagina popup
                        PopupPage page = new PopupPage(playerRef);
                        player.getPageManager().openCustomPage(ref, store, page);

                        player.sendMessage(
                            Message.raw("[UI Gallery] Popup abierto. Pulsa ESC para cerrar.")
                                   .color(Color.CYAN)
                        );
                    }
                }, world);
            }
        } else {
            context.sendMessage(Message.raw("Este comando solo puede usarlo un jugador."));
        }

        return CompletableFuture.completedFuture(null);
    }
}
