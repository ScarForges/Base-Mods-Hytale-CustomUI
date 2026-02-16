package com.scarforges.uigallery;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

import com.scarforges.uigallery.compat.CompatManager;

import java.util.logging.Level;

/**
 * ============================================================
 * ScarForges UI Gallery v2.0.0
 * ============================================================
 *
 * Mod educativo para aprender a crear Custom UI en Hytale.
 *
 * Comandos:
 *   /uigallery  → Abre la galería a pantalla completa
 *   /uipopup    → Abre un popup centrado (no fullscreen)
 *   /uihud      → Activa/desactiva el HUD persistente
 *
 * Características:
 *   - HUD siempre en pantalla (compatible con MultiHUD)
 *   - Página fullscreen con ejemplos visuales
 *   - Popup centrado con botón interactivo
 *   - Botón que envía mensajes al chat
 *   - Scroll que funciona correctamente
 *
 * Autor: ScarForges
 */
public class UIGalleryPlugin extends JavaPlugin {

    // Instancia estática para acceder al plugin desde otras clases
    private static UIGalleryPlugin instance;

    // Manager del HUD (controla el ciclo de vida del HUD para todos los jugadores)
    private GalleryHudManager hudManager;

    public UIGalleryPlugin(@NonNullDecl JavaPluginInit init) {
        super(init);
    }

    /**
     * Se ejecuta al cargar el plugin.
     * Aquí registramos comandos, eventos y el sistema de HUD.
     */
    @Override
    protected void setup() {
        super.setup();
        instance = this;

        // ── Mensaje de bienvenida en consola ──
        getLogger().at(Level.INFO).log("=============================================");
        getLogger().at(Level.INFO).log("   ScarForges UI Gallery v2.0.0");
        getLogger().at(Level.INFO).log("   por ScarForges");
        getLogger().at(Level.INFO).log("   Tutorial de Custom UI para Hytale");
        getLogger().at(Level.INFO).log("=============================================");

        // ── Detectar compatibilidad con mods de MultiHUD ──
        // Esto comprueba si buuz135/MultipleHUD o dairymoose/AutoMultiHud
        // están instalados para que nuestro HUD sea compatible
        CompatManager.initialize();
        getLogger().at(Level.INFO).log("Modo HUD: " + CompatManager.getHudMode());

        // ── Crear el manager del HUD ──
        hudManager = new GalleryHudManager(this);

        // ── Registrar comandos ──
        // Cada comando es una clase separada para mantener el código organizado
        this.getCommandRegistry().registerCommand(new GalleryCommand());
        this.getCommandRegistry().registerCommand(new PopupCommand());
        this.getCommandRegistry().registerCommand(new HudCommand());

        // ── Registrar eventos de jugador ──
        // PlayerReadyEvent: cuando un jugador entra y está listo
        // PlayerDisconnectEvent: cuando un jugador se desconecta
        registerPlayerEvents();

        getLogger().at(Level.INFO).log("Comandos: /uigallery, /uipopup, /uihud");
        getLogger().at(Level.INFO).log("UI Gallery cargado correctamente!");
    }

    /**
     * Se ejecuta cuando el servidor ya está funcionando.
     * Aquí conectamos el HUD a los jugadores que ya estén online.
     */
    @Override
    protected void start() {
        // Conectar HUD a jugadores que ya estén en el servidor
        if (hudManager != null) {
            hudManager.attachToAllOnlinePlayers();
        }
        getLogger().at(Level.INFO).log("UI Gallery start() completado");
    }

    /**
     * Registra los eventos de conexión/desconexión de jugadores.
     * 
     * - PlayerReadyEvent: se dispara cuando el jugador está completamente
     *   cargado en el mundo. Aquí le ponemos el HUD automáticamente.
     * - PlayerDisconnectEvent: se dispara al desconectarse. Limpiamos el HUD.
     */
    private void registerPlayerEvents() {
        // Cuando un jugador entra al servidor y está listo
        getEventRegistry().registerGlobal(
            PlayerReadyEvent.class,
            event -> {
                // Obtener el PlayerRef (referencia al jugador) desde el evento
                // PlayerReadyEvent devuelve Ref<EntityStore>, hay que extraer PlayerRef
                Ref<EntityStore> playerStoreRef = event.getPlayerRef();
                Store<EntityStore> store = playerStoreRef.getStore();
                PlayerRef playerRef = (PlayerRef) store.getComponent(
                    playerStoreRef, PlayerRef.getComponentType()
                );
                if (playerRef != null) {
                    // Conectar el HUD al jugador
                    hudManager.onPlayerReady(playerRef);
                }
            }
        );

        // Cuando un jugador se desconecta
        getEventRegistry().registerGlobal(
            PlayerDisconnectEvent.class,
            event -> {
                // PlayerDisconnectEvent devuelve PlayerRef directamente
                PlayerRef playerRef = event.getPlayerRef();
                hudManager.onPlayerDisconnect(playerRef);
            }
        );

        getLogger().at(Level.INFO).log("Eventos de jugador registrados (Ready/Disconnect)");
    }

    // ── Getters estáticos ──

    public static UIGalleryPlugin getInstance() {
        return instance;
    }

    public GalleryHudManager getHudManager() {
        return hudManager;
    }
}
