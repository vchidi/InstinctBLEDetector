# Open receiver research checkpoint — 2027-01-01

## Public project status

- Juggluco issue search for "Instinct Go" returned open issue 522, with no demonstrated exact-model glucose reception: https://github.com/j-kaltes/Juggluco/issues/522 . The commit search for "Instinct" returned no matches in Juggluco. A search result is not proof of absence across all branches or future work.
- DiaBLE commit e943b489df68e08b9ca996878d9ad380ff3f6d60 defines the Instinct product type. The other matching commit 42d8c3741e26c763813ec48ae89ae898354864dc (15 May 2026) only renames the corresponding sensor type and its empty Libre3 subclass. It does not supply an Instinct-specific receiver implementation or show a successful measurement. https://github.com/gui-dos/DiaBLE/commit/42d8c3741e26c763813ec48ae89ae898354864dc
- xDrip issue search for "Instinct Go" returned no matches. Adjacent public discussions distinguish glucose acquired from a cloud feed from actual direct receiver operation.
- Juggluco documents both direct sensor-to-Wear OS and standalone watch-to-internet operation for supported devices. This confirms the end-to-end architecture is feasible for supported sensors; it requires initial phone scanning/setup and synchronization, and does not establish support for Instinct Go. The direct internet route may increase battery consumption. https://www.juggluco.nl/JugglucoWearOS/intro/index.html ; https://www.juggluco.nl/Juggluco/cmdline/watch/
- A separate reported cloud bridge for MiniMed Go / Instinct is not a direct sensor receiver; do not use unofficial private interfaces or copy session authorization. Not part of the watch-only design.

## Primary source gap

Abbott's Spanish exact-model document index https://www.diabetescare.abbott/support/instinct/es.html lists a distinct Instinct Go Sensor Product Insert and joint Instinct/Instinct Go User Support Information. The linked PDFs could not be opened from the research environment. The site explicitly states country/IP restrictions. Do not circumvent them. A user in Spain can voluntarily supply the public manufacturer manuals already available to them, without opening a sterile replacement or sharing individual label information.

The linked Abbott EU Data Act notice lists several FreeStyle sensor models but not Instinct Go explicitly. It describes access to sensor data via compatible services, not a way to export enrollment secrets or a direct receiver SDK. https://www.diabetescare.abbott/content/dam/adc/diabetescare/documents/Document-diabetescare.abbott-EU_Data_Act_Data_Notice.pdf . EU Regulation 2023/2854 includes data access rights subject to applicable limitations including safety and privacy; no legal or technical entitlement to security credentials is inferred. https://eur-lex.europa.eu/eli/reg/2023/2854/oj?locale=es

## Decision

Pause repeated searches unless new evidence becomes available. Highest-value pending evidence: the exact public EU Instinct Go product insert and support document, or a legitimate supported receiver integration/demo. No additional detection APK, synthetic transport demonstration, clinical receiver manipulation, cloud endpoint calls, or contacts. The architecture and current gating are unchanged; no real glucose measurement or model-specific authorization implementation has been achieved. Use a documented compatible isolated test pathway only if available, then independently validate time, units, provenance and quality.


## Update — October 2026 app IFU located (2027-01-01)

Source: MiniMed Go App User Guide, M084046C002DOC1_A_FINAL_WEB.pdf (MAPS ID 531195-088), listed by the Spanish official patient manual catalogue as “IFU Simplera Instinct Go OUS BUN 1”, model MMT-8600, publication date 2026-10-15. https://www.medtronic.com/content/dam/emanuals/diabetes/M084046C002DOC1_A_FINAL_WEB.pdf . Verified by opening the catalogue entry, exporting the public PDF and reading the English and Spanish editions. The Abbott sensor manuals supplied by the user have now been reviewed separately in EU_INSTINCT_GO_MANUAL_COMPARISON.md.

| Evidence | Printed Spanish pages | Technical implication / limit |
|---|---:|---|
| Instinct Go requires InPen already paired to enable CGM in MiniMed Go; missing InPen disables option to pair next Instinct Go | 163, 201 | Documented application prerequisite, not evidence that pen credentials participate in sensor cryptography or that this restriction applies to the sensor firmware itself. |
| App protects data with encryption, integrity checks and authentication, communicates with devices by BLE/NFC and with MiniMed via mobile data/Wi-Fi | 161–162 | Supports distinct local and network paths, not a description of enrollment protocol or keys or specific server dependence. |
| Uninstalling app removes local stored health/personal data; app communicates with paired devices only | 162, 171 | Local data exists, but neither storage of credentials nor ability to export or transfer them is established. Do not uninstall, unpair or alter the clinical device. |
| Documented CareLink synchronization uses Internet and can be disabled | 198 | Establishes report upload path; does not establish offline enrollment, ongoing offline usage requirements, or direct watch support. |
| Open-source notices and applicable source/object code available from the app | 202 | Read-only examination of the published notices is the next legitimate evidence source, not a promise to expose proprietary receiver code or keys. |
| Manual entry of carbohydrates, smart pen records of insulin | 187–189 | Treat these as separate data sources, not assumed sensor characteristics. |

