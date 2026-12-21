package com.nexacity.app.ui.sensor;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.nexacity.app.R;
import java.util.List;

public class SensorActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor sensorAccel;
    private Sensor sensorLight;
    private Sensor sensorGyro;

    private TextView tvAccel;
    private TextView tvLight;
    private TextView tvGyro;
    private TextView tvSensorList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor);

        tvAccel     = findViewById(R.id.tvAccel);
        tvLight     = findViewById(R.id.tvLight);
        tvGyro      = findViewById(R.id.tvGyro);
        tvSensorList = findViewById(R.id.tvSensorList);

        Button btnBack = findViewById(R.id.btnSensorBack);
        btnBack.setOnClickListener(v -> finish());

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        // Получить список всех датчиков
        List<Sensor> allSensors = sensorManager.getSensorList(Sensor.TYPE_ALL);
        StringBuilder sb = new StringBuilder();
        for (Sensor s : allSensors) {
            sb.append("• ").append(s.getName())
              .append("\n  type: ").append(s.getStringType())
              .append("\n");
        }
        tvSensorList.setText(sb.toString());

        // Получить конкретные датчики
        sensorAccel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        sensorLight = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        sensorGyro  = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);

        if (sensorAccel == null) tvAccel.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.sensor_accel_na));
        if (sensorLight == null) tvLight.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.sensor_light_na));
        if (sensorGyro  == null) tvGyro.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.sensor_gyro_na));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorAccel != null)
            sensorManager.registerListener(this, sensorAccel, SensorManager.SENSOR_DELAY_NORMAL);
        if (sensorLight != null)
            sensorManager.registerListener(this, sensorLight, SensorManager.SENSOR_DELAY_NORMAL);
        if (sensorGyro != null)
            sensorManager.registerListener(this, sensorGyro, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        switch (event.sensor.getType()) {
            case Sensor.TYPE_ACCELEROMETER:
                tvAccel.setText(String.format(
                        "Accelerometer\nX: %.2f  Y: %.2f  Z: %.2f  m/s²",
                        event.values[0], event.values[1], event.values[2]));
                break;
            case Sensor.TYPE_LIGHT:
                tvLight.setText(String.format(
                        "Light\n%.1f lux", event.values[0]));
                break;
            case Sensor.TYPE_GYROSCOPE:
                tvGyro.setText(String.format(
                        "Gyroscope\nX: %.2f  Y: %.2f  Z: %.2f  rad/s",
                        event.values[0], event.values[1], event.values[2]));
                break;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        String acc;
        switch (accuracy) {
            case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:   acc = "HIGH";   break;
            case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM: acc = "MEDIUM"; break;
            case SensorManager.SENSOR_STATUS_ACCURACY_LOW:    acc = "LOW";    break;
            default: acc = "UNRELIABLE";
        }
        android.util.Log.d("SensorActivity", sensor.getName() + " accuracy: " + acc);
    }
}