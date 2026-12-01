# CS-499: Computer Science Capstone - Enhancement One - Software Design and Engineering

[View enhanced application source code](https://github.com/TomArcher/snhu-cs499-portfolio/tree/main/enhancements/1-software-design-and-engineering/EventTrackerApp)

[Download enhancement narrative (Word)](./Enhancement%20One%20-%20Software%20Design%20and%20Engineering.docx)

## Artifact Description

For the Software Design and Engineering enhancement, I selected **Event Tracker**, an Android application I originally developed for CS-360: Mobile Architecture and Programming. The application was written in Java and uses the Room persistence library with a local SQLite database to manage event information. Users can create, view, update, and delete events, and the application supports SMS reminders.

The original implementation performed database operations synchronously on the main application thread. Although this approach was adequate for the limited scope and data volume of the original course project, it could make the user interface unresponsive as data increased or database operations grew more complex. To address this limitation, I refactored the repository layer to run database operations asynchronously on a background thread, keeping the main thread responsive while those operations run.

## Justification for Inclusion

I selected Event Tracker for my ePortfolio because it provided an opportunity to improve an existing application's architecture rather than develop a new application from scratch. Although the original application met the requirements of CS-360, its synchronous database operations represented a design limitation that would become more significant as the application grew in complexity.

This enhancement demonstrates my ability to evaluate an existing software design, identify improvement opportunities, and implement architectural changes using established software engineering practices. By introducing asynchronous database operations through Java's `ExecutorService`, I separated database processing from user interface operations while maintaining communication between the two threads.

The enhancement also required more than simply moving database operations to a background thread. I needed to account for Android fragment lifecycles, handle database errors, and manage user interface states while operations were in progress. These changes demonstrate my ability to consider how individual components interact and to design solutions that improve the maintainability and reliability of an application.

## Enhancement and Course Outcomes

The primary objective of this enhancement was to move database operations off the Android main thread without disrupting the application's existing functionality. I accomplished this by refactoring the repository layer to use Java's `ExecutorService` with a single background worker thread. Database results and errors are returned to the main thread through a `Handler` and a callback interface, allowing the application to update the user interface safely.

I also modified the fragments that interact with the repository to accommodate asynchronous operations. These changes included disabling appropriate controls while database requests were pending, restoring their states when operations completed, and checking whether a fragment's view was still active before processing a callback. I removed Room's `allowMainThreadQueries()` configuration to prevent database operations from inadvertently executing on the main thread. Finally, I synchronized the repository's singleton initialization to prevent concurrent access from creating multiple instances.

These improvements satisfy **Course Outcome 3** by demonstrating my ability to evaluate an existing design, identify architectural limitations, and implement a solution that balances responsiveness, maintainability, and complexity. Using a single-threaded executor also provides predictable sequencing of database operations without introducing unnecessary concurrency.

The enhancement satisfies **Course Outcome 4** by applying Java concurrency APIs, Android threading mechanisms, Room persistence, and lifecycle-aware UI handling. I verified the implementation by rebuilding the application and testing authentication, account creation, event creation, editing, deletion, and data persistence. These tests confirmed that the existing functionality continued to operate after the architectural changes.

## Reflection

The most significant lesson I learned from this enhancement was that implementing asynchronous database operations involves more than moving work to a background thread. Although I was already familiar with concurrent programming, Android introduced additional considerations around fragment lifecycles and UI state management.

One particularly important discovery was the need to verify that a fragment's view was still active before processing an asynchronous callback. A database operation might complete after the user has navigated away from the screen that initiated it. Without appropriate safeguards, the callback could attempt to update a view that was no longer valid. Addressing this issue reinforced the importance of considering component lifecycles when designing asynchronous applications.

The most challenging aspect of the implementation was managing user interface states during authentication and account creation. During testing, I discovered that some controls remained disabled after navigating away from and returning to the login screen. Resolving this issue required examining how the application tracked pending operations and ensuring state variables and controls reset properly.

Overall, this enhancement reinforced the importance of testing architectural changes from the user's perspective rather than focusing exclusively on whether the underlying code executes correctly. The experience also demonstrated how established concurrency principles must be adapted to the lifecycle and state-management requirements of a particular application framework.