package joaquizoe.minidb;

import joaquizoe.minidb.storage.DiskManager;
import joaquizoe.minidb.table.Schema;
import joaquizoe.minidb.table.Table;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Database {

    private final DiskManager diskManager;
    private final Map<String, Table> tables;

    public Database(DiskManager diskManager) {
        this.diskManager = diskManager;
        this.tables = new HashMap<>();
    }

    public void createTable(String name, Schema schema) {
        if(tables.containsKey(name)) {
            throw new IllegalArgumentException("Table already exists");
        }

        Table table = new Table(name, schema, diskManager);
        tables.put(name, table);
    }

    public Table getTable(String name) {
        Table table = tables.get(name);

        if(table == null) {
            throw new IllegalArgumentException("Table " + name + " does not exist");
        }

        return table;
    }

    public void deleteTable(String name) {
        if(!tables.containsKey(name)) {
            throw new IllegalArgumentException("Table " + name + " does not exist");
        }

        tables.remove(name);
    }

    public List<String> getTableNames() {
        return new ArrayList<>(tables.keySet());
    }
}
