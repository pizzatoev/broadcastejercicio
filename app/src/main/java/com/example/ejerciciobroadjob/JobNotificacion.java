package com.example.ejerciciobroadjob;
//Primero creamos esta clase para e Job

import android.app.job.JobParameters;
import android.app.job.JobService;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JobNotificacion extends JobService { //se presiona alt + enter y se implementan los metodos de OnStart y OnStop
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public boolean onStartJob(final JobParameters params) { //se pone final que es la const
        executorService.execute(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Log.e("JobNotificacionStatus", "Hilo interrumpido, hubo error", e);
            }

            handler.post(() ->
                    Toast.makeText(JobNotificacion.this, "JobNotificacion ejecutada", Toast.LENGTH_SHORT).show()
            );
            jobFinished(params, false);
        });
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return false;
    }
}

//-----------------------Este es el thread que se cambio por executor--------------------------
//Thread backgroungThread = new Thread(new Runnable() {
//    @Override
//    public void run() {
//        try
//        {
//            Thread.sleep(3000);
//        }catch (InterruptedException e){
//            Log.e("JobNotificacionStatus", "Hilo interrumpido, hubo error",e); //se maneja en el logcat par que no se mire en la vista usuario
//        }
//        Handler handler = new Handler(Looper.getMainLooper());
//        handler.post(new Runnable(){
//            @Override
//            public void run(){
//                Toast.makeText(JobNotificacion.this, "JobNotificacion ejecutada", Toast.LENGTH_SHORT).show();
//            }
//        });
//        jobFinished(params, false);
//    }
//});
//
//        backgroungThread.start();