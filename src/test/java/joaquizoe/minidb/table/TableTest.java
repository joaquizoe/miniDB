package joaquizoe.minidb.table;

import joaquizoe.minidb.storage.DiskManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TableTest {

    private Table table;
    private Schema schema;
    private DiskManager diskManager;
    private Object[] student1;
    private Object[] student2;
    private Object[] student3;


    @BeforeEach
    void setUp() throws IOException {
        schema = new Schema(List.of(
                new Column("id", DataType.INT),
                new Column("name", DataType.VARCHAR),
                new Column("age", DataType.INT)

        ));

        diskManager = new DiskManager("test.db");

        table = new Table("Student", schema, diskManager);

        student1 = new Object[]{1, "Alice", 18};
        student2 = new Object[]{2, "John", 22};
        student3 = new Object[]{3, "Mark", 20};

        table.insertRecord(student1);
        table.insertRecord(student2);
        table.insertRecord(student3);
    }

    @AfterEach
    void tearDown() throws IOException {
        diskManager.close();
        Files.deleteIfExists(Path.of("test.db"));

    }

    @Test
    void insertRecord() throws IOException {
        Object[] student4 = {4, "Stacy", 19};

        table.insertRecord(student4);

        assertEquals(4, table.getRecordCount());
        assertEquals("Stacy", table.getAllRecords()
                .get(3).getValue("name"));
    }

    @Test
    void insertMultipleRecords() throws IOException {
        assertEquals(3, table.getRecordCount());
    }

    @Test
    void deleteFirstRecord() throws IOException {
        table.deleteRecord("id", 1);

        assertEquals(2, table.getRecordCount());
        assertEquals("John", table.getAllRecords()
                .get(0).getValue("name"));
    }

    @Test
    void deleteMiddleRecord() throws IOException {
        table.deleteRecord("id", 2);

        assertEquals(2, table.getRecordCount());
        assertEquals("Mark", table.getAllRecords()
                .get(1).getValue("name"));
    }

    @Test
    void updateRecord() throws IOException {
        table.updateRecord("id", 1,
                "name", "Stacy");

        assertEquals("Stacy", table.getAllRecords()
                .get(2).getValue("name"));
    }

    @Test
    void findFirstRecord() throws IOException {
        List<Record> results = table.findRecords("id", 1);

        Object[] expected = {1, "Alice", 18};
        Object[] actual = results.get(0).getValues(0);

        assertArrayEquals(expected, actual);
    }

    @Test
    void findMiddleRecord() throws IOException {
        List<Record> results = table.findRecords("id", 2);

        Object[] expected = {2, "John", 22};
        Object[] actual = results.get(0).getValues(0);

        assertArrayEquals(expected, actual);
    }

    @Test
    void getAllRecords() throws IOException {
        List<Record> results = table.getAllRecords();

        assertEquals("Alice", results.get(0).getValue("name"));
        assertEquals("John", results.get(1).getValue("name"));
        assertEquals("Mark", results.get(2).getValue("name"));
    }

    @Test
    void getRecordCount() throws IOException {
        int recordCount = table.getRecordCount();

        assertEquals(3, recordCount);
    }
}