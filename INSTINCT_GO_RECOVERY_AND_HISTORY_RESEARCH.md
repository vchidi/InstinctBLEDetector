# Receiver migration versus reconnect and historical glucose — 2027-01-01

## Model-specific public evidence

MiniMed Ireland explicitly identifies Instinct Go in its MiniMed Go support section. It documents the use of MiniMed Go on a compatible device for startup/scanning and says that the Instinct Go sensor can recover up to 15 days of stored measurements after the existing receiver returns within range. This is potentially important for future lab acceptance tests: newly received historical data must be distinguished from fresh readings. It is not evidence that a different receiver can read past data or that all records are exposed by BLE.
https://www.minimed.com/en-ie/support/help-centre

The US MiniMed Go support page for the Abbott Instinct variant documents pairing and new-sensor startup; it does not describe transferring an already running EU Instinct Go to a new phone.
https://www.minimed.com/en-us/support/product-support/sensors/instinct-sensor-minimed-go

MiniMed Spain confirms NFC startup and model-specific supported app requirements, but no public receiver-transfer interface was found.
https://www.minimed.com/es-es/soporte/comprobar-compatibilidad-aplicaciones

## Separate evidence that must not be extrapolated

MiniMed's US app migration documentation explicitly supports moving an already active **Simplera** sensor to MiniMed Go with preserved warmup and approximately 12 hours of recent data, but it does not establish a corresponding mechanism for Abbott Instinct Go. The associated account sign-in is also distinct from sensor enrollment, and the documentation warns that switching app sign-ins or temporarily unpairing can interrupt service. Do not execute this workflow on the active clinical phone.
https://www.minimed.com/en-us/support/product-support/minimed-go/app-switch/page-2

The Ireland App Manager is a restricted Android device that can run manufacturer-approved MiniMed apps and upload to CareLink using Wi-Fi or mobile data. It establishes an official non-personal-phone option in that market, not a direct wearable interface, API, or ability to move an already-started sensor. Spain availability for this use has not been confirmed. It is only an alternative to carrying a normal smartphone, not fulfillment of the watch-only goal.
https://www.minimed.com/en-ie/support/help-centre
https://www.minimed.com/en-gb/products/minimed-go-system

## Revised technical acceptance gate

- Known receiver reconnecting after signal loss is not receiver transfer, which is not first-time activation. Keep these cases separate.
- Validate a legitimate model-specific authorized receiver path before implementing direct acquisition.
- On a future authorized isolated lab source, verify measurement time vs receipt time, units and provenance. Recovering a history record must never make old glucose look current. Verify duplicate handling and ordered history recovery. The manufacturer-advertised maximum of 15 days is a capability limit, not a test result from this project, and not a guarantee of retrieved history for a detached or expired sensor.
- Keep existing monitoring and unopened test sensor untouched. No active scan, new APK, login migration, device modification, private endpoint use or outside contact has been performed.
- Model-specific official transfer of an already enrolled Instinct Go between different phones is still unverified. No new glucose-reading implementation or successful real glucose sample is claimed.

See RECEIVER_IDENTITY_STORAGE_RESEARCH.md for the location/identity hypotheses and V6_HISTORICAL_GATT_EVIDENCE_AUDIT.md for existing structural observations.
