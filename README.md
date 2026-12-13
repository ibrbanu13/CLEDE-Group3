# CLEDE – Campus Logistics and Emergency Dispatch Engine (Group 3)

## Team

| Name | Student ID |
|---|---|
| Banu Ibrahimli | 24086 |
| Aytaj Mammadova | 23831 |
| Diana Aliyeva | 19636 |

## Language and version

Java 17 (JDK 17 or newer).

## Build and run

Run from the project root (the folder that contains `src`, `test`, and `sample`).

### Build

**Windows (PowerShell)**
```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java -Path src, test).FullName
```

**macOS / Linux**
```bash
javac -d out $(find src test -name "*.java")
```

### Running the Engine

#### No sample input

Starts the interactive prompt (`CLEDE>`). The system starts empty, so create the map, vehicles and packages with commands first (type `HELP` to list them).

**Windows (Powershell)**
```powershell
java -cp out src.Main
```

**macOS / Linux**
```bash
java -cp out src.Main
```

#### With sample input

Pass a command file as the first argument. The program runs every command in the file, printing each one before its result, then exits. Blank lines and lines starting with `#` are ignored.

```bash
java -cp out src.Main sample/input.txt
```

Replace `sample/input.txt` with `sample/bonus.txt` to run the sample for the demonstration of commands related to bonus tasks.

## Running the tests

After building (see above):
```bash
java -cp out test.TestRunner
```
Each check prints `PASS` or `FAIL`, followed by a summary of passed and failed checks.

## Command syntax

Commands are case-insensitive; arguments are separated by spaces. IDs and building names are case-sensitive and cannot contain spaces.

| Command | Description |
|---|---|
| **Setup** | |
| `ADDROAD <from> <to> <minutes>` | Add a two-way road. Missing buildings are created automatically; the travel time must be non-negative |
| `ADDVEHICLE <vehicleId> <location> <ROUTINE\|EMERGENCY\|BOTH>` | Register a vehicle at an existing building, with the task types it can take |
| `ADDPKG <packageId> <destination> [<weight> <value>]` | Add a package. Weight and value are optional and default to 1 |
| `DELETEPKG <packageId>` | Delete a package (refused if a pending or assigned request uses it) |
| **Requests** | |
| `ROUTINE <requestId> <packageId> <destination>` | Submit a routine request for an existing package |
| `EMERGENCY <requestId> <destination> <urgency>` | Submit an emergency request (urgency 1–5) |
| `DISPATCH` | Assign the next serviceable request to the best available vehicle |
| `COMPLETE <requestId>` | Complete an assigned request |
| `CANCEL <requestId>` | Cancel a pending request |
| **Inspection** | |
| `REQUESTS` | Show all requests |
| `VEHICLES` | Show all vehicles |
| `ROUTE <requestId>` | Show the route and cost for an assigned request |
| `MAP` | Show the campus map |
| `AUDIT` | Show the audit log |
| **Bonus Demonstration** | |
| `LOAD <capacity> [<packageId> ...]` | 0/1 package loading, B-3; with no IDs it uses every package in the index |
| `AVLDEMO [<n> ...]` | AVL rotations, B-1; positive numbers insert, negative numbers delete, no arguments runs the built-in cases |
| **Other** | |
| `HELP` | List all commands |
| `EXIT` / `QUIT` | Close the application |

## Claimed bonuses

- **B-1 – AVL package index** (`src/structures/PackageAVL.java`)
- **B-3 – 0/1 package loading** (`src/algo/PackageLoader.java`)

### Notes

1. Loader's tie rule: a package is taken only if it strictly improves the total value, so on equal value the earlier package wins
2. LOAD is a standalone calculation and doesn't assign or remove packages
3. AVLDEMO uses its own temporary tree

## Lookup approach

Vehicles, requests and map vertices are looked up by linear scan.

## Contributions

- **Banu Ibrahimli (24086)** – package BST, vehicle linked list, audit log, B-1 AVL package index, B-3 0/1 package loading, and their tests.
- **Aytaj Mammadova (23831)** – routine FIFO queue, emergency binary heap, campus graph, Dijkstra shortest-path routing, and their tests.
- **Diana Aliyeva (19636)** – model classes, request registry, command interface, dispatcher, test runner and integration tests.