package com.scarforges.uigallery.compat;

import java.util.logging.Logger;

/**
 * Capa de compatibilidad con AutoMultiHud (com.dairymoose.auto_multi_hud).
 *
 * AutoMultiHud funciona de forma TRANSPARENTE:
 * - Intercepta los paquetes de red del HUD a nivel bajo
 * - Mezcla automáticamente todos los CustomUIHud de todos los mods
 * - NO requiere ningún código especial por parte de los mods
 *
 * Es decir: si AutoMultiHud está instalado, simplemente usamos
 * el sistema vanilla (hudManager.setCustomHud) y AutoMultiHud
 * se encarga de que todos los HUDs se muestren simultáneamente.
 *
 * Esta clase solo existe para DETECTAR si AutoMultiHud está presente
 * e informar al usuario en los logs.
 */
public class AutoMultiHudCompat {

    private static final Logger LOGGER = Logger.getLogger("UIGallery-AutoMultiHud");

    // Clase del mod AutoMultiHud (se busca por reflexión)
    private static final String AUTOMULTIHUD_CLASS = "com.dairymoose.auto_multi_hud.AutoMultiHud";

    private static Boolean available = null;

    /**
     * Comprueba si AutoMultiHud está disponible.
     */
    public static boolean isAvailable() {
        if (available == null) {
            try {
                // Si encontramos la clase, AutoMultiHud está instalado
                Class.forName(AUTOMULTIHUD_CLASS);
                available = true;
                LOGGER.info("AutoMultiHud detectado - merge automatico activo");
            } catch (ClassNotFoundException e) {
                available = false;
            }
        }
        return available;
    }
}
