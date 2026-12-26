package joaquizoe.minidb.table;

import joaquizoe.minidb.storage.DiskManager;
import joaquizoe.minidb.storage.Page;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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

    public String getName() {
        return name;
    }

    public Schema getSchema() {
        return schema;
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

