package joaquizoe.minidb.storage;

import java.nio.ByteBuffer;

public class Page {

    public static final int HEADER_SIZE = 8;

    private final long pageID;
    private final ByteBuffer buffer;

    public Page(long pageID) {
        this.pageID = pageID;
        this.buffer = ByteBuffer.allocate(DiskManager.PAGE_SIZE);

        buffer.putInt(0, 0);
        buffer.putInt(4, HEADER_SIZE);
    }

    public Page(long pageID, byte[] data) {
        if(data.length != DiskManager.PAGE_SIZE) {
            throw new IllegalArgumentException("Invalid page data");
        }

        this.pageID = pageID;
        this.buffer = ByteBuffer.wrap(data);
    }

    public long getPageID() {
        return pageID;
    }

    public int getRecordCount() {
        return buffer.getInt(0);
    }

    public int getFreeSpaceOffset() {
        return buffer.getInt(4);
    }

    public int getFreeSpace() {
        return DiskManager.PAGE_SIZE - getFreeSpaceOffset();
    }

    public boolean insertRecord(byte[] record) {
        int requiredSpace = record.length + 4;

        if (requiredSpace > getFreeSpace()) {
            return false;
        }

        int offset = getFreeSpaceOffset();

        buffer.position(offset);
        buffer.putInt(record.length);
        buffer.put(record);

        buffer.putInt(0, getRecordCount() + 1);
        buffer.putInt(4, offset + requiredSpace);

        return true;
    }

    public byte[] readRecord(int recordID) {
        if(recordID < 0 || recordID >= getRecordCount()) {
            throw new IllegalArgumentException("Invalid record ID");
        }

        buffer.position(HEADER_SIZE);

        for(int i = 0; i < recordID; i++) {
            int length = buffer.getInt();
            buffer.position(buffer.position() + length);
        }

        int length = buffer.getInt();
        byte[] record = new byte[length];
        buffer.get(record);

        return record;
    }

    public byte[] getData() {
        return buffer.array();
    }

    public void deleteRecord(int recordID) {
        if(recordID < 0 || recordID >= getRecordCount()) {
            throw new IllegalArgumentException("Invalid record ID");
        }

        buffer.position(HEADER_SIZE);

        for(int i = 0; i < recordID; i++) {
            int length = buffer.getInt();
            buffer.position(buffer.position() + length);
        }

        int startOffset = buffer.position();
        int length = buffer.getInt();
        int recordSize = length + 4;
        int endOffset = startOffset + recordSize;

        int bytesToShift = getFreeSpaceOffset() - endOffset;

        System.arraycopy(
                buffer.array(), endOffset,
                buffer.array(), startOffset,
                bytesToShift
        );

        buffer.putInt(0, getRecordCount() - 1);
        buffer.putInt(4, getFreeSpaceOffset() - recordSize);
    }

    public boolean updateRecord(int recordID, byte[] newRecord) {
        if(recordID < 0 || recordID >= getRecordCount()) {
            throw new IllegalArgumentException("Invalid record ID");
        }

        byte[] oldRecord = readRecord(recordID);

        deleteRecord(recordID);

        if(!insertRecord(newRecord)) {
            insertRecord(oldRecord);
            return false;
        }

        return true;
    }
}
