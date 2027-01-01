# Instinct Go: receiver evidence and remaining decision
Date: 1 January 2027. This note supplements earlier lab results, without modifying the medical app or transmitting anything to the sensor.

## Verified / not verified

| Topic | Evidence | Consequence |
|---|---|---|
| Product and region | Abbott partner list explicitly distinguishes European Instinct Go with MiniMed Go from Instinct with MiniMed 780G. [1] | Do not merge the two models or assume US firmware behavior. |
| NFC initialization | MiniMed Spain says NFC is needed to activate Instinct Go. [2] | Distinguish initial setup from routine BLE receipt. Not proof that watch NFC can initialize the sensor, nor that an independent receiver is supported. |
| Historical recovery | MiniMed Ireland help centre describes backfill of up to 15 days for the Instinct Go on reconnect with MiniMed Go. [3] Abbott document ART54080-001 rev C, p. 2, specifies five-minute storage for up to 15 days. [4] | Backfill for the official receiver is documented; independent receiver access and packet cadence remain unverified. The earlier simulation's 1-minute live cadence is still an assumption. |
| Existing Libre 3 sensor | Juggluco describes eligibility for some already activated Libre 3/3+ sensors, conditional on initial receiver/account context; other activation routes are not supported. [5] | New sensor not intrinsically required by this family of technology, but the same cannot be assumed for Instinct Go. |
| Wear OS | Juggluco supports direct watch reception on supported sensors after initial phone setup [6]. Android documents direct network access via Wi-Fi/LTE without a phone, depending on hardware. [7] | This supports the intended runtime architecture; does not establish exact sensor interoperability. |
| Supported models | Juggluco's current introductory help lists several CGM models including Libre 3/3+, but does not list Instinct Go. [8] | Treat compatibility as unverified, not supported. |
| Security scope | The supplied Spanish system technical guide MAPS 531331-017, printed pp. 36–37, describes security specifically for Simplera and the MiniMed Go application; it mentions BLE/NFC in general. | Do not attribute Simplera's exact implementation to Instinct Go or infer where its session secrets are stored. |
| Previous lab | Historical read attempt returned a GATT failure (see v6/v7 project notes). | Discovery and similarities do not establish authorized glucose receipt. No new physical test was performed. |
| Glucose vs insulin/carbs | MiniMed Spain describes glucose from CGM, dose data from InPen, and logging in MiniMed Go [9]. | Keep independent data sources; no evidence that insulin or meals are stored in the CGM itself. |

## Development implications

- Preserve direct sensor -> watch -> authenticated remote endpoint as the intended design. A compatible setup path may require a phone initially; routine phone-free operation is a separate requirement.
- A new sensor is not required for current research or software work. There is no documented basis to claim either that the active sensor can be migrated to an independent watch or that opening a new sensor would solve it.
- Seek a documented exact-model receiver integration, an SDK or approved test setup; the current research did not locate a public independent BLE receiver SDK for this model.
- Keep the existing clinical setup unchanged. Do not copy credentials, extract session secrets, attempt alternate activation or assume an encrypted message is a valid glucose measurement.
- Diagnostic exports through MiniMed Go's supplied support interface may help distinguish categories of connection/timeout/recovery problems. No real log was inspected here; logs may be binary, encrypted or contain personal/health information. The local script in diagnostics/ only reports coarse counts of mentions, not decrypted or parsed events. It must not be used to infer authentication keys or verify a glucose reading.
- No changes to the existing APK; the requested phase countdown already exists in the v7 passive lab sources. A future real test remains contingent on a legitimate receiver path.

## References

[1] https://www.diabetescare.abbott/partnerships/integrations/sp-sp.html
[2] https://www.minimed.com/es-es/soporte/comprobar-compatibilidad-aplicaciones
[3] https://www.minimed.com/en-ie/support/help-centre (MiniMed Go system, backfill question)
[4] https://freestyleserver.com/Payloads/IFU/2026/q2/ART54080-001_rev-C-web.pdf
[5] https://www.juggluco.nl/Juggluco/sensors/
[6] https://www.juggluco.nl/JugglucoWearOS/install/manual.html
[7] https://developer.android.com/training/wearables/data/network-communication
[8] https://www.juggluco.nl/Jugglucohelp/es/introhelp.html
[9] https://www.minimed.com/es-es/productos/sistema-minimed-go

## Local diagnostic helper
Run with Python 3, from diagnostics/:
```sh
python -m unittest -v
python summarize.py /path/to/private-export.zip
```
Only UTF-8 plaintext and bounded ZIP files with unencrypted text entries are supported. No raw lines, paths, filenames, patient data, timestamps, or matched values are emitted. No network or unpacking to disk. A category count records matching lines, not verified event counts; repeated messages and incidental matches are possible. Zero matches does not prove absence of an event. Binary/encrypted files are skipped, not analyzed. Inspect the aggregate before sharing; do not upload private source logs or credentials to a public repository. All six unit tests passed using fabricated text samples. Actual vendor log format remains unverified.
