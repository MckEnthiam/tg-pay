package com.tgpay.smslistener;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private static final int SMS_PERMISSION_REQUEST = 100;
    private static final String SERVER_URL = "https://mon-serveur.com/sms";
    
    private TextView statusText;
    private Button testButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        testButton = findViewById(R.id.testButton);

        checkSmsPermission();

        testButton.setOnClickListener(v -> {
            // Test d'envoi d'un SMS fictif
            sendTestSMS();
        });
    }

    private void checkSmsPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
                    != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
                    != PackageManager.PERMISSION_GRANTED) {
                
                ActivityCompat.requestPermissions(this,
                        new String[]{
                            Manifest.permission.RECEIVE_SMS,
                            Manifest.permission.READ_SMS
                        },
                        SMS_PERMISSION_REQUEST);
            } else {
                statusText.setText("Listener actif");
            }
        } else {
            statusText.setText("Listener actif");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == SMS_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                statusText.setText("Listener actif");
                Toast.makeText(this, "Permissions accordées", Toast.LENGTH_SHORT).show();
            } else {
                statusText.setText("Permissions refusées");
                Toast.makeText(this, "Les permissions SMS sont nécessaires", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void sendTestSMS() {
        // Envoi d'un test fictif au serveur
        SmsParser parser = new SmsParser();
        SmsData testData = new SmsData();
        testData.amount = 2000;
        testData.from = "90123456";
        testData.provider = "moov";
        testData.timestamp = java.time.Instant.now().toString();
        
        new SmsSender(SERVER_URL).send(testData, new SmsSender.Callback() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Test envoyé avec succès", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Erreur: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}

