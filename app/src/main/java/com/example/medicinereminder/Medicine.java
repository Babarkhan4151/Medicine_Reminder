package com.example.medicinereminder;

/**
 * Model representing a medicine entry.
 */
public class Medicine {
    private long id;
    private String name;
    private String type;
    private String dosage;
    private String time;
    private String startDate;
    private String endDate;
    private String instructions;
    private int synced; // 0 = unsynced, 1 = synced

    public Medicine() {
    }

    public Medicine(long id, String name, String type, String dosage, String time, String startDate, String endDate, String instructions) {
        this(id, name, type, dosage, time, startDate, endDate, instructions, 0);
    }

    public Medicine(long id, String name, String type, String dosage, String time, String startDate, String endDate, String instructions, int synced) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.dosage = dosage;
        this.time = time;
        this.startDate = startDate;
        this.endDate = endDate;
        this.instructions = instructions;
        this.synced = synced;
    }

    public Medicine(String name, String type, String dosage, String time, String startDate, String endDate, String instructions) {
        this(0, name, type, dosage, time, startDate, endDate, instructions, 0);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public int getSynced() {
        return synced;
    }

    public void setSynced(int synced) {
        this.synced = synced;
    }

    public boolean isSynced() {
        return synced == 1;
    }
}
