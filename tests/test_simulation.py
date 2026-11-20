import json
import subprocess
import tempfile
import unittest
from pathlib import Path

from web.simulation import create

ROOT = Path(__file__).resolve().parents[1]


class NewsboyTest(unittest.TestCase):
    def test_matches_java_order_and_histogram_across_window_boundary(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run(
                [
                    "javac",
                    "--release",
                    "25",
                    "-d",
                    directory,
                    *(
                        p
                        for p in sorted((ROOT / "myutil").glob("*.java"))
                        if p.name != "GL.java"
                    ),
                    ROOT / "newsboy/NewsBoy.java",
                    ROOT / "tests/GL.java",
                    ROOT / "tests/NewsboyReference.java",
                ],
                check=True,
                timeout=30,
            )
            for params in (
                (30, 50, 75, 42),
                (1.25, 1, 2, 17),
                (0.5, 1, 1, 0),
                (6, 2, 11, 2**32 - 1),
            ):
                with self.subTest(params=params):
                    state = create(json.dumps(params))
                    output = subprocess.check_output(
                        [
                            "java",
                            "--add-opens",
                            "java.base/java.lang=ALL-UNNAMED",
                            "-Djava.awt.headless=true",
                            "-cp",
                            directory,
                            "newsboy.NewsboyReference",
                            *map(str, params),
                        ],
                        text=True,
                        timeout=30,
                    ).splitlines()
                    self.assertEqual(len(output), 8)
                    for line in output:
                        period, order, below, above, demand, *counts = map(
                            int, line.split(",")
                        )
                        while state.period < period:
                            state.advance(min(500, period - state.period))
                        self.assertEqual(
                            state.frame(), (period, order, demand, below, above, counts)
                        )
                        self.assertEqual(sum(counts), min(period, 500))

    def test_safe_input_limits(self) -> None:
        for params in (
            [0.4, 2, 3, 0],
            [30, 0, 2, 123],
            [30, 2, 1, 0],
            [30, 2, 3, -1],
            [30, 2, 3, True],
        ):
            with self.subTest(params=params), self.assertRaises(ValueError):
                create(json.dumps(params))

    def test_reset_starts_with_a_fresh_histogram(self) -> None:
        parameters = "[10, 2, 5, 42]"
        first = create(parameters)
        first.advance(500)
        second = create(parameters)
        self.assertEqual(second.frame()[:5], (0, 0, None, 0, 0))
        second.advance(500)
        self.assertEqual(first.frame(), second.frame())
