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
