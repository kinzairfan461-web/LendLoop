package com.lendloop.firstapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class requestActivity extends AppCompatActivity {

    Button btnAccept, btnReject;
    TextView txtStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request);

        btnAccept = findViewById(R.id.btnAccept);
        btnReject = findViewById(R.id.btnReject);
        txtStatus = findViewById(R.id.txtStatus);

        btnAccept.setOnClickListener(v -> {
            txtStatus.setText("Status: Accepted");
            txtStatus.setTextColor(
                    android.graphics.Color.rgb(57, 139, 98)
            );
            Toast.makeText(this, "Request Accepted!",
                    Toast.LENGTH_SHORT).show();
        });

        btnReject.setOnClickListener(v -> {
            txtStatus.setText("Status: Rejected");
            txtStatus.setTextColor(
                    android.graphics.Color.RED
            );
            Toast.makeText(this, "Request Rejected!",
                    Toast.LENGTH_SHORT).show();
        });
    }
}
