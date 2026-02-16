package com.scarforges.uigallery;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.entity.entities.player.hud.HudManager;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import com.scarforges.uigallery.compat.CompatManager;
import com.scarforges.uigallery.compat.MultipleHudCompat;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

/**
 * Gestor del HUD persistente para todos los jugadores.
 *
 * Este manager se encarga de:
 * 1. Crear y asignar el HUD cuando un jugador entra
 * 2. Limpiar el HUD cuando un jugador sale
 * 3. Toggle on/off con el comando /uihud
 * 4. Compatibilidad con MultiHUD (múltiples HUDs de diferentes mods)
 *
 * COMPATIBILIDAD CON MULTIHUD:
 *
 * En Hytale vanilla, cada jugador solo puede tener UN HUD a la vez.
 * Si otro mod ya tiene un HUD, el nuestro lo sobreescribiría.
 *
 * Para evitar esto, existen dos mods de la comunidad:
 *
 * 1. MultipleHUD (buuz135): API explícita con "slots" nombrados.
 *    Cada mod registra su HUD en un slot con nombre único.
 *    Se usa mediante reflexión (no necesitas dependencia directa).
 *
 * 2. AutoMultiHud (dairymoose): merge automático a nivel de paquete.
 *    No requiere código especial - intercepta los paquetes y los mezcla.
 *
 * Este manager detecta cuál está disponible y actúa en consecuencia.
 */
public class GalleryHudManager {

    private final UIGalleryPlugin plugin;

    // Mapa de HUDs activos por UUID del jugador
    private final Map<UUID, GalleryHud> hudsActivos = new ConcurrentHashMap<>();

    public GalleryHudManager(UIGalleryPlugin plugin) {
        this.plugin = plugin;
    }

    // ════════════════════════════════════════
    // EVENTOS DE JUGADOR
    // ════════════════════════════════════════

    /**
     * Se llama cuando un jugador está listo (PlayerReadyEvent).
     * Le asigna el HUD automáticamente.
     */
    public void onPlayerReady(PlayerRef playerRef) {
        conectarHud(playerRef);
    }

    /**
     * Se llama cuando un jugador se desconecta (PlayerDisconnectEvent).
     * Limpia su HUD del mapa.
     */
    public void onPlayerDisconnect(PlayerRef playerRef) {
        UUID uuid = playerRef.getUuid();
        GalleryHud hud = hudsActivos.remove(uuid);
        if (hud != null) {
            desconectarHud(playerRef, hud);
        }
    }

    // ════════════════════════════════════════
    // CICLO DE VIDA DEL HUD
    // ════════════════════════════════════════

    /**
     * Conecta el HUD a un jugador.
     *
     * La lógica varía según el modo de MultiHUD detectado:
     * - MULTIPLE_HUD: registrar en un slot nombrado con la API
     * - AUTO_MULTI_HUD: usar sistema vanilla (AutoMultiHud mezcla solo)
     * - VANILLA: usar sistema vanilla pero con cuidado de no sobreescribir
     */
    public void conectarHud(PlayerRef playerRef) {
        Ref<EntityStore> ref = playerRef.getReference();
        if (ref == null) return;

        Store<EntityStore> store = ref.getStore();
        if (store == null) return;

        // Asegurarnos de ejecutar en el hilo del mundo
        if (!store.getExternalData().getWorld().isInThread()) {
            store.getExternalData().getWorld().execute(() -> conectarHud(playerRef));
            return;
        }

        if (!ref.isValid()) return;

        Player player = (Player) store.getComponent(ref, Player.getComponentType());
        if (player == null) return;

        HudManager hudManager = player.getHudManager();

        // Crear el HUD si no existe ya para este jugador
        GalleryHud hud = hudsActivos.computeIfAbsent(
            playerRef.getUuid(),
            uuid -> new GalleryHud(playerRef)
        );

        // ── Modo MultipleHUD (API de slots) ──
        if (CompatManager.shouldUseMultipleHud()) {
            MultipleHudCompat.setHud(player, playerRef, hud);
            // MultipleHUD se encarga de mostrar el HUD internamente
            plugin.getLogger().at(Level.INFO).log(
                "HUD conectado via MultipleHUD para " + playerRef.getUsername()
            );
            return;
        }

        // ── Modo AutoMultiHud o Vanilla ──
        // En modo vanilla, verificar si hay otro HUD activo para no sobreescribirlo
        CustomUIHud existente = hudManager.getCustomHud();
        if (existente != null && !(existente instanceof GalleryHud) && CompatManager.isVanillaMode()) {
            plugin.getLogger().at(Level.INFO).log(
                "Otro HUD activo, no conectamos el nuestro para " + playerRef.getUsername()
            );
            return;
        }

        // Asignar nuestro HUD al jugador
        // setCustomHud ya llama a hud.show() internamente,
        // NO llamar hud.show() otra vez o se envia doble paquete
        hudManager.setCustomHud(playerRef, hud);

        plugin.getLogger().at(Level.INFO).log(
            "HUD conectado para " + playerRef.getUsername()
        );
    }

