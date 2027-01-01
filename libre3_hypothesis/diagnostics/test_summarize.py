import json
import tempfile
import unittest
import zipfile
from pathlib import Path
from unittest.mock import patch
from summarize import summarize, Unsupported

class Tests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.p = Path(self.temp.name)
    def tearDown(self):
        self.temp.cleanup()
    def test_text_counts_redaction(self):
        f = self.p / "dummy.csv"
        f.write_text("BLE connected user=SECRET123\nGATT timeout serial=PERSONAL99\n"
                     "authorization failed value=141\nbackfill retry\n")
        r = summarize(f)
        self.assertEqual(r["lines"],4)
        self.assertEqual(r["mentions"]["bluetooth_mentioned"],2)
        self.assertEqual(r["mentions"]["authorization_mentioned"],1)
        self.assertEqual(r["mentions"]["backfill_mentioned"],1)
        self.assertEqual(r["mentions"]["timeout_mentioned"],1)
        for token in ("SECRET123","PERSONAL99","141","dummy.csv"):
            self.assertNotIn(token,json.dumps(r))
    def test_zip_without_extraction(self):
        f = self.p / "archive.zip"
        with zipfile.ZipFile(f,"w") as z:
            z.writestr("../../private_name.txt","NFC\nretry\n")
            z.writestr("binary.dat",b"\x00\xff")
        r = summarize(f)
        self.assertEqual((r["text_items"],r["skipped_items"],r["lines"]),(1,1,2))
        self.assertEqual(r["mentions"]["nfc_mentioned"],1)
        self.assertNotIn("private_name",json.dumps(r))
        self.assertEqual(list(self.p.iterdir()),[f])
    def test_opaque_binary(self):
        f = self.p / "unknown"
        f.write_bytes(b"\x00\xff")
        r = summarize(f)
        self.assertEqual(r["skipped_items"],1)
        self.assertEqual(sum(r["mentions"].values()),0)
    def test_size_bound(self):
        f = self.p / "oversize"
        f.write_bytes(b"x"*20)
        with patch("summarize.MAX_BYTES",10):
            with self.assertRaises(Unsupported):
                summarize(f)
    def test_zip_expansion_bound(self):
        f = self.p / "large.zip"
        with zipfile.ZipFile(f,"w",compression=zipfile.ZIP_DEFLATED) as z:
            z.writestr("data", "x"*2048)
        with patch("summarize.MAX_BYTES",1024):
            with self.assertRaises(Unsupported):
                summarize(f)
    def test_no_substring_misclassification(self):
        f = self.p/"log"
        f.write_text("disconnected\nBLEED\nconnected\n")
        r=summarize(f)
        self.assertEqual(r["mentions"]["disconnect_mentioned"],1)
        self.assertEqual(r["mentions"]["connection_mentioned"],1)
        self.assertEqual(r["mentions"]["bluetooth_mentioned"],0)
if __name__=="__main__":
    unittest.main()
