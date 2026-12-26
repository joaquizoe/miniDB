package joaquizoe.minidb.storage;

public class BufferFrame {

    private Page page;
    private int pinCount;
    private boolean dirty;
    private long lastUsed;

    public BufferFrame() {
        this.page = null;
        this.pinCount = 0;
        this.dirty = false;
        this.lastUsed = 0;
    }

    public Page getPage() {
        return page;
    }

    public void setPage(Page page) {
        this.page = page;
        this.pinCount = 0;
        this.dirty = false;
        this.lastUsed = 0;
    }

    public int getPinCount() {
        return pinCount;
    }

    public void pin() {
        pinCount++;
    }

    public void unpin() {
        if(pinCount > 0) {
            pinCount--;
        }
    }

    public boolean isDirty() {
        return dirty;
    }

    public void setDirty(boolean dirty) {
        this.dirty = dirty;
    }

    public boolean isPinned() {
        return pinCount > 0;
    }

    public long getLastUsed() {
        return lastUsed;
    }

    public void setLastUsed(long lastUsed) {
        this.lastUsed = lastUsed;
    }
}
