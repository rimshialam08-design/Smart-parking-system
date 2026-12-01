# Smart Parking System

A single-file Java console application modeling a Smart Parking System with vehicle slot allocation, FIFO waiting queues per vehicle type, hourly billing with customizable rate rules, slot management, and lot summary reporting.

## File Structure

- `Main.java` — Contains the console menu and entry point (`Main`), domain types, exceptions, billing rules, slot/slip models, and `ParkingLot` logic.

## Core Features

- **Park Vehicle (`Option 1`)**: Supports `BIKE` (Rs. 20/hr), `CAR` (Rs. 50/hr, with optional EV discount), and `TRUCK` (Rs. 100/hr plus extra truck charge). Validates vehicle type, non-empty plate number and owner name, `0–23` entry hour, duplicate active plate numbers, and assigns a matching free slot or adds the vehicle to the waiting queue.
- **Release Slot & Bill (`Option 2`)**: Displays booked slots and active slips, validates the slip ID and exit hour (`0–23`, not earlier than entry hour), applies a billing rule (`Normal`, `Peak +25%`, or `Discount -15%`), prints a formatted parking bill, frees the slot, and automatically assigns the next matching vehicle from the waiting queue if one is waiting.
- **Show Slots (`Option 3`)**: Lists all parking slots with their ID, allowed vehicle type, status (`FREE` or `BOOKED`), and current plate number.
- **Show Slips & Queue (`Option 4`)**: Shows active parking slips and vehicles currently waiting in the queue.
- **Add Slot (`Option 5`)**: Adds a new slot with a unique slot ID and vehicle type.
- **Summary (`Option 6`)**: Displays total collected income, total free slots, and free slot counts per vehicle type.

## Concepts Covered

- **Classes, Encapsulation & Records/Immutability**: `Vehicle`, `Slot`, `Slip`, `ParkingLot`, and immutable `RateCard`.
- **Inheritance & Polymorphism**: Abstract `Vehicle` extended by `Bike`, `Car`, and `final class Truck`, implementing `Chargeable` and overriding `calcBase` and `toString`.
- **Enums**: `VehicleType` (with hourly rate) and `SlotState` (`FREE`, `BOOKED`).
- **Interfaces & Functional Programming**: `Chargeable` and `@FunctionalInterface BillRule` used with lambda expressions.
- **Custom Exceptions & Exception Handling**: `NoSlotException`, `BadSlipException`, `SamePlateException`, `BadHourException`, and `DuplicateSlotException` handled with `try`/`catch`/`finally`.
- **Generics & Collections**: Bounded generic `SlotBox<T extends Slot>`, wildcard `List<? extends Slot>`, `ArrayList`, `HashMap`, `HashSet`, and `LinkedList` (`Queue`).

## How to Run

Open a terminal in the project folder and run:

```bash
java Main.java
