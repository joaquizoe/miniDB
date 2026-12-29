package joaquizoe.minidb;

import joaquizoe.minidb.sql.ast.Condition;
import joaquizoe.minidb.sql.ast.CreateTableStatement;
import joaquizoe.minidb.sql.ast.SelectStatement;
import joaquizoe.minidb.storage.DiskManager;
import joaquizoe.minidb.table.Record;
import joaquizoe.minidb.sql.ast.ColumnDefinition;
import joaquizoe.minidb.table.Table;

import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        DiskManager diskManager = new DiskManager("gago");

        Database database = new Database(diskManager);
        Execution execution = new Execution(database);

        execution.execute(new CreateTableStatement(
                "Students",
                List.of(
                        new ColumnDefinition("name", "VARCHAR", 50),
                        new ColumnDefinition("city", "VARCHAR", 30),
                        new ColumnDefinition("age", "INT", null)
                )
        ));

        Table table = database.getTable("Students");
        table.insertRecord(new Object[]{"Alice", "Victoria", 20});
        table.insertRecord(new Object[]{"Bob", "Tokyo", 16});
        table.insertRecord(new Object[]{"Charlie", "Spain", 50});

        Condition c1 = new Condition("age", ">", "18", null);
        Condition c2 = new Condition("age", "<", "30", "AND");
        Condition c3 = new Condition("age", "=", "50", "OR");

        SelectStatement statement = new SelectStatement(
                List.of("*"),
                "Students",
                List.of(c1, c2, c3)
        );

        List<Record> results = execution.execute(statement);

        for (Record record : results) {
            System.out.println(record.getValue("name") + " " +
                    record.getValue("city") + " " +
                    record.getValue("age"));
        }
    }
}
