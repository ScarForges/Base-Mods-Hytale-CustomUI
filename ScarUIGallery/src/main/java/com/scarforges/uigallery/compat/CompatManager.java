package com.scarforges.uigallery.compat;

import java.util.logging.Logger;

/**
 * Gestor central de compatibilidad con mods de MultiHUD.
 *
 * Detecta automáticamente qué sistema de multi-HUD está instalado:
 *
 * 1. MultipleHUD (buuz135):
 *    - API explícita con "slots" nombrados
 *    - Cada mod registra su HUD en un slot único
 *    - Requiere llamadas específicas vía reflexión
 *
 * 2. AutoMultiHud (dairymoose):
 *    - Funciona de forma transparente
 *    - Intercepta paquetes de red y mezcla todos los HUDs
 *    - No requiere código especial
 *
 * 3. Vanilla (ninguno):
 *    - Solo un HUD a la vez por jugador
 *    - Hay que tener cuidado de no sobreescribir HUDs de otros mods
 *
 * Prioridad: Si ambos están instalados, preferimos MultipleHUD
 * porque da más control (slots nombrados).
 */
public class CompatManager {

    private static final Logger LOGGER = Logger.getLogger("UIGallery-Compat");

    /**
     * Modos posibles de HUD.
     */
    public enum HudMode {
        /** MultipleHUD de buuz135 - API con slots */
        MULTIPLE_HUD,
        /** AutoMultiHud de dairymoose - merge automático */
        AUTO_MULTI_HUD,
        /** Sin mod de multi-HUD - sistema vanilla */
        VANILLA
    }

    private static HudMode hudMode = null;

    /**
     * Inicializa la detección. Llamar una vez en setup().
     */
    public static void initialize() {
        LOGGER.info("=== Deteccion de compatibilidad MultiHUD ===");

        boolean tieneMultipleHud = MultipleHudCompat.isAvailable();
        boolean tieneAutoMultiHud = AutoMultiHudCompat.isAvailable();

        if (tieneMultipleHud && tieneAutoMultiHud) {
            hudMode = HudMode.MULTIPLE_HUD;
            LOGGER.warning("MultipleHUD Y AutoMultiHud detectados - usando MultipleHUD (API explicita)");
        } else if (tieneMultipleHud) {
            hudMode = HudMode.MULTIPLE_HUD;
        } else if (tieneAutoMultiHud) {
            hudMode = HudMode.AUTO_MULTI_HUD;
        } else {
            hudMode = HudMode.VANILLA;
            LOGGER.info("Ningun mod de multi-HUD detectado - usando sistema vanilla");
        }

        LOGGER.info("Modo HUD seleccionado: " + hudMode);
        LOGGER.info("=============================================");
    }

    public static HudMode getHudMode() {
        if (hudMode == null) initialize();
        return hudMode;
    }

    /** ¿Debemos usar la API de MultipleHUD? */
    public static boolean shouldUseMultipleHud() {
        return getHudMode() == HudMode.MULTIPLE_HUD;
    }

    /** ¿AutoMultiHud se encarga del merge? */
    public static boolean isAutoMergeActive() {
        return getHudMode() == HudMode.AUTO_MULTI_HUD;
    }

    /** ¿Estamos en modo vanilla sin multi-HUD? */
    public static boolean isVanillaMode() {
        return getHudMode() == HudMode.VANILLA;
    }
}
