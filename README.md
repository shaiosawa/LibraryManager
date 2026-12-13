# Personal Library Manager

Jurel Yuman G8

A Java Swing desktop app for managing a collection of books and magazines.

Features

- Add, edit, and delete books and magazines.
- Search by title or book author.
- Borrow an item under a borrower’s name and mark it as returned.
- View item details and see which items are available or borrowed.

 How to run

1. Open the LibraryManager project in IntelliJ IDEA.
2. Set the project SDK to JDK 17 or newer.
3. Open `src/com/library/Main.java`.
4. Click the green triangle beside `main` and choose **Run**.

 Screenshot

![Library table showing Atomic Habits as available and Campus Life as borrowed](docs/screenshot.png)

UML class diagram

![Personal Library Manager class diagram](docs/uml.png)

[Open the editable diagram](docs/uml.drawio)

Personal Reflection

The hardest part of making my Personal Library Manager was figuring out where to put the code. For example, I put the method for adding a book inside the method that updates the table. I wanted the Add book button to open a form, so putting the code near the table seemed right at first. I learned that each method needs its own space inside the class. It helped me to think of each method as doing one job.

My favorite part was testing the program because I could see what my code did. I added Atomic Habits by James Clear and saw it appear in the table. Then I added a magazine called Campus Life and used my name to borrow it. Its status changed from Available to Borrowed. When I tried to borrow it again, the program told me it was already borrowed and showed my name. That test helped me understand why a program needs to check what happens when someone clicks the same button twice.

This project also helped me understand inheritance. A book and a magazine both have a title and a year, and both can be borrowed. I put those shared parts in LibraryItem so I could use them for both. A book still has its own author and genre, while a magazine has an issue number. Having an example I could see on the screen made that idea easier to understand.

I also learned the difference between building the project and running it. Building checked that the code could compile. Running it let me try the buttons and see if they did what I expected.