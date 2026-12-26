package joaquizoe.minidb.table;

import java.util.List;

public class Schema {

    private final List<Column> columns;

    public Schema(List<Column> columns) {
        this.columns = List.copyOf(columns);
    }

    public int getColumnCount() {
        return columns.size();
    }

    public Column getColumn(int index) {
        return columns.get(index);
    }

    public int getColumnIndex(String name) {
        for(int i = 0; i < columns.size(); i++) {
            if(columns.get(i).getName().equals(name)) {
                return i;
            }
        }

        throw new IllegalArgumentException("Column not found");
    }
}
