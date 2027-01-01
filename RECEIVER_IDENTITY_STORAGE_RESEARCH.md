# Receiver identity and authorization storage — research notes (2027-01-01)

## Keep the mechanisms separate

- Account identity: a persistent account identifier, possibly used during initial sensor enrollment. Not necessarily secret, and not necessarily the same value as the login name.
- Receiver / enrollment binding: a relationship recognized by the sensor. The system-level technical guide describes recognition of a linked receiver and proprietary security, but does not publish its representation or storage.
- Session authentication and integrity: cryptographic keys/certificates or session data may be distinct from an identifier. A valid account identifier alone does not establish a valid BLE session.
- Bluetooth OS pairing and application/cloud login are separate mechanisms; the exact relationship for EU Instinct Go is unverified.

## Evidence and uncertainty by location

1. Sensor: linked receiver recognition documented in the MiniMed Go technical guide. Whether a receiver identifier, fingerprint, or key is stored, and its location/format, are unknown.
2. Mobile device (app data or OS protected storage): a plausible location for local enrollment state and connection credentials. Apple documents protected keychain storage generally, but no evidence identifies the relevant MiniMed Go data structure or confirms its use of a particular keychain item. European MiniMed Go app manual documents local medical and personal data and warns that device OS modification can prevent app operation; that manual version discusses Simplera, so do not equate its internals with Instinct Go. Do not modify the active clinical phone.
3. CareLink / MiniMed backend: official documentation confirms account continuity, clinical data synchronization and sharing. US support notes that a move between devices may require signing in again; this does not establish transfer of sensor enrollment or receiver identity. The Juggluco maintainer's comment on issue 522 specifically hypothesizes a server-related receiver identifier for Instinct Go; it is a hypothesis, not a confirmed field, public API, or successful integration.
4. NFC activation: MiniMed Spain confirms NFC is required for activation, but does not publish state/authorization content. NFC is an interface, not proof of any particular persistent storage. Do not run undocumented NFC operations on clinical sensors.
5. Official data export: CareLink reports contain medical data, not a demonstrated receiver enrollment credential. MiniMed's privacy notice describes collection of identifiers and access/portability avenues. These do not imply disclosure of security secrets or guarantee any identifier is the one needed for sensor enrollment.

## Research decision

Continue with publicly documented account/device metadata, official migration/recovery instructions and supported interoperability. A useful discriminating observation would be documented continuity of the *same* activated sensor after a supported receiver migration or app reinstall, without assuming that account login by itself makes a new receiver authorized. Seek documentation, not a live experiment on the clinical device. User prefers no external contacts, so no support requests or messages sent. Do not access private endpoints, extract tokens/keys from protected storage, or change clinical receiver binding. Keep account/device identifiers and patient data out of public repository. No need to open a spare or change the current phone now. If a documented eligible access route is found, evaluate authorized isolated nonclinical tests, with independently validated measurements.

## Sources
- https://www.juggluco.nl/Juggluco/libre3/
- https://www.juggluco.nl/Juggluco/faq.html (FAQ 019: activation identity continuity for Libre 3)
- https://github.com/j-kaltes/Juggluco/issues/522#issuecomment-7766768454
- https://www.minimed.com/content/dam/documents/en-us/MiniMed-Go-System-Technical-Guide.pdf
- https://www.minimed.com/es-es/soporte/comprobar-compatibilidad-aplicaciones
- https://support.apple.com/es-es/guide/security/secb0694df1a/web
- https://resources.cloud.medtronic-diabetes.com/sites/prd/files/documents/2026-05/anvandarhandbok_minimed_go_app.pdf
- https://www.minimed.com/en-us/support/product-support/minimed-go/sharing-your-data
- https://www.minimed.com/es-es/aviso-privacidad
