# Student Result Processing System (Java Swing)

A desktop GUI application built with Java Swing that lets users enter student marks, calculates total marks, percentage, grade, CGPA, and class rank across classmates, displays live rankings in a table, and exports formatted report cards to a text file (`report_cards.txt`).

## Features

* **Graphical User Interface:** Built with `JFrame`, `JPanel`, `JTextField`, `JButton`, `JTable`, and `JOptionPane`, launched on the Event Dispatch Thread using `SwingUtilities.invokeLater`.
* **Input Validation:** Checks for empty roll number or name fields, non-numeric entries, and out-of-range marks (must be between `0` and `100` per subject).
* **Result & CGPA Calculation:**
* **Total Marks:** Sum of all 5 subjects (out of `500`).
* **Percentage:** `(Total Marks / 500) * 100`.
* **CGPA (10-point scale):** `min(10.0, round((Percentage / 9.5) * 100) / 100)`.
* **Grade:** Assigned from percentage (`A+` for `>= 90`, `A` for `>= 80`, `B+` for `>= 70`, `B` for `>= 60`, `C` for `>= 50`, `D` for `>= 40`, and `F` below `40`).


* **Class Ranking:** Sorts students in descending order of total marks and assigns competition ranks (`1`, `2`, `2`, `4`, ...) so tied totals share the same rank.
* **File Export:** Writes timestamped, formatted report cards for all recorded students to `report_cards.txt` using `BufferedWriter` and `FileWriter` inside a try-with-resources block.

## Subjects Configured

1. Mathematics (out of 100)
2. Physics (out of 100)
3. Chemistry (out of 100)
4. Computer Science (out of 100)
5. English (out of 100)

## Prerequisites

* **Java Development Kit (JDK):** JDK 8 or higher (uses `java.time` for timestamps and Swing components).

## How to Compile and Run

1. Save the source file as `StudentResultApp.java`.
2. Open a terminal in the folder containing `StudentResultApp.java`.
3. Compile the program:
```bash
javac StudentResultApp.java

```


4. Run the application:
```bash
java StudentResultApp

```



## Usage

1. Enter **Roll No**, **Student Name**, and marks (`0`–`100`) for each of the five subjects.
2. Click **Add & Calculate** to add the record, recalculate class ranks, and refresh the table.
3. Use **Clear Fields** to reset the input boxes at any time.
4. Click **Save Report Cards to File** to generate or overwrite `report_cards.txt` in the current working directory.

## Output File (`report_cards.txt`)

Each export writes a header with the generation timestamp followed by individual blocks containing rank, roll number, name, subject-wise marks, total marks, percentage, CGPA, and grade.

## Limitations & Possible Improvements

* Records are kept in memory during the session and are not loaded automatically from `report_cards.txt` on startup.
* Clicking **Save Report Cards to File** overwrites `report_cards.txt` rather than appending to previous exports.
* Subject list, maximum marks per subject, and the CGPA/grading scale are hardcoded in `StudentResultApp.java`.
