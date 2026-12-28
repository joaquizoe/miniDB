package joaquizoe.minidb.sql.ast;

import java.util.List;

public class SelectStatement {

    private final List<String> columns;
    private final String table;
    private final List<Condition> conditions;

    public SelectStatement(List<String> columns, String table, List<Condition> conditions) {
        this.columns = columns;
        this.table = table;
        this.conditions = conditions;
    }

    public List<String> getColumns() {
        return columns;
    }

    public String getTable() {
        return table;
    }

    public List<Condition> getConditions() {
        return conditions;
    }
}
