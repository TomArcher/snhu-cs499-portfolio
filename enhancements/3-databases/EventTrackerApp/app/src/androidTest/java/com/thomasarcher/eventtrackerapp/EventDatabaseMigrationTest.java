package com.thomasarcher.eventtrackerapp;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.runner.RunWith;

import android.database.sqlite.SQLiteDatabase;

import android.database.Cursor;

import androidx.room.Room;
import androidx.sqlite.db.SupportSQLiteDatabase;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.thomasarcher.eventtrackerapp.recurrence.RecurrenceRule;
import com.thomasarcher.eventtrackerapp.recurrence.RecurrenceRuleConverter;
import com.thomasarcher.eventtrackerapp.recurrence.RecurrenceFrequency;
import com.thomasarcher.eventtrackerapp.recurrence.RecurrenceEndType;

import static org.junit.Assert.assertArrayEquals;

/**
 * Test nondestructive database schema migrations.
 */
@RunWith(AndroidJUnit4.class)
public class EventDatabaseMigrationTest {

    private static final String TEST_DATABASE_NAME =
            "migration_test.db";

    private Context context;

    /**
     * Initialize the migration test environment.
     */
    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(TEST_DATABASE_NAME);
    }

    /**
     * Remove the temporary migration test database.
     */
    @After
    public void tearDown() {
        context.deleteDatabase(TEST_DATABASE_NAME);
    }

    /**
     * Create a database using the version 4 schema.
     */
    private void createVersion4Database() {

        try (SQLiteDatabase database = context.openOrCreateDatabase(
                TEST_DATABASE_NAME,
                Context.MODE_PRIVATE,
                null)) {

            // Create and serialize a recurring event rule.
            String recurrenceRule =
                    RecurrenceRuleConverter.fromRecurrenceRule(
                            RecurrenceRule.daily(2).endAfter(10)
                    );

            // Create the original events table.
            database.execSQL(
                    "CREATE TABLE events (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "userId INTEGER NOT NULL, " +
                            "title TEXT, " +
                            "date TEXT, " +
                            "time TEXT, " +
                            "description TEXT, " +
                            "recurrenceRule TEXT)"
            );

            // Create the original users table.
            database.execSQL(
                    "CREATE TABLE users (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "username TEXT, " +
                            "password TEXT)"
            );

            // Insert a test user.
            database.execSQL(
                    "INSERT INTO users (id, username, password) " +
                            "VALUES (?, ?, ?)",
                    new Object[]{1, "testuser", "testpassword"}
            );

            // Insert a test event.
            database.execSQL(
                    "INSERT INTO events " +
                            "(id, userId, title, date, time, description, recurrenceRule) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    new Object[]{
                            1,
                            1,
                            "Migration Test Event",
                            "12/15/2026",
                            "10:00 AM",
                            "Verify data preservation",
                            recurrenceRule
                    }
            );

            // Set the database schema version.
            database.setVersion(4);
        }
    }

    /**
     * Verify that migrating from version 4 to version 5
     * preserves existing user and event records.
     */
    @Test
    public void migrateVersion4ToVersion5PreservesData() {

        // Arrange
        createVersion4Database();

        EventDatabase database = Room.databaseBuilder(
                        context,
                        EventDatabase.class,
                        TEST_DATABASE_NAME)
                .addMigrations(EventDatabase.MIGRATION_4_5)
                .build();

        try {

            // Act
            SupportSQLiteDatabase sqliteDatabase =
                    database.getOpenHelper().getWritableDatabase();

            // Assert the database version.
            assertEquals(5, sqliteDatabase.getVersion());

            // Verify user data.
            try (Cursor cursor = sqliteDatabase.query(
                    "SELECT id, username, password FROM users")) {

                assertEquals(1, cursor.getCount());
                assertTrue(cursor.moveToFirst());

                assertEquals(1, cursor.getInt(0));
                assertEquals("testuser", cursor.getString(1));
                assertEquals("testpassword", cursor.getString(2));
            }

            // Verify event data.
            try (Cursor cursor = sqliteDatabase.query(
                    "SELECT id, userId, title, date, time, " +
                            "description, recurrenceRule FROM events")) {

                assertEquals(1, cursor.getCount());
                assertTrue(cursor.moveToFirst());

                assertEquals(1, cursor.getInt(0));
                assertEquals(1, cursor.getInt(1));
                assertEquals("Migration Test Event", cursor.getString(2));
                assertEquals("12/15/2026", cursor.getString(3));
                assertEquals("10:00 AM", cursor.getString(4));
                assertEquals("Verify data preservation", cursor.getString(5));
                // Verify the preserved recurrence rule.
                RecurrenceRule rule =
                        RecurrenceRuleConverter.toRecurrenceRule(
                                cursor.getString(6));

                assertEquals(RecurrenceFrequency.DAILY, rule.getFrequency());
                assertEquals(2, rule.getInterval());
                assertEquals(RecurrenceEndType.OCCURRENCE_COUNT, rule.getEndType());
                assertEquals(10, rule.getOccurrenceCount());
            }

            // Verify that the attachment table exists and is empty.
            try (Cursor cursor = sqliteDatabase.query(
                    "SELECT COUNT(*) FROM event_attachments")) {

                assertTrue(cursor.moveToFirst());
                assertEquals(0, cursor.getInt(0));
            }

            // Insert an attachment for the migrated event.
            byte[] imageData = {1, 2, 3, 4, 5};

            sqliteDatabase.execSQL(
                    "INSERT INTO event_attachments (eventId, imageData) " +
                            "VALUES (?, ?)",
                    new Object[]{1, imageData}
            );

            // Verify the persisted attachment.
            try (Cursor cursor = sqliteDatabase.query(
                    "SELECT eventId, imageData FROM event_attachments")) {

                assertEquals(1, cursor.getCount());
                assertTrue(cursor.moveToFirst());
                assertEquals(1, cursor.getInt(0));
                assertArrayEquals(imageData, cursor.getBlob(1));
            }
        } finally {
            database.close();
        }
    }

}