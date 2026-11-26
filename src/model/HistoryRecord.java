package model;

import java.time.LocalDateTime;

/* Immutable record of one accepted processing operation. */
public final class HistoryRecord {
    private final ImageOperation operation;
    private final String values;
    private final String staffName;
    private final String staffId;
    private final LocalDateTime time;

    public HistoryRecord(ImageOperation operation, String values, Staff staff) {
        this.operation = operation;
        this.values = values;
        this.staffName = staff.getName();
        this.staffId = staff.getId();
        this.time = LocalDateTime.now();
    }

    public int getCharge() { return operation.getCharge(); }

    public void display() {
        System.out.println(operation.getName() + " | " + values + " | "
            + staffName + " (" + staffId + ") | " + time + " | Rs " + getCharge());
    }
}
