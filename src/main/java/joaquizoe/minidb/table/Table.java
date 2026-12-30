package joaquizoe.minidb.table;

import joaquizoe.minidb.storage.DiskManager;
import joaquizoe.minidb.storage.Page;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class Table {

    private final String name;
    private final Schema schema;
    private final DiskManager diskManager;
    private final List<Long> pageIDs;

    public Table(String name, Schema schema, DiskManager diskManager) {
        this.name = name;
        this.schema = schema;
        this.diskManager = diskManager;
        this.pageIDs = new ArrayList<>();
    }

    public Table(String name, Schema schema,
                 DiskManager diskManager, List<Long> pageIDs) {
        this.name = name;
        this.schema = schema;
        this.diskManager = diskManager;
        this.pageIDs = pageIDs;
    }

    public String getName() {
        return name;
    }

    public Schema getSchema() {
        return schema;
    }

    public List<Long> getPageIDs() {return new ArrayList<>(pageIDs);
    }

    public int getPageCount() {
        return pageIDs.size();
    }

    public void insertRecord(Object[] values) throws IOException {
        Record record = new Record(schema, values);
        byte[] data = record.serialize();

        if(data.length + 4 > DiskManager.PAGE_SIZE - Page.HEADER_SIZE) {
            throw new IllegalArgumentException("Record too large");
        }

        for(long pageID : pageIDs) {
            Page page = new Page(pageID, diskManager.readPage(pageID));

            if(page.insertRecord(data)) {
                diskManager.writePage(pageID, page.getData());
                return;
            }
        }

        long pageID = diskManager.allocatePage();

        Page page = new Page(pageID);

        page.insertRecord(data);

        diskManager.writePage(pageID, page.getData());

        pageIDs.add(pageID);
    }

    public void deleteRecord(String columnName, Object value) throws IOException {
        for(long pageID : pageIDs) {
            Page page = new Page(pageID, diskManager.readPage(pageID));
            int i = 0;

            while(i < page.getRecordCount()) {
                byte[] data = page.readRecord(i);
                Record record = Record.deserialize(schema, data);

                if(record.getValue(columnName).equals(value)) {
                    page.deleteRecord(i);
                } else {
                    i++;
                }
            }

            diskManager.writePage(pageID, page.getData());
        }
    }

    public void updateRecord(String whereColumn, Object whereValue,
                             String updateColumn, Object newValue) throws IOException{
        int whereIndex = schema.getColumnIndex(whereColumn);
        int updateIndex = schema.getColumnIndex(updateColumn);

        for(long pageID : pageIDs) {
            Page page = new Page(pageID, diskManager.readPage(pageID));
            boolean updated = false;

            for(int i = 0; i < page.getRecordCount(); i++) {
                byte[] data = page.readRecord(i);
                Record record = Record.deserialize(schema, data);

                if(record.getValue(whereIndex).equals(whereValue)) {
                    Object[] values = new Object[schema.getColumnCount()];

                    for(int j = 0; j < values.length; j++) {
                        values[j] = record.getValue(j);
                    }

                    values[updateIndex] = newValue;

                    Record updatedRecord = new Record(schema, values);

                    if(!page.updateRecord(i, updatedRecord.serialize())) {
                        throw new IllegalStateException("Not enough space to update record");
                    }

                    updated = true;
                }
            }

            if(updated) {
                diskManager.writePage(pageID, page.getData());
            }
        }
    }

    public List<Record> findRecords(String columnName, Object value) throws IOException {
        List<Record> results = new ArrayList<>();

        for(long pageID : pageIDs) {
            Page page = new Page(pageID, diskManager.readPage(pageID));

            for(int i = 0; i < page.getRecordCount(); i++) {
                byte[] data = page.readRecord(i);
                Record record = Record.deserialize(schema, data);

                if(record.getValue(columnName).equals(value)) {
                    results.add(record);
                }
            }
        }

        return results;
    }

    public List<Record> getAllRecords() throws IOException {
        List<Record> records = new ArrayList<>();

        for(long pageID : pageIDs) {
            Page page = new Page(pageID, diskManager.readPage(pageID));

            for(int i = 0; i < page.getRecordCount(); i++) {
                byte[] data = page.readRecord(i);

                records.add(Record.deserialize(schema, data));
            }
        }

        return records;
    }

    public int getRecordCount() throws IOException {
        int count = 0;

        for(long pageID :pageIDs) {
            Page page = new Page(pageID, diskManager.readPage(pageID));
             count += page.getRecordCount();
        }

        return count;
    }
}