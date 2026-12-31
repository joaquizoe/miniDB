package joaquizoe.minidb.table;

import joaquizoe.minidb.storage.DiskManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RecordTest {

    private Schema schema;
    private Record record;

    @BeforeEach
    void setUp() {
        schema = new Schema(List.of(
                new Column("id", DataType.INT),
                new Column("name", DataType.VARCHAR),
                new Column("age", DataType.INT)

        ));

        record = new Record(schema, new Object[] {
                1, "Alice", 18
        });
    }

    @Test
    void getValueByIndex() {
        assertEquals(1, record.getValue(0));
        assertEquals("Alice", record.getValue(1));
        assertEquals(18, record.getValue(2));
    }

    @Test
    void getValueByColumnName() {
        assertEquals(1, record.getValue("id"));
        assertEquals("Alice", record.getValue("name"));
        assertEquals(18, record.getValue("age"));
    }

    @Test
    void getSize() {
        assertEquals(17, record.getSize());
    }

    @Test
    void serialize() {
        byte[] result = record.serialize();

        assertNotNull(result);
        assertEquals(17, record.getSize());
    }

    @Test
    void deserialize() {
        Record original = new Record(schema, new Object[] {
                1, "Alice", 18
        });

        byte[] data = original.serialize();

        Record result = Record.deserialize(schema, data);

        assertEquals(1, result.getValue(0));
        assertEquals("Alice", result.getValue(1));
        assertEquals(18, result.getValue(2));
    }
}