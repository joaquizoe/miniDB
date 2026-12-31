package joaquizoe.minidb.table;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class Record {

    private final Schema schema;
    private final Object[] values;

    public Record(Schema schema, Object[] values) {
        if(values.length != schema.getColumnCount()) {
            throw new IllegalArgumentException("Invalid number of values");
        }

        this.schema = schema;
        this.values = values.clone();
    }

    public Object getValue(int index) {
        return values[index];
    }

    public Object getValue(String columnName) {
        int index = schema.getColumnIndex(columnName);
        return values[index];
    }

    public Object[] getValues(int index) {
        return values;
    }

    public int getSize() {
        int size = 0;

        for(int i = 0; i < values.length; i++) {
            switch(schema.getColumn(i).getType()) {
                case INT -> size += 4;
                case DOUBLE -> size += 8;
                case BOOLEAN -> size += 1;

                case VARCHAR -> {
                    byte[] bytes = ((String) values[i]).getBytes(StandardCharsets.UTF_8);
                    size += 4 + bytes.length;
                }
            }
        }

        return size;
    }

    public byte[] serialize() {
        ByteBuffer buffer = ByteBuffer.allocate(getSize());

        for(int i = 0; i <values.length; i++) {
            switch(schema.getColumn(i).getType()) {
                case INT -> buffer.putInt((Integer) values[i]);

                case DOUBLE -> buffer.putDouble((Double) values[i]);

                case BOOLEAN ->
                        buffer.put((byte) ((Boolean) values[i] ? 1 : 0));

                case VARCHAR -> {
                    byte[] bytes = ((String) values[i]).getBytes(StandardCharsets.UTF_8);
                    buffer.putInt(bytes.length);
                    buffer.put(bytes);
                }
            }
        }

        return buffer.array();
    }

    public static Record deserialize(Schema schema, byte[] data) {
        ByteBuffer buffer = ByteBuffer.wrap(data);
        Object[] values = new Object[schema.getColumnCount()];

        for(int i = 0; i < values.length; i++) {
            switch(schema.getColumn(i).getType()) {
                case INT -> values[i] = buffer.getInt();

                case DOUBLE -> values[i] = buffer.getDouble();

                case BOOLEAN -> values[i] = buffer.get() != 0;

                case VARCHAR -> {
                    int length = buffer.getInt();
                    byte[] bytes = new byte[length];

                    buffer.get(bytes);

                    values[i] = new String(bytes, StandardCharsets.UTF_8);
                }
            }
        }

        return new Record(schema, values);
    }

    @Override
    public String toString() {
        return Arrays.toString(values);
    }
}
