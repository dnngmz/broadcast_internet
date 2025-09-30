package com.example.recordatorio_mensaje;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private static final int JOB_ID = 2;
    private static TextView txtMensaje;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        txtMensaje = findViewById(R.id.txtMensaje);
    }

    private BroadcastReceiver connectivityReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();

            String mensaje;
            if (activeNetwork != null && activeNetwork.isConnected()) {
                mensaje = "Conectado a Internet";
                txtMensaje.setText("Broadcast dinámico: " + mensaje);
                Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show();

                JobInfo jobInfo = getJobInfo(MainActivity.this);
                JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);

                if (scheduler != null) {
                    scheduler.cancel(JOB_ID);
                    int result = scheduler.schedule(jobInfo);

                    if (result == JobScheduler.RESULT_SUCCESS) {
                        Toast.makeText(context, "Job programado para sincronizar mensajes", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Fallo al programar el job", Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                mensaje = "Sin conexión";
                txtMensaje.setText("Broadcast dinámico: " + mensaje);
                Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show();
            }
        }
    };

    public static JobInfo getJobInfo(MainActivity mainActivity) {
        ComponentName componentName = new ComponentName(mainActivity, ConnectivityJobService.class);
        return new JobInfo.Builder(JOB_ID, componentName)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setMinimumLatency(2000)
                .setOverrideDeadline(5000)
                .setPersisted(false)
                .build();
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(connectivityReceiver, filter);
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(connectivityReceiver);
    }
}