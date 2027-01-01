# Instinct Go: EU model identification and Libre 3 relationship

## Evidence

- Instinct Go Glucose Sensor, catalogue reference `78954-01`, UDI-DI `05021791009039`; manufacturer Abbott Diabetes Care Ltd.
- DM Atlas reproduces EUDAMED records for this specific product: https://dm-atlas.fr/entreprise/adc-ltd-gb-mf-000029309/produit/instinct-go-glucose-sensor-05021791009039/mdr
- Its Basic UDI-DI, `5021791FLS0003E3`, groups FreeStyle Libre 3, FreeStyle Libre 3 Plus, Instinct and Instinct Go: https://dm-atlas.fr/entreprise/adc-ltd-gb-mf-000029309/basic-udi/freestyle-libre-3-continuous-glucose-monitoring-system-sensor-kit-freestyle-libre-3-plus-continuous-glucose-monitoring-system-sensor-kit-instinct-sensor-instinct-go-sensor--5021791fls0003e3
- Abbott's 24 September 2020 declaration for FreeStyle Libre 3 independently confirms the same Basic UDI-DI: https://freestyleserver.com/Payloads/IFU/2020/q3/CEDEC125_Rev-A.pdf

## Interpretation and boundaries

Shared regulatory family supports investigating technical commonalities, but does not prove identical hardware, firmware, BLE wire format, authentication, receiver binding, or approved compatibility. The earlier GATT observations and public-source comparisons remain separate evidence. No successful live glucose decoding has been demonstrated for this exact model. See RESEARCH_JUGGLUCO_ISSUE_522.md and DIRECT_GLUCOSE_NEXT_STEPS.md.

## Next research decision

Prioritize a model-specific comparison with publicly documented supported access paths and source code. Distinguish a sensor already enrolled with the official receiver from a fresh sensor. Do not assume interoperability from the family identifier; avoid undocumented activation or modification of clinical devices. Keep an unopened spare intact pending a defensible isolated test design. Preserve the existing clinical monitoring path and never use experimental values for treatment decisions.

No individual sensor serial number, lot, patient identifier or label image is included here.
