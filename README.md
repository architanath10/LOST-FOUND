# Campus Lost & Found Management System

A Java Swing desktop application for reporting, browsing, searching, and tracking lost and found belongings on a university campus. The application stores records locally in a text file, so no database or external service is required.

## Features

- **Report Lost Items:** Submit details about belongings that have been lost.
- **Report Found Items:** Record belongings that have been found.
- **Browse All Reports:** View reported items in a table with their ID, name, type, category, location, date, and status.
- **Search and Filter:** Search the item list across its displayed fields, including name, category, location, type, and status.
- **Find Possible Matches:** Check a lost-item report for open found-item reports with matching or partially matching names. Exact name matches are shown before partial matches.
- **Manage Item Status:** Claim a found item, mark a claimed item as returned, or mark a lost item as resolved.
- **Local Data Persistence:** Load saved records when the application starts and save changes to `items.txt`.
- **Input Validation:** Check required fields, date format, future dates, text-length limits, and Bangladesh mobile number format before accepting a report.

## Technology Stack

- **Language:** Java
- **GUI:** Java Swing
- **Data Storage:** Local UTF-8 text file (`items.txt`)
- **Build Tool:** No build tool is required; compile with the JDK.
- **Database:** Not required

## Project Structure

```text
LOST-FOUND/
├── src/
│   ├── Main.java
│   ├── model/
│   │   ├── Item.java
│   │   ├── LostItem.java
│   │   └── FoundItem.java
│   ├── service/
│   │   └── ItemManager.java
│   ├── storage/
│   │   └── FileManager.java
│   └── ui/
│       ├── MainFrame.java
│       ├── ItemListFrame.java
│       └── ReportItemForm.java
└── README.md
```

### Package Responsibilities

| Package / File | Responsibility |
|---|---|
| `model` | Defines the common `Item` model and its `LostItem` and `FoundItem` types. |
| `service/ItemManager.java` | Handles item records, searching, matching, ID generation, and status changes. |
| `storage/FileManager.java` | Reads and writes item records in the local text file. |
| `ui` | Contains the dashboard, report form, and item-list interface. |
| `Main.java` | Loads saved data and starts the desktop application. |

## Requirements

- Java Development Kit (JDK) 8 or later
- A desktop environment that supports Java Swing
- A terminal or IDE, such as Visual Studio Code, IntelliJ IDEA, or Eclipse

To check that Java is installed, open a terminal and run:

```bash
java -version
javac -version
```

Both commands should display a version number. If `javac` is not recognised, install a JDK and make sure its `bin` directory is available on your system `PATH`.

## How to Run

Open a terminal in the **project root directory** (the directory containing the `src` folder).

### Windows (PowerShell or Command Prompt)

Create an output directory, compile the application, and run it:

```bash
mkdir out
javac -d out -sourcepath src src/Main.java
java -cp out Main
```

If the `out` directory already exists, you can keep it and run the compile and launch commands again.

### Other Platforms

From the project root, use the same commands with the platform's terminal:

```bash
mkdir -p out
javac -d out -sourcepath src src/Main.java
java -cp out Main
```

The first command creates a folder for compiled `.class` files. The `javac` command compiles `Main.java` and the application source files it depends on. The final command launches the GUI.

## How to Use

1. Launch the application. The dashboard provides options to report a lost item, report a found item, or view and search reported items.
2. Choose **Report Lost** or **Report Found** and complete the form. Item name, location, date, and contact number are required; the description is optional.
3. Open **View Items** to browse the reports. Use the search field to filter the table, or select an item to view its details and available actions.
4. For a lost-item report, use the matching option to see possible found-item reports with similar names.
5. Update an item's status when appropriate:
   - **Found Item:** `FOUND` → `CLAIMED` → `RETURNED`
   - **Lost Item:** `LOST` → `RESOLVED`

Matching results are suggestions based on item names. A possible match should be checked against the item's other details before taking action.

## Data Storage

The application uses a local file named `items.txt` in the program's **current working directory**. When started from the project root using the commands above, this file will be created in the project root after data is saved. Existing records are loaded when the application starts.

The storage component also attempts to preserve a backup named `items.txt.bak` if it detects damaged records or encounters a file-reading problem. Keep a separate backup of `items.txt` if the records are important.

> **Privacy Note:** Item reports can contain contact numbers. The data file is stored locally as plain text, not encrypted. Use sample information for demonstrations, and do not publish real personal contact details in a public Git repository.

## Notes

- This is a local desktop application; it does not provide online accounts, cloud synchronisation, or a shared central database.
- Run the application from the project root so that `items.txt` is created and read from the expected location.
- No Maven or Gradle setup is included or required by the current source structure.

---

**Developed as a Java programming project.**