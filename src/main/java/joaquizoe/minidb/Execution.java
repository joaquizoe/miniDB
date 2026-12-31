package joaquizoe.minidb;

import joaquizoe.minidb.sql.Lexer;
import joaquizoe.minidb.sql.Parser;
import joaquizoe.minidb.sql.ast.*;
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

    public Object executeSQL(String sql) throws IOException {
        Lexer lexer = new Lexer(sql);
        Parser parser = new Parser(lexer.tokenize());

        Object statement = parser.parse();

        if(statement instanceof CreateTableStatement s) {
            execute(s);
        } else if(statement instanceof SelectStatement s) {
            return execute(s);
        } else if(statement instanceof DropTableStatement s) {
            execute(s);
        } else if(statement instanceof UpdateStatement s) {
            execute(s);
        } else if(statement instanceof InsertStatement s) {
            execute(s);
        } else if(statement instanceof DeleteStatement s) {
            execute(s);
        }

        database.saveCatalog();

        return null;
    }

    private void execute(CreateTableStatement createTableStatement) {
        List<Column> columns = new ArrayList<>();

        for(ColumnDefinition columnDefinition : createTableStatement.getColumns()) {
            DataType dataType = DataType.valueOf(columnDefinition.getDataType().toUpperCase());

            columns.add(new Column(columnDefinition.getName(), dataType));
        }

        Schema schema = new Schema(columns);

        database.createTable(createTableStatement.getTableName(), schema);
    }

    private void execute(InsertStatement insertStatement) throws IOException {
        Table table = database.getTable(insertStatement.getTableName());

        Object[] values = insertStatement.getValues().toArray();

        table.insertRecord(values);
    }

    private List<Record> execute(SelectStatement selectStatement) throws IOException {
        Table table = database.getTable(selectStatement.getTable());
        List<Record> records = table.getAllRecords();

        if(selectStatement.getConditions().isEmpty()) {
            return records;
        }

        List<Record> results = new ArrayList<>();

        for(Record record : records) {
            if(matchesConditions(record, selectStatement.getConditions(), table.getSchema())) {
                results.add(projectRecord(record, selectStatement, table.getSchema()));
            }
        }

        return results;
    }

    private void execute(UpdateStatement updateStatement) throws IOException {
        Table table = database.getTable(updateStatement.getTableName());

        table.updateRecord(updateStatement.getWhereColumn(),
                updateStatement.getWhereValue(),
                updateStatement.getColumnName(),
                updateStatement.getValue());
    }

    private void execute(DeleteStatement deleteStatement) throws IOException {
        Table table = database.getTable(deleteStatement.getTableName());

        table.deleteRecord(deleteStatement.getWhereColumn(), deleteStatement.getWhereValue());
    }

    private void execute(DropTableStatement dropTableStatement) {
        database.deleteTable(dropTableStatement.getTableName());
    }

    private boolean matchesConditions(Record record,
                                      List<Condition> conditions, Schema schema) {
        boolean overall = false;
        boolean currentGroup = false;

        for(int i = 0; i < conditions.size(); i++) {
            Condition condition = conditions.get(i);

            boolean matches = matchesCondition(record, condition, schema);

            if(i == 0) {
                currentGroup = matches;
            } else if(condition.getLogicalOperator().equals("AND")) {
                currentGroup = currentGroup && matches;
            } else if(condition.getLogicalOperator().equals("OR")) {
                overall = overall || currentGroup;
                currentGroup = matches;
            }
        }

        return overall || currentGroup;
    }

    private boolean matchesCondition(Record record, Condition condition, Schema schema) {
        int index = schema.getColumnIndex(condition.getColumn());
        DataType dataType = schema.getColumn(index).getType();

        Object actual = record.getValue(index);
        Object expected;

        if(dataType == DataType.INT) {
            expected = Integer.parseInt(condition.getValue());
        } else {
            expected = condition.getValue();
        }

        int comparison = ((Comparable) actual).compareTo(expected);

        return switch((condition.getOperator())) {
            case "=" -> comparison == 0;
            case ">" -> comparison > 0;
            case ">=" -> comparison >= 0;
            case "<" -> comparison < 0;
            case "<=" -> comparison <= 0;
            case "!=" -> comparison != 0;
            default -> throw new IllegalArgumentException("Invalid operator");
        };
    }

    private Record projectRecord(Record record, SelectStatement selectStatement,
                                 Schema schema) {
        if(selectStatement.getColumns().contains("*")) {
            return record;
        }

        List<Column> columns = new ArrayList<>();
        Object[] values = new Object[selectStatement.getColumns().size()];

        for(int i = 0; i < selectStatement.getColumns().size(); i++) {
            String columnName = selectStatement.getColumns().get(i);
            int index = schema.getColumnIndex(columnName);

            columns.add(schema.getColumn(index));
            values[i] = record.getValue(index);
        }

        Schema newSchema = new Schema(columns);

        return new Record(newSchema, values);
    }
}