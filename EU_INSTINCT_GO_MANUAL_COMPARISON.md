# Exact EU Instinct Go manuals and Libre 3 Plus comparison

Reviewed 2027-01-01. The two official Abbott documents supplied by the user were read in the Spanish and English sections; their public URL references are below. No individual device or patient data were used.

## Primary sources
- Instinct Go Product Insert, ART53177-003 Rev A 11/25: https://freestyleserver.com/Payloads/IFU/2026/q2/ART53177-003_rev-A-web.pdf (PDF pages 1–2).
- Instinct / Instinct Go User Support Information, ART54080-001 Rev C 02/26: https://freestyleserver.com/Payloads/IFU/2026/q2/ART54080-001_rev-C-web.pdf (Spanish PDF page 4; English PDF page 2).
- Abbott FreeStyle Libre 3 / Libre 3 Plus User Manual, ART48560-201 Rev A, sensor specifications: https://freestyleserver.com/Payloads/IFU/2025/q3/ART48560-201_rev-A.pdf#page=52 (European/UK documentation).

## Manufacturer specifications

| Specification | Instinct Go | Libre 3 Plus |
|---|---|---|
| Measurement principle | Electrochemical amperometry | Same |
| Specified measurement range | 2.2–27.8 mmol/L (40–500 mg/dL) | 2.2–27.8 mmol/L |
| Size | 21 mm diameter × 2.9 mm high | Same |
| Weight | 1 g | Same |
| Battery type | Single silver oxide cell | Same |
| Rated sensor life | Up to 15 days | Up to 15 days |
| History cadence and storage | Five-minute records, up to 15 days | Same |
| Radio | BLE 2.402–2.480 GHz, GFSK, 4.6 dBm EIRP | Same |
| Operating temperature | 10–45 °C | Same |
| Storage temperature (sensor kit/applicator) | 2–28 °C | Same published range |
| Relative humidity | 10–90%, noncondensing | Same |
| Ingress protection | IP27 | Same |

This is direct manufacturer-document evidence for very close published specifications, in addition to the regulatory grouping and earlier GATT fingerprint. It does NOT prove identical integrated circuits, firmware, protocol semantics, cryptographic interoperability, or reader entitlement. Region-specific specifications may differ; do not compare a US manual as though it were the same version.

## History acceptance
15 × 24 × 60 / 5 = 4,320 nominal five-minute time slots over a complete 15-day interval. This is a calculation, not an observed record count: warmup, missing measurements, clock boundaries and sensor state can reduce coverage. A historical sample cadence is not proof of the real-time BLE update cadence. Treat live and historic measurements separately, preserve measurement timestamp versus arrival, do not treat an old sample as current, and never manufacture missing values. Report out-of-range indications distinctly; a physiological or specified measurement range is not evidence that decoded data is authentic.

## What the sources do not publish
Product insert specifies authorized systems and refers readers to the compatible receiver's manual. Neither document provides receiver binding data layout, authentication identifiers, an export mechanism, session security material, a public BLE protocol/SDK, or transfer instructions for an already active Instinct Go. The insert also cites the radio conformity declaration at https://www.diabetescare.abbott/doc; the declaration page could not be opened in this environment.

## Decision
The requested manuals are now reviewed; the previous prospective-document gap is closed. Libre 3 Plus remains the strongest public architectural reference. The remaining unknown is legitimate model-specific receiver compatibility and authorization. Neither a live clinical receiver change nor an unverified activation of a spare is justified by specification similarity. No new APK, real sensor interaction or validated glucose reception occurred. Preserve current monitoring and keep the spare sealed; continue only with an authorized documented isolated access path. No external contact was made.
