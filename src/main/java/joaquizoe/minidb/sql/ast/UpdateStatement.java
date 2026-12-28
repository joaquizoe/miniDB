package joaquizoe.minidb.sql.ast;

public class UpdateStatement {

    private final String tableName;
    private final String columnName;
    private final Object value;
    private final String whereColumn;
    private final Object whereValue;

    public UpdateStatement(String tableName, String columnName, Object value,
                           String whereColumn, Object whereValue) {
        this.tableName = tableName;
        this.columnName = columnName;
        this.value = value;
        this.whereColumn = whereColumn;
        this.whereValue = whereValue;
    }

    public String getTableName() {
        return tableName;
    }

    public String getColumnName() {
        return columnName;
    }

    public Object getValue() {
        return value;
    }

    public String getWhereColumn() {
        return whereColumn;
    }

    public Object getWhereValue() {
        return whereValue;
    }
}