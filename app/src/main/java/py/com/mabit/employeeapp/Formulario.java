package py.com.mabit.employeeapp;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import py.com.mabit.employeeapp.databinding.FormEmpleadoBinding;
import py.com.mabit.models.Employee;
import py.com.mabit.viewmodel.EmployeeViewModel;

public class Formulario extends AppCompatActivity {

    private EmployeeViewModel viewModel;
    private Uri photoUri;
    private Employee employee;
    private FormEmpleadoBinding binding;

    private ActivityResultLauncher<Intent> imageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = DataBindingUtil.setContentView(this, R.layout.form_empleado);

        binding.btnVolver.setOnClickListener(v -> finish());
        binding.btnGuardar.setOnClickListener(v -> guardar());

        binding.btnEliminar.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Eliminar")
                        .setMessage("¿Desea eliminar este empleado?")
                        .setPositiveButton("Sí", (d, w) -> {
                            viewModel.delete(employee);
                        })
                        .setNegativeButton("No", null)
                        .show()
        );

        viewModel = new ViewModelProvider(this).get(EmployeeViewModel.class);
        viewModel.getResult().observe(this, result -> {
            if (result == null) return;

            Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();

            if (result.success) {
                finish(); // cerrar solo si fue exitoso
            }
        });

        // Obtener id pasado desde MainActivity
        int idEmpleado = getIntent().getIntExtra("idEmpleado", 0);

        if (idEmpleado == 0) {
            // Nuevo empleado
            employee = new Employee();
            binding.setEmployee(employee);
        } else {
            // Empleado existente: OBSERVAR LiveData
            viewModel.cargarEmpleado(idEmpleado);
            viewModel.getEmployee().observe(this, e -> {
                if (e != null) {
                    employee = e;
                    binding.setEmployee(employee);
                    cargarFotoSiExiste(); // si tiene foto en Base64
                }
            });
        }


        imageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Uri uri = (photoUri != null)
                                ? photoUri
                                : (result.getData() != null ? result.getData().getData() : null);

                        if (uri != null) {
                            mostrarYGuardarImagen(uri);
                        }
                    }
                }
        );

        binding.btnCamara.setOnClickListener(v -> abrirCamara());
        binding.imgFoto.setOnClickListener(v -> abrirGaleria());
    }

    /* =========================================================
       MÉTODO CENTRALIZADO: MOSTRAR + GUARDAR EN BASE64
       ========================================================= */
    private void mostrarYGuardarImagen(Uri uri) {
        try (InputStream inputStream = getContentResolver().openInputStream(uri);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            // Decodificar tamaño de la imagen para no saturar memoria
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(inputStream, null, options);
            inputStream.close();

            // Escalar la imagen si es muy grande
            int maxSize = 1024; // ancho o alto máximo
            int scale = 1;
            int width = options.outWidth;
            int height = options.outHeight;
            while (width / scale > maxSize || height / scale > maxSize) {
                scale *= 2;
            }

            options.inJustDecodeBounds = false;
            options.inSampleSize = scale;

            InputStream inputStream2 = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream2, null, options);
            inputStream2.close();

            if (bitmap == null) {
                Toast.makeText(this, "No se pudo leer la imagen", Toast.LENGTH_SHORT).show();
                return;
            }

            // Mostrar en ImageView
            binding.imgFoto.setImageBitmap(bitmap);

            // Guardar Base64
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, baos);
            byte[] bytes = baos.toByteArray();
            employee.setFoto(Base64.encodeToString(bytes, Base64.NO_WRAP));

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al procesar la imagen", Toast.LENGTH_SHORT).show();
        }
    }


    /* ========================================================= */

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*");
        imageLauncher.launch(intent);
    }

    private void abrirCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    100
            );
            return;
        }

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "NuevaFoto");
        values.put(MediaStore.Images.Media.DESCRIPTION, "Foto desde mi app");

        photoUri = getContentResolver()
                .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        if (photoUri == null) {
            Toast.makeText(this, "No se pudo crear URI", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
        imageLauncher.launch(intent);
    }

    private void guardar() {
        if (employee.getSexo() == 0) {
            binding.sexo.setBackgroundColor(Color.YELLOW);
            binding.sexo.animate()
                    .alpha(0.5f)
                    .setDuration(100)
                    .withEndAction(() ->
                            binding.sexo.animate()
                                    .alpha(1f)
                                    .setDuration(100)
                                    .start()
                    ).start();
            Toast.makeText(this, "Seleccione un sexo", Toast.LENGTH_SHORT).show();
            return;
        }
        viewModel.save(employee);

    }

    private void cargarFotoSiExiste() {
        if (employee.getFoto() == null || employee.getFoto().isEmpty()) return;

        try {
            byte[] bytes = Base64.decode(employee.getFoto(), Base64.NO_WRAP);

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);

            int maxSize = 512; // para ImageView
            int scale = 1;
            while (options.outWidth / scale > maxSize || options.outHeight / scale > maxSize) {
                scale *= 2;
            }

            options.inJustDecodeBounds = false;
            options.inSampleSize = scale;

            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
            binding.imgFoto.setImageBitmap(bitmap);

        } catch (Exception e) {
            e.printStackTrace();
            binding.imgFoto.setImageResource(R.drawable.persona);
        }
    }

}
