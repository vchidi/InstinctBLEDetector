# v6 historical GATT evidence audit — 2027-01-01

## Scope and evidence quality

Three original screenshots of the v6 report were re-read offline. The photographs show a detached sensor alongside the Android phone. The report itself explicitly leaves device identity unconfirmed: this is evidence for a compatible candidate in the retired-sensor test, not independently verified proof of the exact catalogue number. No new sensor interaction was performed. No individual identifiers, health records or screenshots are published here.

## Direct observations (not a protocol implementation)

- One compatible candidate; 23 compatible advertisements, all marked connectable.
- GATT connection succeeded (reported status 0, 622 ms); discovery completed in 1,695 ms with 15 characteristics.
- Visible services include Generic Access, Generic Attribute, Device Information and two vendor-specific services. The Bluetooth SIG standardized CGM service (0x181F) is not visible in these screenshots; we cannot rule out conditional/undisplayed services or generalize across firmware states.
- The application labels the candidate's characteristics using the Libre 3 reference. The entries labeled current glucose, historical glucose, clinical data, event log and factory data have property 0x10 (notification support, not the read property). These names are inferred from the reference; they do not prove that the candidate emits these kinds of data, that the payload schema is identical, or that a receiver is entitled to receive them.
- The earlier state-characteristic read returned status 8 after 77 ms. Android documents 8 for insufficient authorization in this operation context; it is not evidence that the radio link failed. Do not equate read status with disconnect status.
- The seven-element fingerprint check passed. It proves structural resemblance only.
- No authenticated session or validated glucose sample was observed. No insulin or carbohydrate data were obtained.

## Implication

A generic direct-read CGM client is not a demonstrated route for this candidate. The existing evidence is compatible with a vendor-specific notification interface that requires authorization. The US MiniMed Go technical guide likewise describes receiver linking and proprietary security (system-level evidence, not proof of the exact EU sensor implementation). Abbott's Spanish authorized integrations list MiniMed Go for Instinct Go. A current check of Juggluco issue 522 found only the existing 16 December maintainer comment: it distinguishes a new sensor from a previously activated sensor, but does not document validated Instinct Go access. Juggluco's current public supported-sensor documentation describes Libre 3 and 3 Plus and their account-link constraints; it does not establish support for this variant.

## Decision and acceptance criteria

Prioritize a legitimate supported receiver integration for an already activated sensor. No new detection APK, no repeated physical scans, no attempt to switch the active clinical receiver, and keep the unopened spare intact. A new sensor would remove only the known prior-link variable; it still needs valid initialization and data access. If an authorized, model-specific isolated test path becomes available, the next milestone is a genuine timestamped glucose measurement with recognized units, origin and quality, independently compared against an appropriate reference. Separate observable transport success from actual glucose reception. No clinical use of experimental output. No contacts or private credential retrieval are part of this research.

Sources:
- https://developer.android.com/reference/android/bluetooth/BluetoothGatt
- https://developer.android.com/reference/android/bluetooth/BluetoothGattCharacteristic
- https://www.bluetooth.com/wp-content/uploads/Files/Specification/HTML/Assigned_Numbers/out/en/index-en.html
- https://www.minimed.com/content/dam/documents/en-us/MiniMed-Go-System-Technical-Guide.pdf
- https://www.diabetescare.abbott/partnerships/integrations/sp-sp.html
- https://www.juggluco.nl/Juggluco/sensors/
- https://github.com/j-kaltes/Juggluco/issues/522

Related: DIRECT_GLUCOSE_NEXT_STEPS.md, INSTINCT_GO_EU_MODEL_RESEARCH.md.
