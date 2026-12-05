package uk.ac.ebi.protvar.service;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import uk.ac.ebi.protvar.config.RetentionProperties;
import uk.ac.ebi.protvar.model.response.DownloadState;
import uk.ac.ebi.protvar.model.response.DownloadStatus;
import uk.ac.ebi.protvar.store.KeyValueStore;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DownloadStatusProgressTest {

    private final AtomicReference<Object> stored = new AtomicReference<>();
    private final DownloadStatusService svc;

    DownloadStatusProgressTest() {
        KeyValueStore kv = mock(KeyValueStore.class);
        when(kv.get(anyString())).thenAnswer(i -> stored.get());
        doAnswer(i -> { stored.set(i.getArgument(1)); return null; })
                .when(kv).set(anyString(), any(), any(Duration.class));
        svc = new DownloadStatusService(kv, new RetentionProperties());
        ReflectionTestUtils.setField(svc, "cacheVersion", "v1");
    }

    private DownloadStatus status() {
        return (DownloadStatus) stored.get();
    }

    @Test
    void progressThenReady() {
        svc.markQueued("j");
        svc.markProgress("j", 10);             // not processing yet: ignored
        assertNull(status().getProgress());
        svc.markProcessing("j", 1);
        svc.markProgress("j", 40);
        assertEquals(40, status().getProgress());
        svc.markReady("j", 123);
        assertEquals(DownloadState.READY, status().getState());
        assertEquals(100, status().getProgress());
    }

    @Test
    void pageDownloadReadyHasNoProgress() {
        svc.markQueued("p");
        svc.markProcessing("p", 1);
        svc.markReady("p", 1);
        assertNull(status().getProgress());
    }

    @Test
    void redeliveryStartsAgain() {
        svc.markQueued("r");
        svc.markProcessing("r", 1);
        svc.markProgress("r", 70);
        svc.markProcessing("r", 2);
        assertNull(status().getProgress());
    }
}
