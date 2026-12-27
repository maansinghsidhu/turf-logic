# Política de Privacidad — TurfLogic (`com.northfield.turflogic`)

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Contacto de Soporte:** `maanindersinghsidhu@gmail.com`  
**URL de Política en Línea:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#turf-logic`

## 1. Arquitectura Offline-First y Sin Anuncios
TurfLogic está diseñado para funcionar 100% sin conexión para todos los cálculos principales de fertilizantes N-P-K, calibración de esparcidores, identificación botánica de césped, controles de seguridad de herbicidas selectivos y registros estacionales de zona única. La aplicación **no contiene SDKs de publicidad de terceros** ni **rastreadores de análisis de comportamiento**.

## 2. Permisos
TurfLogic solicita **cero permisos confidenciales en tiempo de ejecución** (sin ubicación, contactos, micrófono, cámara ni permisos amplios de almacenamiento externo). La selección de fotos para la identificación de malezas por IA utiliza el Selector de Fotos de Android sin permisos.

## 3. Funciones Opcionales Pro en la Nube
- **Google Play Billing:** Las suscripciones (`turflogic_pro_monthly`, `turflogic_pro_yearly`, `turflogic_pro_lifetime`) son procesadas exclusivamente por Google Play. Northfield Software LTD nunca recibe los detalles de su tarjeta de pago.
- **Google Sign-In Opcional y Sincronización con Cloud Firestore:** Solo si inicia sesión explícitamente desde Configuración, sus zonas de césped, registros de aplicación, registros de malezas y preferencias se almacenan bajo su registro de usuario aislado en inquilinos en Google Cloud Firestore (`fleet-03-maani` / `turf-logic`).
- **Identificación de Malezas por IA Gemini 2.5 Flash Opcional (Pro):** Las fotos de césped seleccionadas se transmiten únicamente cuando inicia un análisis de IA mientras está en línea para identificar rasgos de malezas/césped a través de Firebase AI Logic y no se venden ni se utilizan con fines publicitarios.

## 4. Exportación y Eliminación de Datos
Puede exportar sus registros de aplicación en cualquier momento como archivos CSV o PDF sanitizados, eliminar registros individuales o zonas de césped dentro de la aplicación, o solicitar la eliminación completa de su cuenta en la nube enviando un correo electrónico a `maanindersinghsidhu@gmail.com`.
