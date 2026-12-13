# Personal Library Manager

**OOP 1 - Final Project**
**Vaughn Michel L. Tan** - Section: G8

A desktop application built with **Java Swing** that keeps track of a personal book and
magazine collection: add items, search them, edit them, delete them, and lend them out.

![The running application](docs/screenshot.png)

---

## Features

| Feature | What it does |
|---|---|
| List every item | `JTable` inside a `JScrollPane`, columns: Title, Author / Publisher, Year, Genre, Issue, Status |
| Add an item | The form at the top; **Type** switches between Book and Magazine |
| Edit / delete | Select a row, the form fills in, **Save changes** writes it back; **Delete** asks for confirmation with `JOptionPane` |
| Search | The search box filters the table by title or author while you type; **Clear** shows everything again |
| Validation | Empty title or author, a year that is not a number, a year outside 1450-current year, and an issue number that is not a positive number are all rejected with a message |
| Borrow / return | **Borrow** asks for the borrower's name, **Return** puts the item back; both update the status column |
| Details | Double-click a row to see the full description of the item |
| Save / load | `File > Save`, `File > Save as...`, `File > Open...` use a small CSV file; the program loads `library.csv` automatically at start-up when the file exists |
| Sort | Click any column header (row sorter is enabled) |

## Screenshot

The picture at the top of this page is `docs/screenshot.png`: the window with a few books
and magazines in the table, three of them out on loan.

## How to run

### IntelliJ IDEA

1. Open the `LibraryManager` folder (**File > Open**).
2. If IntelliJ asks for a JDK, choose **Download JDK > version 17 > Temurin**, or point
   it at any JDK 17 you already have (**File > Project Structure > Project > SDK**).
3. Open `src/com/library/Main.java`, click the green Run button next to `main`, or use the
   **LibraryManager** run configuration that is already in the project.

### From a terminal (Windows)

```powershell
javac -d out (Get-ChildItem src -Recurse -Filter *.java | % FullName)
java -cp out com.library.Main
```

## Project structure

```
LibraryManager/
+-- src/com/library/
|   +-- Main.java                  entry point, loads library.csv, starts the GUI
|   +-- model/
|   |   +-- LibraryItem.java       abstract base class
|   |   +-- Borrowable.java        interface
|   |   +-- Book.java              subclass: author + genre
|   |   +-- Magazine.java          subclass: publisher + issue number
|   +-- service/
|   |   +-- Library.java           owns the ArrayList<LibraryItem>
|   |   +-- LibraryStore.java      CSV save / load
|   +-- ui/
|       +-- MainFrame.java         the window: layout, table, buttons, menus
|       +-- ItemFormPanel.java     the input fields
|       +-- ItemTableModel.java    JTable <-> LibraryItem adapter
+-- docs/
|   +-- screenshot.png
|   +-- uml.png
+-- .gitignore
+-- README.md
```

## OOP design

| Principle | Where it lives |
|---|---|
| **Abstraction** | `LibraryItem` is abstract. It keeps the shared fields and declares the abstract methods `getDetails()`, `getAuthor()`, `getGenre()` and `getKind()`, so there is no such thing as a "generic" item. |
| **Inheritance** | `Book` and `Magazine` extend `LibraryItem`. `Book` adds `author` and `genre`, `Magazine` adds `publisher` and `issueNumber`, and both reuse the shared title/year/borrower logic. |
| **Encapsulation** | Every field is `private`. Constructors and setters validate: a blank title, a blank author, a year before 1450, a year in the future or a zero issue number throws `IllegalArgumentException`, so an invalid object can never exist. |
| **Polymorphism** | The table and the details dialog work with `LibraryItem` references: `getDetails()`, `getAuthor()` and `getIssueLabel()` each return something different depending on the real subclass, so the caller needs no `if`. The CSV writer is the one place that branches on the type, because a book and a magazine fill different columns. |
| **Interface** | `Borrowable` declares `borrow(String)`, `returnItem()` and `isBorrowed()`. `LibraryItem` implements it, so every book and magazine is borrowable. |
| **Separation of concerns** | `Library` is the only class that stores the collection. The window calls `library.addBook(...)`, `library.search(...)`, `library.remove(id)` and rebuilds the table from `library`; it never keeps its own list of items. |

Layout managers used: `BorderLayout` for the window, `GridLayout` for the form,
`FlowLayout` for the button bars. All Swing code is hand written; no `.form` files.

## UML class diagram

![UML class diagram](docs/uml.png)

## Data file

`library.csv` is a plain text file with one line per item:

```
type,id,title,year,author,genre,publisher,issue,borrower
Book,1,"The Hobbit",1937,J.R.R. Tolkien,Fantasy,,,
Magazine,12,"National Geographic",2024,,,National Geographic Partners,142,
```

Fields that contain a comma, a quote or extra spaces are wrapped in double quotes, and a
quote inside a field is written twice (`""`). Loading is defensive: a row with a bad year
or a missing column is skipped and reported, and the rest of the file still loads.

## Testing

I tested the program mostly by clicking through it with a library full of junk, because
that is where it broke the first few times: an empty title, an empty author, `abc` in the
year box, the year 1400, the year 2100, an empty borrower name, Delete with no row
selected, borrowing the same book twice, returning a book that was not borrowed, and
opening a CSV that I had deliberately broken. Every one of those shows a message and the
window keeps working. Nothing throws an exception to the console.

For the file part I saved a library, closed the program, opened it again and compared the
rows, including a title with a comma in it and a borrower name with quotes, because those
are the two things that break a plain comma separated file.

## Reflection

The GUI gave me the most trouble, not the classes. I wrote the model and the Library class
first and checked them from main with println, so by the time I started on Swing I knew the
data side worked.

My first version kept the rows inside the table model and updated them by hand after every
button. That fell apart once I added the search box, because the table was showing search
results while the buttons were still working on the full list, and the two lists drifted
apart. I moved the collection into Library and made refreshTable() rebuild the rows from
library.search(...) after every change. That felt like extra work, but most of the strange
little bugs went away after it.

Sorting got me next. I turned on setAutoCreateRowSorter(true) because it was one line, and
then editing a row changed a different book. getSelectedRow() gives the row on the screen,
not the row in your model, and you have to convert it with convertRowIndexToModel(). It
only clicked after I read the JTable page in the Java documentation a couple of times.

For the OOP requirements: LibraryItem is the abstract class. It holds id, title and year
and every subclass has to write getDetails(). Book adds author and genre, Magazine adds
publisher and the issue number, and both inherit the borrow and return code. The fields
are private and the setters throw an exception instead of storing a blank title or the
year 1400, so a broken object can never exist. The Borrowable interface is what makes
borrowing work for both types. Polymorphism is the details dialog: it calls getDetails()
through a LibraryItem reference and gets a different text back for a magazine without
asking what type it is. MainFrame talks to Library and never keeps its own copy of the
books.

One thing I would change: the validation is split between the form and the setters, and I
would move all of it into one place.
