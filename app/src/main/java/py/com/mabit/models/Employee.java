package py.com.mabit.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.BaseObservable;
import androidx.databinding.Bindable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "employee")
public class Employee extends BaseObservable implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String dni;

    private String foto;
    private String nombre;
    private String cargo;
    private String salario;
    private String telefono;
    private int sexo;
    private boolean activo;


    public Employee() {
        this.id = 0;
        this.dni = "0";
        this.foto = "";
        this.nombre = "";
        this.cargo = "";
        this.salario = "0";
        this.telefono = "0";
        this.sexo = 0;
        this.activo = true;
    }

    @Bindable
    public String getFoto() {
        return foto;
    }

    @Bindable
    public int getSexo() {
        return sexo;
    }

    @Bindable
    public int getId() {
        return id;
    }

    @Bindable
    public String getDni() {
        return dni;
    }
    @Bindable
    public String getNombre() {
        return nombre;
    }

    @Bindable
    public String getSalario() {
        return salario;
    }

    @Bindable
    public String getTelefono() {
        return telefono;
    }
    @Bindable
    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public void setSexo(int sexo) {
        this.sexo = sexo;
    }

    @Bindable
    public boolean isActivo() {
        return activo;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setSalario(String salario) {
        this.salario = salario;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @NonNull
    @Override
    public String toString() {
        return nombre;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
