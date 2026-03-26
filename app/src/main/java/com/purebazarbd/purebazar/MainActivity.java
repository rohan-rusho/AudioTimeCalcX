package com.purebazarbd.purebazar;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextSize, editTextBitrate;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextSize = findViewById(R.id.editTextSize);
        editTextBitrate = findViewById(R.id.editTextBitrate);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Audio duration will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAudioDuration();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateAudioDuration() {
        String sizeStr = editTextSize.getText().toString().trim();
        String bitrateStr = editTextBitrate.getText().toString().trim();

        if (sizeStr.isEmpty() || bitrateStr.isEmpty()) {
            Toast.makeText(this, "Enter both size and bitrate.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double sizeMB = Double.parseDouble(sizeStr);
            double bitrateKbps = Double.parseDouble(bitrateStr);

            if (sizeMB <= 0 || bitrateKbps <= 0) {
                Toast.makeText(this, "Please enter positive values greater than zero.", Toast.LENGTH_SHORT).show();
                return;
            }

            // duration in seconds = (size in MB * 8192) / bitrate in kbps
            double durationSecs = (sizeMB * 8192) / bitrateKbps;
            int minutes = (int) (durationSecs / 60);
            int seconds = (int) (durationSecs % 60);

            String timeStr = (minutes > 0)
                    ? (minutes + " min " + seconds + " sec")
                    : (seconds + " sec");

            resultText = "Audio duration: " + timeStr;
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("AudioTimeCalcX Result", resultText);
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
        editTextSize.setText("");
        editTextBitrate.setText("");
        resultText = "";
        textResult.setText("Audio duration will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}