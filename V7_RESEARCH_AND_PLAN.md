# Instinct Go: v7 passive countdown and research

19 December 2026. Branch based on v6 (7fbaa7026009031c9da94a2b047534b3ffd7cb1d). V6 remains available in its original laboratory branch.

## Evidence and interpretation

- MiniMed's Spain product page officially identifies Abbott as the manufacturer of Instinct Go, with 15-day wear. [MiniMed Spain](https://www.minimed.com/es-es/productos/sistema-minimed-go).
- Abbott explicitly lists the European Instinct Go / MiniMed Go integration. This is separate from the Libre 3 integrations in the same list. [Abbott partner integrations](https://www.diabetescare.abbott/partnerships/integrations/en.html).
- MiniMed's technical guide describes BLE reception by a linked compatible device, proprietary security and integrity checks, and remote monitoring through CareLink. [Technical guide, p. 7](https://www.minimed.com/content/dam/documents/en-us/MiniMed-Go-System-Technical-Guide.pdf#page=7).
- The historical lab report v6 presented read status 8 for the characteristic labeled status in the Libre 3 reference. In Android's characteristic-read context this is GATT_INSUFFICIENT_AUTHORIZATION, not a decoded sensor status nor a diagnosis of the connection. [Android BluetoothGatt](https://developer.android.com/reference/android/bluetooth/BluetoothGatt#GATT_INSUFFICIENT_AUTHORIZATION).
- Historical lab results establish an advertisement/service similarity; they do not demonstrate Instinct Go authentication or decrypted measurements. No verified sensor model, exact protocol or live glucose in this project.
- A zero count of compatible advertisements only means no observed matching advertised UUID in that scan. Android may filter some beacons with neverForLocation; retain this privacy setting. [Android permission guidance](https://developer.android.com/develop/connectivity/bluetooth/bt-permissions).

## Juggluco: primary engineering reference

[Source repository](https://github.com/j-kaltes/Juggluco), [supported sensors](https://www.juggluco.nl/Juggluco/sensors/), [Libre 3 documentation](https://www.juggluco.nl/Juggluco/libre3/), [Wear OS design](https://www.juggluco.nl/JugglucoWearOS/intro/index.html).

The project supports Libre 3 and direct sensor-to-Wear OS on supported hardware after setup. Its phone/watch synchronization design is a valuable precedent. Its documentation also differentiates sensor versions and receiver authorization requirements. No explicit supported Instinct Go integration for this project was found. Do not equate compatible BLE service layout with interoperability or copy authorization logic into an unverified medical device.

Reuse as architectural inspiration: lifecycle and permission handling, distinct model adapters, reconnection state machines, timestamp/freshness management, explicit unavailable status, phone/watch data ownership, bounded buffers and tests. Verify the license before incorporating source. No credential extraction, unauthorized access or experimental treatment decisions.

## Alternate supported pathway

MiniMed Go documentation describes remote viewing via CareLink Connect and reports through CareLink Personal. It requires the official receiver; it does not meet the direct-to-watch goal. A community report describes different cloud API behavior for Instinct Go, but it is not manufacturer integration documentation; do not use undocumented private endpoints as though authorized. [MiniMed Spain device compatibility](https://www.minimed.com/es-es/soporte/comprobar-compatibilidad-aplicaciones).

No publicly documented authorized Instinct Go raw BLE SDK for independent developers was located in this search. Ask MiniMed/Abbott about an integration program or test hardware, the regional variant and supported access to glucose, trends, timestamps and quality indicators. Consider supported data exports independently for glucose, InPen doses and logged meals. Do not contact a vendor on the user's behalf without explicit request.

## Version 7

- Separate installable application ID, retains original lab APK independently.
- Real 90-second advertisement scan only; no GATT, NFC, authorization, write, pairing or network.
- The visible countdown uses monotonic elapsed realtime; no negative seconds. Shared simulated GATT budget is not renewed per subphase.
- Abbreviated, clearly marked simulation: scan, wait, connect, discover services, wait for response. It never uses Bluetooth and produces no glucose.
- Cancel on demand or leaving foreground; discard late scan callbacks; no automatic retry.
- Anonymous scan report separates all devices and advertisements from reference-compatible candidates; report partial scans as partial.
- Distinct device objects held only in memory; no serial, MAC, raw payload or patient information in export.
- No permissions to connect to paired devices, use NFC or access Internet in the v7 manifest.
- Real GATT countdown integration is deferred until the lab conditions and legitimate receiver authorization are established; v6 remains historically preserved.
- Any clinical monitoring must continue through the official system. V7 is a diagnostic observation tool only.

## Next development gates

1. Verify pure-Java countdown and existing offline tests; compile the APK; exercise simulation in an Android test environment or later on a phone.
2. Seek supported integration and hardware pathways; no live experiment on an in-use or replacement sensor.
3. Build model-specific receiver only once authorization and the relevant interface are established. Require provenance, stale/missing data handling and comparison against authorized reference during appropriate laboratory validation.
4. Only then assess watch transport and secure remote sharing. No fabricated or unvalidated clinical values.
