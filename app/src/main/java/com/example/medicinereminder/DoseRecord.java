package com.example.medicinereminder;

/**
 * Model representing a dose history entry.
 */
public class DoseRecord {
    private long id;
    private long medicineId;
    private String medicineName;
    private String scheduledTime;
    private String status; // TAKEN or SKIPPED
    private String actionTime; // timestamp

    public DoseRecord() {
    }

    public DoseRecord(long id, long medicineId, String medicineName, String scheduledTime, String status, String actionTime) {
        this.id = id;
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.scheduledTime = scheduledTime;
        this.status = status;
        this.actionTime = actionTime;
    }

    public DoseRecord(long medicineId, String medicineName, String scheduledTime, String status, String actionTime) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.scheduledTime = scheduledTime;
        this.status = status;
        this.actionTime = actionTime;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(long medicineId) {
        this.medicineId = medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(String scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getActionTime() {
        return actionTime;
    }

    public void setActionTime(String actionTime) {
        this.actionTime = actionTime;
    }
}
