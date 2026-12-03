package com.thomasarcher.eventtrackerapp;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.runner.RunWith;

import android.database.sqlite.SQLiteConstraintException;
import androidx.sqlite.db.SupportSQLiteDatabase;

import org.junit.Test;

import android.database.Cursor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Test database relationships and referential integrity.
 */
@RunWith(AndroidJUnit4.class)
public class EventDatabaseTest {

    private EventDatabase database;

    /**
     * Create an isolated in-memory database before each test.
     */
    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();

        database = Room.inMemoryDatabaseBuilder(
                context,
                EventDatabase.class
        ).build();
    }

    /**
     * Close the database after each test.
     */
    @After
    public void tearDown() {
        database.close();
    }

    /**
     * Verify that an attachment cannot reference a nonexistent event.
     */
    @Test(expected = SQLiteConstraintException.class)
    public void insertAttachmentWithInvalidEventId() {

        // Arrange
        SupportSQLiteDatabase sqliteDatabase =
                database.getOpenHelper().getWritableDatabase();

        int eventId = 999;
        byte[] imageData = {1, 2, 3};

        // Act and Assert
        sqliteDatabase.execSQL(
                "INSERT INTO event_attachments (eventId, imageData) " +
                        "VALUES (?, ?)",
                new Object[]{eventId, imageData}
        );
    }

    /**
     * Verify that an attachment can reference an existing event.
     */
    @Test
    public void insertAttachmentWithValidEventId() {

        // Arrange
        SupportSQLiteDatabase sqliteDatabase =
                database.getOpenHelper().getWritableDatabase();

        int eventId = 1;
        byte[] imageData = {1, 2, 3};

        sqliteDatabase.execSQL(
                "INSERT INTO events (id, userId, title) " +
                        "VALUES (?, ?, ?)",
                new Object[]{eventId, 1, "Test Event"}
        );

        // Act
        sqliteDatabase.execSQL(
                "INSERT INTO event_attachments (eventId, imageData) " +
                        "VALUES (?, ?)",
                new Object[]{eventId, imageData}
        );

        // Assert
        try (Cursor cursor = sqliteDatabase.query(
                "SELECT COUNT(*) FROM event_attachments")) {

            assertTrue(cursor.moveToFirst());
            assertEquals(1, cursor.getInt(0));
        }
    }

    /**
     * Verify that deleting an event automatically deletes
     * its associated attachments.
     */
    @Test
    public void deleteEventCascadesToAttachments() {

        // Arrange
        SupportSQLiteDatabase sqliteDatabase =
                database.getOpenHelper().getWritableDatabase();

        int eventId = 1;
        byte[] imageData = {1, 2, 3};

        sqliteDatabase.execSQL(
                "INSERT INTO events (id, userId, title) " +
                        "VALUES (?, ?, ?)",
                new Object[]{eventId, 1, "Test Event"}
        );

        for (int i = 0; i < 3; i++) {
            sqliteDatabase.execSQL(
                    "INSERT INTO event_attachments (eventId, imageData) " +
                            "VALUES (?, ?)",
                    new Object[]{eventId, imageData}
            );
        }

        // Act
        sqliteDatabase.execSQL(
                "DELETE FROM events WHERE id = ?",
                new Object[]{eventId}
        );

        // Assert
        try (Cursor cursor = sqliteDatabase.query(
                "SELECT COUNT(*) FROM event_attachments")) {

            assertTrue(cursor.moveToFirst());
            assertEquals(0, cursor.getInt(0));
        }
    }

    /**
     * Verify that deleting an event preserves attachments
     * associated with other events.
     */
    @Test
    public void deleteEventPreservesUnrelatedAttachments() {

        // Arrange
        SupportSQLiteDatabase sqliteDatabase =
                database.getOpenHelper().getWritableDatabase();

        int firstEventId = 1;
        int secondEventId = 2;
        byte[] imageData = {1, 2, 3};

        sqliteDatabase.execSQL(
                "INSERT INTO events (id, userId, title) " +
                        "VALUES (?, ?, ?)",
                new Object[]{firstEventId, 1, "First Event"}
        );

        sqliteDatabase.execSQL(
                "INSERT INTO events (id, userId, title) " +
                        "VALUES (?, ?, ?)",
                new Object[]{secondEventId, 1, "Second Event"}
        );

        sqliteDatabase.execSQL(
                "INSERT INTO event_attachments (eventId, imageData) " +
                        "VALUES (?, ?)",
                new Object[]{firstEventId, imageData}
        );

        sqliteDatabase.execSQL(
                "INSERT INTO event_attachments (eventId, imageData) " +
                        "VALUES (?, ?)",
                new Object[]{secondEventId, imageData}
        );

        // Act
        sqliteDatabase.execSQL(
                "DELETE FROM events WHERE id = ?",
                new Object[]{firstEventId}
        );

        // Assert
        try (Cursor cursor = sqliteDatabase.query(
                "SELECT eventId FROM event_attachments")) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());
            assertEquals(secondEventId, cursor.getInt(0));
        }
    }
}