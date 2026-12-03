package com.thomasarcher.eventtrackerapp;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.thomasarcher.eventtrackerapp.recurrence.RecurrenceRuleConverter;

/**
 * Room database used to store application events and user accounts.
 */
@Database(
        entities = {
                Event.class,
                User.class,
                EventAttachment.class
        },
        version = 5,
        exportSchema = false
)
@TypeConverters(RecurrenceRuleConverter.class)
public abstract class EventDatabase extends RoomDatabase {

    /**
     * Migrate the database from version 4 to version 5
     * without deleting existing user or event records.
     */
    public static final Migration MIGRATION_4_5 = new Migration(4, 5) {

        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS event_attachments (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "eventId INTEGER NOT NULL, " +
                            "imageData BLOB NOT NULL, " +
                            "FOREIGN KEY(eventId) REFERENCES events(id) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE)"
            );

            database.execSQL(
                    "CREATE INDEX IF NOT EXISTS " +
                            "index_event_attachments_eventId " +
                            "ON event_attachments(eventId)"
            );
        }
    };

    /**
     * Returns the Data Access Object (DAO) for event operations.
     *
     * @return EventDao instance
     */
    public abstract EventDao eventDao();

    /**
     * Returns the Data Access Object (DAO) for user operations.
     *
     * @return UserDao instance
     */
    public abstract UserDao userDao();

    /**
     * Return the Data Access Object (DAO) for attachment operations.
     *
     * @return EventAttachmentDao instance
     */
    public abstract EventAttachmentDao eventAttachmentDao();
}