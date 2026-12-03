package com.thomasarcher.eventtrackerapp;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Represents an image attachment associated with an event.
 */
@Entity(
        tableName = "event_attachments",
        foreignKeys = @ForeignKey(
                entity = Event.class,
                parentColumns = "id",
                childColumns = "eventId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = @Index("eventId")
)
public class EventAttachment {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int eventId;

    @NonNull
    private byte[] imageData;

    /**
     * Create an image attachment for an event.
     *
     * @param eventId Associated event ID
     * @param imageData Image data
     */
    public EventAttachment(int eventId, @NonNull byte[] imageData) {
        this.eventId = eventId;
        this.imageData = imageData;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    @NonNull
    public byte[] getImageData() {
        return imageData;
    }

    public void setImageData(@NonNull byte[] imageData) {
        this.imageData = imageData;
    }
}