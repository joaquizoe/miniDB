package joaquizoe.minidb.storage;

import java.io.RandomAccessFile;
import java.io.IOException;

public class DiskManager {

    public static final int PAGE_SIZE = 4096;

    private final RandomAccessFile file;

    public DiskManager(String fileName) throws IOException {
        this.file = new RandomAccessFile(fileName, "rw");
    }

    public long getPageCount() throws IOException {
        return file.length() / PAGE_SIZE;
    }

    public long allocatePage() throws IOException {
        long newPageID = getPageCount();
        byte[] bytes = new byte[PAGE_SIZE];

        file.seek(file.length());
        file.write(bytes);

        return newPageID;
    }

    public byte[] readPage(long pageID) throws IOException {
        if(pageID < 0 || pageID >= getPageCount()) {
            throw new IllegalArgumentException("Invalid page ID");
        }

        byte[] bytes = new byte[PAGE_SIZE];
        long offset = pageID * PAGE_SIZE;

        file.seek(offset);
        file.read(bytes);

        return bytes;
    }

    public void writePage(long pageID, byte[] data) throws IOException {
        if(pageID < 0 || pageID >= getPageCount()) {
            throw new IllegalArgumentException("Invalid page ID");
        }

        if(data.length != PAGE_SIZE) {
            throw new IllegalArgumentException("Invalid page size");
        }

        long offset = pageID * PAGE_SIZE;

        file.seek(offset);
        file.write(data);
    }

    public void close() throws IOException {
        file.close();
    }
}
