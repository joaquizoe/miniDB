package joaquizoe.minidb;

import joaquizoe.minidb.sql.ast.ColumnDefinition;
import joaquizoe.minidb.sql.ast.CreateTableStatement;
import joaquizoe.minidb.sql.ast.InsertStatement;
import joaquizoe.minidb.sql.ast.SelectStatement;
import joaquizoe.minidb.table.Column;
import joaquizoe.minidb.table.DataType;
import joaquizoe.minidb.table.Schema;
import joaquizoe.minidb.table.Table;
import joaquizoe.minidb.table.Record;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Execution {

    private final Database database;

    public Execution(Database database) {
        this.database = database;
    }

    public void execute(CreateTableStatement createTableStatement) {
        List<Column> columns = new ArrayList<>();

        for(ColumnDefinition columnDefinition : createTableStatement.getColumns()) {
            DataType dataType = DataType.valueOf(columnDefinition.getDataType().toUpperCase());

            columns.add(new Column(columnDefinition.getName(), dataType));
        }

        Schema schema = new Schema(columns);

        database.createTable(createTableStatement.getTableName(), schema);
    }

    public void execute(InsertStatement insertStatement) throws IOException {
        Table table = database.getTable(insertStatement.getTableName());

        Object[] values = insertStatement.getValues().toArray();

        table.insertRecord(values);
    }

    public List<Record> execute(SelectStatement selectStatement) throws IOException {
        Table table = database.getTable(selectStatement.getTable());
        List<Record> records = table.getAllRecords();

        if(selectStatement.getConditions().isEmpty()) {
            return records;
        }


    }
}
