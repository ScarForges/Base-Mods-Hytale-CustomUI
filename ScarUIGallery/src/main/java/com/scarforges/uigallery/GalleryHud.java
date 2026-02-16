package com.scarforges.uigallery;

import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;

/**
 * HUD persistente de la galería.
 *
 * Un CustomUIHud es un overlay que se muestra SIEMPRE en pantalla,
 * sin capturar input del ratón (el jugador puede seguir jugando).
 *
 * Diferencias con CustomPage:
 * - CustomPage: captura input, se cierra con ESC, es interactiva
 * - CustomUIHud: display-only, no captura input, siempre visible
 *
 * Para actualizar el HUD usamos:
 * - update(false, builder): actualización parcial (solo cambios)
 * - update(true, builder):  reconstrucción total (builder vacío = ocultar)
 *
 * IMPORTANTE: NUNCA llamar setCustomHud(null) porque crashea el cliente.
 * Para ocultar, usar update(true, builderVacio).
 *
 * Archivo .ui: Hud/GalleryHud.ui
 */
public class GalleryHud extends CustomUIHud {

    // Ruta al archivo .ui del HUD (relativa a Common/UI/Custom/)
    private static final String HUD_DOCUMENT = "Hud/GalleryHud.ui";

    // Estado de visibilidad (para toggle)
    private boolean oculto = false;

    public GalleryHud(PlayerRef playerRef) {
        super(playerRef);
    }

    /**
     * Construye el HUD inicial.
     * Se llama automáticamente cuando se asigna el HUD al jugador.
     *
     * @param builder constructor de comandos UI
     */
    @Override
    protected void build(UICommandBuilder builder) {
        // Cargar el documento .ui del HUD
        builder.append(HUD_DOCUMENT);
    }

    /**
     * Alterna la visibilidad del HUD.
     *
     * Cuando ocultamos: enviamos update(true, builderVacio)
     *   → true = reconstruir todo, builder vacío = nada que mostrar = se oculta
     *
     * Cuando mostramos: enviamos update(true, builderConContenido)
     *   → true = reconstruir todo, builder con append = se muestra
     */
    public void toggleVisibilidad() {
        oculto = !oculto;

        UICommandBuilder builder = new UICommandBuilder();
        if (!oculto) {
            // Reconstruir con contenido completo
            builder.append(HUD_DOCUMENT);
        }
        // Si oculto = true, el builder queda vacío → el HUD desaparece
        // rebuild=true: reconstrucción total
        update(true, builder);
    }

    /**
     * Comprueba si el HUD está oculto.
     */
    public boolean estaOculto() {
        return oculto;
    }

    /**
     * Establece el estado de visibilidad sin enviar paquetes.
     * Usado por GalleryHudManager cuando MultipleHUD gestiona
     * la visibilidad a través de su propia API (add/remove slots).
     */
    public void setOculto(boolean oculto) {
        this.oculto = oculto;
    }
}
