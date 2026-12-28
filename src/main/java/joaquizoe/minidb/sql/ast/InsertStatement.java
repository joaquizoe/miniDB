package joaquizoe.minidb.sql.ast;

import java.util.List;

public class InsertStatement {

    private final String tableName;
    private final List<Object> values;

    public InsertStatement(String tableName, List<Object> values) {
        this.tableName = tableName;
        this.values = List.copyOf(values);
    }

    public String getTableName() {
        return tableName;
    }

    public List<Object> getValues() {
        return values;
    }
}