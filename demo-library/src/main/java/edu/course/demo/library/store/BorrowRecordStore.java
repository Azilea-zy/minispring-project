package edu.course.demo.library.store;

import edu.course.demo.library.domain.BorrowRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 借阅记录存储：只在借阅成功后由工作流写入。
 */
public final class BorrowRecordStore {

    private final List<BorrowRecord> records = new ArrayList<>();

    public void save(BorrowRecord record) {
        records.add(Objects.requireNonNull(record, "record 不能为空"));
    }

    // 根据借阅者查询借阅记录
    public List<BorrowRecord> findByBorrower(String borrowerId) {
        List<BorrowRecord> matched = new ArrayList<>();
        for (BorrowRecord record : records) {
            if (record.borrowerId().equals(borrowerId)) {
                matched.add(record);
            }
        }
        return List.copyOf(matched);
    }

    public List<BorrowRecord> all() {
        return List.copyOf(records);
    }

    public int count() {
        return records.size();
    }
}
