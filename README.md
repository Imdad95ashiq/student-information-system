# Student Information System

A small console application in Java that stores students, courses and grades in a relational SQL database (SQLite).

> I first built this as a university project at HAW Hamburg. The original code was lost, so this repository is a rebuild from December 2026.

## What it does

- Add, list, search, update and delete students
- Add courses with credit points
- Enroll students in courses and enter grades (German scale 1.0 to 5.0)
- Show a student's transcript with a credit-weighted average grade

## Database

Three tables. `enrollments` links students and courses (many-to-many).

```
students                 enrollments               courses
---------                -----------               -------
id (PK)        <---      student_id (FK)
matric_no (unique)       course_id (FK)    --->    id (PK)
first_name               grade                     code (unique)
last_name                                          title
email (unique)                                     credits
```

The database itself checks the rules:

- a matriculation number or email can only exist once (`UNIQUE`)
- a grade must be between 1.0 and 5.0 (`CHECK`)
- you cannot enroll a student or course that does not exist (`FOREIGN KEY`)
- deleting a student also deletes their enrollments (`ON DELETE CASCADE`)

The full schema is in [`src/main/resources/schema.sql`](src/main/resources/schema.sql).

## How to run

You need Java 17 or newer and Maven.

```
mvn compile exec:java
```

The first start creates the database file `students.db` in the project folder.

## Code structure

| File | Purpose |
| --- | --- |
| `Main.java` | Console menu |
| `Database.java` | Opens the SQLite connection and creates the tables |
| `StudentRepository.java` | SQL for students (insert, search, update, delete) |
| `CourseRepository.java` | SQL for courses, enrollments, grades and the transcript |
| `Student.java`, `Course.java` | Simple data classes |

All queries use `PreparedStatement`, so user input is never pasted into the SQL text (protection against SQL injection).

## Example SQL: transcript with a JOIN

```sql
SELECT c.code, c.title, c.credits, e.grade
FROM enrollments e
JOIN courses c ON c.id = e.course_id
WHERE e.student_id = ?
ORDER BY c.code;
```
