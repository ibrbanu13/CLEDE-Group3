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

Run from the project root (the folder that contains `src` and `test`).

**Windows (PowerShell)**
```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java -Path src, test).FullName
java -cp out src.Main
```

**macOS / Linux**
```bash
javac -d out $(find src test -name "*.java")
java -cp out src.Main
```

## Command syntax

Commands are case-insensitive; arguments are separated by spaces.

| Command | Description |
|---|---|
| `HELP` | List all commands |
| `ROUTINE <requestId> <packageId> <destination>` | Submit a routine request for an existing package |
| `EMERGENCY <requestId> <destination> <urgency>` | Submit an emergency request (urgency 1–5) |
| `DISPATCH` | Assign the next serviceable request to the best available vehicle |
| `COMPLETE <requestId>` | Complete an assigned request |
| `CANCEL <requestId>` | Cancel a pending request |
| `DELETEPKG <packageId>` | Delete a package (refused if a pending or assigned request uses it) |
| `REQUESTS` | Show all requests |
| `VEHICLES` | Show all vehicles |
| `ROUTE <requestId>` | Show the route and cost for an assigned request |
| `MAP` | Show the campus map |
| `AUDIT` | Show the audit log |
| `EXIT` / `QUIT` | Close the application |

## Claimed bonuses

- **B-1 – AVL package index** (`src/structures/PackageAVL.java`)
- **B-3 – 0/1 package loading** (`src/algo/PackageLoader.java`)

## Running the tests

After building (see above):
```bash
java -cp out test.TestRunner
```
Each check prints `PASS` or `FAIL`, followed by a summary of passed and failed checks.

## Lookup approach

Vehicles, requests and map vertices are looked up by linear scan.

## Contributions

- **Banu Ibrahimli (24086)** – package BST, vehicle linked list, audit log, B-1 AVL package index, B-3 0/1 package loading, and their tests.
- **Aytaj Mammadova (23831)** – routine FIFO queue, emergency binary heap, campus graph, Dijkstra shortest-path routing, and their tests.
- **Diana Aliyeva (19636)** – model classes, request registry, command interface, dispatcher, test runner and integration tests.