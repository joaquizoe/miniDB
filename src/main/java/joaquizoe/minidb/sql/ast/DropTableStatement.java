package joaquizoe.minidb.sql.ast;

public class DropTableStatement {

    private final String tableName;

    public DropTableStatement(String tableName) {
        this.tableName = tableName;
    }

    public String getTableName() {
        return tableName;
    }
}
