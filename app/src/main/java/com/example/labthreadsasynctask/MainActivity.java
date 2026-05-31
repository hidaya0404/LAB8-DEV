package com.example.labthreadsasynctask;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView txtStatus;
    private ProgressBar progressBar;
    private ImageView imageView;

    private Button btnLoadImage;
    private Button btnHeavyTask;
    private Button btnToast;

    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        txtStatus = findViewById(R.id.txtStatus);
        progressBar = findViewById(R.id.progressBar);
        imageView = findViewById(R.id.imageView);

        btnLoadImage = findViewById(R.id.btnLoadImage);
        btnHeavyTask = findViewById(R.id.btnHeavyTask);
        btnToast = findViewById(R.id.btnToast);


        mainHandler = new Handler(Looper.getMainLooper());


        btnLoadImage.setOnClickListener(v -> chargerImageAvecThread());


        btnHeavyTask.setOnClickListener(v -> {
            HeavyTaskAsyncTask task = new HeavyTaskAsyncTask();
            task.execute();
        });


        btnToast.setOnClickListener(v -> {
            Toast.makeText(MainActivity.this,
                    "Toast affiché : l'interface n'est pas bloquée",
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void chargerImageAvecThread() {

        txtStatus.setText("Statut : chargement de l'image...");
        progressBar.setProgress(0);

        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {

                for (int i = 1; i <= 5; i++) {
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    int progress = i * 20;


                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setProgress(progress);
                            txtStatus.setText("Chargement image : " + progress + "%");
                        }
                    });
                }


                imageView.post(new Runnable() {
                    @Override
                    public void run() {
                        imageView.setImageResource(R.mipmap.ic_launcher);
                        txtStatus.setText("Image chargée avec Thread");
                        progressBar.setProgress(100);
                    }
                });
            }
        });

        thread.start();
    }

    private class HeavyTaskAsyncTask extends AsyncTask<Void, Integer, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            txtStatus.setText("Calcul lourd en cours...");
            progressBar.setProgress(0);
            btnHeavyTask.setEnabled(false);
        }

        @Override
        protected String doInBackground(Void... voids) {

            for (int i = 0; i <= 100; i += 10) {
                try {
                    Thread.sleep(400);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }


                publishProgress(i);
            }

            return "Calcul terminé";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            super.onProgressUpdate(values);

            int progress = values[0];
            progressBar.setProgress(progress);
            txtStatus.setText("Calcul lourd : " + progress + "%");
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            txtStatus.setText(result);
            progressBar.setProgress(100);
            btnHeavyTask.setEnabled(true);

            Toast.makeText(MainActivity.this,
                    "AsyncTask terminé",
                    Toast.LENGTH_SHORT).show();
        }
    }
}