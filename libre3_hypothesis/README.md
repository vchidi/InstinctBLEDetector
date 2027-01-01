# v11 — Libre 3 behaviour hypothesis: isolated offline simulation

2027-01-01. Run on a desktop with Python 3 (standard library only):

```sh
cd libre3_hypothesis
python -m unittest -v
python simulator.py
```

## Evidence and assumptions

| Aspect | Basis | Model implemented |
|---|---|---|
| Live reading interval | Libre 3 Plus public Abbott FAQ, https://www.freestyle.abbott/en-ca/support/how-often-does-the-freestyle-libre-3-system-measure-my-glucose.html | 1 min, intentionally an assumption for exact EU Instinct Go receiver behaviour |
| Historical storage | Instinct Go user support ART54080-001 rev C, https://freestyleserver.com/Payloads/IFU/2026/q2/ART54080-001_rev-C-web.pdf | 5 min, up to 15 days (nominal 4,320 slots; no warmup or sensor-end policy modelled) |
| History reception by Bluetooth | Juggluco describes this for supported Libre 3/3+ sensors: https://www.juggluco.nl/Jugglucohelp/sensorhelp.html | Assume the simulated source can deliver these history records after connection returns; not a verified Instinct Go capability or packet format |
| Receiver authorization | Earlier physical GATT test did not authorize a glucose read | Explicit synthetic-only allow/deny gate; no actual authentication, enrollment, keys, NFC, BLE, medical devices, network or real patient records |
| Presentation freshness | Lab choice only | 3 virtual minutes; not a clinical cutoff or alert |
| Cloud | Fictional in-process receiver, no HTTP/network | queue, idempotent retry, original measurement time |

The fictional schema and deterministic glucose-looking values are invented test fixtures, not a reconstruction of actual encrypted payloads. The simulated sensor ticks through a virtual 24h with one artificial 60-minute BLE outage and a separate 120-minute network outage. It does not simulate authentication cryptography, radio timing, battery, latency, fitting sensor calibration, warm-up, or vendor-specific algorithms. The model tests transport behavior only and **must not be used for treatment, dosing, safety alerts or real monitoring**.

## Result (executed on 2027-01-01)

11 unit tests passed. See `results.json` for the deterministic run. Of 1,440 notional minute readings, 1,380 arrive live; 12 of the 60 missed minutes are recovered as five-minute history, and 48 remain unobserved (no guessing/interpolation). The caregiver mailbox eventually has the same 1,392 unique records as the watch. During the independent internet outage the watch keeps receiving synthetic records, while the caregiver state becomes stale. 120 pending points plus the next live point are delivered after simulated reconnection; no duplicates are retained. The model rejects wrong source, unit, future time, invalid history cadence and conflicting values; an old history value never becomes current. The retention test covers the 4,320-slot nominal capacity.

The one lost acknowledgment at minute 1,000 was retried and recognized as a duplicate. The in-memory simulated backlog is not a production durable store. No real sensor or physical watch was touched, no APK was built, and no new claims of interoperability are made.

## Consequence for next real implementation

Keep current and historical measurements distinct; retain timestamps, provenance and quality state; never fill unavailable minutes with fabricated data. Preserve an explicit stale/no-data state when reception or caregiver delivery is interrupted. These tests are complementary to v8/v9 rather than an alternate receiver protocol. A legitimate, documented exact-model receiver integration plus independent validation is still required before connection or clinical use. At the next justified APK build implement the user's phase countdown, separate from data validity.
