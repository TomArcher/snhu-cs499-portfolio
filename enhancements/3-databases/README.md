# CS-499: Computer Science Capstone - Enhancement Three - Databases

[View enhanced application source code](https://github.com/TomArcher/snhu-cs499-portfolio/tree/main/enhancements/3-databases/EventTrackerApp)

[Original enhancement narrative (Word)](./Enhancement%20Three%20-%20Databases.docx)

## Artifact Description

For the Databases enhancement, I continued working with Event Tracker, an Android application I originally developed for CS-360: Mobile Architecture and Programming. The application was written in Java and uses the Room persistence library with a local SQLite database to manage event information. The previous two enhancements focused on improving the application's architecture through asynchronous database operations and extending its functionality to support recurring events.

The application previously let users associate text with events but did not support image attachments. For this enhancement, I extended the database schema to support a one-to-many relationship between events and image attachments. Users can now associate up to five images with an existing event and subsequently view or remove those images.

The application stores images as binary large objects (BLOBs) in a separate database table. Each image is resized and compressed before storage, with an enforced maximum size of approximately one megabyte (MB) per image. Referential integrity is maintained through foreign key constraints, where an event's associated attachments are automatically removed when the owning event is deleted.

In addition to extending the application's functionality, this enhancement introduced explicit database schema migration and repository-level ownership validation. These improvements address data preservation, database integrity, resource management, and preventing unauthorized access to image attachments.

## Justification for Inclusion

I selected Event Tracker for this enhancement because implementing image attachments presented an opportunity to expand my knowledge of relational database design, schema migration, referential integrity, and data security. Although the previous enhancements involved database operations, this enhancement required more extensive consideration of how data is structured, stored, protected, and maintained.

One of the most important design decisions was whether to store images directly in the database as BLOBs or store them in the file system and maintain references to those files in the database. Although file-based storage would reduce database size, it would also add complexity in maintaining consistency between the database and the file system. For example, deleting an event would require coordinating the deletion of database records and their associated image files. 

Given the application's anticipated storage requirements, I selected BLOB storage and imposed limits on both the quantity of attachments per event and the size of each attachment. This approach let me use SQLite's foreign key constraints and cascading deletion capabilities without adding separate file-management logic.

Another important consideration was preserving existing user and event information when modifying the database schema. Rather than relying on Room's destructive migration option, I implemented an explicit migration that adds the new table and its associated index without recreating existing tables.

This enhancement also demonstrates my ability to anticipate potential security vulnerabilities. Rather than relying exclusively on the user interface to restrict access to attachments, I implemented ownership validation within the repository layer. This approach provides an additional layer of protection against unauthorized attachment operations. Additionally, storing image attachments outside the database could introduce data integrity issues if another application or user could access and subsequently modify or delete those files. Storing images directly in the database eliminates the need to keep database records consistent with separately stored image files.

The resulting implementation demonstrates my ability to evaluate alternative storage strategies, design relational database structures, manage schema changes, and incorporate security considerations into the application's persistence layer.

## Enhancement and Course Outcomes

The primary objective of this enhancement was to extend the application's database capabilities while maintaining data integrity, preserving existing information, and addressing potential security vulnerabilities. To accomplish this, I developed an EventAttachment entity and an associated data access object (DAO). Each attachment contains a unique identifier, a foreign key referencing its associated event, and the binary image data. I also created an index on the foreign key column to facilitate attachment retrieval.

I configured the foreign key constraint to perform cascading deletions. This delegates responsibility for maintaining referential integrity to the database engine rather than requiring the application to explicitly delete associated attachments when an event is deleted.

To accommodate the modified database schema, I incremented the database version from four to five and implemented an explicit Room migration. I also removed the destructive migration configuration to prevent unsupported schema migrations from silently deleting existing user and event information.

Another important consideration was managing the application's storage and memory requirements. I implemented image-processing logic that preserves an image's aspect ratio while limiting its maximum dimensions to 1920 pixels. The application progressively reduces JPEG compression quality until the resulting image satisfies the maximum storage size. These operations execute on a background thread using the asynchronous repository architecture developed during the first enhancement.

These improvements satisfy Course Outcome 3 by demonstrating my ability to evaluate alternative storage strategies and manage trade-offs involving storage requirements, processing overhead, data integrity, and implementation complexity.

The enhancement satisfies Course Outcome 4 by applying relational database design principles, foreign key constraints, indexing, database transactions, schema migration, and Android image-processing APIs to implement a practical solution. I developed and executed automated database tests covering foreign key enforcement, cascading deletion, preservation of unrelated records, and schema migration. I also performed manual testing on a physical Android device to verify attachment insertion, retrieval, removal, persistence, and capacity restrictions.

The enhancement addresses Course Outcome 5 by incorporating security considerations into the application's persistence layer. Each attachment operation validates event ownership, and attachment retrieval and deletion additionally verify that the requested attachment belongs to the specified event. The repository also enforces attachment size and quantity restrictions independently of the user interface. I used a database transaction to ensure that ownership validation, attachment count verification, and insertion execute as a single atomic operation.

To verify that ownership validation operates independently of the user interface, I developed an automated repository test that attempts to associate an image with an event belonging to another user. The test confirmed that the repository rejects the operation by returning a SecurityException.

My original outcome-coverage plan remains unchanged. Although this enhancement also addresses Course Outcomes 3 and 4, its primary contribution to my ePortfolio is demonstrating Course Outcome 5 by identifying and mitigating potential security vulnerabilities and data integrity issues.

## Reflection

One of the most interesting aspects of this enhancement was examining the Java source code generated by Room. This reminded me of working with embedded SQL precompilers earlier in my software development career. Although the underlying technologies differ, both approaches generate database-access code from higher-level declarations. Examining Room's generated implementation gave me a better understanding of how entity definitions, DAO interfaces, and annotations translate into executable database operations.

One of the most important lessons I learned involved database schema migration. During development, I discovered that existing user and event information was no longer present in the database. Although I could not conclusively determine the cause of the data loss, the experience reinforced the risks associated with destructive migration configurations. It also demonstrated the importance of developing and testing migration logic before deploying database schema changes. I subsequently verified through automated testing that the migration from version four to version five preserved existing user information, event information, and recurrence rules.

Another interesting discovery involved foreign key enforcement in SQLite. While examining the database in Android Studio's Database Inspector, I noticed a discrepancy between the reported foreign key enforcement setting and the code generated by Room. Rather than assuming that the generated code behaved as expected, I developed automated tests to verify that the database rejected attachments referencing nonexistent events and automatically removed associated attachments when an event was deleted. This experience reinforced the importance of verifying actual behavior rather than relying exclusively on configuration settings or source code inspection.

This enhancement also reinforced the importance of considering security during the design phase rather than treating it as a separate development activity. Decisions involving image storage, ownership validation, attachment size restrictions, and database transactions were incorporated into the design to address potential vulnerabilities before they became problems. Implementing restrictions within the repository rather than relying exclusively on the user interface also demonstrated the value of a defense-in-depth approach.

Overall, this enhancement reinforced the importance of viewing database design as more than defining tables and implementing CRUD operations. A well-designed persistence layer must also consider data integrity, security, resource consumption, and the preservation of existing information as an application evolves. Completing this enhancement also demonstrated how the architectural improvements implemented during the first enhancement provided a foundation for extending the application's database capabilities without introducing unnecessary architectural changes.
