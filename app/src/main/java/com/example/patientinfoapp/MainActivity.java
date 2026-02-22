package com.example.patientinfoapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    EditText etName, etAge, etPhone;
    RadioGroup rgGender;
    RadioButton rbMale, rbFemale, rbOther;
    Spinner spinnerIllness;
    Button btnPickDate, btnSubmit;
    TextView tvSelectedDate;
    String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName    = findViewById(R.id.etName);
        etAge     = findViewById(R.id.etAge);
        etPhone   = findViewById(R.id.etPhone);
        rgGender  = findViewById(R.id.rgGender);
        rbMale    = findViewById(R.id.rbMale);
        rbFemale  = findViewById(R.id.rbFemale);
        rbOther   = findViewById(R.id.rbOther);
        spinnerIllness = findViewById(R.id.spinnerIllness);
        btnPickDate    = findViewById(R.id.btnPickDate);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        btnSubmit      = findViewById(R.id.btnSubmit);

        // Spinner setup
        String[] illnesses = {
                "Select Illness", "Fever", "Diabetes", "Hypertension",
                "Asthma", "Arthritis", "Heart Disease", "Cancer", "COVID-19", "Other"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, illnesses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerIllness.setAdapter(adapter);

        // DatePicker
        btnPickDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            DatePickerDialog dpd = new DatePickerDialog(MainActivity.this,
                    (view, year, month, day) -> {
                        selectedDate = day + "/" + (month + 1) + "/" + year;
                        tvSelectedDate.setText("Date: " + selectedDate);
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH));
            dpd.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            dpd.show();
        });

        // Submit
        btnSubmit.setOnClickListener(v -> {
            String name  = etName.getText().toString().trim();
            String age   = etAge.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();

            int selectedGenderId = rgGender.getCheckedRadioButtonId();
            String gender = "";
            if (selectedGenderId == R.id.rbMale)        gender = "Male";
            else if (selectedGenderId == R.id.rbFemale) gender = "Female";
            else if (selectedGenderId == R.id.rbOther)  gender = "Other";

            String illness = spinnerIllness.getSelectedItem().toString();

            // Validation
            if (name.isEmpty()) {
                etName.setError("Please enter patient name"); etName.requestFocus(); return;
            }
            if (age.isEmpty()) {
                etAge.setError("Please enter age"); etAge.requestFocus(); return;
            }
            if (phone.isEmpty() || phone.length() < 10) {
                etPhone.setError("Enter valid phone number"); etPhone.requestFocus(); return;
            }
            if (gender.isEmpty()) {
                Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show(); return;
            }
            if (illness.equals("Select Illness")) {
                Toast.makeText(this, "Please select illness type", Toast.LENGTH_SHORT).show(); return;
            }
            if (selectedDate.isEmpty()) {
                Toast.makeText(this, "Please select appointment date", Toast.LENGTH_SHORT).show(); return;
            }

            Intent intent = new Intent(MainActivity.this, PatientDetailActivity.class);
            intent.putExtra("name",    name);
            intent.putExtra("age",     age);
            intent.putExtra("phone",   phone);
            intent.putExtra("gender",  gender);
            intent.putExtra("illness", illness);
            intent.putExtra("date",    selectedDate);
            startActivity(intent);
        });
    }
}