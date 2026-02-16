package com.scarforges.uigallery;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.awt.Color;

/**
 * Página popup centrada (parece que no ocupa toda la pantalla).
 *
 * TRUCO IMPORTANTE:
 * En Hytale, todas las Custom Pages son técnicamente "fullscreen"
 * (ocupan toda la pantalla y capturan el input del ratón).
 * 
 * Para que PAREZCA un popup, el .ui tiene:
 * - Fondo semi-transparente oscuro que cubre toda la pantalla
 * - Un panel más pequeño centrado con LayoutMode: CenterMiddle
 *
 * Esto crea el efecto visual de "ventana flotante" mientras
 * sigue siendo una Custom Page normal con ESC para cerrar.
 *
 * Archivo .ui: Pages/Popup.ui
 */
public class PopupPage extends InteractiveCustomUIPage<PopupPage.PopupEventData> {

    private static final String UI_DOCUMENT = "Pages/Popup.ui";
    private int contadorMensajes = 0;
    private int contadorColores = 0;

    public PopupPage(@Nonnull PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismiss, PopupEventData.CODEC);
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref,
                      @Nonnull UICommandBuilder uiBuilder,
                      @Nonnull UIEventBuilder eventBuilder,
                      @Nonnull Store<EntityStore> store) {

        // Cargar el popup
        uiBuilder.append(UI_DOCUMENT);

        // Registrar el botón que envía mensaje al chat
        eventBuilder.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#BtnEnviarMensaje",
            new EventData().append("Accion", "enviar_mensaje")
        );

        // Registrar el botón de "cambiar color"
        eventBuilder.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#BtnCambiarColor",
            new EventData().append("Accion", "cambiar_color")
        );
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref,
                                @Nonnull Store<EntityStore> store,
                                @Nonnull PopupEventData data) {

        Player player = (Player) store.getComponent(ref, Player.getComponentType());

        if ("enviar_mensaje".equals(data.accion)) {
            contadorMensajes++;

            // Enviar mensaje al chat del jugador
            if (player != null) {
                player.sendMessage(
                    Message.raw("[Popup] Mensaje #" + contadorMensajes
                        + " - Este texto se envia desde el servidor al chat!")
                        .color(Color.MAGENTA)
                );
            }

            // Actualizar el contador en la UI del popup
            UICommandBuilder cmd = new UICommandBuilder();
            cmd.set("#ContadorLabel.Text", "Mensajes enviados: " + contadorMensajes);
            this.sendUpdate(cmd, null, false);
        }

        if ("cambiar_color".equals(data.accion)) {
            // Ejemplo de cómo cambiar propiedades visuales desde Java
            // Cambiamos el color del texto del título del popup
            // NOTA: Empezamos desde indice 1 para que el primer click
            // muestre un color DIFERENTE al color inicial (#f0c674)
            contadorColores++;
            String[] colores = {"#f0c674", "#4ade80", "#60a5fa", "#f472b6", "#a78bfa"};
            String color = colores[contadorColores % colores.length];

            UICommandBuilder cmd = new UICommandBuilder();
            cmd.set("#TituloPopup.Style.TextColor", color);
            cmd.set("#EstadoLabel.Text", "Color cambiado a " + color);
            this.sendUpdate(cmd, null, false);
        }
    }

    /**
     * Datos de evento del popup.
     * Mismo patrón que GalleryPage.GalleryEventData.
     */
    public static class PopupEventData {
        private static final String KEY_ACCION = "Accion";

        public static final BuilderCodec<PopupEventData> CODEC = BuilderCodec
            .<PopupEventData>builder(PopupEventData.class, PopupEventData::new)
            .append(
                new KeyedCodec<>(KEY_ACCION, Codec.STRING),
                (data, s) -> data.accion = s,
                data -> data.accion
            ).add()
            .build();

        private String accion;
    }
}
