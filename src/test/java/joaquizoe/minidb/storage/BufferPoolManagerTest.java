package joaquizoe.minidb.storage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class BufferPoolManagerTest {

    private DiskManager diskManager;
    private BufferPoolManager bufferPoolManager;


    @BeforeEach
    void setUp() throws IOException {
        diskManager = new DiskManager("test.db");
        bufferPoolManager = new BufferPoolManager(3, diskManager);
    }

    @AfterEach
    void tearDown() throws IOException {
        diskManager.close();
        Files.deleteIfExists(Path.of("test.db"));
    }

    @Test
    void fetchPage() throws IOException {
        long pageID = diskManager.allocatePage();

        Page result = bufferPoolManager.fetchPage(pageID);

        assertNotNull(result);
        assertEquals(pageID, result.getPageID());
    }

    @Test
    void loadPage() throws IOException {
        long pageID = diskManager.allocatePage();
        BufferFrame frame = new BufferFrame();

        Page result = bufferPoolManager.loadPage(frame, pageID);

        assertNotNull(result);
        assertEquals(pageID, result.getPageID());
        assertEquals(result, frame.getPage());
        assertTrue(frame.isPinned());
    }

    @Test
    void unpinPage() throws IOException {
        long pageID = diskManager.allocatePage();

        bufferPoolManager.fetchPage(pageID);

        assertDoesNotThrow(() -> bufferPoolManager.unpinPage(pageID, false));
    }

    @Test
    void unpinPageNotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> bufferPoolManager.unpinPage(999, false));
    }

    @Test
    void flushPage() throws IOException {
        long pageID = diskManager.allocatePage();

        bufferPoolManager.fetchPage(pageID);
        bufferPoolManager.unpinPage(pageID, true);

        assertDoesNotThrow(() -> bufferPoolManager.flushPage(pageID));
    }

    @Test
    void flushAllPages() throws IOException {
        long pageID1 = diskManager.allocatePage();
        long pageID2 = diskManager.allocatePage();

        bufferPoolManager.fetchPage(pageID1);
        bufferPoolManager.fetchPage(pageID2);

        bufferPoolManager.unpinPage(pageID1, true);
        bufferPoolManager.unpinPage(pageID2, false);

        assertDoesNotThrow(() -> bufferPoolManager.flushAllPages());
    }

    @Test
    void getPoolSize() {
        assertEquals(3, bufferPoolManager.getPoolSize());
    }
}