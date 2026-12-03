package com.thomasarcher.eventtrackerapp;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class EventRepositoryTest {

    private EventRepository repository;
    private Event event;
    private int eventId;

    private static final int OWNER_ID = 10001;
    private static final int OTHER_USER_ID = 10002;

    /**
     * Create an event for ownership validation tests.
     */
    @Before
    public void setUp() throws InterruptedException {

        Context context =
                ApplicationProvider.getApplicationContext();

        repository = EventRepository.getInstance(context);

        event = new Event(
                OWNER_ID,
                "Repository Security Test",
                "12/15/2026",
                "10:00 AM",
                "Temporary test event");

        TestCallback<Long> callback = new TestCallback<>();

        repository.insertEvent(event, callback);

        callback.awaitCompletion();

        assertNull(callback.error.get());
        assertNotNull(callback.result.get());

        eventId = callback.result.get().intValue();
        event.setId(eventId);
    }

    /**
     * Remove the temporary event and its attachments.
     */
    @After
    public void tearDown() throws InterruptedException {

        if (eventId > 0) {

            TestCallback<Void> callback = new TestCallback<>();

            repository.deleteEvent(event, callback);

            callback.awaitCompletion();

            assertNull(callback.error.get());
        }
    }

    /**
     * Verify that another user cannot attach an image
     * to an event they do not own.
     */
    @Test
    public void rejectAttachmentInsertionByNonOwner()
            throws InterruptedException {

        // Arrange
        byte[] imageData = {1, 2, 3, 4, 5};
        TestCallback<Long> callback = new TestCallback<>();

        // Act
        repository.insertAttachment(
                eventId,
                OTHER_USER_ID,
                imageData,
                callback);

        callback.awaitCompletion();

        // Assert
        assertTrue(callback.error.get() instanceof SecurityException);
        assertNull(callback.result.get());
    }

    /**
     * Capture asynchronous repository results for assertions
     * on the instrumentation test thread.
     */
    private static class TestCallback<T>
            implements EventRepository.RepositoryCallback<T> {

        private final CountDownLatch latch =
                new CountDownLatch(1);

        private final AtomicReference<T> result =
                new AtomicReference<>();

        private final AtomicReference<Exception> error =
                new AtomicReference<>();

        @Override
        public void onSuccess(T value) {

            result.set(value);
            latch.countDown();
        }

        @Override
        public void onError(Exception exception) {

            error.set(exception);
            latch.countDown();
        }

        private void awaitCompletion()
                throws InterruptedException {

            assertTrue(
                    "Repository operation timed out.",
                    latch.await(10, TimeUnit.SECONDS));
        }
    }
}