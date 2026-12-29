package joaquizoe.minidb.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PageTest {

    @TempDir
    Path tempDir;

    private Page page;

    @BeforeEach
    void setUp() {
        page = new Page(0);
    }

    @Test
    void emptyPage() {
        assertEquals(0, page.getPageID());
        assertEquals(0, page.getRecordCount());
        assertEquals(8, page.getFreeSpaceOffset());
        assertEquals(4088, page.getFreeSpace());
    }

    @Test
    void insertSingleRecord() {
        byte[] record = new byte[100];

        record[0] = 10;
        record[1] = 20;
        record[3] = 30;

        page.insertRecord(record);

        assertEquals(0, page.getPageID());
        assertEquals(1, page.getRecordCount());
        assertEquals(112, page.getFreeSpaceOffset());
        assertEquals(3984, page.getFreeSpace());

        assertArrayEquals(record, page.readRecord(0));
    }

    @Test
    void insertMultipleRecords() {
        byte[] record1 = new byte[100];
        byte[] record2 = new byte[200];
        byte[] record3 = new byte[300];

        assertTrue(page.insertRecord(record1));
        assertTrue(page.insertRecord(record2));
        assertTrue(page.insertRecord(record3));

        assertEquals(3, page.getRecordCount());
        assertEquals(620, page.getFreeSpaceOffset());
        assertEquals(3476, page.getFreeSpace());

        assertArrayEquals(record1, page.readRecord(0));
        assertArrayEquals(record2, page.readRecord(1));
        assertArrayEquals(record3, page.readRecord(2));
    }

    @Test
    void insertFullPage() {
        byte[] record1 = new byte[4084];
        byte[] record2 = new byte[1];

        page.insertRecord(record1);

        assertFalse(page.insertRecord(record2));

        assertEquals(1, page.getRecordCount());
        assertEquals(4096, page.getFreeSpaceOffset());
    }

    @Test
    void readRecord() {
        byte[] record = new byte[100];

        record[0] = 10;
        record[1] = 20;
        record[2] = 30;

        page.insertRecord(record);

        assertArrayEquals(record, page.readRecord(0));
    }

    @Test
    void invalidRecordID() {
        assertThrows(IllegalArgumentException.class,
                () -> page.readRecord(-1));

        assertThrows(IllegalArgumentException.class,
                () -> page.readRecord(1));
    }

    @Test
    void deleteFirstRecord() {
        byte[] record1 = new byte[100];
        byte[] record2 = new byte[200];
        byte[] record3 = new byte[300];

        record1[0] = 10;
        record2[0] = 20;
        record3[0] = 30;

        page.insertRecord(record1);
        page.insertRecord(record2);
        page.insertRecord(record3);

        page.deleteRecord(0);

        assertEquals(2, page.getRecordCount());
        assertArrayEquals(record2, page.readRecord(0));
        assertArrayEquals(record3, page.readRecord(1));
        assertEquals(516, page.getFreeSpaceOffset());
        assertEquals(3580, page.getFreeSpace());
    }

    @Test
    void deleteMiddleRecord() {
        byte[] record1 = new byte[100];
        byte[] record2 = new byte[200];
        byte[] record3 = new byte[300];

        record1[0] = 10;
        record2[0] = 20;
        record3[0] = 30;

        page.insertRecord(record1);
        page.insertRecord(record2);
        page.insertRecord(record3);

        page.deleteRecord(1);

        assertEquals(2, page.getRecordCount());
        assertArrayEquals(record1, page.readRecord(0));
        assertArrayEquals(record3, page.readRecord(1));
        assertEquals(416, page.getFreeSpaceOffset());
        assertEquals(3680, page.getFreeSpace());
    }

    @Test
    void updateFirstRecord() {
        byte[] record1 = new byte[100];
        byte[] record2 = new byte[200];
        byte[] record3 = new byte[300];

        byte[] newRecord = new byte[400];

        record1[0] = 10;
        record2[0] = 20;
        record3[0] = 30;

        newRecord[0] = 40;


        page.insertRecord(record1);
        page.insertRecord(record2);
        page.insertRecord(record3);

        page.updateRecord(0, newRecord);

        assertArrayEquals(newRecord, page.readRecord(2));
        assertEquals(920, page.getFreeSpaceOffset());
        assertEquals(3176, page.getFreeSpace());
    }

    @Test
    void updateMiddleRecord() {
        byte[] record1 = new byte[100];
        byte[] record2 = new byte[200];
        byte[] record3 = new byte[300];

        byte[] newRecord = new byte[400];

        record1[0] = 10;
        record2[0] = 20;
        record3[0] = 30;

        newRecord[0] = 40;


        page.insertRecord(record1);
        page.insertRecord(record2);
        page.insertRecord(record3);

        page.updateRecord(1, newRecord);

        assertArrayEquals(newRecord, page.readRecord(2));
        assertEquals(820, page.getFreeSpaceOffset());
        assertEquals(3276, page.getFreeSpace());
    }

    @Test
    void saveAndLoadPage() throws IOException {
        String filename = tempDir.resolve("test.db").toString();

        DiskManager dm = new DiskManager(filename);

        long pageID = dm.allocatePage();

        Page original = new Page(pageID);

        byte[] record = {10, 20, 30};

        original.insertRecord(record);

        dm.writePage(pageID, original.getData());

        dm.close();

        dm = new DiskManager(filename);

        byte[] data = dm.readPage(pageID);

        Page loaded = new Page(pageID, data);

        dm.close();

        assertEquals(1, loaded.getRecordCount());
        assertEquals(15, loaded.getFreeSpaceOffset());
        assertArrayEquals(record, loaded.readRecord(0));
    }
}