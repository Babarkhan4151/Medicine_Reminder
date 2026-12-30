package com.example.medicinereminder;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Screen for adding a new medicine or editing an existing one.
 */
public class AddEditMedicineActivity extends AppCompatActivity {

    public static final String EXTRA_MEDICINE_ID = "EXTRA_MEDICINE_ID";

    private TextView tvTitle;
    private TextInputLayout tilName, tilDosage, tilTime, tilStartDate, tilEndDate, tilInstructions;
    private TextInputEditText etName, etDosage, etTime, etStartDate, etEndDate, etInstructions;
    private Spinner spinnerType;

    private DatabaseHelper databaseHelper;
    private long medicineId = -1;
    private final String[] medicineTypes = new String[]{"Tablet", "Capsule", "Syrup", "Injection", "Drops", "Ointment", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_medicine);

        databaseHelper = DatabaseHelper.getInstance(this);

        tvTitle = findViewById(R.id.tvTitle);
        tilName = findViewById(R.id.tilName);
        tilDosage = findViewById(R.id.tilDosage);
        tilTime = findViewById(R.id.tilTime);
        tilStartDate = findViewById(R.id.tilStartDate);
        tilEndDate = findViewById(R.id.tilEndDate);
        tilInstructions = findViewById(R.id.tilInstructions);

        etName = findViewById(R.id.etName);
        etDosage = findViewById(R.id.etDosage);
        etTime = findViewById(R.id.etTime);
        etStartDate = findViewById(R.id.etStartDate);
        etEndDate = findViewById(R.id.etEndDate);
        etInstructions = findViewById(R.id.etInstructions);
        spinnerType = findViewById(R.id.spinnerType);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, medicineTypes);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);

        etTime.setOnClickListener(v -> showTimePicker());
        etStartDate.setOnClickListener(v -> showDatePicker(etStartDate));
        etEndDate.setOnClickListener(v -> showDatePicker(etEndDate));

        MaterialButton btnSave = findViewById(R.id.btnSave);
        MaterialButton btnBack = findViewById(R.id.btnBack);

        btnSave.setOnClickListener(v -> saveMedicine());
        btnBack.setOnClickListener(v -> finish());

        if (getIntent().hasExtra(EXTRA_MEDICINE_ID)) {
            medicineId = getIntent().getLongExtra(EXTRA_MEDICINE_ID, -1);
        }

        if (medicineId > 0) {
            tvTitle.setText(R.string.title_edit_medicine);
            loadMedicineDetails(medicineId);
        } else {
            tvTitle.setText(R.string.title_add_medicine);
            setDefaultDatesAndTitle();
        }
    }

    private void setDefaultDatesAndTitle() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();
        etStartDate.setText(sdf.format(cal.getTime()));
        cal.add(Calendar.DAY_OF_MONTH, 30);
        etEndDate.setText(sdf.format(cal.getTime()));
        etTime.setText("08:00");
    }

    private void loadMedicineDetails(long id) {
        Medicine medicine = databaseHelper.getMedicineById(id);
        if (medicine != null) {
            etName.setText(medicine.getName());
            etDosage.setText(medicine.getDosage());
            etTime.setText(medicine.getTime());
            etStartDate.setText(medicine.getStartDate());
            etEndDate.setText(medicine.getEndDate());
            etInstructions.setText(medicine.getInstructions());

            for (int i = 0; i < medicineTypes.length; i++) {
                if (medicineTypes[i].equalsIgnoreCase(medicine.getType())) {
                    spinnerType.setSelection(i);
                    break;
                }
            }
        }
    }

    private void showTimePicker() {
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(this, (view, hourOfDay, minuteOfHour) -> {
            String timeStr = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteOfHour);
            etTime.setText(timeStr);
        }, hour, minute, true);
        dialog.show();
    }

    private void showDatePicker(TextInputEditText targetEditText) {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this, (view, yearSelected, monthSelected, daySelected) -> {
            String dateStr = String.format(Locale.getDefault(), "%04d-%02d-%02d", yearSelected, monthSelected + 1, daySelected);
            targetEditText.setText(dateStr);
        }, year, month, day);
        dialog.show();
    }

    private void saveMedicine() {
        tilName.setError(null);
        tilDosage.setError(null);
        tilTime.setError(null);
        tilStartDate.setError(null);
        tilEndDate.setError(null);

        String name = Validator.text(etName);
        String type = spinnerType.getSelectedItem().toString();
        String dosage = Validator.text(etDosage);
        String time = Validator.text(etTime);
        String startDate = Validator.text(etStartDate);
        String endDate = Validator.text(etEndDate);
        String instructions = Validator.text(etInstructions);

        boolean valid = true;

        if (name.isEmpty()) {
            tilName.setError(getString(R.string.error_med_name_required));
            valid = false;
        }

        if (dosage.isEmpty()) {
            tilDosage.setError(getString(R.string.error_dosage_required));
            valid = false;
        }

        if (time.isEmpty()) {
            tilTime.setError(getString(R.string.error_time_required));
            valid = false;
        }

        if (startDate.isEmpty()) {
            tilStartDate.setError(getString(R.string.error_start_date_required));
            valid = false;
        }

        if (endDate.isEmpty()) {
            tilEndDate.setError(getString(R.string.error_end_date_required));
            valid = false;
        }

        if (!startDate.isEmpty() && !endDate.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            try {
                Date dStart = sdf.parse(startDate);
                Date dEnd = sdf.parse(endDate);
                if (dEnd != null && dStart != null && dEnd.before(dStart)) {
                    tilEndDate.setError(getString(R.string.error_end_date_before_start));
                    valid = false;
                }
            } catch (ParseException ignored) {
            }
        }

        if (!valid) {
            return;
        }

        Medicine medicine = new Medicine(medicineId, name, type, dosage, time, startDate, endDate, instructions, 0);

        if (medicineId > 0) {
            databaseHelper.updateMedicine(medicine);
            ReminderScheduler.schedule(this, medicine);
        } else {
            long newId = databaseHelper.addMedicine(medicine);
            medicine.setId(newId);
            ReminderScheduler.schedule(this, medicine);
        }

        Toast.makeText(this, R.string.msg_med_saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}
