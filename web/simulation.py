"""The Java newsvendor demo's Poisson sampler and one-unit order updates."""

import json
from math import isfinite, log

WINDOW = 500
TOTAL_PERIODS = 100_000


class JavaRandom:
    def __init__(self, seed: int) -> None:
        self.state = (seed ^ 0x5DEECE66D) & ((1 << 48) - 1)

    def bits(self, width: int) -> int:
        self.state = (self.state * 0x5DEECE66D + 11) & ((1 << 48) - 1)
        return self.state >> (48 - width)

    def random(self) -> float:
        return ((self.bits(26) << 27) + self.bits(27)) / (1 << 53)


class Simulation:
    def __init__(self, demand: float, ratio: float, seed: int) -> None:
        self.demand = demand
        self.ratio = ratio
        self.rng = JavaRandom(seed)
        self.cap = int(2 * demand)
        self.histogram = [0] * (self.cap + 1)
        self.history = [0] * WINDOW
        self.period = self.order = self.below = self.above = 0
        self.last: int | None = None

    def sample(self) -> int:
        arrivals, elapsed = 0, 0.0
        while True:
            uniform = self.rng.random()
            if uniform == 0:
                return min(arrivals, self.cap)
            elapsed += log(1 / uniform)
            if elapsed > self.demand:
                return min(arrivals, self.cap)
            arrivals += 1

    def advance(self, periods: int) -> None:
        if type(periods) is not int or not 1 <= periods <= WINDOW:
            raise ValueError("Use 1 to 500 periods per update.")
        for _ in range(min(periods, TOTAL_PERIODS - self.period)):
            slot = self.period % WINDOW
            new = self.sample()
            if self.period >= WINDOW:
                old = self.history[slot]
                self.histogram[old] -= 1
                self.below -= old < self.order
                self.above -= old > self.order
            self.histogram[new] += 1
            self.history[slot] = new
            self.below += new < self.order
            self.above += new > self.order

            # Java uses the previous window count during its initial fill.
            target = self.ratio * min(self.period, WINDOW)
            if self.above >= target:
                self.below += self.histogram[self.order]
                self.order += 1
                self.above -= self.histogram[self.order]
            if target > self.histogram[self.order] + self.above:
                self.above += self.histogram[self.order]
                self.order -= 1
                self.below -= self.histogram[self.order]
            self.last = new
            self.period += 1

    def frame(self) -> tuple[int, int, int | None, int, int, list[int]]:
        return (
            self.period,
            self.order,
            self.last,
            self.below,
            self.above,
            self.histogram.copy(),
        )


def create(parameters: str) -> Simulation:
    values = json.loads(parameters)
    if not isinstance(values, list) or len(values) != 4:
        raise ValueError("Enter mean demand, cost, price, and a seed.")
    demand, cost, price, seed = values
    if not all(
        type(item) in (int, float) and 0 <= item <= 1e9
        for item in (demand, cost, price)
    ):
        raise ValueError("Use finite numeric inputs up to one billion.")
    if not 0.5 <= demand <= 500 or not 0 < cost <= price:
        raise ValueError(
            "Use mean demand from 0.5 to 500. "
            "Unit cost must be positive and at most the price."
        )
    ratio = cost / price
    if not isfinite(ratio) or ratio == 0:
        raise ValueError("The cost-to-price ratio must be positive.")
    if type(seed) is not int or not 0 <= seed < 2**32:
        raise ValueError("Use an integer seed from 0 to 4,294,967,295.")
    return Simulation(demand, ratio, seed)
