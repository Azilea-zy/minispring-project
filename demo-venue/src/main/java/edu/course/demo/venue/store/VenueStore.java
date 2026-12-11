package edu.course.demo.venue.store;

import java.util.ArrayList;
import java.util.List;

/**
 * 内存存储：仅记录登记条目，不持久化。
 */
public class VenueStore {

    private final List<String> records = new ArrayList<>();

    public void add(String record) {
        records.add(record);
    }

    public int count() {
        return records.size();
    }
}
