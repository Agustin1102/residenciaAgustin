package com.acdlt.luciernagas;



import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;

import jxl.write.Label;
import jxl.write.WritableSheet;
import jxl.write.WritableWorkbook;
import jxl.Workbook;



public class Historial extends AppCompatActivity {

    private TableLayout tvHistorial;
    private ModeloHistorial modeloHistorial;
    private ArrayList<String> registrosActuales = new ArrayList<>();

    @Override

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.historial);

        tvHistorial = findViewById(R.id.tvHistorial);
        modeloHistorial = new ModeloHistorial();

        mostrarHistorial();

    }

    private void mostrarHistorial() {
        modeloHistorial.obtenerHistorial(this, registros -> {
            registrosActuales = registros;
            runOnUiThread(() -> {
                TableLayout tabla = findViewById(R.id.tvHistorial);
                tabla.removeAllViews(); // Limpiar filas anteriores

                // Encabezado
                TableRow encabezado = new TableRow(this);
                encabezado.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_onboarding));
                String[] titulos = {getString(R.string.stringTitulo1), getString(R.string.stringTitulo2), getString(R.string.stringTitulo3)};
                for (String titulo : titulos) {
                    TextView tv = new TextView(this);
                    tv.setText(titulo);
                    tv.setPadding(8, 8, 8, 8);
                    tv.setTypeface(null, android.graphics.Typeface.BOLD);
                    encabezado.addView(tv);
                }
                tabla.addView(encabezado);

                // Filas con datos
                for (String registro : registros) {
                    TableRow fila = new TableRow(this);
                    String[] columnas = registro.split(";"); // suponiendo que los datos estén separados por ;
                    for (String columna : columnas) {
                        TextView tv = new TextView(this);
                        tv.setText(columna);
                        tv.setPadding(8, 8, 8, 8);
                        fila.addView(tv);
                    }
                    tabla.addView(fila);
                }

                if (registros.isEmpty()) {
                    Toast.makeText(this, getString(R.string.toasthistorial), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }


    @SuppressLint("RestrictedApi")
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_historial, menu);
        if (menu instanceof androidx.appcompat.view.menu.MenuBuilder) {
            ((androidx.appcompat.view.menu.MenuBuilder) menu).setOptionalIconsVisible(true);
        }

        return true;

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_acerca_de) {
            Intent intent = new Intent(Historial.this, AcercaDe.class);
            intent.putExtra("actividad_origen_acerca_de", "Historial");
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_regresar) {
            Intent intent = new Intent(this, DashboardActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_export_excel) {
            exportarExcel(registrosActuales);
            return true;
        } else if (id == R.id.menu_export_pdf) {
            exportarPDF(registrosActuales);
            return true;
        } else if (id == R.id.menu_borrar_historial) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle(getString(R.string.titlealertdialog))
                    .setMessage(getString(R.string.messageAlertdialog))
                    .setPositiveButton(getString(R.string.postivebutton), (dialog, which) -> {
                        modeloHistorial.borrarHistorial(this, () -> runOnUiThread(() -> {
                            registrosActuales.clear();
                            tvHistorial.removeAllViews();
                            // Agrega un mensaje indicando que no hay registros
                            TableRow fila = new TableRow(this);
                            TextView mensaje = new TextView(this);
                            mensaje.setText(getString(R.string.tvhistorial));
                            mensaje.setPadding(8, 8, 8, 8);
                            fila.addView(mensaje);
                            tvHistorial.addView(fila);
                            Toast.makeText(this, getString(R.string.toastalert), Toast.LENGTH_SHORT).show();
                        }));
                    })
                    .setNegativeButton(getString(R.string.negativebutton), (dialog, which) -> dialog.dismiss())
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void exportarPDF(ArrayList<String> registros) {
        try {
            File file = new File(getExternalFilesDir(null), getString(R.string.cardHistorial) + ".pdf");
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            // Crear una tabla con 3 columnas: Fecha, Hora, Ubicación
            com.itextpdf.text.pdf.PdfPTable tabla = new com.itextpdf.text.pdf.PdfPTable(3);
            tabla.setWidthPercentage(100);

            // Encabezado
            tabla.addCell(getString(R.string.stringTitulo1));
            tabla.addCell(getString(R.string.stringTitulo2));
            tabla.addCell(getString(R.string.stringTitulo3));

            // Filas con datos
            for (String registro : registros) {
                String[] columnas = registro.split(";"); // separar campos
                tabla.addCell(columnas[0]); // Fecha
                tabla.addCell(columnas[1]); // Hora
                tabla.addCell(columnas[2]); // Ubicación
            }

            document.add(tabla);
            document.close();

            Toast.makeText(this, getString(R.string.Toastmakepdf) + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
            compartirArchivo(file, "application/pdf");

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, getString(R.string.Toastmakeerrorpdf) + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    private void exportarExcel(ArrayList<String> registros) {
        try {
            File file = new File(getExternalFilesDir(null), getString(R.string.cardHistorial) + ".xls");
            WritableWorkbook workbook = Workbook.createWorkbook(file);
            WritableSheet sheet = workbook.createSheet("Historial", 0);

            sheet.addCell(new Label(0, 0, getString(R.string.stringTitulo1)));
            sheet.addCell(new Label(1, 0, getString(R.string.stringTitulo2)));
            sheet.addCell(new Label(2, 0, getString(R.string.stringTitulo3)));

            for (int i = 0; i < registros.size(); i++) {
                String[] columnas = registros.get(i).split(";");
                sheet.addCell(new Label(0, i + 1, columnas[0])); // Fecha
                sheet.addCell(new Label(1, i + 1, columnas[1])); // Hora
                sheet.addCell(new Label(2, i + 1, columnas[2])); // Ubicación
            }

            workbook.write();
            workbook.close();
            Toast.makeText(this, getString(R.string.Toastmakexls) + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
            compartirArchivo(file, "application/vnd.ms-excel");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, getString(R.string.Toastmakeerrorxls) + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void compartirArchivo(File file, String mimeType) {
        Uri uri = androidx.core.content.FileProvider.getUriForFile(
                this,
                getPackageName() + ".provider",
                file
        );

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(intent, getString(R.string.startactivity)));
    }
}