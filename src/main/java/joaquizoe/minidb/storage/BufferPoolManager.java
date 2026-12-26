package joaquizoe.minidb.storage;

import java.io.IOException;
import java.nio.Buffer;

public class BufferPoolManager {

    private final BufferFrame[] frames;
    private final DiskManager diskManager;
    private long accessCounter = 0;

    public BufferPoolManager(int poolSize, DiskManager diskManager) {
        if(poolSize <= 0) {
            throw new IllegalArgumentException("Invalid pool size");
        }

        this.frames = new BufferFrame[poolSize];
        this.diskManager = diskManager;

        for(int i = 0; i < poolSize; i++) {
            frames[i] = new BufferFrame();
        }
    }

    public Page fetchPage(long pageID) throws IOException {
        for(BufferFrame frame : frames) {
            if(frame.getPage() != null && frame.getPage().getPageID() == pageID) {
                frame.pin();
                frame.setLastUsed(++accessCounter);

                return frame.getPage();
            }
        }

        for(BufferFrame frame : frames) {
            if(frame.getPage() == null) {
                return loadPage(frame, pageID);
            }
        }

        BufferFrame victim = null;

        for(BufferFrame frame : frames) {
            if(!frame.isPinned()) {
                if(victim == null || frame.getLastUsed() < victim.getLastUsed()) {
                    victim = frame;
                }
            }
        }

        if(victim == null) {
            throw new IllegalStateException("All buffer frames are pinned");
        }

        if(victim.isDirty()) {
            long oldPageID = victim.getPage().getPageID();

            diskManager.writePage(oldPageID, victim.getPage().getData());
        }

        return loadPage(victim, pageID);
    }

    public Page loadPage(BufferFrame frame, long pageID) throws IOException {
        byte[] data = diskManager.readPage(pageID);
        Page page = new Page(pageID, data);

        frame.setPage(page);
        frame.pin();
        frame.setLastUsed(++accessCounter);

        return page;
    }

    public void unpinPage(long pageID, boolean isDirty) {
        for(BufferFrame frame : frames) {
            if(frame.getPage() != null && frame.getPage().getPageID() == pageID) {
                frame.unpin();

                if(isDirty) {
                    frame.setDirty(true);
                }

                return;
            }
        }

        throw new IllegalArgumentException("Page not found in buffer pool");
    }

    public void flushPage(long pageID) throws IOException {
        for(BufferFrame frame : frames) {
            if(frame.getPage() != null && frame.getPage().getPageID() == pageID) {
                diskManager.writePage(pageID, frame.getPage().getData());

                frame.setDirty(false);

                return;
            }
        }

        throw new IllegalArgumentException("Page not found in buffer pool");
    }

    public void flushAllPages() throws IOException {
        for(BufferFrame frame : frames) {
            if(frame.getPage() != null && frame.isDirty()) {
                long pageID = frame.getPage().getPageID();

                diskManager.writePage(pageID, frame.getPage().getData());

                frame.setDirty(false);
            }
        }
    }

    public int getPoolSize() {
        return frames.length;
    }
}
