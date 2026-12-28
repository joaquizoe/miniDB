package joaquizoe.minidb.sql.ast;

import joaquizoe.minidb.table.Column;

import java.util.List;

public class CreateTableStatement {

    private final String tableName;
    private final List<ColumnDefinition> columns;


    public CreateTableStatement(String tableName, List<ColumnDefinition> columns) {
        this.tableName = tableName;
        this.columns = List.copyOf(columns);
    }

    public String getTableName() {
        return tableName;
    }

    public List<ColumnDefinition> getColumns() {
        return columns;
    }

    @Override
    public String toString() {
        return "CREATE TABLE " + tableName + " " + columns;
    }
}
