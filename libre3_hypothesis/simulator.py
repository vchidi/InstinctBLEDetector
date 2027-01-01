"""Offline, fictional Libre 3-like behaviour model; not a CGM protocol or clinical tool."""
from dataclasses import dataclass
import json
from math import sin

LIVE_INTERVAL_MIN = 1  # Libre 3 Plus behaviour assumed for this experiment
HISTORY_INTERVAL_MIN = 5  # Instinct Go published storage cadence
HISTORY_SLOTS = 15 * 24 * 60 // HISTORY_INTERVAL_MIN
STALE_AFTER_MIN = 3  # arbitrary lab display policy, NOT a clinical recommendation
SESSION = 'SYNTHETIC-DEMO'

@dataclass(frozen=True)
class Reading:
    minute: int
    value: int
    kind: str  # live or history; fictional schema, not a radio packet
    session: str = SESSION
    unit: str = 'mg/dL'
    synthetic: bool = True


def fictional_value(minute):
    return round(125 + 28 * sin(minute / 47) + 10 * sin(minute / 13))


class SimulatedSensor:
    def __init__(self):
        self.history = {}

    def tick(self, minute):
        if minute < 1:
            raise ValueError('virtual time starts at minute 1')
        value = fictional_value(minute)
        if minute % HISTORY_INTERVAL_MIN == 0:
            self.history[minute] = Reading(minute, value, 'history')
            while len(self.history) > HISTORY_SLOTS:
                del self.history[next(iter(self.history))]
        return Reading(minute, value, 'live')

    def backfill(self, after, before):
        return [r for t, r in self.history.items() if after < t < before]


class Receiver:
    """The only interface accepts synthetic records, never actual device traffic."""
    def __init__(self, lab_allowed=False):
        self.lab_allowed = lab_allowed
        self.records = {}
        self.latest_live = None
        self.duplicates = 0
        self.rejected = 0
        self.pending = {}

    def accept(self, reading, now):
        valid = (self.lab_allowed and isinstance(reading, Reading)
                 and reading.synthetic is True and reading.session == SESSION
                 and reading.unit == 'mg/dL' and type(reading.minute) is int
                 and 1 <= reading.minute <= now and type(reading.value) is int
                 and 40 <= reading.value <= 500
                 and reading.kind in ('live', 'history')
                 and (reading.kind != 'history' or reading.minute % HISTORY_INTERVAL_MIN == 0))
        if not valid:
            self.rejected += 1
            return False
        prior = self.records.get(reading.minute)
        if prior is not None:
            if prior.value != reading.value:
                self.rejected += 1  # conflict: no overwrite or fabrication
                return False
            self.duplicates += 1
            return False  # a late repeat cannot become current
        self.records[reading.minute] = reading
        self.pending[reading.minute] = reading
        if reading.kind == 'live' and (self.latest_live is None or reading.minute > self.latest_live.minute):
            self.latest_live = reading
        return True

    def state(self, now):
        if self.latest_live is None:
            return 'NO_DATA'
        age = now - self.latest_live.minute
        return 'FRESH_SYNTHETIC' if 0 <= age < STALE_AFTER_MIN else 'STALE'

    def sync(self, peer, now, internet, lose_ack_for=None):
        if not internet:
            return
        for key in sorted(self.pending):
            reading = self.pending[key]
            # peer accepts idempotently; rejected/conflicting records cannot be acknowledged.
            accepted = peer.accept(reading, now)
            trusted_duplicate = peer.records.get(key) == reading
            if (accepted or trusted_duplicate) and key != lose_ack_for:
                del self.pending[key]


def simulate():
    """24h virtual time, independent BLE/network faults. No hardware/network IO."""
    sensor = SimulatedSensor()
    watch = Receiver(lab_allowed=True)
    caregiver = Receiver(lab_allowed=True)
    last_connected = None
    summary = {'watch_stale_minutes': 0, 'caregiver_stale_minutes': 0,
               'max_queued': 0, 'history_recovered': 0, 'ack_loss_injected': 0}
    timeline = []
    for minute in range(1, 1441):
        reading = sensor.tick(minute)
        bluetooth = not 360 <= minute < 420
        internet = not 800 <= minute < 920
        if bluetooth:
            if last_connected is not None and minute - last_connected > LIVE_INTERVAL_MIN:
                recovered = sensor.backfill(last_connected, minute)
                for item in recovered:
                    summary['history_recovered'] += watch.accept(item, minute)
                # Deliberately replay history to exercise deduplication.
                for item in recovered:
                    watch.accept(item, minute)
            watch.accept(reading, minute)
            last_connected = minute
        summary['max_queued'] = max(summary['max_queued'], len(watch.pending))
        lose_ack_for = minute if minute == 1000 else None
        watch.sync(caregiver, minute, internet, lose_ack_for)
        if lose_ack_for is not None:
            summary['ack_loss_injected'] += 1
        ws, cs = watch.state(minute), caregiver.state(minute)
        summary['watch_stale_minutes'] += ws == 'STALE'
        summary['caregiver_stale_minutes'] += cs == 'STALE'
        if minute in (359, 360, 362, 419, 420, 799, 800, 802, 919, 920, 1000, 1001, 1440):
            timeline.append({'minute': minute, 'bluetooth': bluetooth, 'internet': internet,
                             'watch_state': ws, 'caregiver_state': cs, 'queue': len(watch.pending)})
    summary.update({'virtual_minutes': 1440, 'live_expected': 1440,
                    'live_received': sum(r.kind == 'live' for r in watch.records.values()),
                    'unique_watch_records': len(watch.records),
                    'unique_caregiver_records': len(caregiver.records),
                    'unrecoverable_minute_slots': 1440 - len(watch.records),
                    'watch_duplicates': watch.duplicates, 'caregiver_duplicates': caregiver.duplicates,
                    'queue_remaining': len(watch.pending), 'history_slots_capacity': HISTORY_SLOTS,
                    'rejected_records': watch.rejected + caregiver.rejected})
    return {'mode': 'SIMULATION_ONLY_NO_REAL_GLUCOSE', 'summary': summary, 'timeline': timeline}


if __name__ == '__main__':
    print(json.dumps(simulate(), indent=2))
