# ScarForges UI Gallery

> Mod tutorial de **Custom UI** para Hytale — aprende creando.

---

## Que es?

Un mod que sirve como **referencia visual y codigo ejemplo** de todo lo que puedes hacer con el sistema de Custom UI de Hytale. Tres ejemplos interactivos que puedes copiar y adaptar:

| Comando | Tipo | Descripcion |
|---------|------|-------------|
| `/uigallery` | Fullscreen Page | Galeria con todos los elementos UI organizados en 8 secciones |
| `/uipopup` | Popup centrado | Ventana flotante con overlay oscuro y botones interactivos |
| `/uihud` | HUD persistente | Overlay siempre visible, compatible con MultiHUD |

---

## Que vas a aprender?

### Sistema de UI (.ui)

El Custom UI de Hytale usa archivos `.ui` con una sintaxis propia (no JSON, no XML). Aprenderas:

- **Elementos basicos**: `Group`, `Label`, `Button`, `CheckBox`, `TextField`, `NumberField`, `Slider`, `Sprite`
- **Elementos avanzados**: `MultilineTextField`, `CompactTextField`, `DropdownBox`, `ColorPicker`, `ItemIcon`
- **Layout**: `LayoutMode` (Top, Left, CenterMiddle, Full, TopScrolling), `Anchor`, `FlexWeight`, `Padding`
- **Estilos reutilizables**: Named Expressions (`@MiEstilo`), Document References (`$C = "../Common.ui"`)
- **Background**: colores hex (`#3b82f6`), con alpha (`#3b82f6(0.7)`), texturas PNG (`TexturePath: "ruta.png"`)
- **Scroll**: como hacer que funcione (Height fijo + `TopScrolling` + `ScrollbarStyle`)
- **Tabs**: sistema de pestanas con botones + paneles con `Visible` toggle
- **Texturas**: 4 metodos distintos (ver seccion dedicada mas abajo)
- **Eventos**: `Activating`, `ValueChanged`, `@SliderValue`, `@StringValue` — como el cliente avisa al servidor

### Codigo Java (servidor)

- **Plugin basico**: estructura, setup, registro de comandos y eventos de jugador
- **InteractiveCustomUIPage**: `build()` → `append()` → eventos → `handleDataEvent()` → `sendUpdate()`
- **BuilderCodec con `@` keys**: como recibir valores de la UI (sliders, dropdowns, colorpicker)
- **CustomUIHud**: diferencia con Pages, `update()`, toggle de visibilidad
- **Compatibilidad MultiHUD**: deteccion por reflexion de MultipleHUD y AutoMultiHud sin dependencia directa
- **Popup trick**: toda Page es fullscreen, pero `Background: #000000(0.6)` + panel centrado simula una ventana
- **ItemIcon desde Java**: `cmd.set("#Icon.ItemId", "Weapon_Sword_Iron")` — sin PNG

---

## Secciones de la galeria

La galeria (`/uigallery`) tiene **8 secciones** en una sola pagina con scroll:

| # | Seccion | Que muestra |
|---|---------|-------------|
| 1 | **Botones** | `$C.@TextButton`, `$C.@SecondaryTextButton`, `$C.@SmallSecondaryTextButton`, disabled, tooltip, evento click, mensaje al chat |
| 2 | **Layout y Contenedores** | LayoutMode Top/Left/CenterMiddle/Full, FlexWeight (1:2:1), posicionamiento absoluto, stretch |
| 3 | **Textos y Colores** | FontSize, FontName (Default/Secondary/Mono), TextColor, RenderBold, RenderUppercase |
| 4 | **Controles de Entrada** | `$C.@TextField`, `Slider` con `$C.@DefaultSliderStyle`, `CheckBox` con `$C.@DefaultCheckBoxStyle`, `$C.@CheckBox`, `$C.@CheckBoxWithLabel`, `$C.@NumberField` |
| 5 | **Controles Avanzados** | `MultilineTextField`, `CompactTextField`, `$C.@DropdownBox`, `ColorPicker` con `$C.@DefaultColorPickerStyle`, preview de color en tiempo real |
| 6 | **Tabs** | Pestanas manuales con `Button` + toggle de `Visible` desde servidor (3 tabs) |
| 7 | **Scroll** | `TopScrolling` + `$C.@DefaultScrollbarStyle`, 10 elementos en contenedor de altura fija |
| 8 | **Texturas y Decoraciones** | 4 metodos: `$C.@Container`, TexturePath directo, PNG custom, `ItemIcon` por ID |

