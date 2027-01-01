# Instinct Go — prueba física de radio Wear OS (v9)

1 de enero de 2027. V8 compilada correctamente: https://github.com/vchidi/InstinctBLEDetector/actions/runs/50610116075 (33 comprobaciones de modelo). V9 conserva v6, v7 y v8 y añade un APK separado para ambos dispositivos.

## Qué demuestra (y qué no)

Juggluco demuestra la arquitectura de conexión directa para sus sensores compatibles. Su documentación también advierte de diferencias entre relojes, incluidos algunos Galaxy Watch4: https://www.juggluco.nl/Jugglucohelp/es/wearosinfo.html. El éxito de un laboratorio Android no acredita el receptor Wear OS del reloj concreto.

Esta prueba **física** de radio BLE utiliza exclusivamente una baliza artificial propia y no conectable, con un UUID aleatorio del proyecto. No emula mensajes, identificadores, servicios, autenticación ni formato de Instinct Go. No solicita conexión ni emparejamiento alguno, no toca NFC, no lee características y no guarda identificadores ni datos privados. No hay acceso a internet. No constituye una prueba de recepción del sensor médico, ni de glucosa, GATT, transmisión continua en segundo plano, autonomía de batería o eficacia clínica.

La aplicación solo emite ese UUID como marcador y el receptor pide al sistema un filtro por el mismo UUID, comprobándolo de nuevo antes de contabilizar. Android 12+ requiere permiso de dispositivos cercanos; Android 11 exige permiso de ubicación para escanear (no se obtiene ubicación). Referencia: https://developer.android.com/develop/connectivity/bluetooth/bt-permissions. El hardware puede no admitir publicidad BLE; el error se indica en pantalla.

## Prueba propuesta, no ejecutada aún en hardware

1. Instalar el mismo APK de `radiolab` en el Android de laboratorio y el Galaxy Watch. No sustituye a otra aplicación.
2. Mantener el sistema MiniMed Go habitual sin cambios; no desactivar Bluetooth de ningún dispositivo clínico. Realizar la prueba lejos del sensor.
3. En Android abrir Instinct Radio LAB; pulsar EMITIR y aceptar el permiso si se solicita. Esperar "Baliza LAB emitiendo".
4. En el reloj abrir Instinct Radio LAB; pulsar RECIBIR y autorizar si se solicita. Mantener ambas apps visibles. Quedan 90 s de recepción y 120 s de emisión; pantalla activa. El reloj mostrará número de anuncios propios, demora hasta el primero, RSSI e intervalo máximo.
5. Capturar foto del resultado, sin datos personales. Si se reciben anuncios, se ha demostrado una ruta BLE de laboratorio sin emparejamiento. Cero anuncios es inconcluyente (permisos, radio, modelo, distancia, rol emisor o filtro). No convertir intervalos a fiabilidad clínica. Cerrar ambas apps.

La emisión y recepción terminan por temporizador monotónico, por botón PARAR o al salir de la pantalla; la emisión no conectable además tiene límite del sistema. En algunos modelos no funcionan los anuncios o el escaneo con el filtro; no insistir si falla.

## Siguiente decisión

- Validar transporte BLE real en reloj y, separadamente, acceso HTTPS desde el reloj sin depender del Android. No enviar información médica.
- La puerta crítica sigue siendo el acceso legítimo a un receptor/SDK documentado específico para Instinct Go. Coincidencia de GATT y código de autorización no constituyen una lectura válida. No realizar pruebas contra el sensor clínico activo.
- Verificar la fuente de glucosa, sus fechas y calidad frente a equipo autorizado; insulina y carbohidratos requerirán su propia fuente documentada. No asumir que están en el sensor.
