# Newsboy Problem Simulator

Part of [Prof. Robert Vanderbei's Java Applications](https://pubino.github.io/vanderbei-apps#newsboy-sim).

A Java application for simulating the classic newsvendor (newsboy) problem from operations research. Originally based on Professor Robert Vanderbei, Princeton University.

## Overview

The newsvendor problem is a classic inventory management problem that determines the optimal order quantity when:
- Demand is uncertain (modeled as Poisson distribution)
- There is a cost to ordering inventory
- Revenue is earned from sales
- Unsold inventory has no salvage value

The simulator finds the optimal order quantity `x` such that the probability of demand exceeding `x` equals the critical ratio `cost/price`.

## Parameters

- **lambda**: Expected demand (Poisson distribution parameter)
- **cost**: Cost per unit ordered
- **price**: Selling price per unit

The critical fractile solution sets `P(Demand > x) = cost/price`.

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
3. Dynamically adjusts the order quantity to satisfy `P(D > x) = cost/price`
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
