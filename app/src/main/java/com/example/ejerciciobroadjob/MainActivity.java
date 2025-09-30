package com.example.ejerciciobroadjob;

import android.app.Activity;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private static final int JOB_ID = 1;
    private TextView textView2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        textView2 = findViewById(R.id.textView2);
    }

    // se crea a nivel de Onrecive no de Oncreate, ahi esta la instancia
    // este intent es del broadcast
    //el job trabajada a nivel de job scheduler service
    private BroadcastReceiver airplaneReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            boolean isAirplaneModeOn = intent.getBooleanExtra("state", false);
            String mensaje;
            if(isAirplaneModeOn){
                mensaje = "Modo avion activado";
            }else{
                mensaje = "Modo Avion desactivado";
            }
            textView2.setText(mensaje);

            //Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show();
            JobInfo jobInfo = getJobInfo(MainActivity.this);
            JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (scheduler != null){
                scheduler.cancel(JOB_ID);
                int result = scheduler.schedule(jobInfo);
//                if (result == JobScheduler.RESULT_SUCCESS){
//                    Toast.makeText(context, "Job programado al cambiar modo avión", Toast.LENGTH_SHORT).show();
//                }else {
//                    Toast.makeText(context, "Fallo al programar el job servicio", Toast.LENGTH_SHORT).show();
//                }
                if (result == JobScheduler.RESULT_SUCCESS) {
                    textView2.setText("Job programado al cambiar modo avión");
                } else {
                    textView2.setText("Fallo al programar el job servicio");
                }
            }
        }
    };
    //confiugra el job le hace saber a la app que condiciones debe tener para ejcutarse
    private static JobInfo getJobInfo(MainActivity mainActivity){
        ComponentName componentName = new ComponentName(mainActivity, JobNotificacion.class);

        // aqui se definen los requerimientos que debe tener para ejecutarse el job,
        // permite configurar cuando y como se ejcuta el job
        return new JobInfo.Builder(JOB_ID, componentName)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setMinimumLatency(2000)
                .setOverrideDeadline(5000)
                .setPersisted(false)
                .build();
    }

    //antes en el Main se ponia el <service/> pero ya no se hace eso porque arriesga
    // la privacidad del cliente
    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter= new IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED);
        registerReceiver(airplaneReceiver, filter);
    }

    @Override
    protected void onStop() {// se desincribe o deja de escuchar al reciver
        super.onStop();
        unregisterReceiver(airplaneReceiver);
    }
}