<div align="center">
  <h1>Compose iOS Liquid Glass Navbar</h1>
  <p>
    Kit reutilizable y especificación técnica completa para implementar una <strong>barra de navegación flotante estilo iOS 26</strong> en <strong>Jetpack Compose</strong>, con modo ligero por defecto y efecto <strong>Liquid Glass</strong> opcional (refracción AGSL + <code>RenderEffect</code>).
  </p>

  <p>
    <img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/AGSL-Liquid%20Glass%20(API%2033%2B)-00897B?style=flat-square" alt="AGSL Liquid Glass" />
    <img src="https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Min SDK 24" />
    <img src="https://img.shields.io/badge/Zero%20Third--Party%20AARs-Source%20Vendored-2E7D32?style=flat-square" alt="Source Vendored" />
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-blue.svg?style=flat-square" alt="License GPL-3.0" /></a>
  </p>
</div>

---

## ¿Por qué este repositorio?

En Jetpack Compose, las librerías binarias (`.aar`) de efectos *glass* o *floating tab bar* suelen romperse cuando actualizas tu `Compose BOM` o Kotlin. Además, renderizar desenfoque y refracción en tiempo real puede afectar la fluidez en teléfonos de gama baja.

Este repositorio resuelve ambos problemas entregando **código fuente limpio + especificación completa** para copiar e integrar en minutos en cualquier app futura:

- **Fluido por defecto (`FloatingBottomBar`):** barra flotante en forma de píldora con cero captura de *backdrop* y cero shaders en GPU.
- **Liquid Glass bajo demanda (`GlassNavBar`):** interruptor en Ajustes (`liquidGlassEnabled = false` por defecto) que activa `RenderEffect` (Android 12+) y refracción AGSL con aberración cromática (Android 13+).
- **Binariamente compatible:** tanto `Kyant0/backdrop` como `FloatingTabBar` están incluidos como código fuente Kotlin dentro de `src/`.

---

## Características principales

1. **Arquitectura dual (`FloatingBottomBar` ↔ `GlassNavBar`):**
   - Ambas barras comparten exactamente las mismas dimensiones externas (`NAV_BAR_GUTTER = 19.dp`, `NAV_BAR_LIFT = 6.dp`, `PILL_INSET = 4.dp`), de modo que activar o desactivar Liquid Glass cambia el material sin mover el layout.
2. **Física líquida y gestos táctiles:**
   - Resorte subamortiguado (`GlassSpring`: `dampingRatio = 0.72f`, `stiffness = 320f`).
   - Elongación direccional al desplazarse (`STRETCH = 0.16f`, `SQUASH = 0.5f`) y píldora lente elevada (`GlassSelectionPill`) en modo cristal.
   - Arrastre horizontal con el dedo (*drag scrub*) entre pestañas con respuesta háptica (`SegmentTick`).
   - Toque en la pestaña activa para volver suavemente al inicio de la lista (`animateScrollToItem(0)`).
3. **Colapso inteligente al hacer scroll (`GlassNavBar`):**
   - Expandida: todas las pestañas comparten una píldora única.
   - Al hacer scroll hacia abajo: se pliega en una fila compacta con la pestaña activa y el botón independiente (ej. *Buscar*) como círculo separado.
4. **Degradado inferior sin *banding* (`BottomFadeScrim`) y *Bottom Clearance*:**
   - Gradiente de 16 paradas con curva `EaseInCubic` (cero costo de *blur* por frame).
   - Helper `floatingNavBarBottomClearance()` para el `contentPadding` de tus listas, evitando que el último elemento quede tapado detrás de la barra.
5. **Iconos vectoriales de trazo grueso (`AppIcons`):**
   - Familia consistente de `2.2px` con `StrokeCap.Round` y `StrokeJoin.Round` inspirada en BitChord / Telegram, diseñada para leerse con nitidez sobre fondo sólido o cristalino.

---

## Compatibilidad por versión de Android