---

## Los 4 metodos para mostrar texturas

La seccion 8 ensena todas las formas de usar recursos visuales:

### Metodo 1: Estilos `$C.@Container` (recomendado)
```
$C.@Container #MiPanel {
    #Title { $C.@Title { @Text = "Titulo"; } }
    #Content { ... }
}
```
Usa las texturas del juego automaticamente. No necesitas copiar ningun PNG. Tambien disponible: `$C.@DecoratedContainer` (con decoraciones extra).

### Metodo 2: TexturePath directo al juego base
```
Group { Background: (TexturePath: "../Common/ContainerPatch.png", Border: 23); }
```
Ruta relativa desde `Pages/`: `../Common/Nombre.png` (sin `@2x` — el engine lo resuelve solo). No copias ningun PNG, referencia directa. Demostrados: `ContainerPatch`, `ContainerHeader`, `ContainerPanelPatch`, `OptionBackgroundPatch`, `TooltipDefaultBackground`.

### Metodo 3: PNG custom empaquetado en tu mod
```
Group { Background: (TexturePath: "../Icons/MiTextura.png"); }
```
Tus propios PNGs van dentro de `resources/Common/UI/Custom/Icons/`. Ruta relativa al `.ui`: `../Icons/Nombre.png`.

### Metodo 4: ItemIcon por ID (sin PNG)
```
ItemIcon #MiIcon { Anchor: (Height: 52, Width: 52); }
```
```java
cmd.set("#MiIcon.ItemId", "Weapon_Sword_Iron");
```
El engine renderiza el icono automaticamente con solo el ID del item. IDs de ejemplo: `Weapon_Sword_Iron`, `Weapon_Axe_Iron`, `Weapon_Shortbow_Iron`, `Armor_Iron_Chest`, `Food_Bread`, `Potion_Health`.

---

## Como funciona el Custom UI

```
  Servidor (Java)                        Cliente (C#)
+-----------------+                   +-----------------+
|                  |  append/set/clear |                  |
|  Tu Plugin       | ----------------> |  Parsea .ui      |
|                  |                  |  Renderiza        |
|  handleDataEvent | <---------------- |  Envia eventos    |
|                  |  click, change.. |  (click, hover..) |
+-----------------+                   +-----------------+
```

1. Tu plugin Java carga `.ui` con `builder.append("Gallery.ui")`
2. El cliente parsea el archivo y renderiza la interfaz
3. El jugador interactua → el cliente envia eventos al servidor
4. Tu `handleDataEvent()` procesa y responde con `sendUpdate()`

### Ciclo de vida de eventos

```java
// 1. En build(): registrar que queremos escuchar
eventBuilder.addEventBinding(
    CustomUIEventBindingType.Activating,     // Tipo: click
    "#BtnPrimario",                          // Selector: ID del elemento
    new EventData().append("Accion", "mi_click")  // Datos que recibiremos
);

// 2. En handleDataEvent(): procesar la interaccion
if ("mi_click".equals(data.accion)) {
    UICommandBuilder cmd = new UICommandBuilder();
    cmd.set("#MiLabel.Text", "Has pulsado!");  // Actualizar la UI
    this.sendUpdate(cmd, null, false);          // Enviar al cliente
}
```

### Leer valores de la UI con `@`

```java
// En build(): el @ le dice al engine "resuelve este valor en el momento del evento"
eventBuilder.addEventBinding(
    CustomUIEventBindingType.ValueChanged,
    "#MiSlider",
    new EventData()
        .append("Accion", "slider_changed")
        .append("@SliderValue", "#MiSlider.Value"),  // @ = resolver en cliente
    false  // false = no rebuild, solo enviar datos
);

// En handleDataEvent(): el valor ya viene resuelto
float valor = data.sliderValue;  // Ya tiene el valor actual del slider
```

---

## `$C` = Document Reference a Common.ui

