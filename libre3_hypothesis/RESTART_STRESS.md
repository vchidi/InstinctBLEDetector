# Laboratorio v11 — persistencia ante reinicios

Complemento de la hipótesis Libre 3. Fecha: 2027-01-01. Solo datos inventados; no utiliza Bluetooth, NFC, dispositivos médicos, cuentas ni servicios externos. La autorización es una condición ficticia del simulador, no una implementación de autenticación de Instinct Go.

## Modelo

- Un receptor ficticio conserva las muestras y su estado de entrega en una única transacción SQLite (WAL y synchronous=FULL).
- El receptor remoto ficticio confirma después de guardar. Si se pierde esa confirmación, el reenvío es idempotente por sesión/minuto; un conflicto de valor conserva la cola y detiene el envío.
- Se preserva la fecha original y se distingue histórico de muestra en vivo; la antigüedad no se reinicia al recibir un dato atrasado.
- No se reaprovecha automáticamente el permiso simulado al reabrir la base.
- Este es un laboratorio Python local, no una aplicación Android/Wear OS ni una garantía de fiabilidad clínica. No hay cifrado de almacenamiento, comunicación real ni pruebas físicas de pérdida de alimentación.

## Resultado reproducible

```sh
cd libre3_hypothesis
python -m unittest -v
python durable_lab.py
```

18 pruebas unitarias superadas (11 anteriores + 7 nuevas). El escenario dura 24 h virtuales con una muestra ficticia por minuto. Internet cae durante 360 minutos; BLE se supone disponible todo el tiempo. Se simulan dos reaperturas del almacenamiento del reloj durante la caída y dos reaperturas adicionales (reloj y receptor remoto) al perder la primera confirmación después de restablecer Internet.

| Resultado | Valor |
|---|---:|
| Registros únicos en el reloj | 1440 |
| Registros únicos en el receptor remoto | 1440 |
| Máximo de registros en cola | 362 |
| Reaperturas de bases | 4 |
| Reenvíos duplicados reconocidos | 1 |
| Registros pendientes al final | 0 |
| Igualdad de registros | exacta |
| Vaciado de cola tras recuperar Internet | 6 minutos virtuales |

La duración de recuperación pertenece al modelo, con lotes de 64 entradas por minuto virtual, no es una medición de rendimiento. Los resultados detallados se guardan en restart_results.json.

## Próxima decisión técnica

Identificar una vía autorizada y documentada de recepción directa del modelo exacto del sensor por el reloj, antes de incorporar datos reales. El parentesco con Libre 3 es una hipótesis, no una prueba de interoperabilidad. En una eventual nueva APK experimental incluir un contador de segundos por fase, límites claros, cancelación, y diagnóstico exportable sin identificadores personales. No hace falta activar un sensor nuevo para continuar este laboratorio.
