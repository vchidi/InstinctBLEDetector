# Direct glucose: next steps and success criteria
1 January 2027

## Triangulation
- Our earlier retired-sensor test matched seven reference GATT elements (structure only); one read was rejected for insufficient authorization. No glucose values were decoded.
- Juggluco maintainer considers Instinct Go similar to Libre 3 Plus but does not confirm interoperability: https://github.com/j-kaltes/Juggluco/issues/522#issuecomment-7766768454 .
- DiaBLE classifies Instinct as a distinct ProductType (10) in its Libre3 family and implements an Instinct subclass of Libre3. See https://github.com/gui-dos/DiaBLE/blob/main/DiaBLE/Libre3.swift and https://github.com/gui-dos/DiaBLE/commit/e943b489df68e08b9ca996878d9ad380ff3f6d60 . These are source-code classifications, not evidence of successful reception on the exact EU Instinct Go variant. Do not copy cryptographic material or assume compatibility.
- Abbott lists Instinct Go with MiniMed Go in Europe https://www.diabetescare.abbott/partnerships/integrations/sp-sp.html ; MiniMed identifies NFC as required for activation https://www.minimed.com/es-es/soporte/comprobar-compatibilidad-aplicaciones . No supported third-party direct data interface was established in this review.

## Staged decisions (no repeated Bluetooth-only APKs)
1. Record product name, non-unique REF/model and regional variant from outer packaging of an unused dedicated test sensor; keep it sealed. Do not publish serial, lot, UDI instance or QR data. Verify it is not needed for treatment.
2. Compare the exact product with documented support, source classifications and public release notes of Juggluco and DiaBLE. No external contact; no private endpoint use or authorization extraction. A classification match is not a supported receiver.
3. Identify a legitimate initialization and data-reception route for authorized isolated bench equipment. A spare unactivated clinical sensor is not a glucose simulator; do not insert it into a person or use an unverified activation routine. Do not run unauthorized takeover experiments on an active clinical sensor. If no compatible documented path is established, stop before activation.
4. Only with a legitimate data source and suitable isolated lab setup, accept timestamped glucose measurements with known units/quality/provenance; compare with independent authorized test references, track missing/duplicate/old samples and distinguish connection from valid measurement. Do not use any experimental output for treatment or dose decisions.
5. Port/validate authorized receiver on Wear OS. A phone may be needed once for NFC/setup, not for normal runtime. Compare standalone connectivity and recovery, then HTTPS caregiver transport using explicit stale-data handling.
6. Reassess battery and network when actual data-reception path exists.

Existing v6 framing/decoder contracts and v8 wearable transport tests remain useful scaffolding. InstinctGoDecoder correctly refuses unimplemented decoding; do not relax that check or map ciphertext to glucose. No APK revision is needed until a specific new test or supported interface is available.
