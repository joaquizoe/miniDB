package joaquizoe.minidb.storage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DiskManagerTest {

    @TempDir
    Path tempDir;

    private DiskManager dm;

    @BeforeEach
    void setUp() throws IOException {
        dm = new DiskManager(
                tempDir.resolve("test.db").toString()
        );
    }

    @AfterEach
    void tearDown() throws IOException {
        dm.close();
    }

    @Test
    void getPageCount() throws IOException {
        assertEquals(0, dm.getPageCount());

        dm.allocatePage();

        assertEquals(1, dm.getPageCount());
    }

    @Test
    void allocatePage() throws IOException {
        assertEquals(0, dm.allocatePage());
        assertEquals(1, dm.allocatePage());
        assertEquals(2, dm.allocatePage());
        assertEquals(3, dm.allocatePage());
    }

    @Test
    void readPage() throws Exception {
        long pageID = dm.allocatePage();
        byte[] expected = new byte[DiskManager.PAGE_SIZE];

        assertArrayEquals(expected, dm.readPage(pageID));
    }

    @Test
    void writePage() throws IOException {
        long pageID = dm.allocatePage();
        byte[] data = new byte[DiskManager.PAGE_SIZE];

        data[0] = 10;
        data[1] = 20;
        data[2] = 30;

        dm.writePage(pageID, data);

        assertArrayEquals(data, dm.readPage(pageID));
    }

    @Test
    void invalidPageID() throws IOException {
        assertThrows(IllegalArgumentException.class,
                () -> dm.readPage(-1));

        assertThrows(IllegalArgumentException.class,
                () -> dm.readPage(1));
    }

    @Test
    void invalidPageSize() throws IOException {
        long pageID = dm.allocatePage();
        byte[] data = new byte[100];

        assertThrows(IllegalArgumentException.class,
                () -> dm.writePage(pageID, data));
    }

    @Test
    void testPersistence() throws IOException {
        long pageID = dm.allocatePage();
        byte[] data = new byte[DiskManager.PAGE_SIZE];

        data[0] = 100;

        dm.writePage(pageID, data);
        dm.close();

        dm = new DiskManager(
                tempDir.resolve("test.db").toString()
        );

        assertEquals(1, dm.getPageCount());
        assertArrayEquals(data, dm.readPage(pageID));
    }

    @Test
    void close() throws IOException {
        dm.close();

        assertThrows(IOException.class,
                () -> dm.getPageCount());
    }
}