package joaquizoe.minidb;

import joaquizoe.minidb.storage.DiskManager;
import joaquizoe.minidb.table.Column;
import joaquizoe.minidb.table.DataType;
import joaquizoe.minidb.table.Schema;
import joaquizoe.minidb.table.Table;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Database {

    private final DiskManager diskManager;
    private final Map<String, Table> tables;
    private final String catalogFile;

    public Database(DiskManager diskManager) {
        this(diskManager, "catalog.dat");
    }

    public Database(DiskManager diskManager, String catalogFile) {
        this.diskManager = diskManager;
        this.tables = new HashMap<>();
        this.catalogFile = catalogFile;

        try {
            loadCatalog();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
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

    public void saveCatalog() throws IOException {
        try(DataOutputStream out = new DataOutputStream(
                new FileOutputStream(catalogFile))) {
            out.writeInt(tables.size());

            for(Table table : tables.values()) {
                out.writeUTF(table.getName());

                Schema schema = table.getSchema();

                out.writeInt(schema.getColumnCount());

                for(int i = 0; i < schema.getColumnCount(); i++) {
                    Column column = schema.getColumn(i);

                    out.writeUTF(column.getName());
                    out.writeUTF(column.getType().name());
                }

                List<Long> pageIDs = table.getPageIDs();

                out.writeInt(pageIDs.size());

                for(long pageID : pageIDs) {
                    out.writeLong(pageID);
                }
            }
        }
    }

    public void loadCatalog() throws IOException {
        File file = new File(catalogFile);

        if(!file.exists()) {
            return;
        }

        try(DataInputStream in = new DataInputStream(
                new FileInputStream(file))) {
            int tableCount = in.readInt();

            for(int i = 0; i < tableCount; i++) {
                String name = in.readUTF();
                int columnCount = in.readInt();

                List<Column> columns = new ArrayList<>();

                for(int j = 0; j < columnCount; j++) {
                    String columnName = in.readUTF();
                    DataType dataType = DataType.valueOf(in.readUTF());

                    columns.add(new Column(columnName, dataType));
                }

                Schema schema = new Schema(columns);

                int pageCount = in.readInt();
                List<Long> pageIDs = new ArrayList<>();

                for(int j = 0; j < pageCount; j++) {
                    pageIDs.add(in.readLong());
                }

                Table table = new Table(name, schema, diskManager, pageIDs);

                tables.put(name, table);
            }
        }
    }
}