**Next evidence checkpoint:** obtain the actual app version and, if visible in ordinary Help/About, the open-source software/licence notices from the clinical app without changing configuration, disconnecting, signing out, or accessing any secrets. An informational screenshot of the licence names is sufficient initially; redact any medical information, account or device identifiers. If notices do not identify a documented integration route, the direct receiver remains blocked on exact-model authorized protocol/availability. A new sensor alone does not solve this gating condition. The tested scanner remains a diagnostic only; no new APK or verified glucose values in this update.


## Installed app evidence — 2027-01-01

Read-only review of the normal iOS Help screens, without configuration changes:

- Product information: MiniMed Go 1.3.0 (build 331). Public App Store listing for the international/Spanish app is ID 6755320926: https://apps.apple.com/es/app/aplicaci%C3%B3n-minimed-go/id6755320926 . The international version history associates 1.3.0 with 21 October and documents Instinct Go support and general connectivity/reliability improvements: https://apps.apple.com/si/app/minimed-go-app/id6755320926?platform=watch . No inference about specific protocol changes.
- Attribution screen contains trademark notices for Bluetooth, Wi-Fi, Apple/iOS, Google/Android and Abbott. It does not expose a software dependency list or source code. The notices seen are insufficient to establish the existence or absence of any particular library.
- Bluetooth help page states that the official app expects Bluetooth and internet connectivity (mobile data or Wi-Fi). This is a general operating requirement, not proof of an internet-mediated sensor authentication step or of any particular credential storage location.
- About Apple Watch screen documents availability of the companion app for watchOS 10 or later; the screen does not indicate direct sensor pairing. MiniMed's published user guidance explicitly requires the watch to be within range of its mobile device for glucose/alerts and describes the mirror setting: https://resources.cloud.medtronic-diabetes.com/sites/prd/files/documents/2026-05/anvandarhandbok_minimed_go_app.pdf#page=19 ; https://www.minimed.com/en-us/important-safety-information . These documents do not demonstrate an independent receiver.
- The Help menu also has Diagnostic Logs and User Guides and Resources. Do not generate/upload diagnostic bundles or collect credentials, raw health records, account identifiers or device serials. If useful, inspect only the visible menu labels and publicly documented guide links.

**Decision:** the version and normal Help screens have now been reviewed. The source-code attribution route did not yield dependencies, and the official Apple Watch app does not meet the standalone requirement. The direct Wear OS receiver remains blocked on documented exact-model authorization/receiver availability. No new APK or verified glucose measurement. No personal identifiers or original screenshots added to repository.


## Diagnostic-export menu and technical guide — 2027-01-01

Normal iOS Help > Diagnostic Logs screen documents separate manual upload to the CareLink Personal audit log, periodic automatic upload, and local export for technical support. The local export is explicitly intended for troubleshooting. The screen does not disclose diagnostic format, content, crypto properties, or any transferable receiver authorization. No log was generated, collected, uploaded or published for this review; no settings changed. Do not treat this feature as an authorization or sensor-data API.

The in-app User Guides and Resources menu includes a separate System Technical Guide, as well as guides for Instinct Go, Simplera and InPen. The previously located Spanish catalogue's June 2026 technical guide entry (M062591C007DOC1_A_FINAL_WEB.pdf, MAPS ID 531331-017, created 2026-03-24, 148 pages) was retrieved and reviewed at https://www.medtronic.com/content/dam/emanuals/diabetes/M062591C007DOC1_A_FINAL_WEB.pdf . It covers Simplera, not Instinct Go. The BLE 4.2 and security descriptions in that guide cannot be attributed to Instinct Go. The exact newer guide linked by the installed app is still needed if it differs; request only its public URL or public PDF. Even the newer guide may not disclose the receiver integration/protocol.

No change to the direct watch receiver gate or clinical system.


## In-app system technical guide verified — 2027-01-01

The in-app Spanish technical PDF supplied by the user is byte-identical to the public June catalogue copy above (SHA-256 d4ba513725038da3d567db7440465eba25b84467d075a8628da5bbc0aae3277c). The guide describes only Simplera as its sensor and cannot establish Instinct Go protocol details. No further copy requested; this evidence gap is now resolved as a negative result.

Corroboration, limited to US product: FDA K253512 (https://www.accessdata.fda.gov/cdrh_docs/reviews/K253512.pdf) describes the US MiniMed Go app obtaining glucose directly from supported CGMs rather than from the cloud, with Wi-Fi used by the optional Android App Manager to transfer data to CareLink. US FDA listing for K233537 lists Libre 2, Libre 3 and Instinct together: https://www.accessdata.fda.gov/scrIpts/cdrh/cfdocs/cfRL/rl.cfm?lid=920999&lpcd=QLG . Neither source establishes EU Instinct Go model 78954-01 receiver enrollment, interoperability with Juggluco, use of identical authentication, or safe autonomous reception.

Stop requesting further copies of the same manuals. Preserve the active clinical system; no new sensor or build is justified without a documented new receiver integration path. No verified glucose measurements have been obtained directly.
