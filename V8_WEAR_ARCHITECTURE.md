# Instinct Go — Wear OS laboratory v8

20 December 2026. A separate experimental branch from v7, leaving v6/v7 phone APKs unchanged.

## Research and decision

Juggluco documents a working design for its supported sensors: initialization on Android,
synchronization of state, then a direct sensor-watch connection with the watch as sole receiver.
See https://www.juggluco.nl/Jugglucohelp/wearosinfo.html?lang=en and
https://www.juggluco.nl/JugglucoWearOS/intro/index.html.
That validates the *architectural concept*, not compatibility with Instinct Go.
It also reinforces the importance of a single owner of the actual sensor connection;
the lab never performs ownership transfer. No Juggluco source code is copied.

For future phone/watch synchronization, Android's recommended Wear OS Data Layer
requires matching package names and signing identities across paired Android devices.
It may route via cloud; it is not the path for a standalone watch to contact our own backend.
For the latter use authenticated HTTPS over available Wi-Fi/LTE, subject to watch hardware,
network availability and privacy requirements. Official references:
https://developer.android.com/training/wearables/data/overview
https://developer.android.com/training/wearables/data/network-communication
https://developer.android.com/training/wearables/data/sync

Abbott lists Instinct Go / MiniMed Go as an authorized integration in Spain,
separately from Libre 3 integrations:
https://www.diabetescare.abbott/partnerships/integrations/sp-sp.html
We found no public SDK or independent receiver authorization for this exact sensor.
The v6 characteristic read was rejected; don't treat shared GATT layout as evidence of readable data.

## Implemented

A standalone, separately installable Wear OS APK (module :wearlab, minSdk 30,
app ID com.lucyago.instinctwearlab). No Bluetooth, NFC, internet or health permissions.
The UI is labeled LAB / SIN GLUCOSA REAL. The simulated sensor emits only sequence-numbered
test messages, not glucose, every 3 s. A simulated remote mailbox is in the same process;
this is explicitly not a cloud connection.

LabFlow is an independent Java model:
- Accept monotonically ordered, non-future synthetic samples.
- Detect duplicates, out-of-order sequences and timestamp regressions.
- Hide the current sample after 12 s without fresh synthetic data (demo threshold, not a medical threshold).
- Keep a bounded in-memory FIFO outbox; report overflow losses.
- A simulated offline period retains pending messages.
- Simulated ACK loss retries without counting the same message twice at the remote peer.
- Stop/reset on leaving the screen. No background service, storage, notifications, or real sensor data.
- 33 deterministic checks: expiry boundary, missing information, recovery, retries, duplicate suppression,
  capacity, clocks and clean restart.

The watch UI allows start/stop, simulated signal loss, simulated network loss and a lost acknowledgment.
These are in-process exercises, not measurements of actual BLE, LTE, power or latency.

## Proposed real architecture, deliberately not yet enabled

1. Approved receiver adapter -> validated sample including clinical source, model and quality metadata,
   sample timestamp, reception timestamp, provenance and units. Do not invent a reading if not authorized.
2. Watch-local durable encrypted store and presentation -> explicit missing/old status,
   no use of historical values as current. Device monotonic time only valid locally within a boot;
   define UTC timestamps and trusted freshness policy for real cross-device transport.
3. Encrypted authenticated remote ingestion -> session-specific identifiers and idempotent message keys,
   durable outbox, server acknowledgment, bounded resource policy, explicit recovery gaps. Current
   test mailbox only models ordered delivery within one run; it is not a production protocol.
4. Caregiver client with access control, revocation, timestamps and explicit loss-of-data feedback.
5. Validation on authorized test equipment; confirm supported receiver and compare measurements
   against official clinical system. No experimental dose calculations or clinical alarms.

Gates: legitimate interface and credentials; real protocol verified; isolated lab hardware;
reliability, time/freshness, privacy, power and clinical suitability independently assessed.
Only then pursue real Wear OS receiver and real remote transport.

## Manufacturer request (draft, not sent)

MiniMed Spain publishes technical support 900 120 330 (option 1) and
diabetes.spain@medtronic.com:
https://www.minimed.com/es-es/centro-informacion-diabetes/contacto

Preguntas técnicas: ¿existe un SDK, API documentada o programa de integraciones para Instinct Go
en España? ¿Está previsto el uso directo con Wear OS/Apple Watch sin teléfono de por medio?
¿Hay posibilidad de probar con hardware o datos de desarrollo sin afectar al sensor clínico?
¿Existe autorización de lectura para recibir datos de glucosa, tendencia, fecha y calidad,
o una API oficial para un cuidador, con consentimiento? ¿Cómo se gestionan los receptores compatibles?

No personal details, credentials, or health data should accompany the initial request.
