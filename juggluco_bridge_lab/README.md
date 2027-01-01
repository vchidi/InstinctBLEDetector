# v12 Juggluco Bridge LAB
A separate Android/Wear OS diagnostic app for the public local Juggluco broadcast (not a BLE driver).
It does not scan, connect, pair, activate, authenticate, modify, or read any sensor directly. It
does not display or store glucose values, identifiers or raw messages and has no BLE/NFC/Internet
permissions. The 180-second foreground test counts well-formed recent broadcasts, duplicates and
rejected inputs, with a monotonic countdown, cancel and stop on leaving the screen. On Android
14+ sender package is checked when available; absence of sender identity is counted as unverified.
The exported dynamic receiver can be spoofed, hence counts are only diagnostic; no authentication
or clinical validation is implied. No data are transmitted or logged. The app is experimental,
never for treatment, glucose alarms, or replacement of a medical monitor.

Protocol source: https://www.juggluco.nl/Juggluco/glucosebroadcast.html (glucodata.Minute, .mgdl int,
.Time long epoch ms, optional sender identity not part of the payload). The public interface is
documented on Android; actual availability with the Wear OS build is unverified. The app uses
the published application ID tk.glucodata for package visibility; other package variants not
detected. It requires Juggluco installed on the same device, so the app does not claim independent
standalone operation. It relies on Juggluco for routine reception, which itself can work directly
with supported sensors on Wear OS after setup on Android.

First physical test, only with a compatible supported Libre 3/3+ on appropriate lab equipment and
with the official monitoring setup unaffected: use the upstream Juggluco version and enable the
documented local Glucodata broadcast to com.lucyago.jugglucobridgelab, launch Bridge LAB and
listen for 180 s. Compare the receipt count with Juggluco in the same interval. A zero count
may indicate configuration, background execution or an unavailable watch broadcast, not sensor failure.
No test on an active Instinct Go is proposed. Instinct Go is not listed as supported by Juggluco;
this module will not add its receiver or solve its authorization. No vendor code copied.
Do not install experimental APKs on the device responsible for clinical monitoring.

Public refs: https://www.juggluco.nl/JugglucoWearOS/install/manual.html ;
https://developer.android.com/develop/background-work/background-tasks/broadcasts

CI compiles the separate module and runs deterministic BridgeGate tests with fictional inputs.
Physical installation and actual broadcasts are not yet verified.
