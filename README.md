# Flivo Android

Aplicación móvil **Flivo** (migración completa desde SwiftUI a Kotlin + Jetpack Compose con arquitectura modular multi-módulo).

Flivo permite a los clientes gestionar sus líneas de crédito (*fiados*) en bodegas y tiendas afiliadas, consultar el detalle de consumos, revisar el historial y comprobantes de pago, vincular nuevas tiendas mediante código QR, recibir notificaciones y administrar su perfil.

---

## Arquitectura Modular

El proyecto está organizado siguiendo una arquitectura modular limpia basada en capas **Core** y **Features**:

```text
flivo/
├── app/                      # Punto de entrada, MainActivity, FlivoApplication y navegación raíz
├── core/
│   ├── model/                # Modelos de dominio (Credit, Payment, Store, UserProfile, etc.) y DTOs
│   ├── designsystem/         # Tema, paleta de colores, tipografía Poppins, assets y componentes reutilizables
│   ├── network/              # Cliente HTTP (OkHttp), manejo de sesión/tokens y servicios de API
│   └── data/                 # Stores de estado reactivos (StateFlow), utilidades, datos legales y mocks
└── feature/
    ├── auth/                 # Splash, Bienvenida, Login, Registro, Verificación y Recuperación de contraseña + Escáner QR
    ├── home/                 # Inicio, resumen de crédito, tiendas vinculadas, barra inferior y vinculación QR
    ├── credits/              # Listado de fiados por tienda, filtros de estado y detalle de crédito
    ├── payments/             # Historial de pagos, detalle y generación de comprobante compartible
    ├── notifications/        # Centro de notificaciones, badge numérico y persistencia de lectura
    ├── profile/              # Menú lateral, perfil, edición de datos, foto de avatar y cambio de contraseña
    └── support/              # Ayuda (FAQ), Términos, Privacidad, Acerca de Flivo y minijuego FlivoMarket
```

---

## Stack Tecnológico

- **Lenguaje:** Kotlin 2.2
- **UI:** Jetpack Compose + Material 3
- **Navegación:** Jetpack Navigation Compose
- **Asincronía:** Kotlin Coroutines & StateFlow
- **Red y Serialización:** OkHttp + Kotlinx Serialization
- **Imágenes:** Coil Compose
- **Escáner QR:** CameraX + Google ML Kit Barcode Scanning
- **Build System:** Gradle (Kotlin DSL) con Version Catalog (`gradle/libs.versions.toml`)

---

## Flujo de Ramas (Git Flow)

- `main`: Contiene la estructura modular base y documentación del proyecto.
- `develop`: Rama principal de desarrollo donde se implementa cada funcionalidad mediante commits atómicos y descriptivos (`<tipo>(<alcance>): <resumen>`).

---

## Requisitos de Compilación

- Android Studio Ladybug / Meerkat o superior
- JDK 21
- Android SDK 36 (`minSdk = 26`, `targetSdk = 36`)
