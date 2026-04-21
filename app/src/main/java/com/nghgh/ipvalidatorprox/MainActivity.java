package com.nghgh.ipvalidatorprox;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.util.regex.Pattern;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextIp, editTextFormat;
    private AppCompatButton btnValidate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    // Simple IPv4 and IPv6 regex patterns
    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|[0-1]?\\d?\\d)(\\.|$)){4}$"
    );
    private static final Pattern IPV6_PATTERN = Pattern.compile(
            "^(?:[\\da-fA-F]{1,4}:){7}[\\da-fA-F]{1,4}$"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextIp = findViewById(R.id.editTextIp);
        editTextFormat = findViewById(R.id.editTextFormat);
        btnValidate = findViewById(R.id.btnValidate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Validation will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnValidate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateIp();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void validateIp() {
        String ip = editTextIp.getText().toString().trim();
        String format = editTextFormat.getText().toString().trim().toLowerCase();

        if (ip.isEmpty()) {
            Toast.makeText(this, "Enter an IP address.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isV4 = IPV4_PATTERN.matcher(ip).matches();
        boolean isV6 = IPV6_PATTERN.matcher(ip).matches();

        if (format.equals("ipv4")) {
            if (isV4) {
                resultText = "IPv4: VALID";
            } else {
                resultText = "IPv4: INVALID";
            }
        } else if (format.equals("ipv6")) {
            if (isV6) {
                resultText = "IPv6: VALID";
            } else {
                resultText = "IPv6: INVALID";
            }
        } else { // "any" or unspecified
            if (isV4) {
                resultText = "Valid IPv4 address";
            } else if (isV6) {
                resultText = "Valid IPv6 address";
            } else {
                resultText = "Invalid IP address";
            }
        }

        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("IPValidatorProX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextIp.setText("");
        editTextFormat.setText("");
        resultText = "";
        textResult.setText("Validation will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}