| Versión de Android | Modo por defecto (`false`) | Modo Liquid Glass (`true`) |
| :--- | :--- | :--- |
| **Android 7.0 – 11 (API 24–30)** | `FloatingBottomBar` completo | Fallback automático a `FloatingBottomBar` |
| **Android 12 – 12L (API 31–32)** | `FloatingBottomBar` completo | `GlassNavBar` con `RenderEffect` blur + tinte + borde especular |
| **Android 13+ (API 33+)** | `FloatingBottomBar` completo | `GlassNavBar` completo con blur + shader AGSL de refracción y aberración cromática |

---

## Estructura del Repositorio

```text
compose-ios-liquid-glass-navbar/
├── README.md
├── LICENSE
├── THIRD_PARTY_NOTICES.md
├── docs/
│   ├── SPEC.md                 # Especificación completa: diseño, físicas, shaders AGSL, métricas y rendimiento
│   ├── DEPENDENCIES.md         # Dependencias Gradle, versiones probadas de Compose/Kotlin y Edge-to-Edge
│   ├── INTEGRATION_GUIDE.md    # Guía paso a paso + prompt reutilizable para integrarlo en futuras apps
│   └── ICON_STYLE_GUIDE.md     # Reglas y plantilla para crear más iconos 2.2px redondeados
├── examples/
│   ├── MainScaffoldExample.kt  # Ejemplo completo funcional con Scaffold, scrim, backdrop y listas
│   └── LiquidGlassSettingsToggle.kt # Tarjeta reutilizable de interruptor para Ajustes / Personalización
└── src/
    └── com/yourapp/ui/
        ├── components/
        │   ├── BottomFadeScrim.kt
        │   ├── FloatingBottomBar.kt
        │   ├── GlassNavBar.kt
        │   ├── LiquidGlass.kt
        │   ├── backdrop/       # Motor Kyant0/backdrop (RenderEffect + shaders AGSL)
        │   └── floatingtabbar/ # FloatingTabBar + GlassSelectionPill
        └── icons/
            └── AppIcons.kt     # Iconos vectoriales Home, Bible, Songs, Bookmarks, Notes, Search, LiquidGlass
```

---

## Instalación rápida

1. Revisa los requisitos en [docs/DEPENDENCIES.md](docs/DEPENDENCIES.md).
2. Copia la carpeta [`src/com/yourapp/ui/`](src/com/yourapp/ui/) dentro de tu módulo `app/src/main/java/<tu_paquete>/ui/` y renombra `com.yourapp.ui` por tu paquete.
3. Sigue los 5 pasos de [docs/INTEGRATION_GUIDE.md](docs/INTEGRATION_GUIDE.md) usando [`examples/MainScaffoldExample.kt`](examples/MainScaffoldExample.kt) como referencia.
4. Añade el interruptor de [`examples/LiquidGlassSettingsToggle.kt`](examples/LiquidGlassSettingsToggle.kt) en tu pantalla de Ajustes o Personalización.

---

## Documentación detallada

- **Especificación técnica y de diseño:** [docs/SPEC.md](docs/SPEC.md)
- **Dependencias y compatibilidad:** [docs/DEPENDENCIES.md](docs/DEPENDENCIES.md)
- **Guía de integración y prompt reutilizable:** [docs/INTEGRATION_GUIDE.md](docs/INTEGRATION_GUIDE.md)
- **Guía de estilo de iconos:** [docs/ICON_STYLE_GUIDE.md](docs/ICON_STYLE_GUIDE.md)
- **Atribuciones de terceros:** [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)

---

## Créditos y Licencia

Este proyecto se distribuye bajo la licencia **GPL-3.0** ([LICENSE](LICENSE)), integrando componentes de código abierto de **Kyant0/backdrop** (Apache-2.0), **compose-floating-tab-bar** (Apache-2.0), **liquid_glass_easy** (MIT) e inspiración arquitectónica de **Echo-Music** y **BitChord** (GPL-3.0). Consulta [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) para más detalles.
