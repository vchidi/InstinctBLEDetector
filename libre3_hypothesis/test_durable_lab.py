import tempfile
import unittest
from pathlib import Path
from simulator import Reading
from durable_lab import DurableLab, run_restart_stress

class DurableLabTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.path = Path(self.tmp.name)
        self.watch = DurableLab(self.path/'watch.db', allowed=True, forward=True)
        self.peer = DurableLab(self.path/'peer.db', allowed=True)

    def tearDown(self):
        self.watch.close(); self.peer.close(); self.tmp.cleanup()

    def restart_watch(self):
        self.watch.close()
        self.watch = DurableLab(self.path/'watch.db', allowed=True, forward=True)

    def test_persistence_offline(self):
        for minute in range(1, 21):
            self.assertEqual(self.watch.accept(Reading(minute, 120, 'live'), minute), 'accepted')
        self.assertEqual(self.watch.sync(self.peer, 20, False), 0)
        self.restart_watch()
        self.assertEqual(self.watch.pending(), 20)
        self.assertEqual(self.watch.sync(self.peer, 21, True, batch=5), 5)
        self.restart_watch()
        self.assertEqual(self.watch.pending(), 15)
        self.watch.sync(self.peer, 21, True)
        self.assertEqual(self.watch.rows(), self.peer.rows())
        self.assertEqual(self.watch.pending(), 0)

    def test_commit_before_ack_restart(self):
        self.watch.accept(Reading(1, 120, 'live'), 1)
        self.assertEqual(self.watch.sync(self.peer, 1, True, stop_after_peer_commit=True), 0)
        self.assertEqual(self.peer.count(), 1)
        self.restart_watch()
        self.peer.close(); self.peer = DurableLab(self.path/'peer.db', allowed=True)
        self.assertEqual(self.watch.pending(), 1)
        self.assertEqual(self.watch.sync(self.peer, 2, True), 1)
        self.assertEqual((self.peer.count(), self.peer.duplicates), (1, 1))
        self.assertEqual(self.watch.pending(), 0)

    def test_conflict_retains_backlog(self):
        self.watch.accept(Reading(1, 120, 'live'), 1)
        self.peer.accept(Reading(1, 121, 'live'), 1)
        self.assertEqual(self.watch.sync(self.peer, 1, True), 0)
        self.restart_watch()
        self.assertEqual(self.watch.pending(), 1)
        self.assertNotEqual(self.watch.rows(), self.peer.rows())

    def test_stale_after_restart_and_clock_regression(self):
        self.watch.accept(Reading(5, 120, 'live'), 5)
        self.restart_watch()
        self.assertEqual(self.watch.state(4), 'STALE')
        self.assertEqual(self.watch.state(8), 'STALE')
        self.assertEqual(self.watch.state(6), 'FRESH_SYNTHETIC')
        self.watch.accept(Reading(10, 124, 'history'), 10)
        self.assertEqual(self.watch.state(10), 'STALE')

    def test_reject_real_like_data(self):
        self.assertEqual(self.watch.accept(Reading(1, 120, 'live', synthetic=False), 1), 'rejected')
        self.assertEqual(self.watch.count(), 0)
        self.assertEqual(self.watch.pending(), 0)

    def test_no_implicit_authorization_on_reopen(self):
        self.watch.accept(Reading(1, 120, 'live'), 1)
        self.watch.close()
        self.watch = DurableLab(self.path/'watch.db', forward=True)
        self.assertEqual(self.watch.state(2), 'NO_DATA')
        self.assertEqual(self.watch.accept(Reading(2, 120, 'live'), 2), 'rejected')
        self.assertEqual(self.watch.sync(self.peer, 2, True), 0)

    def test_full_day_with_restarts(self):
        with tempfile.TemporaryDirectory() as p:
            r = run_restart_stress(p)
        self.assertEqual(r['watch_unique'], 1440)
        self.assertEqual(r['caregiver_unique'], 1440)
        self.assertTrue(r['exact_record_equality'])
        self.assertEqual(r['pending_end'], 0)
        self.assertEqual(r['database_reopens'], 4)
        self.assertEqual(r['peer_retries_detected'], 1)
        self.assertEqual(r['max_pending'], 362)
        self.assertEqual(r['backlog_cleared_virtual_minute'], 846)

if __name__ == '__main__':
    unittest.main(verbosity=2)
