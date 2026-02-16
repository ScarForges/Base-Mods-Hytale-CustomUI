package com.scarforges.uigallery.compat;

import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import java.lang.reflect.Method;
import java.util.logging.Logger;

/**
 * Capa de compatibilidad con MultipleHUD (com.buuz135.mhud).
 *
 * MultipleHUD es un mod de buuz135 que permite que varios mods
 * tengan su propio HUD sin sobreescribirse entre ellos.
 *
 * Funciona con "slots" nombrados: cada mod registra su HUD
 * con un nombre único. MultipleHUD se encarga de mostrarlos todos.
 *
 * API (invocada por reflexión para evitar dependencia directa):
 *   MultipleHUD.getInstance().setCustomHud(player, playerRef, "slotName", hud)
 *   MultipleHUD.getInstance().hideCustomHud(player, playerRef, "slotName")
 *
 * REFLEXIÓN: Usamos reflexión (Class.forName, getMethod, invoke)
 * porque NO queremos que nuestro mod dependa directamente de MultipleHUD.
 * Si MultipleHUD no está instalado, simplemente no lo usamos.
 */
public class MultipleHudCompat {

    private static final Logger LOGGER = Logger.getLogger("UIGallery-MultipleHUD");

    // Clase del mod MultipleHUD (se busca por reflexión)
    private static final String MULTIHUD_CLASS = "com.buuz135.mhud.MultipleHUD";

    // Nombre del slot donde registramos nuestro HUD
    // Debe ser único por mod para no colisionar con otros
    private static final String HUD_SLOT_NAME = "ScarUIGallery";

    // Cache de reflexión (se inicializa una sola vez)
    private static Boolean available = null;
    private static Object multipleHudInstance = null;
    private static Method setCustomHudMethod = null;
    private static Method hideCustomHudMethod = null;

    /**
     * Comprueba si MultipleHUD está disponible.
     * El resultado se cachea tras la primera comprobación.
     */
    public static boolean isAvailable() {
        if (available == null) {
            try {
                // Intentar cargar la clase de MultipleHUD
                Class<?> clazz = Class.forName(MULTIHUD_CLASS);

                // Obtener la instancia singleton
                Method getInstance = clazz.getMethod("getInstance");
                multipleHudInstance = getInstance.invoke(null);

                // Cachear los métodos que necesitamos
                // setCustomHud(Player, PlayerRef, String, CustomUIHud)
                setCustomHudMethod = clazz.getMethod("setCustomHud",
                    Player.class, PlayerRef.class, String.class, CustomUIHud.class);

                // hideCustomHud(Player, PlayerRef, String)
                hideCustomHudMethod = clazz.getMethod("hideCustomHud",
                    Player.class, PlayerRef.class, String.class);

                available = true;
                LOGGER.info("MultipleHUD detectado - compatibilidad activa (slot: " + HUD_SLOT_NAME + ")");

            } catch (ClassNotFoundException e) {
                available = false;
                LOGGER.info("MultipleHUD no detectado - usando HUD vanilla");
            } catch (Exception e) {
                available = false;
                LOGGER.warning("Error inicializando MultipleHUD: " + e.getMessage());
            }
        }
        return available;
    }

    /**
     * Registra un HUD en el slot de MultipleHUD.
     */
    public static boolean setHud(Player player, PlayerRef playerRef, CustomUIHud hud) {
        if (!isAvailable()) return false;
        try {
            setCustomHudMethod.invoke(multipleHudInstance, player, playerRef, HUD_SLOT_NAME, hud);
            return true;
        } catch (Exception e) {
            LOGGER.warning("Error registrando HUD en MultipleHUD: " + e.getMessage());
            return false;
        }
    }

    /**
     * Oculta/elimina el HUD del slot de MultipleHUD.
     */
    public static boolean hideHud(Player player, PlayerRef playerRef) {
        if (!isAvailable()) return false;
        try {
            hideCustomHudMethod.invoke(multipleHudInstance, player, playerRef, HUD_SLOT_NAME);
            return true;
        } catch (Exception e) {
            LOGGER.warning("Error ocultando HUD en MultipleHUD: " + e.getMessage());
            return false;
        }
    }
}