    /**
     * Desconecta el HUD de un jugador.
     */
    private void desconectarHud(PlayerRef playerRef, GalleryHud hud) {
        Ref<EntityStore> ref = playerRef.getReference();
        if (ref == null || !ref.isValid()) return;

        Store<EntityStore> store = ref.getStore();
        if (store == null) return;

        store.getExternalData().getWorld().execute(() -> {
            if (!ref.isValid()) return;

            Player player = (Player) store.getComponent(ref, Player.getComponentType());
            if (player == null) return;

            // Si MultipleHUD, usar su API para ocultar
            if (CompatManager.shouldUseMultipleHud()) {
                MultipleHudCompat.hideHud(player, playerRef);
                return;
            }

            // En vanilla/auto, limpiar solo si nuestro HUD sigue activo
            // IMPORTANTE: NO usar setCustomHud(null) porque crashea el cliente.
            // En su lugar, enviamos un update vacio para limpiar visualmente.
            HudManager hudMgr = player.getHudManager();
            if (hudMgr.getCustomHud() == hud) {
                // Limpiar visualmente el HUD con un builder vacio
                UICommandBuilder emptyBuilder = new UICommandBuilder();
                hud.update(true, emptyBuilder);
            }
        });
    }

    // ════════════════════════════════════════
    // TOGGLE ON/OFF
    // ════════════════════════════════════════

    /**
     * Alterna la visibilidad del HUD.
     * IMPORTANTE: Este método DEBE llamarse desde el WorldThread.
     *
     * Cuando MultipleHUD está activo, NO podemos usar hud.update() directamente
     * porque eso envía paquetes raw sin el prefijo/namespace de MultipleHUD,
     * lo que corrompe el árbol UI del cliente y causa disconnect.
     *
     * En su lugar usamos la API de MultipleHUD:
     * - Ocultar: hideHud() → remove(slotName) → quita solo nuestro slot
     * - Mostrar: setHud() → add(slotName, hud) → re-añade nuestro slot
     *
     * @return true si ahora es visible, false si se ocultó
     */
    public boolean toggleHud(PlayerRef playerRef) {
        UUID uuid = playerRef.getUuid();
        GalleryHud hud = hudsActivos.get(uuid);
        if (hud == null) return false;

        // ── Modo MultipleHUD: usar su API para toggle ──
        if (CompatManager.shouldUseMultipleHud()) {
            Ref<EntityStore> ref = playerRef.getReference();
            if (ref == null || !ref.isValid()) return false;
            Store<EntityStore> store = ref.getStore();
            Player player = (Player) store.getComponent(ref, Player.getComponentType());
            if (player == null) return false;

            boolean estabaOculto = hud.estaOculto();
            hud.setOculto(!estabaOculto);

            if (estabaOculto) {
                // Mostrar: re-registrar en MultipleHUD
                MultipleHudCompat.setHud(player, playerRef, hud);
            } else {
                // Ocultar: quitar de MultipleHUD
                MultipleHudCompat.hideHud(player, playerRef);
            }

            return estabaOculto; // si estaba oculto, ahora es visible
        }

        // ── Modo vanilla/AutoMultiHud: toggle directo ──
        hud.toggleVisibilidad();
        return !hud.estaOculto();
    }

    // ════════════════════════════════════════
    // UTILIDADES
    // ════════════════════════════════════════

    /**
     * Conecta el HUD a todos los jugadores online.
     * Se llama desde start() para cubrir jugadores que ya estaban conectados.
     */
    public void attachToAllOnlinePlayers() {
        try {
            for (PlayerRef playerRef : Universe.get().getPlayers()) {
                conectarHud(playerRef);
            }
        } catch (Exception e) {
            plugin.getLogger().at(Level.WARNING).log(
                "Error conectando HUD a jugadores online: " + e.getMessage()
            );
        }
    }

    /**
     * Limpia todos los HUDs al apagar el plugin.
     */
    public void shutdown() {
        // Al apagar, limpiar los HUDs de forma segura
        for (Map.Entry<UUID, GalleryHud> entry : hudsActivos.entrySet()) {
            try {
                GalleryHud hud = entry.getValue();
                PlayerRef pRef = hud.getPlayerRef();

                if (CompatManager.shouldUseMultipleHud()) {
                    // Con MultipleHUD, usar su API para quitar nuestro slot
                    Ref<EntityStore> ref = pRef.getReference();
                    if (ref != null && ref.isValid()) {
                        Store<EntityStore> store = ref.getStore();
                        Player player = (Player) store.getComponent(ref, Player.getComponentType());
                        if (player != null) {
                            MultipleHudCompat.hideHud(player, pRef);
                        }
                    }
                } else {
                    // Sin MultipleHUD, limpiar visualmente con update vacío
                    UICommandBuilder emptyBuilder = new UICommandBuilder();
                    hud.update(true, emptyBuilder);
                }
            } catch (Exception e) {
                // Ignorar errores al apagar (jugador ya desconectado, etc.)
            }
        }
        hudsActivos.clear();
    }
}