La linea `$C = "../Common.ui";` al inicio de cada `.ui` importa el archivo Common.ui del juego base. Esto te da acceso a todos los **Named Expressions** (estilos, templates, valores) que Hytale define para su propia UI.

Se usa asi:
- **Templates**: `$C.@TextButton #MiBoton { @Text = "Click"; }` — crea una instancia
- **Estilos**: `Style: $C.@DefaultSliderStyle;` — aplica un estilo
- **Valores**: `Background: $C.@InputBoxBackground;` — usa un valor definido

---

## Catalogo completo de Common.ui

Todo lo que esta disponible con `$C.@` organizado por categoria. Se indica con ✅ lo que se usa en este mod y con ⬜ lo que no (pero puedes usarlo en tus mods).

### Templates de elementos (instanciables)

Estos se usan como `$C.@Nombre #MiId { ... }` para crear un elemento con el estilo del juego.

| Named Expression | Tipo | Descripcion | Usado? |
|---|---|---|:---:|
| `$C.@TextButton` | TextButton | Boton primario del juego (azul/dorado) | ✅ |
| `$C.@SecondaryTextButton` | TextButton | Boton secundario (gris) | ✅ |
| `$C.@SmallSecondaryTextButton` | TextButton | Boton secundario pequeno (height 32) | ✅ |
| `$C.@CancelTextButton` | TextButton | Boton destructivo/cancelar (rojo) | ⬜ |
| `$C.@TertiaryTextButton` | TextButton | Boton terciario | ⬜ |
| `$C.@SmallTertiaryTextButton` | TextButton | Boton terciario pequeno (height 32) | ⬜ |
| `$C.@HeaderTextButton` | TextButton | Boton para headers/barras | ⬜ |
| `$C.@Button` | Button | Boton cuadrado primario (solo icono) | ⬜ |
| `$C.@CancelButton` | Button | Boton cuadrado destructivo | ⬜ |
| `$C.@SecondaryButton` | Button | Boton cuadrado secundario | ⬜ |
| `$C.@TertiaryButton` | Button | Boton cuadrado terciario | ⬜ |
| `$C.@CloseButton` | Button | Boton X para cerrar paneles (32x32) | ⬜ |
| `$C.@BackButton` | Group | Boton de "volver atras" (esquina inferior) | ⬜ |
| `$C.@Container` | Group | Panel con barra de titulo + fondo con textura | ✅ |
| `$C.@DecoratedContainer` | Group | Panel con titulo + decoraciones superior/inferior | ✅ |
| `$C.@Title` | Label | Titulo estilizado (uppercase, fuente Secondary) | ✅ |
| `$C.@Subtitle` | Label | Subtitulo estilizado | ⬜ |
| `$C.@TitleLabel` | Label | Titulo grande centrado (FontSize 40) | ⬜ |
| `$C.@Panel` | Group | Panel simple con fondo de textura | ⬜ |
| `$C.@PageOverlay` | Group | Overlay semi-transparente negro (alpha 0.45) | ⬜ |
| `$C.@TextField` | TextField | Campo de texto con fondo InputBox | ✅ |
| `$C.@NumberField` | NumberField | Campo numerico con fondo InputBox | ✅ |
| `$C.@DropdownBox` | DropdownBox | Selector desplegable (width 330) | ✅ |
| `$C.@CheckBox` | CheckBox | Checkbox con marco y checkmark | ✅ |
| `$C.@CheckBoxWithLabel` | Group | Checkbox + label integrados | ✅ |
| `$C.@HeaderSearch` | Group | Barra de busqueda compacta con icono | ⬜ |
| `$C.@ContentSeparator` | Group | Separador horizontal (1px) | ⬜ |
| `$C.@PanelSeparatorFancy` | Group | Separador decorativo con adorno central | ⬜ |
| `$C.@VerticalSeparator` | Group | Separador vertical (6px) | ⬜ |
| `$C.@HeaderSeparator` | Group | Separador entre tabs del header | ⬜ |
| `$C.@ActionButtonContainer` | Group | Contenedor de botones de accion (esquina inferior) | ⬜ |
| `$C.@ActionButtonSeparator` | Group | Espaciador horizontal entre botones (35px) | ⬜ |
| `$C.@VerticalActionButtonSeparator` | Group | Espaciador vertical entre botones (20px) | ⬜ |
| `$C.@PanelTitle` | Group | Sub-titulo de panel con linea divisoria | ⬜ |
| `$C.@DefaultSpinner` | Sprite | Spinner animado de carga (72 frames, 30fps) | ⬜ |

