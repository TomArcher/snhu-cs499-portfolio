package com.thomasarcher.eventtrackerapp;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * Define database operations for event attachments.
 */
@Dao
public interface EventAttachmentDao {

    /**
     * Insert an attachment.
     *
     * @param attachment Attachment to insert
     * @return Database-generated attachment ID
     */
    @Insert
    long insert(EventAttachment attachment);

    /**
     * Retrieve attachment IDs associated with an event.
     *
     * @param eventId Associated event ID
     * @return List of attachment IDs
     */
    @Query("SELECT id FROM event_attachments " +
            "WHERE eventId = :eventId ORDER BY id")
    List<Integer> getAttachmentIds(int eventId);

    /**
     * Retrieve the binary image data for an attachment.
     *
     * @param attachmentId Attachment ID
     * @return Binary image data
     */
    @Query("SELECT imageData FROM event_attachments " +
            "WHERE id = :attachmentId")
    byte[] getImageData(int attachmentId);

    /**
     * Count the attachments associated with an event.
     *
     * @param eventId Associated event ID
     * @return Number of attachments
     */
    @Query("SELECT COUNT(*) FROM event_attachments " +
            "WHERE eventId = :eventId")
    int getAttachmentCount(int eventId);

    /**
     * Delete an individual attachment.
     *
     * @param attachmentId Attachment ID
     * @return Number of deleted records
     */
    @Query("DELETE FROM event_attachments " +
            "WHERE id = :attachmentId")
    int delete(int attachmentId);
}