import unittest
from simulator import (Reading, Receiver, SimulatedSensor, simulate, HISTORY_SLOTS)

class LabTests(unittest.TestCase):
    def test_denied(self):
        r = Receiver()
        self.assertFalse(r.accept(Reading(1, 123, 'live'), 1))
        self.assertEqual(r.state(1), 'NO_DATA')
        self.assertFalse(r.records or r.pending)

    def test_wrong_source_and_unit(self):
        r = Receiver(True)
        for item in (Reading(1, 123, 'live', synthetic=False),
                     Reading(1, 123, 'live', session='OTHER'),
                     Reading(1, 123, 'live', unit='mmol/L')):
            self.assertFalse(r.accept(item, 1))
        self.assertEqual(r.rejected, 3)

    def test_invalid_future_value_and_history_alignment(self):
        r = Receiver(True)
        for sample in (Reading(2, 123, 'live'), Reading(1, 999, 'live'),
                       Reading(1, 123, 'history'), Reading(0, 123, 'live'),
                       Reading(1, 123, 'unknown')):
            self.assertFalse(r.accept(sample, 1))
        self.assertFalse(r.records)

    def test_duplicate_and_conflict(self):
        r = Receiver(True)
        self.assertTrue(r.accept(Reading(5, 120, 'live'), 5))
        self.assertFalse(r.accept(Reading(5, 120, 'history'), 6))
        self.assertFalse(r.accept(Reading(5, 121, 'history'), 6))
        self.assertEqual(r.records[5].value, 120)
        self.assertEqual((r.duplicates, r.rejected), (1, 1))

    def test_history_never_becomes_live(self):
        r = Receiver(True)
        r.accept(Reading(5, 120, 'history'), 6)
        self.assertEqual(r.state(6), 'NO_DATA')
        r.accept(Reading(6, 121, 'live'), 6)
        r.accept(Reading(10, 123, 'history'), 10)
        self.assertEqual(r.state(10), 'STALE')
        self.assertEqual(r.latest_live.minute, 6)

    def test_late_live_cannot_roll_back(self):
        r = Receiver(True)
        r.accept(Reading(8, 120, 'live'), 8)
        r.accept(Reading(6, 121, 'live'), 9)
        self.assertEqual(r.latest_live.minute, 8)
        self.assertEqual(r.state(10), 'FRESH_SYNTHETIC')
        self.assertEqual(r.state(11), 'STALE')

    def test_delayed_delivery_not_fresh(self):
        r, peer = Receiver(True), Receiver(True)
        r.accept(Reading(1, 120, 'live'), 1)
        r.sync(peer, 10, internet=False)
        self.assertEqual(peer.state(10), 'NO_DATA')
        r.sync(peer, 10, internet=True)
        self.assertEqual(peer.state(10), 'STALE')

    def test_ack_loss_retry(self):
        r, peer = Receiver(True), Receiver(True)
        r.accept(Reading(1, 120, 'live'), 1)
        r.sync(peer, 1, True, lose_ack_for=1)
        self.assertEqual(len(r.pending), 1)
        r.sync(peer, 2, True)
        self.assertEqual(len(r.pending), 0)
        self.assertEqual((len(peer.records), peer.duplicates), (1, 1))

    def test_peer_denied(self):
        r, peer = Receiver(True), Receiver(False)
        r.accept(Reading(1, 120, 'live'), 1)
        r.sync(peer, 1, True)
        self.assertEqual(len(r.pending), 1)
        self.assertFalse(peer.records)

    def test_history_retention(self):
        sensor = SimulatedSensor()
        for minute in range(1, 15*24*60 + 6):
            sensor.tick(minute)
        self.assertEqual(len(sensor.history), HISTORY_SLOTS)
        self.assertEqual(min(sensor.history), 10)
        self.assertEqual(max(sensor.history), 21605)

    def test_24_hour_recovery(self):
        result = simulate()
        s = result['summary']
        self.assertEqual(s['live_received'], 1380)
        self.assertEqual(s['history_recovered'], 12)
        self.assertEqual(s['unrecoverable_minute_slots'], 48)
        self.assertEqual(s['unique_watch_records'], 1392)
        self.assertEqual(s['unique_caregiver_records'], 1392)
        self.assertEqual(s['watch_duplicates'], 12)
        self.assertEqual(s['caregiver_duplicates'], 1)
        self.assertEqual(s['queue_remaining'], 0)
        t = {x['minute']: x for x in result['timeline']}
        self.assertEqual(t[419]['watch_state'], 'STALE')
        self.assertEqual(t[420]['watch_state'], 'FRESH_SYNTHETIC')
        self.assertEqual(t[919]['watch_state'], 'FRESH_SYNTHETIC')
        self.assertEqual(t[919]['caregiver_state'], 'STALE')
        self.assertEqual(t[920]['caregiver_state'], 'FRESH_SYNTHETIC')

if __name__ == '__main__':
    unittest.main(verbosity=2)