### Estilos (para propiedad `Style:`)

Estos se usan como `Style: $C.@NombreStyle;` dentro de un elemento.

| Named Expression | Tipo | Descripcion | Usado? |
|---|---|---|:---:|
| `$C.@DefaultButtonStyle` | ButtonStyle | Estilo de boton primario (azul) | ⬜ |
| `$C.@CancelButtonStyle` | ButtonStyle | Estilo de boton destructivo (rojo) | ⬜ |
| `$C.@SecondaryButtonStyle` | ButtonStyle | Estilo de boton secundario (gris) | ⬜ |
| `$C.@TertiaryButtonStyle` | ButtonStyle | Estilo de boton terciario | ⬜ |
| `$C.@DefaultTextButtonStyle` | TextButtonStyle | Estilo de texto para boton primario | ⬜ |
| `$C.@SmallDefaultTextButtonStyle` | TextButtonStyle | Estilo pequeno para boton primario | ⬜ |
| `$C.@CancelTextButtonStyle` | TextButtonStyle | Estilo de texto para cancelar | ⬜ |
| `$C.@SecondaryTextButtonStyle` | TextButtonStyle | Estilo de texto para secundario | ⬜ |
| `$C.@SmallSecondaryTextButtonStyle` | TextButtonStyle | Estilo pequeno para secundario | ⬜ |
| `$C.@TertiaryTextButtonStyle` | TextButtonStyle | Estilo de texto para terciario | ⬜ |
| `$C.@HeaderTextButtonStyle` | TextButtonStyle | Estilo de texto para header | ⬜ |
| `$C.@DefaultScrollbarStyle` | ScrollbarStyle | Barra de scroll estandar (6px) | ✅ |
| `$C.@DefaultExtraSpacingScrollbarStyle` | ScrollbarStyle | Scroll con 12px de margen | ⬜ |
| `$C.@TranslucentScrollbarStyle` | ScrollbarStyle | Scroll que solo aparece al hover | ⬜ |
| `$C.@DefaultPlaceholderScrollbarStyle` | ScrollbarStyle | Scroll placeholder (12px, 10px) | ⬜ |
| `$C.@DefaultCheckBoxStyle` | CheckBoxStyle | Checkbox con texturas de check | ✅ |
| `$C.@DefaultSliderStyle` | SliderStyle | Slider con handle diamante dorado | ✅ |
| `$C.@DefaultColorPickerStyle` | ColorPickerStyle | Selector de color con opacidad | ✅ |
| `$C.@DefaultColorPickerDropdownBoxStyle` | ColorPickerDropdownBoxStyle | Color picker dentro de dropdown | ⬜ |
| `$C.@DefaultDropdownBoxStyle` | DropdownBoxStyle | Estilo del dropdown con sonidos | ⬜ |
| `$C.@DefaultFileDropdownBoxStyle` | FileDropdownBoxStyle | Dropdown para archivos | ⬜ |
| `$C.@DefaultPopupMenuLayerStyle` | PopupMenuLayerStyle | Estilo de menu contextual/popup | ⬜ |
| `$C.@DefaultInputFieldStyle` | InputFieldStyle | Estilo de campo de texto | ✅ |
| `$C.@DefaultInputFieldPlaceholderStyle` | InputFieldStyle | Estilo de placeholder (gris #6e7da1) | ✅ |
| `$C.@DefaultTextTooltipStyle` | TextTooltipStyle | Estilo de tooltip (fondo + texto) | ⬜ |
| `$C.@ClearButtonStyle` | Tuple | Icono X para limpiar campos de texto | ✅ |
| `$C.@TopTabsStyle` | TabNavigationStyle | Estilo de barra de tabs superior | ⬜ |
| `$C.@TopTabStyle` | TabStateStyle | Estilo de tab individual (superior) | ⬜ |
| `$C.@HeaderTabsStyle` | TabNavigationStyle | Estilo de barra de tabs en header | ⬜ |
| `$C.@HeaderTabStyle` | TabStateStyle | Estilo de tab individual (header) | ⬜ |

### Valores y backgrounds (para propiedades inline)

Estos se usan como valor directo: `Background: $C.@InputBoxBackground;`

| Named Expression | Tipo | Descripcion | Usado? |
|---|---|---|:---:|
| `$C.@InputBoxBackground` | PatchStyle | Fondo de campo de texto | ✅ |
| `$C.@InputBoxHoveredBackground` | PatchStyle | Fondo campo de texto al hover | ⬜ |
| `$C.@InputBoxPressedBackground` | PatchStyle | Fondo campo de texto al pulsar | ⬜ |
| `$C.@InputBoxSelectedBackground` | PatchStyle | Fondo campo de texto seleccionado | ⬜ |
| `$C.@DefaultButtonDefaultBackground` | PatchStyle | Fondo boton primario (default) | ⬜ |
| `$C.@DefaultButtonHoveredBackground` | PatchStyle | Fondo boton primario (hover) | ⬜ |
| `$C.@DefaultButtonPressedBackground` | PatchStyle | Fondo boton primario (pulsado) | ⬜ |
| `$C.@DefaultButtonDisabledBackground` | PatchStyle | Fondo boton primario (disabled) | ⬜ |
| `$C.@DefaultSquareButtonDefaultBackground` | PatchStyle | Fondo boton cuadrado (default) | ⬜ |
| `$C.@DefaultSquareButtonHoveredBackground` | PatchStyle | Fondo boton cuadrado (hover) | ⬜ |
| `$C.@DefaultSquareButtonPressedBackground` | PatchStyle | Fondo boton cuadrado (pulsado) | ⬜ |
| `$C.@DefaultSquareButtonDisabledBackground` | PatchStyle | Fondo boton cuadrado (disabled) | ⬜ |
| `$C.@DefaultLabelStyle` | LabelStyle | Estilo label por defecto (16px, #96a9be) | ⬜ |
| `$C.@DefaultButtonLabelStyle` | LabelStyle | Label dentro de boton primario | ⬜ |
| `$C.@DefaultButtonDisabledLabelStyle` | LabelStyle | Label boton disabled | ⬜ |
| `$C.@PrimaryButtonLabelStyle` | LabelStyle | Alias de DefaultButtonLabelStyle | ⬜ |
| `$C.@PrimaryButtonDisabledLabelStyle` | LabelStyle | Alias disabled | ⬜ |
| `$C.@SecondaryButtonLabelStyle` | LabelStyle | Label boton secundario (#bdcbd3) | ⬜ |
| `$C.@SecondaryButtonDisabledLabelStyle` | LabelStyle | Label boton secundario disabled | ⬜ |
| `$C.@SmallButtonLabelStyle` | LabelStyle | Label boton pequeno (14px) | ⬜ |
| `$C.@SmallButtonDisabledLabelStyle` | LabelStyle | Label boton pequeno disabled | ⬜ |
| `$C.@SmallSecondaryButtonLabelStyle` | LabelStyle | Label boton secundario pequeno | ⬜ |
| `$C.@SmallSecondaryButtonDisabledLabelStyle` | LabelStyle | Label boton sec. pequeno disabled | ⬜ |
| `$C.@HeaderTextButtonLabelStyle` | LabelStyle | Label boton de header | ⬜ |
| `$C.@TitleStyle` | LabelStyle | Estilo titulo (Secondary, uppercase) | ⬜ |
| `$C.@SubtitleStyle` | LabelStyle | Estilo subtitulo (15px, uppercase) | ⬜ |
| `$C.@PopupTitleStyle` | LabelStyle | Estilo titulo popup (38px, centrado) | ⬜ |
| `$C.@DefaultDropdownBoxLabelStyle` | LabelStyle | Label del dropdown | ⬜ |
| `$C.@DefaultDropdownBoxEntryLabelStyle` | LabelStyle | Label de cada opcion del dropdown | ⬜ |
| `$C.@ButtonSounds` | Sound | Sonido click de boton (ligero) | ⬜ |
| `$C.@ButtonsCancel` | Sound | Sonido boton cancelar | ⬜ |
| `$C.@ButtonDestructiveSounds` | Sound | Sonido boton destructivo | ⬜ |

### Constantes numericas

| Named Expression | Tipo | Valor | Descripcion |
|---|---|---|---|
| `$C.@PrimaryButtonHeight` | int | 44 | Altura boton primario |
| `$C.@SmallButtonHeight` | int | 32 | Altura boton pequeno |
| `$C.@BigButtonHeight` | int | 48 | Altura boton grande |
| `$C.@ButtonPadding` | int | 24 | Padding de botones |
| `$C.@DefaultButtonMinWidth` | int | 172 | Ancho minimo boton |
| `$C.@DefaultButtonHeight` | int | 44 | Alias PrimaryButtonHeight |
| `$C.@DefaultButtonPadding` | int | 24 | Alias ButtonPadding |
| `$C.@ButtonBorder` | int | 12 | Borde 9-patch de botones |
| `$C.@DropdownBoxHeight` | int | 32 | Altura dropdown |
| `$C.@TitleHeight` | int | 38 | Altura barra titulo container |
| `$C.@TitleOffset` | int | 4 | Offset vertical del titulo |
| `$C.@ContentPaddingFull` | int | 17 | Padding completo del contenido |
| `$C.@InnerPaddingValue` | int | 8 | Padding interno |
| `$C.@FullPaddingValue` | int | 17 | Padding completo |
| `$C.@DisabledColor` | Color | #797b7c | Color texto disabled |
| `$C.@ContentPadding` | Padding | (Full: 17) | Padding area de contenido |
| `$C.@TopTabAnchor` | Anchor | (...) | Posicion de tab superior |

**Resumen**: ~114 Named Expressions en Common.ui. Este mod usa **18** de ellas directamente.

---

## Tipos de elementos nativos del Custom UI

Ademas de los templates de Common.ui, estos son los **tipos de elementos** nativos que el motor soporta:

| Elemento | Descripcion | En ejemplo? |
|---|---|:---:|
| `Group` | Contenedor base. Layout, fondo, padding. Todo empieza con Group. | ✅ |
| `Label` | Texto. FontSize, TextColor, FontName, RenderBold, Wrap... | ✅ |
| `Button` | Boton base (sin texto). Captura clicks. | ✅ |
| `TextButton` | Boton con texto integrado. El mas usado (via templates). | ✅ (via $C) |
| `CheckBox` | Casilla de verificacion on/off. Value: true/false. | ✅ |
| `TextField` | Campo de texto de una linea. PlaceholderText, MaxLength. | ✅ (via $C) |
| `MultilineTextField` | Campo de texto multilinea. MaxLines, AutoGrow. | ✅ |
| `CompactTextField` | Campo que se expande al hacer click. CollapsedWidth/ExpandedWidth. | ✅ |
| `NumberField` | Campo numerico con flechas. Format: (MinValue, MaxValue, Step). | ✅ (via $C) |
| `Slider` | Deslizador con Value, Min, Max, Step. | ✅ |
| `DropdownBox` | Selector desplegable. Entries se ponen desde Java. | ✅ (via $C) |
| `ColorPicker` | Selector de color RGB. Format: Rgb. DisplayTextField: true. | ✅ |
| `ItemIcon` | Renderiza icono de item por ID. Se pone ItemId desde Java. | ✅ |
| `Sprite` | Imagen/animacion. Usado internamente para spinners. | ⬜ |
| `FloatSlider` | Slider con valores decimales (float). | ⬜ |
| `ProgressBar` | Barra de progreso. Value entre 0 y 1. | ⬜ |
| `ScrollableList` | Lista con scroll integrado (item templates). | ⬜ |
| `TabNavigation` | Tabs nativas del engine (con TabNavigationStyle). | ⬜ |
| `BackButton` | Boton de volver atras nativo. | ⬜ |

---

## Estructura del proyecto

```
ScarUIGallery/
|-- build.gradle                  # Configuracion del build
|-- gradle.properties             # group, name, version, entry_point
|-- settings.gradle
|-- README.md
|
+-- src/main/
    |-- java/com/scarforges/uigallery/
    |   |-- UIGalleryPlugin.java       # Plugin principal (setup, comandos, eventos)
    |   |-- GalleryCommand.java        # /uigallery — abre la galeria
    |   |-- PopupCommand.java          # /uipopup — abre el popup
    |   |-- HudCommand.java            # /uihud — toggle del HUD
    |   |-- GalleryPage.java           # Pagina fullscreen + todos los eventos
    |   |-- PopupPage.java             # Popup con boton -> chat + cambiar color
    |   |-- GalleryHud.java            # HUD persistente (display-only)
    |   |-- GalleryHudManager.java     # Gestor del HUD (ciclo de vida)
    |   +-- compat/
    |       +-- CompatManager.java     # Deteccion MultiHUD por reflexion
    |
    +-- resources/
        |-- manifest.json              # Metadata del mod
        +-- Common/UI/Custom/
            |-- Icons/                 # PNGs custom del mod (7 archivos)
            |   |-- WardrobeLogo.png         # Logo custom
            |   |-- WardrobeModalBg.png      # Fondo de modal
            |   |-- WardrobeModalDeco.png    # Decoracion de modal
            |   |-- WardrobeBanner.png       # Banner decorativo
            |   |-- Weapon_Sword_Adamantite.png  # Item icon (alternativa PNG)
            |   |-- Food_Bread.png               # Item icon (alternativa PNG)
            |   +-- Ore_Adamantite.png           # Item icon (alternativa PNG)
            |-- Hud/
            |   +-- GalleryHud.ui      # UI del HUD
            +-- Pages/
                |-- Gallery.ui         # Galeria principal (~980 lineas)
                +-- Popup.ui           # Popup centrado
```

---

## Tips importantes

### Scroll
Necesita 4 cosas:
1. **Height fijo** en el contenedor (no FlexWeight)
2. `LayoutMode: TopScrolling`
3. `ScrollbarStyle: $C.@DefaultScrollbarStyle`
4. El contenido tiene que ser **mas alto** que el contenedor

### Tabs
No hay tabs nativas en el Custom UI que los mods reales usen. El patron es:
1. Un `Button` por tab con evento `Activating`
2. Un `Group` por panel con `Visible: true/false`
3. Java cambia `Visible` y `Background` de los botones con `sendUpdate()`

### `@` en eventos
`@SliderValue` le dice al engine "resuelve este valor del elemento UI en el momento del evento". Siempre debe apuntar a `#Elemento.Propiedad`, nunca puede ser un literal.

### Unicode
El parser de `.ui` **NO soporta** escapes tipo `\u00f1`. Usa texto plano ASCII (sin tildes ni caracteres especiales).

### `$C` = Document Reference
La linea `$C = "../Common.ui";` al inicio importa los estilos del juego. La ruta es relativa al `.ui`: desde `Pages/`, subimos a `Custom/` donde esta `Common.ui`.

### TexturePath
- Ruta relativa al `.ui`. Desde `Pages/`: `../Icons/MiPng.png` o `../Common/Textura.png`
- **No** poner `@2x` en la ruta — el engine lo resuelve solo
- **No** puedes escapar del directorio `Custom/` hacia arriba

### Eventos — siempre responder
Despues de `handleDataEvent()`, **siempre** llama a `sendUpdate()` aunque no cambies nada. Si no, la UI se queda en estado "loading" esperando respuesta.

### ColorPicker y MultilineTextField
Estos dos elementos tienen un **bug conocido del motor**: sus overlays se desfasan al hacer scroll en la pagina. Es de Hytale, no del mod.

---

## Compilar e instalar

```bash
.\gradlew.bat build
```

Copia `build/libs/ScarUIGallery-1.0.0.jar` a:
```
%appdata%/Hytale/UserData/Saves/<TuMundo>/mods/
```

Requisitos:
- Java 25 (la version que usa Hytale)
- Hytale Server con soporte para Custom UI

---

## Autor

**ScarForges** — Mods para Hytale

Basado en documentacion de Hytale Custom UI y patrones de TalaniaEconomy, SimpleClaims, Where-This-At y la comunidad.
