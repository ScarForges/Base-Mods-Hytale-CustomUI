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
import com.hypixel.hytale.server.core.ui.DropdownEntryInfo;
import com.hypixel.hytale.server.core.ui.LocalizableString;

import javax.annotation.Nonnull;
import java.awt.Color;

/**
 * Página de galería a pantalla completa.
 *
 * Esta clase demuestra cómo crear una InteractiveCustomUIPage:
 * 1. Extiende InteractiveCustomUIPage con un tipo de datos para eventos
 * 2. En build() se carga el archivo .ui y se registran los eventos
 * 3. En handleDataEvent() se procesan las interacciones del usuario
 * 4. Con sendUpdate() se envían cambios de vuelta al cliente
 *
 * El archivo .ui está en: Pages/Gallery.ui
 * Todos los ejemplos visuales están definidos en el .ui.
 * Esta clase Java solo maneja el evento del boton interactivo.
 */
public class GalleryPage extends InteractiveCustomUIPage<GalleryPage.GalleryEventData> {

    // Ruta al archivo .ui principal (relativa a Common/UI/Custom/)
    private static final String UI_DOCUMENT = "Pages/Gallery.ui";

    // Contador de clicks para el boton interactivo
    private int contadorClicks = 0;

    /**
     * Constructor de la página.
     *
     * @param playerRef referencia al jugador que abre la página
     *
     * Parámetros del super():
     * - playerRef: jugador dueño de esta página
     * - CustomPageLifetime.CanDismiss: el jugador puede cerrar con ESC
     * - GalleryEventData.CODEC: codec para deserializar los datos de eventos
     */
    public GalleryPage(@Nonnull PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismiss, GalleryEventData.CODEC);
    }

    /**
     * Construye la UI inicial.
     * Se ejecuta una sola vez cuando se abre la página.
     *
     * @param ref referencia de entidad
     * @param uiBuilder constructor de comandos UI (append, set, clear)
     * @param eventBuilder constructor de bindings de eventos
     * @param store store de entidad
     */
    @Override
    public void build(@Nonnull Ref<EntityStore> ref,
                      @Nonnull UICommandBuilder uiBuilder,
                      @Nonnull UIEventBuilder eventBuilder,
                      @Nonnull Store<EntityStore> store) {

        // ── Cargar el archivo .ui ──
        // append() carga un documento .ui y lo añade al árbol de la página
        uiBuilder.append(UI_DOCUMENT);

        // ── Registrar evento del botón interactivo ──
        // addEventBinding() conecta un evento de un elemento UI con datos
        // que recibiremos en handleDataEvent() cuando el jugador interactúe
        //
        // Parámetros:
        // 1. Tipo de evento: Activating = cuando se "activa" (click en botón)
        // 2. Selector: "#BtnInteraccion" = ID del elemento en el .ui
        // 3. EventData: datos extra que recibiremos con el evento
        eventBuilder.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#BtnInteraccion",
            new EventData().append("Accion", "click_galeria")
        );

        // ── Registrar evento del botón que envía mensaje al chat ──
        eventBuilder.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#BtnMensajeChat",
            new EventData().append("Accion", "mensaje_chat")
        );

        // ── Registrar evento ValueChanged del slider principal ──
        // Cuando el usuario mueve el slider, recibimos el nuevo valor
        // y actualizamos el Label que muestra el número
        eventBuilder.addEventBinding(
            CustomUIEventBindingType.ValueChanged,
            "#DemoSlider",
            new EventData().append("Accion", "slider_changed").append("@SliderValue", "#DemoSlider.Value"),
            false
        );

        // ── Registrar evento ValueChanged del slider de porcentaje ──
        eventBuilder.addEventBinding(
            CustomUIEventBindingType.ValueChanged,
            "#PorcentajeSlider",
            new EventData().append("Accion", "porcentaje_changed").append("@SliderValue", "#PorcentajeSlider.Value"),
            false
        );

        // ═══════════════════════════════════════════════
        // EVENTOS: SECCIÓN CONTROLES AVANZADOS
        // ═══════════════════════════════════════════════

        // ── Poblar el DropdownBox con opciones ──
        java.util.List<DropdownEntryInfo> opcionesDropdown = java.util.List.of(
            new DropdownEntryInfo(LocalizableString.fromString("Opcion Alpha"), "alpha"),
            new DropdownEntryInfo(LocalizableString.fromString("Opcion Beta"), "beta"),
            new DropdownEntryInfo(LocalizableString.fromString("Opcion Gamma"), "gamma"),
            new DropdownEntryInfo(LocalizableString.fromString("Opcion Delta"), "delta"),
            new DropdownEntryInfo(LocalizableString.fromString("Opcion Epsilon"), "epsilon")
        );
        uiBuilder.set("#DemoDropdown.Entries", opcionesDropdown);

        // ── Evento ValueChanged del DropdownBox ──
        // TEST 1: Dropdown
        eventBuilder.addEventBinding(
            CustomUIEventBindingType.ValueChanged,
            "#DemoDropdown",
            new EventData().append("Accion", "dropdown_changed").append("@StringValue", "#DemoDropdown.Value"),
            false
        );

        // ── Evento ValueChanged del ColorPicker ──
        // TEST 2: ColorPicker
        eventBuilder.addEventBinding(
            CustomUIEventBindingType.ValueChanged,
            "#DemoColorPicker",
            new EventData().append("Accion", "colorpicker_changed").append("@StringValue", "#DemoColorPicker.Value"),
            false
        );

        // ── Eventos de Tabs ──
        // Cada botón envía una acción diferente (sin @, no hay propiedad que resolver)

        // ── Poblar ItemIcon con IDs de items del juego ──
        // ItemIcon renderiza el icono automaticamente con solo poner el ItemId.
        // No necesitas ningun PNG — el engine lo resuelve del juego base.
        uiBuilder.set("#ItemIconSword.ItemId", "Weapon_Sword_Iron");
        uiBuilder.set("#ItemIconAxe.ItemId", "Weapon_Axe_Iron");
        uiBuilder.set("#ItemIconBow.ItemId", "Weapon_Shortbow_Iron");
        uiBuilder.set("#ItemIconArmor.ItemId", "Armor_Iron_Chest");
        uiBuilder.set("#ItemIconBread.ItemId", "Food_Bread");
        uiBuilder.set("#ItemIconPotion.ItemId", "Potion_Health");

        eventBuilder.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#BtnTab1",
            new EventData().append("Accion", "tab_1"),
            false
        );
        eventBuilder.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#BtnTab2",
            new EventData().append("Accion", "tab_2"),
            false
        );
        eventBuilder.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#BtnTab3",
            new EventData().append("Accion", "tab_3"),
            false
        );

    }

    /**
     * Procesa los eventos de la UI.
     * Se ejecuta cada vez que el jugador interactúa con un elemento
     * que tiene un binding registrado.
     *
     * @param data los datos del evento (deserializados con el CODEC)
     */
    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref,
                                @Nonnull Store<EntityStore> store,
                                @Nonnull GalleryEventData data) {

        // ── Manejar click en botón interactivo ──
        if ("click_galeria".equals(data.accion)) {
            contadorClicks++;

            // Mensajes rotativos para hacerlo divertido
            String[] mensajes = {
                "Has pulsado el boton! (x" + contadorClicks + ")",
                "El evento viaja: Cliente -> Servidor -> Respuesta!",
                "Le vas pillando el truco! (x" + contadorClicks + ")",
                "handleDataEvent() recibe tus clicks!",
                "sendUpdate() envia datos de vuelta! (x" + contadorClicks + ")"
            };
            String mensaje = mensajes[contadorClicks % mensajes.length];

            // ── Actualizar la UI ──
            // Creamos un nuevo UICommandBuilder para enviar cambios
            UICommandBuilder cmd = new UICommandBuilder();

            // set() modifica una propiedad de un elemento existente
            // Selector: "#ResultadoClick.Text" = propiedad Text del Label #ResultadoClick
            cmd.set("#ResultadoClick.Text", mensaje);

            // sendUpdate() envía los cambios al cliente
            // Parámetros: (commandBuilder, eventBuilder, rebuild)
            // rebuild=false: solo aplica los cambios, no reconstruye toda la UI
            this.sendUpdate(cmd, null, false);
        }

        // ── Manejar botón que envía mensaje al chat ──
        if ("mensaje_chat".equals(data.accion)) {
            // Obtener el jugador para enviarle un mensaje al chat
            Player player = (Player) store.getComponent(ref, Player.getComponentType());
            if (player != null) {
                player.sendMessage(
                    Message.raw("[UI Gallery] Hola! Este mensaje viene del boton de la galeria :)")
                           .color(Color.YELLOW)
                );
            }

            // ¡IMPORTANTE! Siempre hay que responder con sendUpdate() después de
            // un evento, si no la UI se queda en estado "loading" esperando respuesta
            this.sendUpdate(new UICommandBuilder(), null, false);
        }

        // ── Manejar cambio de valor del slider principal ──
        if ("slider_changed".equals(data.accion) && data.sliderValue != null) {
            int valor = data.sliderValue.intValue();
            onSliderChanged("DemoSlider", valor, ref, store);

            // Actualizar el Label que muestra el valor del slider
            UICommandBuilder cmd = new UICommandBuilder();
            cmd.set("#SliderValueLabel.Text", String.valueOf(valor));
            this.sendUpdate(cmd, null, false);
        }

        // ── Manejar cambio de valor del slider de porcentaje ──
        if ("porcentaje_changed".equals(data.accion) && data.sliderValue != null) {
            int valor = data.sliderValue.intValue();
            onSliderChanged("PorcentajeSlider", valor, ref, store);

            UICommandBuilder cmd = new UICommandBuilder();
            cmd.set("#PorcentajeValueLabel.Text", String.valueOf(valor));
            this.sendUpdate(cmd, null, false);
        }

        // ── Manejar cambio en DropdownBox ──
        if ("dropdown_changed".equals(data.accion)) {
            Player player = (Player) store.getComponent(ref, Player.getComponentType());
            if (player != null && data.stringValue != null) {
                player.sendMessage(
                    Message.raw("[Dropdown] Seleccionaste: " + data.stringValue)
                           .color(Color.CYAN)
                );
            }
            this.sendUpdate(new UICommandBuilder(), null, false);
        }

        // ── Manejar cambio de color en ColorPicker ──
        if ("colorpicker_changed".equals(data.accion)) {
            UICommandBuilder cmd = new UICommandBuilder();
            String colorText = data.stringValue != null ? data.stringValue : "?";
            cmd.set("#ColorPickerValueLabel.Text", colorText);
            // Background con hex directo funciona si el elemento ya tenia un color plano.
            // Usa .Background (no .Background.Color) — igual que BarterPage del juego.
            if (colorText.startsWith("#") && colorText.length() >= 7) {
                cmd.set("#ColorPickerPreview.Background", colorText.substring(0, 7));
            }
            this.sendUpdate(cmd, null, false);
        }

        // ── Manejar click en tabs ──
        // Cada tab envía "tab_1", "tab_2", "tab_3" como acción
        String tabId = null;
        if ("tab_1".equals(data.accion)) tabId = "1";
        if ("tab_2".equals(data.accion)) tabId = "2";
        if ("tab_3".equals(data.accion)) tabId = "3";

        if (tabId != null) {
            UICommandBuilder cmd = new UICommandBuilder();

            // Ocultar todos los paneles
            cmd.set("#TabPanel1.Visible", false);
            cmd.set("#TabPanel2.Visible", false);
            cmd.set("#TabPanel3.Visible", false);

            // Resetear fondos de todos los botones (inactivo)
            cmd.set("#BtnTab1.Background", "#1e3a5f");
            cmd.set("#BtnTab2.Background", "#1e3a5f");
            cmd.set("#BtnTab3.Background", "#1e3a5f");

            // Activar el panel y botón seleccionado
            cmd.set("#TabPanel" + tabId + ".Visible", true);
            cmd.set("#BtnTab" + tabId + ".Background", "#2563eb");

            this.sendUpdate(cmd, null, false);
        }

    }

    /**
     * Callback que se ejecuta cada vez que un slider cambia de valor.
     * Aquí puedes poner tu lógica personalizada.
     *
     * @param sliderId  identificador del slider que cambió
     * @param value     nuevo valor del slider
     * @param ref       referencia de entidad
     * @param store     store de entidad
     */
    private void onSliderChanged(String sliderId, int value,
                                  Ref<EntityStore> ref, Store<EntityStore> store) {
        // Ejemplo: loguear el cambio (puedes sustituir esto por tu lógica)
        Player player = (Player) store.getComponent(ref, Player.getComponentType());
        if (player != null) {
            // Descomenta la línea siguiente para enviar mensaje al chat al mover el slider:
            // player.sendMessage(
            //     Message.raw("[Slider] " + sliderId + " = " + value).color(Color.CYAN)
            // );
        }
    }

    /**
     * Clase de datos para deserializar eventos de la UI.
     *
     * El CODEC (BuilderCodec) define qué campos esperamos recibir
     * del cliente cuando se dispara un evento. En nuestro caso solo
     * necesitamos el campo "Accion" que identifica qué botón se pulsó.
     *
     * Este patrón es estándar en todos los mods de Hytale que usan
     * InteractiveCustomUIPage.
     */
    public static class GalleryEventData {

        // Nombre del campo en el EventData (debe coincidir con lo que pusimos en build())
        private static final String KEY_ACCION = "Accion";

        // Clave para el valor del slider
        // IMPORTANTE: debe llevar el prefijo @ igual que en EventData
        // El BuilderCodec busca esta clave exacta en los datos recibidos
        private static final String KEY_SLIDER_VALUE = "@SliderValue";

        // Clave para valores de tipo string (dropdown, color, etc.)
        private static final String KEY_STRING_VALUE = "@StringValue";

        // CODEC: define cómo se deserializan los datos del evento
        // Incluye Accion (siempre presente) y campos opcionales para cada tipo
        // BuilderCodec ignora claves ausentes: si un evento no envía un campo,
        // queda en null (por eso usamos tipos boxed: Float, String, Boolean)
        public static final BuilderCodec<GalleryEventData> CODEC = BuilderCodec
            .<GalleryEventData>builder(GalleryEventData.class, GalleryEventData::new)
            .append(
                new KeyedCodec<>(KEY_ACCION, Codec.STRING),
                (data, s) -> data.accion = s,
                data -> data.accion
            ).add()
            .append(
                new KeyedCodec<>(KEY_SLIDER_VALUE, Codec.FLOAT),
                (data, f) -> data.sliderValue = f,
                data -> data.sliderValue
            ).add()
            .append(
                new KeyedCodec<>(KEY_STRING_VALUE, Codec.STRING),
                (data, s) -> data.stringValue = s,
                data -> data.stringValue
            ).add()
            .build();

        // Campo donde se guarda el valor de "Accion"
        private String accion;

        // Campo donde se guarda el valor del slider (null si el evento no es de slider)
        private Float sliderValue;

        // Campo para valores string (dropdown, color picker, etc.)
        private String stringValue;
    }
}
