package joaquizoe.minidb;

import joaquizoe.minidb.storage.*;

public class Main {

    public static void main(String[] args) throws Exception {

        DiskManager disk = new DiskManager("minidb.db");

        // Allocate three pages
        long page0 = disk.allocatePage();
        long page1 = disk.allocatePage();
        long page2 = disk.allocatePage();

        // Create buffer pool
        BufferPoolManager bpm =
                new BufferPoolManager(2, disk);

        Page first = bpm.fetchPage(page0);
        bpm.unpinPage(page0, false);

        Page second = bpm.fetchPage(page1);
        bpm.unpinPage(page1, false);

        // Triggers LRU replacement
        Page third = bpm.fetchPage(page2);
        bpm.unpinPage(page2, false);

        System.out.println("Buffer pool size: "
                + bpm.getPoolSize());

        System.out.println("Page 2 loaded: "
                + (third.getPageID() == page2));

        bpm.flushAllPages();

        // Close manually
        disk.close();
    }
}