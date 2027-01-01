# Direct receiver research — Juggluco issue 522
1 January 2027

A relevant public thread was located: https://github.com/j-kaltes/Juggluco/issues/522 . On 16 December 2026 Juggluco's author suggested that MiniMed Instinct Go resembles Libre 3 Plus and asked whether anyone had tried activating it with Juggluco. The author distinguished fresh activation from taking over a sensor already activated in MiniMed Go, noting that receiver authorization differs. Source: https://github.com/j-kaltes/Juggluco/issues/522#issuecomment-7766768454

This is a valuable lead, not a demonstration of compatibility, a validated glucose reading or a manufacturer-supported integration. The issue is open and there is no success report in that thread as of this review. A repository search for Instinct-related commits returned no matches. Abbott's official integration list names MiniMed Go as the authorized integration in Europe: https://www.diabetescare.abbott/partnerships/integrations/sp-sp.html .

## Priority decision
Put further advertisement-only versions and simulated transport work on hold. The critical question is whether an exact European Instinct Go can be supported as a legitimate independent receiver, starting with an authorized isolated test setup. Do not attempt to take over an active or replacement sensor used for treatment, obtain authorization material from private endpoints, or assume interoperability from a UUID or hardware resemblance.

The fastest meaningful next action is to ask the Juggluco maintainer whether any tests of this exact model successfully produced validated glucose measurements, whether implementation is planned, and whether a laboratory test pathway exists. In parallel ask MiniMed about support, developer access, approved test equipment and direct-to-watch plans. No message sent; do not include patient identifiers or credentials.

The glucose-specific acceptance milestone is reception of time-stamped values with known provenance and quality and comparison against a supported reference in an appropriate lab; never interpret an encrypted packet or raw GATT response as a glucose reading. The long-term goal remains independent Wear OS receiver and direct internet connection; the phone is not intended as runtime relay. Initial activation/setup may require a compatible NFC device, separately from autonomous runtime.
