\# Student Expense \& Budget Tracker (Java)



An Object-Oriented personal finance and budget management application built in Java, featuring both a native-styled Swing Desktop GUI and a Console interface.



\## Features

\- \*\*Dual User Interfaces:\*\* Includes a desktop GUI (`ExpenseTrackerGUI.java`) built with Java Swing and a menu-driven CLI (`ExpenseTracker.java`).

\- \*\*Category Analytics:\*\* Tracks and sums spending per category (`Food`, `Transport`, `Rent`, `Utilities`, `Entertainment`, `Other`) using `LinkedHashMap`.

\- \*\*Smart Budget Alerts:\*\* Monitors monthly budget limits and triggers visual warnings when spending reaches 80% or exceeds the limit.

\- \*\*Persistent CSV Storage:\*\* Automatically saves and loads transactions (`expenses.csv`) and budget settings (`budget.txt`) using Java File I/O.

\- \*\*Standalone Desktop Release:\*\* Packaged as a double-clickable executable `.jar` file with a native Windows Look \& Feel.

\- Packaged as a standalone executable JAR with a native Windows Look \& Feel.



\## How to Run

1\. Open the project in \*\*Apache NetBeans\*\* (or compile via terminal: `javac src/\*.java`).

2\. Run `ExpenseTrackerGUI.java` for the desktop app or `ExpenseTracker.java` for the console version.



