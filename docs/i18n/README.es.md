# TurfLogic — Identificador de Malas Hierbas, Dial de Fertilizante N-P-K y Almanaque de Césped

**TurfLogic** (`com.northfield.turflogic`) es una estación de trabajo agronómica para Android que funciona completamente sin conexión, construida con Jetpack Compose y Material 3 para calcular tasas exactas de esparcimiento de fertilizante N-P-K, realizar un seguimiento de presupuestos anuales de nitrógeno, programar ventanas de herbicidas preemergentes a `55°F` / `70°F` y verificar la seguridad de herbicidas selectivos en céspedes de temporada fría y cálida.

## Capacidades Principales
- **Dial Interactivo de Relación de Bolsa N-P-K y Calibración de Esparcidor**: Dial rotativo personalizado de Compose `Canvas` que calcula el peso exacto del producto (`lbs / 1,000 sq ft` y `kg / 100 m²`), conteo de bolsas, configuraciones de esparcidor (Scotts, Echo, Lesco, EarthWay) y límites en vivo del presupuesto anual de nitrógeno.
- **Almanaque de Temperatura del Suelo de 55°F / 70°F y Calendario de 12 Meses**: Bandas de altura de corte adaptadas a cultivares, alertas de preemergentes de grama de cangrejo en primavera (`55°F`), activadores de Poa annua en otoño (`70°F`), bloqueos por volatilidad de herbicidas a `85°F+` y exportación CSV sanitizada.
- **Clave Botánica de Césped y Matriz de Seguridad de Herbicidas contra Malezas**: Filtre Bermuda, Zoysia, St. Augustine, Tall Fescue, Kentucky Bluegrass y Perennial Ryegrass por lígula, aurícula, vernación y hábito de crecimiento, además de insignias de seguridad de herbicidas selectivos.
- **Superpoderes Nativos de Android**: Widget de Ventana Estacional de Césped en Pantalla de Inicio Glance de Jetpack y Acceso Directo de Aplicación 'Quick NPK Calc'.
- **TurfLogic Pro (Google Play Billing v8)**: Identificación fotográfica multimodal de malezas y césped con Gemini 2.5 Flash mediante el Selector de Fotos de Android sin permisos, seguimiento ilimitado multi-zona, informes de nutrientes PDF de HOA con marca y sincronización opcional con Google Sign-In y Cloud Firestore.

## Privacidad y Arquitectura
- **Sin Anuncios · Sin Registro Forzado · Sin Permisos Sensibles**
- Todos los calculadoras principales, claves botánicas, reglas de seguridad de herbicidas y registros de aplicación funcionan 100% sin conexión.

## Compilar desde el Código Fuente
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Desarrollado por **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
