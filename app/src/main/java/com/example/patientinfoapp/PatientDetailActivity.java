package com.example.patientinfoapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class PatientDetailActivity extends AppCompatActivity {

    // Doctor's contact info (hardcoded for demo)
    private static final String DOCTOR_PHONE = "9876543210";
    private static final String DOCTOR_EMAIL = "doctor@hospital.com";

    TextView tvName, tvAge, tvGender, tvPhone, tvIllness, tvDate;
    Button btnCall, btnSMS, btnEmail, btnBack;

    String patientName, patientPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_detail);

        tvName    = findViewById(R.id.tvName);
        tvAge     = findViewById(R.id.tvAge);
        tvGender  = findViewById(R.id.tvGender);
        tvPhone   = findViewById(R.id.tvPhone);
        tvIllness = findViewById(R.id.tvIllness);
        tvDate    = findViewById(R.id.tvDate);
        btnCall   = findViewById(R.id.btnCall);
        btnSMS    = findViewById(R.id.btnSMS);
        btnEmail  = findViewById(R.id.btnEmail);
        btnBack   = findViewById(R.id.btnBack);

        // Retrieve data
        Intent intent = getIntent();
        patientName  = intent.getStringExtra("name");
        patientPhone = intent.getStringExtra("phone");
        String age     = intent.getStringExtra("age");
        String gender  = intent.getStringExtra("gender");
        String illness = intent.getStringExtra("illness");
        String date    = intent.getStringExtra("date");

        tvName.setText("Name: "              + patientName);
        tvAge.setText("Age: "               + age + " years");
        tvGender.setText("Gender: "          + gender);
        tvPhone.setText("Phone: "            + patientPhone);
        tvIllness.setText("Illness: "        + illness);
        tvDate.setText("Appointment Date: " + date);

        // Call Doctor
        btnCall.setOnClickListener(v -> showConfirmDialog(
                "Call Doctor",
                "Are you sure you want to call Dr. Smith at " + DOCTOR_PHONE + "?",
                () -> {
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                            != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(this,
                                new String[]{Manifest.permission.CALL_PHONE}, 1);
                    } else {
                        startActivity(new Intent(Intent.ACTION_CALL,
                                Uri.parse("tel:" + DOCTOR_PHONE)));
                    }
                }
        ));

        // SMS Doctor
        btnSMS.setOnClickListener(v -> showConfirmDialog(
                "Send SMS",
                "Send appointment request SMS to Dr. Smith?",
                () -> {
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                            != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(this,
                                new String[]{Manifest.permission.SEND_SMS}, 2);
                    } else {
                        sendSms();
                    }
                }
        ));

        // Email Doctor
        btnEmail.setOnClickListener(v -> showConfirmDialog(
                "Send Email",
                "Send appointment request email to Dr. Smith?",
                () -> {
                    Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                    emailIntent.setData(Uri.parse("mailto:" + DOCTOR_EMAIL));
                    emailIntent.putExtra(Intent.EXTRA_SUBJECT,
                            "Appointment Request - " + patientName);
                    emailIntent.putExtra(Intent.EXTRA_TEXT,
                            "Dear Dr. Smith,\n\nPatient " + patientName +
                                    " is requesting an appointment.\n\nRegards.");
                    startActivity(Intent.createChooser(emailIntent, "Send Email"));
                }
        ));

        btnBack.setOnClickListener(v -> finish());
    }

    private void showConfirmDialog(String title, String message, Runnable onConfirm) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setIcon(android.R.drawable.ic_dialog_info)
                .setPositiveButton("Yes", (dialog, which) -> onConfirm.run())
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void sendSms() {
        try {
            String msg = "Hello Dr. Smith, Patient " + patientName +
                    " is requesting an appointment. Contact: " + patientPhone;
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(DOCTOR_PHONE, null, msg, null, null);
            Toast.makeText(this, "SMS sent successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to send SMS: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (requestCode == 1) {
                startActivity(new Intent(Intent.ACTION_CALL,
                        Uri.parse("tel:" + DOCTOR_PHONE)));
            } else if (requestCode == 2) {
                sendSms();
            }
        } else {
            Toast.makeText(this, "Permission denied.", Toast.LENGTH_SHORT).show();
        }
    }
}