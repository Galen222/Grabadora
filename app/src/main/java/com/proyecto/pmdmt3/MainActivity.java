package com.proyecto.pmdmt3;

// Importaciones
// Permisos de Android.
import android.Manifest;
import android.content.pm.PackageManager;

// Clases multimedia.
import android.media.MediaPlayer;
import android.media.MediaRecorder;

// Ciclo de vida y utilidades.
import android.os.Bundle;
import android.util.Log;
import android.view.View;

// Widgets Interfaz.
import android.widget.ImageButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.widget.TextView;
import android.widget.Toast;

// Compatibilidad AndroidX.
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

// Manejo de retardos.
import android.os.Handler;
import android.os.Looper;

// Diálogo.
import android.content.DialogInterface;
import android.app.AlertDialog;

// Manejo de archivos.
import java.io.File;
import java.io.IOException;

/**
 * MainActivity
 * -------------
 * Actividad principal que gestiona:
 *  - Grabación de audio
 *  - Reproducción de audio
 *  - Eliminación del archivo grabado
 *  - Gestión de permisos
 */
public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    // Declaraciones.
    // Botones de la Grabadora.
    private ImageButton btn_IniciarGrabacion, btn_DetenerGrabacion;
    private FloatingActionButton btn_BorrarGrabacion;

    // Botones del Reproductor.
    private ImageButton btn_IniciarReproduccion, btn_AvanzarReproduccion,
            btn_RetrocederReproduccion, btn_DetenerReproduccion;

    // Textos de estado.
    private TextView txt_EstadoGrabacion;
    private TextView txt_EstadoReproduccion;

    // Multimedia.
    private MediaRecorder mediaRecorder = null;
    private MediaPlayer mediaPlayer = null;

    // Archivo de audio.
    private String archivoAudio = null;

    // Permisos.
    private static final int REQUEST_RECORD_AUDIO_PERMISSION = 200;
    private boolean permissionToRecordAccepted = false;
    private String[] permissions = {Manifest.permission.RECORD_AUDIO};

    /**
     * Método que se ejecuta al crear la Activity
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Defino la ruta del archivo de audio en Almacenamiento interno, no requiere permisos.
        archivoAudio = getFilesDir().getAbsolutePath() + "/Grabacion.3gp";

        // Inicializo Vistas.
        btn_IniciarGrabacion = findViewById(R.id.btn_IniciarGrabacion);
        btn_DetenerGrabacion = findViewById(R.id.btn_DetenerGrabacion);
        btn_BorrarGrabacion = findViewById(R.id.btn_BorrarGrabacion);

        btn_IniciarReproduccion = findViewById(R.id.btn_IniciarReproduccion);
        btn_AvanzarReproduccion = findViewById(R.id.btn_AvanzarReproduccion);
        btn_RetrocederReproduccion = findViewById(R.id.btn_RetrocederReproduccion);
        btn_DetenerReproduccion = findViewById(R.id.btn_DetenerReproduccion);

        txt_EstadoGrabacion = findViewById(R.id.txt_EstadoGrabacion);
        txt_EstadoReproduccion = findViewById(R.id.txt_EstadoReproduccion);

        // Configuro Listeners.
        btn_IniciarGrabacion.setOnClickListener(this);
        btn_DetenerGrabacion.setOnClickListener(this);
        btn_BorrarGrabacion.setOnClickListener(this);
        btn_IniciarReproduccion.setOnClickListener(this);
        btn_AvanzarReproduccion.setOnClickListener(this);
        btn_RetrocederReproduccion.setOnClickListener(this);
        btn_DetenerReproduccion.setOnClickListener(this);

        // Compruebo si ya existe un audio grabado para habilitar el reproductor.
        verificarArchivoAudioYBotones();
    }

    // Gestiono que botón se pulsa.
    @Override
    public void onClick(View v) {
        int id = v.getId();

        // Uso de if/else para decidir acción según botón pulsado
        if (id == R.id.btn_IniciarGrabacion) {
            iniciarGrabacion();
        } else if (id == R.id.btn_DetenerGrabacion) {
            detenerGrabacion();
        } else if (id == R.id.btn_IniciarReproduccion) {
            iniciarReproduccion();
        } else if (id == R.id.btn_DetenerReproduccion) {
            detenerReproduccion();
        } else if (id == R.id.btn_AvanzarReproduccion) {
            avanzarReproduccion();
        } else if (id == R.id.btn_RetrocederReproduccion) {
            retrocederReproduccion();
        } else if (id == R.id.btn_BorrarGrabacion) {
            mostrarConfirmacionBorrarGrabacion();
        }
    }

    /**
     * Inicia la grabación de audio usando el micrófono
     */
    private void iniciarGrabacion() {

        // Verifico permiso de grabación.
        if (ContextCompat.checkSelfPermission(this, permissions[0]) ==
                PackageManager.PERMISSION_GRANTED) {

            // Configuro MediaRecorder.
            mediaRecorder = new MediaRecorder(this);
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setOutputFile(archivoAudio);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);

            try {
                mediaRecorder.prepare();
                mediaRecorder.start();

                // Deshabilito reproductor mientras se graba para evitar conflictos.
                if (mediaPlayer != null) {
                    detenerReproduccion();
                }
                activarBotonIniciarReproduccion(false);

                // Actualizo mensaje y cambio botones.
                txt_EstadoGrabacion.setText("GRABANDO AUDIO...");
                btn_IniciarGrabacion.setVisibility(View.GONE); // Oculto icono microfono.
                btn_DetenerGrabacion.setVisibility(View.VISIBLE); // Muestro icono parar.

            } catch (IOException e) {
                mediaRecorder.reset();
                mediaRecorder.release();
                mediaRecorder = null;
                e.printStackTrace();
                Log.e("Grabadora", "Error en grabación");
                txt_EstadoReproduccion.setText("Error en grabación");
            }
        } else {
            // Si no hay permisos, los solicito.
            ActivityCompat.requestPermissions(this, permissions,
                    REQUEST_RECORD_AUDIO_PERMISSION);
        }
    }

    /**
     * Detiene la grabación y guarda el archivo
     */
    private void detenerGrabacion() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                mediaRecorder.reset();
                mediaRecorder.release();
                mediaRecorder = null;

                // Mensaje de Éxito y restauro los botones.
                txt_EstadoGrabacion.setText("Grabación guardada");
                btn_IniciarGrabacion.setVisibility(View.VISIBLE);
                btn_DetenerGrabacion.setVisibility(View.GONE);

                // Verifico el archivo para el reproductor.
                verificarArchivoAudioYBotones();

                // Espero 4 segundos y vuelvo a mostrar el texto inicial.
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        // Solo restauro el texto si no se está grabando otra vez.
                        if (mediaRecorder == null) {
                            txt_EstadoGrabacion.setText("Presiona el micro para grabar");
                        }
                    }
                }, 4000);

            } catch (Exception e) {
                e.printStackTrace();
                Log.e("Grabadora", "Error al detener grabación");
                txt_EstadoReproduccion.setText("Error al detener grabación");
            }
        }
    }

    /**
     * Muestra un diálogo de confirmación antes de borrar el audio
     */
    private void mostrarConfirmacionBorrarGrabacion() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Eliminar grabación");
        builder.setMessage("¿Estás seguro de que deseas eliminar la grabación permanentemente?");

        // Si el usuario dice si.
        builder.setPositiveButton("Sí, eliminar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                borrarArchivoAudio();
            }
        });

        // Si el usuario dice no.
        builder.setNegativeButton("Cancelar", null);

        builder.show();
    }

    /**
     * Elimina el archivo de audio del almacenamiento interno
     */
    private void borrarArchivoAudio() {

        // Si se está reproduciendo primero lo paro.
        if (mediaPlayer != null) {
            detenerReproduccion();
        }

        // Borro el archivo.
        File file = new File(archivoAudio);
        if (file.exists()) {
            boolean audioBorrado = file.delete();
            if (audioBorrado) {
                Toast.makeText(this, "Grabación eliminada correctamente",
                        Toast.LENGTH_SHORT).show();
                // Actualizo los botones del reproductor.
                verificarArchivoAudioYBotones();
            } else {
                Toast.makeText(this, "Error al eliminar la grabación",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Reproducción del archivo de audio con pausa
     */
    private void iniciarReproduccion() {

        // Si está sonando entonces pausar.
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();

            // Cambio icono a reproducir, mensaje y desactivo botones.
            btn_IniciarReproduccion.setImageResource(R.drawable.reproducir);
            txt_EstadoReproduccion.setText("Pausado");
            activarBotonesAvanceRetrocesoReproduccion(false);
            return;
        }

        // Si está pausado entonces reproducir.
        if (mediaPlayer != null) {
            mediaPlayer.start();

            // Cambio icono a pause, mensaje y desactivo botones.
            btn_IniciarReproduccion.setImageResource(R.drawable.pausar);
            txt_EstadoReproduccion.setText("Reproduciendo...");
            activarBotonesAvanceRetrocesoReproduccion(true);
            return;
        }

        // Si no existe (está en null) entonces iniciar de cero.
        iniciaReproducccionNueva();
    }

    /**
     * Inicia una reproducción nueva desde el inicio
     */
    private void iniciaReproducccionNueva() {
        File file = new File(archivoAudio);
        // Ya controlo desabilitando los botones sino hay archivo de audio,
        // pero por si acaso muestro notificación sino existe.
        if (!file.exists()) {
            Toast.makeText(this, "No hay audio grabado", Toast.LENGTH_SHORT).show();
            return;
        }

        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(archivoAudio);
            mediaPlayer.prepare();
            mediaPlayer.start();

            // Muestro icono de pausar y cambio texto.
            btn_IniciarReproduccion.setImageResource(R.drawable.pausar);
            txt_EstadoReproduccion.setText("Reproduciendo...");
            activarBotonPararReproduccion(true);
            activarBotonesAvanceRetrocesoReproduccion(true);

            // Listener para detectar cuando acaba el audio.
            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    // Reseteo estado y muestro notificación.
                    detenerReproduccion();
                    Toast.makeText(MainActivity.this, "Fin del audio",
                            Toast.LENGTH_SHORT).show();
                }
            });

        } catch (IOException e) {
            e.printStackTrace();
            Log.e("Reproductor", "Error al reproducir");
            txt_EstadoReproduccion.setText("Error al reproducir");
        }
    }

    /**
     * Detiene completamente la reproducción
     */
    private void detenerReproduccion() {
        if (mediaPlayer != null) {
            // Detengo reproduccion y limpio recursos.
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;

            // Cambio botones botones y texto.
            btn_IniciarReproduccion.setImageResource(R.drawable.reproducir);
            activarBotonPararReproduccion(false);
            activarBotonesAvanceRetrocesoReproduccion(false);
            txt_EstadoReproduccion.setText("Reproducción detenida");

            // Espero 4 segundos y vuelvo al mensaje inicial.
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    // Solo restauro si el reproductor sigue apagado (es null).
                    if (mediaPlayer == null && mediaRecorder == null) {
                        verificarArchivoAudioYBotones();
                    }
                }
            }, 4000);
        }
    }

    /**
     * Avanza la reproducción 5 segundos
     */
    private void avanzarReproduccion() {
        if (mediaPlayer != null) {
            int actual = mediaPlayer.getCurrentPosition();
            int duracion = mediaPlayer.getDuration();

            if (actual + 5000 <= duracion) {
                mediaPlayer.seekTo(actual + 5000); // Avanza 5sg.
                Toast.makeText(MainActivity.this, "Avanzar 5sg",
                        Toast.LENGTH_SHORT).show();
            } else {
                mediaPlayer.seekTo(duracion); // Ir al final.
                Toast.makeText(MainActivity.this, "Fin del audio",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Retrocede la reproducción 5 segundos
     */
    private void retrocederReproduccion() {
        if (mediaPlayer != null) {
            int actual = mediaPlayer.getCurrentPosition();

            if (actual - 5000 >= 0) {
                mediaPlayer.seekTo(actual - 5000); // Retrocede 5sg.
                Toast.makeText(MainActivity.this, "Retroceder 5sg",
                        Toast.LENGTH_SHORT).show();
            } else {
                mediaPlayer.seekTo(0); // Ir al principio.
                Toast.makeText(MainActivity.this, "Inicio del audio",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Verifica si el archivo existe y habilita/deshabilita
     * botones del reproductor y cambia texto
     */
    private void verificarArchivoAudioYBotones() {
        File file = new File(archivoAudio);
        if (file.exists()) {
            activarBotonIniciarReproduccion(true);
            activarBotonPararReproduccion(false);
            activarBotonesAvanceRetrocesoReproduccion(false);
            txt_EstadoReproduccion.setText("grabación lista para escuchar");
            btn_BorrarGrabacion.setVisibility(View.VISIBLE);
        } else {
            activarBotonIniciarReproduccion(false);
            activarBotonPararReproduccion(false);
            activarBotonesAvanceRetrocesoReproduccion(false);
            txt_EstadoReproduccion.setText("No hay grabación guardada");
            btn_BorrarGrabacion.setVisibility(View.GONE);
        }
    }

     /**
     * Activa o desactiva el boton de iniciar del reproducir
     */
    private void activarBotonIniciarReproduccion(boolean activo) {
        btn_IniciarReproduccion.setEnabled(activo);

        if (activo) {
            btn_IniciarReproduccion.setAlpha(1.0f); // Visible.
        } else {
            btn_IniciarReproduccion.setAlpha(0.5f); // Atenuado.
        }
    }

    /**
     * Activa o desactiva el boton de Parar del reproductor
    */
    private void activarBotonPararReproduccion(boolean activo) {
        btn_DetenerReproduccion.setEnabled(activo);
        if (activo) {
            btn_DetenerReproduccion.setAlpha(1.0f); // Visible.
        } else {
            btn_DetenerReproduccion.setAlpha(0.5f); // Atenuado.
        }
    }

    /**
     * Activa o desactiva los botones de Avanzar y Retroceder del reproductor
     */
    private void activarBotonesAvanceRetrocesoReproduccion(boolean activo) {
        btn_AvanzarReproduccion.setEnabled(activo);
        btn_RetrocederReproduccion.setEnabled(activo);
        if (activo) {
            btn_AvanzarReproduccion.setAlpha(1.0f); // Visible.
            btn_RetrocederReproduccion.setAlpha(1.0f); // Visible.
        } else {
            btn_AvanzarReproduccion.setAlpha(0.5f); // Atenuado.
            btn_RetrocederReproduccion.setAlpha(0.5f); // Atenuado.
        }
    }

    /**
     * Gestióna la respuesta del permiso de grabación.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_RECORD_AUDIO_PERMISSION) {

            // Pregunto si el usuario acepto el permiso.
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                permissionToRecordAccepted = true;
                iniciarGrabacion();
            } else {
                // El usuario niega el permiso.
                permissionToRecordAccepted = false;

                boolean showRationale =
                        ActivityCompat.shouldShowRequestPermissionRationale(this,
                                Manifest.permission.RECORD_AUDIO);

                if (!showRationale) {
                    // Android ha bloqueado el permiso al denegarlo 2 veces.
                    txt_EstadoGrabacion.setText("Permiso bloqueado.\nActívalo en Ajustes > Aplicaciones.");
                    btn_IniciarGrabacion.setEnabled(false);
                    btn_IniciarGrabacion.setAlpha(0.5f);
                } else {
                    // Solo se ha denegado 1 vez.
                    txt_EstadoGrabacion.setText("Permiso denegado.\nPresiona el micro para grabar.");
                }
            }
        }
    }

    // Libero recursos al salir de la app.
    @Override
    protected void onStop() {
        super.onStop();
        if (mediaRecorder != null) {
            mediaRecorder.release();
            mediaRecorder = null;
        }
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
