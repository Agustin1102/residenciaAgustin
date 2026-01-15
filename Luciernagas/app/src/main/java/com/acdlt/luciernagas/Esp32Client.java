package com.acdlt.luciernagas;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clase para manejar la comunicación con el ESP32 de forma asíncrona.
 * Las operaciones de red se ejecutan en un hilo de segundo plano
 * para evitar bloqueos del hilo principal (UI thread).
 */
public class Esp32Client {

    private static final String TAG = "Esp32Client";
    private final String esp32Ip;
    private final int port = 80; // El puerto del servidor web del ESP32
    // Un pool de hilos para ejecutar las tareas de red
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    // Un Handler para publicar tareas de vuelta al hilo principal
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public Esp32Client(String esp32Ip) {
        this.esp32Ip = esp32Ip;
    }

    /**
     * Envía un comando HTTP GET al ESP32 de forma asíncrona.
     * @param context El contexto de la aplicación para mostrar mensajes Toast.
     * @param path El path de la URL para el comando (ej. "/abrir").
     */
    public void sendCommand(final Context context, final String path) {
        // Ejecutar la tarea de red en el hilo de segundo plano
        executorService.execute(() -> {
            Socket socket = null;
            try {
                // Paso 1: Intentar conectarse al ESP32
                socket = new Socket(esp32Ip, port);

                // Paso 2: Crear el comando HTTP
                String request = "GET " + path + " HTTP/1.1\r\n" +
                        "Host: " + esp32Ip + "\r\n" +
                        "Connection: close\r\n\r\n";

                // Paso 3: Enviar el comando al ESP32
                OutputStream outputStream = socket.getOutputStream();
                outputStream.write(request.getBytes());
                Log.d(TAG, "Comando enviado: " + path);

                // Paso 4: Mostrar un mensaje de éxito en el hilo principal
                showToast(context, "Comando enviado: " + path);

            } catch (IOException e) {
                // Manejar errores de conexión o escritura
                Log.e(TAG, "Error de conexión o al enviar comando al ESP32", e);
                // Mostrar un mensaje de error en el hilo principal
                showToast(context, "Error de conexión con el ESP32: " + e.getMessage());
            } finally {
                // Asegurarse de cerrar el socket en todos los casos
                if (socket != null) {
                    try {
                        socket.close();
                    } catch (IOException e) {
                        Log.e(TAG, "Error al cerrar el socket", e);
                    }
                }
            }
        });
    }

    /**
     * Muestra un mensaje Toast en el hilo principal.
     * @param context El contexto de la aplicación.
     * @param message El mensaje a mostrar.
     */
    private void showToast(final Context context, final String message) {
        mainHandler.post(() -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show());
    }

    /**
     * Cierra el servicio de ejecución para liberar los hilos.
     * Debería ser llamado desde el método `onStop()` de la Actividad.
     */
    public void close() {
        if (!executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}
