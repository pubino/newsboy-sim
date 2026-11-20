# Newsboy Problem Simulator

[Run in your browser](https://pubino.github.io/newsboy-sim/).

The browser port keeps the Java Poisson sampler, capped demand, and
one-unit ordering rule over the latest 500 observations. Each run is
seeded and ends after 100,000 periods. Reset starts with empty history
and replays the same seed. Mean demand must be between 0.5 and 500, and
unit cost must be positive and at most the selling price.

Preview with `docker-compose up --build preview` on http://localhost:8000.
Run the Java comparison, Python checks, and Chromium tests with
`docker-compose run --build --rm test`. Run the JavaScript checks with
`docker-compose run --build --rm js-check`.


Part of [Prof. Robert Vanderbei's Java Applications](https://pubino.github.io/vanderbei-apps#newsboy-sim).

A Java application for simulating the classic newsvendor (newsboy) problem from operations research. Originally based on Professor Robert Vanderbei, Princeton University.

## Overview

The newsvendor problem is a classic inventory management problem that determines the optimal order quantity when:
- Demand is uncertain (modeled as Poisson distribution)
- There is a cost to ordering inventory
- Revenue is earned from sales
- Unsold inventory has no salvage value

The simulator adjusts the order quantity `x` as the observed demand distribution changes.

## Parameters

- **lambda**: Expected demand (Poisson distribution parameter)
- **cost**: Cost per unit ordered
- **price**: Selling price per unit

The discrete critical fractile is reached when the cost-to-price ratio lies between the probabilities of demand exceeding and meeting the order quantity.

## Requirements

- Java 14+ (for running the JAR)
- Java 14+ with `jpackage` (for building macOS app bundle)

## Building

```bash
# Build the JAR file
make jar

# Build macOS .app bundle (unsigned)
make app
```

## Running

```bash
# Run the JAR
make run

# Or run directly
java -jar dist/NewsboySim.jar
```

## Usage

1. Set the lambda parameter (expected demand)
2. Set the cost per unit
3. Set the selling price per unit
4. Click "Simulate" to run the simulation

The histogram shows the simulated demand distribution with the optimal order quantity highlighted in red.

## Algorithm

The simulator:
1. Generates Poisson-distributed random demand values
2. Maintains a sliding window of recent demand observations
3. Uses the observed demand counts above and at the order to raise or lower it by one
4. Visualizes the demand histogram with the current optimal order quantity

## Project Structure

```
newsboy-sim/
├── newsboy/
│   └── NewsBoy.java        # Main application and simulation logic
├── myutil/
│   ├── AppletFrame.java    # Applet-to-Frame wrapper
│   ├── Format.java         # Number formatting utilities
│   ├── GL.java             # Graphics library helpers
│   └── SL.java             # String parsing utilities
├── Makefile                # Build configuration
└── .github/workflows/      # CI/CD configuration
```
