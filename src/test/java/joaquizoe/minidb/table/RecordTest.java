package joaquizoe.minidb.table;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RecordTest {

    @Test
    void getValueByIndex() {
        Schema schema = new Schema(List.of(
                new Column("id", DataType.INT),
                new Column("name", DataType.VARCHAR),
                new Column("age", DataType.INT)

        ));

        Record record = new Record(schema, new Object[] {
                1, "Alice", 18
        });

        assertEquals(1, record.getValue(0));
        assertEquals("Alice", record.getValue(1));
        assertEquals(18, record.getValue(2));
    }

    @Test
    void getValueByColumnName() {
        Schema schema = new Schema(List.of(
                new Column("id", DataType.INT),
                new Column("name", DataType.VARCHAR),
                new Column("age", DataType.INT)
        ));

        Record record = new Record(schema, new Object[] {
                1, "Alice", 18
        });

        assertEquals(1, record.getValue("id"));
        assertEquals("Alice", record.getValue("name"));
        assertEquals(18, record.getValue("age"));
    }

    @Test
    void getSize() {
        Schema schema = new Schema(List.of(
                new Column("id", DataType.INT),
                new Column("name", DataType.VARCHAR),
                new Column("age", DataType.INT)
        ));

        Record record = new Record(schema, new Object[] {
                1, "Alice", 18
        });

        assertEquals(17, record.getSize());
    }

    @Test
    void serialize() {
        Schema schema = new Schema(List.of(
                new Column("id", DataType.INT),
                new Column("name", DataType.VARCHAR),
                new Column("age", DataType.INT)
        ));

        Record record = new Record(schema, new Object[] {
                1, "Alice", 18
        });

        byte[] result = record.serialize();

        assertNotNull(result);
        assertEquals(17, record.getSize());
    }

    @Test
    void deserialize() {
        Schema schema = new Schema(List.of(
                new Column("id", DataType.INT),
                new Column("name", DataType.VARCHAR),
                new Column("age", DataType.INT)
        ));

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