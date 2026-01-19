package py.com.mabit.employeeapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import py.com.mabit.adapter.EmpleadoAdapter;
import py.com.mabit.employeeapp.databinding.ActivityMainBinding;
import py.com.mabit.models.Employee;
import py.com.mabit.viewmodel.EmployeeViewModel;

public class MainActivity extends AppCompatActivity {
    private EmployeeViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        ActivityMainBinding binding =
                DataBindingUtil.setContentView(this, R.layout.activity_main);
        binding.btnNuevo.setOnClickListener(v->abrirFormulario(new Employee()));

        viewModel = new ViewModelProvider(this).get(EmployeeViewModel.class);
        binding.rvEmployees.setLayoutManager(
                new LinearLayoutManager(this)
        );
        EmpleadoAdapter adapter = new EmpleadoAdapter();
      //  adapter.setOnItemClickListener(employee -> abrirFormulario(employee));
        adapter.setOnItemClickListener(this::abrirFormulario);//forma abreviada, da igual si se hace como el de arriba
        binding.rvEmployees.setAdapter(adapter);
        // Observar UNA sola vez
        viewModel.getEmployees().observe(this, adapter::submitList);
        viewModel.setFiltro(null);

        binding.tfBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count
            ) {
                viewModel.setFiltro(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
    void abrirFormulario(Employee employee){
        Intent intent = new Intent(this, Formulario.class);
        intent.putExtra("idEmpleado", employee.getId());
        startActivity(intent);
    }
}