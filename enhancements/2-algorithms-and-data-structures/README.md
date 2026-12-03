# CS-499: Computer Science Capstone - Enhancement Two - Algorithms and Data Structures

[View enhanced application source code](https://github.com/TomArcher/snhu-cs499-portfolio/tree/main/enhancements/2-algorithms-and-data-structures/EventTrackerApp)

[Original enhancement narrative (Word)](./Enhancement%20Two%20-%20Algorithms%20and%20Data%20Structures.docx)

## Artifact Description

For the Algorithms and Data Structures enhancement, I continued working with **Event Tracker**, an Android application I originally developed for the course CS-360: Mobile Architecture and Programming. The application was written in Java and uses the Room persistence library with a local SQLite database to manage event information. The previous enhancement focused on improving the application's architecture by moving database operations off the main application thread.

The original application supported creating, viewing, editing, and deleting individual events but did not support recurring events. Consequently, users who wanted to schedule regularly occurring activities, such as weekly appointments or annual birthdays, had to create each event individually.

For this enhancement, I developed a recurrence model and a set of algorithms that calculate event occurrences based on user-defined recurrence rules. The enhanced application supports daily, weekly, monthly, and yearly recurrence patterns, configurable intervals, and recurrence termination based on a specific date or number of occurrences. Users can also create recurring events without specifying an end date.

Rather than storing each occurrence in the database, the application stores the original event and its recurrence rule. Individual occurrences are calculated dynamically within a user-selected date range. This approach reduces persistent storage requirements and eliminates the need to generate and maintain potentially unlimited future occurrences.

## Justification for Inclusion

I selected Event Tracker for this enhancement because implementing recurring events presented an opportunity to solve a practical problem involving algorithms, data structures, and computational efficiency. Although the original application supported individual events, extending it to support recurrence required more than simply adding functionality to the user interface.

One of the most important design decisions involved determining how to represent recurring events. I considered the alternative of storing individual occurrences in the database. However, this approach would increase storage requirements, complicate modifications to recurring events, and require an arbitrary limit for events without an end date. By storing recurrence rules instead, I was able to separate the representation of an event from the calculation of its occurrences.

This enhancement also demonstrates my ability to develop algorithms that account for irregularities in the Gregorian calendar, including varying month lengths, leap years, and relative dates such as the last weekday of a month or the fourth Thursday of November.

Another important consideration was computational efficiency. Rather than calculating every occurrence between an event's original start date and the requested viewing range, the algorithms calculate an appropriate starting index. This allows the application to bypass historical occurrences that are irrelevant to the requested range.

The resulting implementation demonstrates my ability to evaluate alternative data representations, develop algorithms that solve calendar-related problems, and balance computational processing against persistent storage requirements.

## Enhancement and Course Outcomes

The primary objective of this enhancement was to implement recurring events without requiring the application to persist individual occurrences. To accomplish this, I developed a `RecurrenceRule` class that encapsulates an event's frequency, interval, recurrence pattern, and termination criteria. I used enumerations to represent recurrence options and Java's `EnumSet` data structure to represent the selected days of the week for weekly recurrence patterns.

I separated the recurrence calculations into a `RecurrenceCalculator` class that operates independently of the application's user interface and database. Because the `RecurrenceCalculator` class has no dependencies on Android-specific APIs or database components, I was able to execute the recurrence algorithm unit tests directly within the Java Virtual Machine without launching an Android emulator or connecting a physical device. I also used Java's `LocalDate` and `YearMonth` classes to perform calendar arithmetic rather than manually implementing Gregorian calendar calculations.

One algorithmic challenge involved handling events scheduled for the 31st day of each month. Rather than introducing conditional logic for individual months and leap years, I used `Math.min()` to select the smaller value of the requested day and the number of days in the target month. This approach preserves the original recurrence rule while accommodating months of different lengths.

The recurrence algorithms also calculate a starting index based on the requested date range. This eliminates the need to enumerate historical occurrences before generating the requested results. The occurrence generation algorithm has a time complexity of $O(n)$, where $n$ represents the number of recurrence pattern repetitions examined, and an auxiliary space complexity of $O(1)$, excluding the returned collection of occurrences.

I integrated the recurrence calculations into the asynchronous repository architecture developed during the previous enhancement. The repository generates occurrences for the requested date range and sorts them chronologically by date and time. I also modified the existing SMS reminder functionality to use the same recurrence algorithms, thereby avoiding duplicate implementations of recurrence logic.

These improvements satisfy **Course Outcome 3** by demonstrating my ability to design and evaluate algorithmic solutions while managing trade-offs involving computational efficiency, persistent storage, and implementation complexity. The decision to calculate occurrences dynamically rather than persist them illustrates how the selection of an appropriate data representation can influence the scalability and maintainability of an application.

The enhancement satisfies **Course Outcome 4** by applying Java collections, enumerations, date and time APIs, asynchronous processing, and automated unit testing to implement a practical scheduling solution. I developed and executed 28 unit tests covering recurrence patterns, calendar irregularities, termination criteria, date range boundaries, and invalid arguments. I also performed manual regression testing and verified SMS reminder delivery and duplicate prevention on a physical Android device.

The current implementation supports editing and deleting recurring series as a whole rather than modifying individual occurrences. Fixed monthly dates and yearly recurrence months are derived from the original event's start date. These limitations provide opportunities for future enhancements without changing the fundamental recurrence model.

My original outcome-coverage plan remains unchanged. This enhancement addresses Course Outcomes 3 and 4, while the subsequent database enhancement will focus on Course Outcome 5.

## Reflection

One of the most rewarding aspects of this enhancement was solving a problem I had encountered several years ago. At that time, I attempted to design a similar recurring event system but struggled with figuring out how to manage events with a large number of future occurrences or no specified end date. The solution I designed for this enhancement addressed that problem by persisting the original event and its recurrence rule rather than persisting individual occurrences. This experience reinforced how changing the representation of data can simplify an otherwise complex computational problem.

Another interesting design consideration involved the distinction between recurring and nonrecurring events. During development, I realized that a nonrecurring event could be represented as a daily recurring event with a termination criterion of one occurrence. Although this approach could eliminate some conditional logic, I ultimately retained an explicit recurrence frequency of NONE. This decision makes the data model more accurately reflect the user's intent and avoids introducing an artificial recurrence pattern for an event that does not repeat. Evaluating these alternatives reinforced the importance of balancing algorithmic simplicity with semantic clarity.

One of the most challenging aspects of the implementation was handling calendar irregularities and recurrence boundaries. Weekly recurrence patterns can produce multiple occurrences within a single week, while monthly and yearly patterns must accommodate varying month lengths and leap years. Calculating the number of occurrences preceding a requested date range was also necessary to enforce occurrence-count termination criteria without enumerating historical occurrences. These challenges reinforced the importance of identifying boundary conditions when designing algorithms and developing corresponding unit tests.

Testing the enhanced application on a physical Android device also revealed issues that were not apparent during emulator testing. For example, the longer date format caused event times to overlap the Delete button. I corrected this issue by modifying the layout constraints and displaying the time on a separate line. Testing on a physical device also allowed me to verify actual SMS delivery for recurring and nonrecurring events and confirm that reopening the application did not generate duplicate reminders.

Overall, this enhancement reinforced the importance of considering data representation, algorithmic efficiency, testability, and user experience as interconnected aspects of software development. Rather than treating recurrence as an isolated feature, I needed to consider how the algorithms would interact with the application's persistence layer, asynchronous architecture, user interface, and existing notification functionality.
