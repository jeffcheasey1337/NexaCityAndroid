package com.nexacity.app.ui.lifecycle;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.nexacity.app.R;

public class LifecycleActivity extends AppCompatActivity {

    private TextView tvLog;
    private StringBuilder log = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lifecycle);
        tvLog = findViewById(R.id.tvLifecycleLog);
        Button btnBack = findViewById(R.id.btnLifecycleBack);
        btnBack.setOnClickListener(v -> finish());
        appendLog("onCreate");
    }

    @Override protected void onStart()   { super.onStart();   appendLog("onStart");   }
    @Override protected void onResume()  { super.onResume();  appendLog("onResume");  }
    @Override protected void onPause()   { super.onPause();   appendLog("onPause");   }
    @Override protected void onStop()    { super.onStop();    appendLog("onStop");    }
    @Override protected void onRestart() { super.onRestart(); appendLog("onRestart"); }
    @Override protected void onDestroy() { super.onDestroy(); appendLog("onDestroy"); }

    private void appendLog(String method) {
        log.append("→ ").append(method).append("\n");
        if (tvLog != null) tvLog.setText(log.toString());
    }
}