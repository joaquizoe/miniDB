package joaquizoe.minidb.sql.ast;

public class DeleteStatement {

    private final String tableName;
    private final String whereColumn;
    private final Object whereValue;

    public DeleteStatement(String tableName, String whereColumn, Object value) {
        this.tableName = tableName;
        this.whereColumn = whereColumn;
        this.whereValue = value;
    }

    public String getTableName() {
        return tableName;
    }

    public String getWhereColumn() {
        return whereColumn;
    }

    public Object getWhereValue() {
        return whereValue;
    }
}
