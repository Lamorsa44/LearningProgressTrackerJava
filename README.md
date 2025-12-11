Learning Progress Tracker (Java)

Brief description
- A console app to register students, track their points across courses (Java, DSA, Databases, Spring), view course statistics, and notify students who complete a course.

Overview
- Stores students in memory for the current session.
- Validates names and email; prevents duplicate emails.
- Supports adding students, adding points, listing IDs, finding a student by ID, viewing statistics and per‑course leaderboards, and sending completion notifications.

Courses and maximum points
- Java — 600
- DSA — 400
- Databases — 480
- Spring — 550

Available commands
- add students
  - Start entering students, one per line: FirstName LastName Email
  - Last name may include spaces, hyphens, or apostrophes.
  - Email must be valid and unique.
  - Type back to return.

- add points
  - Add points for a student in the order: id java dsa databases spring
  - Example: 5 10 0 5 7
  - Only non‑negative integers are accepted.
  - Type back to return.

- list
  - Show all stored student IDs.

- find
  - Enter a student ID to see: "<id> points: Java=<v>; DSA=<v>; Databases=<v>; Spring=<v>"
  - Type back to return.

- statistics
  - Prints overall stats: Most/Least popular, Highest/Lowest activity, Easiest/Hardest course.
  - Then enter a course name (Java, DSA, Databases, Spring) to see a leaderboard of
    "id points completed" sorted by points (desc). Type back to return.

- notify
  - Prints notifications for students who reached the max points in any course and
    reports how many students were notified in total.

- back
  - When prompted within a command, returns to main prompt and keeps the app running.

- exit
  - Quits the application (prints "Bye!").

Example session
```
Learning Progress Tracker
add students
John Doe john.doe@example.com
The student has been added.
back
list
Students:
0
add points
0 10 5 0 0
Points updated.
back
statistics
Type the name of a course to see details or 'back' to quit
Java
Java
id points completed
0 10 1.7%
back
exit
Bye!
```

Notes
- Data is not persisted; restarting the app clears all records.
- Input is validated; errors such as duplicate emails, invalid IDs, and bad formats are reported.
- Notification and statistics are computed for the current in‑memory dataset only.
