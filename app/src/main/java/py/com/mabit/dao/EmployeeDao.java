package py.com.mabit.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import py.com.mabit.models.Employee;

@Dao
public abstract class EmployeeDao {

    @Insert
    public abstract long insert(Employee employee);

    @Update
    public abstract int update(Employee employee);

    @Delete
    public abstract int delete(Employee employee);

    @Query("SELECT * FROM employee WHERE nombre LIKE :nombre ORDER BY nombre")
    public abstract LiveData<List<Employee>> findByNombre(String nombre);


    @Query("SELECT * FROM employee ORDER BY nombre LIMIT 100")
    public abstract LiveData<List<Employee>> findAll();

    @Query("SELECT * FROM employee WHERE id = :id LIMIT 1")
    public abstract Employee findById(int id);


}
