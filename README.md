# Dispatch Queue

A Java command-line workshop dispatch queue inspired by data structures coursework. It assigns urgent jobs first and uses arrival order to break priority ties.

## Features

- Add a job, change its priority, cancel it, or dispatch the next job.
- Priorities range from 1 (highest) to 3 (lowest).
- Reprioritization preserves the original arrival order.
- Undo reverses the last successful change; invalid commands and unchanged-priority requests do not alter the queue or history.
- Job IDs are not reused after undoing an addition.

## Technologies and structure

Java 17+, with standard-library data structures: `TreeSet`, `HashMap`, and `ArrayDeque`. No external dependencies.

| File | Purpose |
| --- | --- |
| `Dispatch.java` | Queue, undo history, validation and command-line interface |
| `DispatchTest.java` | Standalone automated checks for queue behavior and CLI input |
| `.gitignore` | Excludes compiled files and local development artifacts |

## Install and run

Install a JDK (17 or later), make sure `java` and `javac` are available, and open a terminal in this directory.

```sh
javac Dispatch.java DispatchTest.java
java Dispatch
```

Enter commands one per line:

```text
add 2 Tyre rotation
add 1 Cooling system inspection
list
next
undo
priority 1 1
list
quit
```

The cooling inspection leads initially. After restoring it and raising the rotation's priority, the older rotation comes first. The two `list` results, with intermediate CLI output omitted, are:

```text
[Job[id=2, priority=1, task=Cooling system inspection], Job[id=1, priority=2, task=Tyre rotation]]
[Job[id=1, priority=1, task=Tyre rotation], Job[id=2, priority=1, task=Cooling system inspection]]
```

Other commands: `cancel ID`, `list`, `next`, `undo`, `help`, `quit`.

## Automated tests

```sh
javac Dispatch.java DispatchTest.java
java DispatchTest
```

Verified December 25, 2026 with OpenJDK 21.0.13.1: **24 checks passed**, compiling for Java 17 source and target levels. The suite covers priority ordering, FIFO ties, undo, invalid priorities, empty queue/history, cancellation and reprioritization errors, malformed commands, and preservation of state after rejected input. The environment provided the standard JDK compiler via its module entry point, rather than the standalone `javac` executable. A separate interactive command pipeline was also exercised. No external services or GUI are needed.

Reverified December 26, 2026: **28 checks passed** with the OpenJDK 21 compiler module at Java 17 source/target levels, including four added checks for unchanged-priority requests, undo state and Unicode whitespace. A separate CLI process reproduced both ordering examples above. This is a standalone executable test harness, not a JUnit suite; no coverage percentage or actual Java 17 runtime was measured.

## Trade-offs and known limitations

| Structure | Why it is used |
| --- | --- |
| `TreeSet<Job>` | Ordered priority and arrival ID; removal of a known job is logarithmic. |
| `HashMap<Integer, Job>` | Average constant-time ID lookup for cancellation and reprioritization. |
| `ArrayDeque<Runnable>` | Last-in-first-out inverse operations for undo. |

Unlike a plain priority queue, the tree allows efficient removal of the exact known job without a linear scan. The map and tree must be updated together; all mutations and inverses use the same `replace` helper. Add, change, dispatch, cancel, and undo use O(log n) queue operations with average constant-time map lookup. Listing uses O(n) time. Data and history are in memory and reset on exit; history grows with each successful mutation. This demonstration has no multi-user concurrency, durable persistence, or starvation prevention.

## Provenance

AI-assisted portfolio implementation based on a project brief. This repository contains demonstration code, not an original course submission or a deployed service.
