package py.com.mabit.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import py.com.mabit.dao.EmployeeDao;
import py.com.mabit.models.Employee;
import py.com.mabit.util.AppDatabase;

public class EmployeeViewModel extends AndroidViewModel {

    private final EmployeeDao dao;
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    /* ===============================
       LISTADO + FILTRO
       =============================== */

    private final MutableLiveData<String> filtroLiveData =
            new MutableLiveData<>("%");

    private final LiveData<List<Employee>> employeesLiveData;

    /* ===============================
       EMPLEADO INDIVIDUAL
       =============================== */

    private final MutableLiveData<Employee> employeeLiveData =
            new MutableLiveData<>();

    /* ===============================
       RESULTADOS CRUD
       =============================== */

    private final MutableLiveData<Result> resultLiveData =
            new MutableLiveData<>();

    public EmployeeViewModel(@NonNull Application application) {
        super(application);
        dao = AppDatabase.getInstance(application).employeeDao();

        employeesLiveData = Transformations.switchMap(
                filtroLiveData,
                filtro -> {
                    if ("%".equals(filtro)) {
                        return dao.findAll();
                    }
                    return dao.findByNombre(filtro);
                }
        );
    }

    /* ===============================
       GETTERS
       =============================== */

    public LiveData<List<Employee>> getEmployees() {
        return employeesLiveData;
    }

    public LiveData<Employee> getEmployee() {
        return employeeLiveData;
    }

    public LiveData<Result> getResult() {
        return resultLiveData;
    }

    /* ===============================
       ACCIONES
       =============================== */

    // Cambia el filtro de búsqueda
    public void setFiltro(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            filtroLiveData.setValue("%");
        } else {
            filtroLiveData.setValue("%" + texto.trim() + "%");
        }
    }

    // Obtiene un empleado puntual
    public void cargarEmpleado(int id) {
        executor.execute(() -> {
            Employee e = dao.findById(id);
            employeeLiveData.postValue(e);
        });
    }

    // Inserta o actualiza
    public void save(Employee employee) {
        executor.execute(() -> {
            try {
                if (employee.getId() == 0) {
                    long id = dao.insert(employee);
                    resultLiveData.postValue(
                            id > 0
                                    ? Result.success("Empleado creado correctamente ✅")
                                    : Result.error("No se pudo insertar ❌")
                    );
                } else {
                    int rows = dao.update(employee);
                    resultLiveData.postValue(
                            rows > 0
                                    ? Result.success("Empleado actualizado correctamente ✅")
                                    : Result.error("No se actualizó ningún registro ❌")
                    );
                }
            } catch (Exception e) {
                resultLiveData.postValue(Result.error(e.getMessage()));
            }
        });
    }

    // Elimina
    public void delete(Employee employee) {
        executor.execute(() -> {
            try {
                int rows = dao.delete(employee);
                resultLiveData.postValue(
                        rows > 0
                                ? Result.success("Empleado ELIMINADO ⚠\uFE0F")
                                : Result.error("No se eliminó ningún registro ❌")
                );
            } catch (Exception e) {
                resultLiveData.postValue(Result.error(e.getMessage()));
            }
        });
    }
    public interface OnItemClickListener {
        void onItemClick(Employee employee);
    }


    /* ===============================
       CLASE RESULTADO
       =============================== */

    public static class Result {
        public final boolean success;
        public final String message;

        private Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static Result success(String msg) {
            return new Result(true, msg);
        }

        public static Result error(String msg) {
            return new Result(false, msg);
        }
    }
}
