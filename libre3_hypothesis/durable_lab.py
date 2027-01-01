"""Synthetic-only SQLite queue and restart stress test. No BLE, network or patient data."""
from pathlib import Path
import sqlite3
import tempfile
import json
from simulator import Reading, SESSION, HISTORY_INTERVAL_MIN, STALE_AFTER_MIN, SimulatedSensor


class DurableLab:
    def __init__(self, path, *, allowed=False, forward=False):
        self.allowed = allowed
        self.forward = forward
        self.db = sqlite3.connect(path)
        self.db.execute('PRAGMA journal_mode=WAL')
        self.db.execute('PRAGMA synchronous=FULL')
        self.db.execute('''CREATE TABLE IF NOT EXISTS fictional_readings (
            session TEXT NOT NULL CHECK(session = 'SYNTHETIC-DEMO'),
            minute INTEGER NOT NULL CHECK(minute >= 1), value INTEGER NOT NULL CHECK(value BETWEEN 40 AND 500),
            kind TEXT NOT NULL CHECK(kind IN ('live','history')),
            acked INTEGER NOT NULL CHECK(acked IN (0,1)), PRIMARY KEY(session, minute))''')
        self.db.commit()
        self.duplicates = 0
        self.rejected = 0

    def close(self):
        self.db.close()

    def accept(self, r, now):
        if not (self.allowed and isinstance(r, Reading) and r.synthetic is True
                and r.session == SESSION and r.unit == 'mg/dL'
                and type(r.minute) is int and 1 <= r.minute <= now
                and type(r.value) is int and 40 <= r.value <= 500
                and r.kind in ('live', 'history')
                and (r.kind != 'history' or r.minute % HISTORY_INTERVAL_MIN == 0)):
            self.rejected += 1
            return 'rejected'
        with self.db:
            # Atomically insert the sample and its delivery state. A conflict never overwrites it.
            cur = self.db.execute('INSERT OR IGNORE INTO fictional_readings VALUES (?,?,?,?,?)',
                                  (SESSION, r.minute, r.value, r.kind, int(not self.forward)))
            if cur.rowcount:
                return 'accepted'
            prior = self.db.execute('SELECT value FROM fictional_readings WHERE session=? AND minute=?',
                                    (SESSION, r.minute)).fetchone()
            if prior and prior[0] == r.value:
                self.duplicates += 1
                return 'duplicate'
            self.rejected += 1
            return 'conflict'

    def pending(self):
        return self.db.execute('SELECT count(*) FROM fictional_readings WHERE acked=0').fetchone()[0]

    def count(self):
        return self.db.execute('SELECT count(*) FROM fictional_readings').fetchone()[0]

    def rows(self):
        return self.db.execute('SELECT session,minute,value,kind FROM fictional_readings ORDER BY minute').fetchall()

    def state(self, now):
        if not self.allowed:
            return 'NO_DATA'
        last = self.db.execute("SELECT MAX(minute) FROM fictional_readings WHERE kind='live'").fetchone()[0]
        if last is None:
            return 'NO_DATA'
        if not 0 <= now - last < STALE_AFTER_MIN:
            return 'STALE'
        return 'FRESH_SYNTHETIC'

    def sync(self, peer, now, internet, *, batch=64, stop_after_peer_commit=False):
        """Simulated commit-before-ACK. A process stop before local ACK leaves queued data."""
        if not (self.allowed and self.forward and internet):
            return 0
        if not 1 <= batch <= 1024:
            raise ValueError('invalid synthetic batch size')
        rows = self.db.execute('SELECT minute,value,kind FROM fictional_readings WHERE acked=0 ORDER BY minute LIMIT ?', (batch,)).fetchall()
        delivered = 0
        for minute, value, kind in rows:
            status = peer.accept(Reading(minute, value, kind), now)
            if status not in ('accepted', 'duplicate'):
                break  # no ACK on conflict, preserve backlog
            if stop_after_peer_commit:
                break  # model abrupt stop after durable peer write, before sender ACK
            with self.db:
                self.db.execute('UPDATE fictional_readings SET acked=1 WHERE session=? AND minute=?', (SESSION, minute))
            delivered += 1
        return delivered


def run_restart_stress(root):
    root = Path(root)
    watch_path, peer_path = root / 'watch.sqlite3', root / 'caregiver.sqlite3'
    sensor = SimulatedSensor()
    watch = DurableLab(watch_path, allowed=True, forward=True)
    peer = DurableLab(peer_path, allowed=True)
    timeline = []
    recovered_at = None
    max_pending = 0
    restarts = 0
    duplicates_after_restart = 0
    try:
        for minute in range(1, 1441):
            internet = not 480 <= minute < 840
            if minute in (600, 720):
                before = watch.pending()
                watch.close()
                watch = DurableLab(watch_path, allowed=True, forward=True)
                assert watch.pending() == before
                restarts += 1
            assert watch.accept(sensor.tick(minute), minute) == 'accepted'
            max_pending = max(max_pending, watch.pending())
            if minute == 840:
                # Peer stores first record but its acknowledgment never reaches watch.
                watch.sync(peer, minute, internet, stop_after_peer_commit=True)
                watch.close(); peer.close()
                watch = DurableLab(watch_path, allowed=True, forward=True)
                peer = DurableLab(peer_path, allowed=True)
                restarts += 2
            else:
                watch.sync(peer, minute, internet)
            if minute >= 840 and recovered_at is None and watch.pending() == 0:
                recovered_at = minute
            if minute in (479, 480, 600, 720, 839, 840, 841, 846, 847, 1440):
                timeline.append({'minute': minute, 'internet': internet, 'pending': watch.pending(),
                                 'watch': watch.state(minute), 'caregiver': peer.state(minute)})
        duplicates_after_restart = peer.duplicates
        return {'mode':'SYNTHETIC_ONLY_NO_REAL_RECEIVER', 'virtual_minutes':1440,
                'internet_outage_minutes':360, 'database_reopens':restarts,
                'max_pending':max_pending, 'backlog_cleared_virtual_minute':recovered_at,
                'recovery_virtual_minutes_after_link':None if recovered_at is None else recovered_at-840,
                'watch_unique':watch.count(), 'caregiver_unique':peer.count(),
                'exact_record_equality':watch.rows()==peer.rows(),
                'pending_end':watch.pending(), 'peer_retries_detected':duplicates_after_restart,
                'timeline':timeline}
    finally:
        watch.close(); peer.close()


if __name__ == '__main__':
    with tempfile.TemporaryDirectory() as root:
        print(json.dumps(run_restart_stress(root), indent=2))
