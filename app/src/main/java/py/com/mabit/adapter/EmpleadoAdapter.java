package py.com.mabit.adapter;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;

import py.com.mabit.employeeapp.R;
import py.com.mabit.models.Employee;

public class EmpleadoAdapter
        extends ListAdapter<Employee, EmpleadoAdapter.ViewHolder> {

    String hombrEmoji = "\uD83D\uDC68\uD83C\uDFFB";
    String mujerEmoji  = "\uD83D\uDC69\uD83C\uDFFB";

    String maletin = "\uD83D\uDCBC";
    String dineroEmoji  = "\uD83D\uDCB5";

    public interface OnItemClickListener {
        void onItemClick(Employee employee);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    /* ===== CONSTRUCTOR ===== */
    public EmpleadoAdapter() {
        super(DIFF_CALLBACK);
    }

    /* ===== VIEW HOLDER ===== */
    class ViewHolder extends RecyclerView.ViewHolder {

        ImageView img;
        TextView nombre, detalle;


        ViewHolder(View itemView) {
            super(itemView);

            img = itemView.findViewById(R.id.imgEmpleado);
            nombre = itemView.findViewById(R.id.txtNombre);
            detalle = itemView.findViewById(R.id.txtDetalle);

            itemView.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    Employee emp = getItem(pos);
                    if (emp != null) {
                        listener.onItemClick(emp);
                    }
                }
            });

        }

        void bind(Employee e) {
            nombre.setText((e.getSexo()==1?hombrEmoji:mujerEmoji)+" "+e.getNombre());
            double dinero = 0d;
            try{
                dinero = Double.parseDouble(e.getSalario());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            detalle.setText(
                    maletin+" "+ e.getCargo() + " "+dineroEmoji +" "+ NumberFormat.getInstance().format(dinero)
            );
            if (e.getFoto() != null && !e.getFoto().isEmpty()) {
                Bitmap bmp = base64ToBitmapRedimensionado(e.getFoto(), 100, 100); // tamaño de ImageView
                if (bmp != null) {
                    img.setImageBitmap(bmp);
                } else {
                    img.setImageResource(R.drawable.persona);
                }
            } else {
                img.setImageResource(R.drawable.persona);
            }

        }
    }
    private Bitmap base64ToBitmapRedimensionado(String base64, int maxWidth, int maxHeight) {
        try {
            byte[] bytes = Base64.decode(base64, Base64.DEFAULT);

            // Decodificar solo tamaño
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);

            // Calcular escalado
            int scale = 1;
            while (options.outWidth / scale > maxWidth || options.outHeight / scale > maxHeight) {
                scale *= 2;
            }

            options.inJustDecodeBounds = false;
            options.inSampleSize = scale;

            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    /* ===== ADAPTER METHODS ===== */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_empleado, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {
        holder.bind(getItem(position));
    }
    private Bitmap base64ToBitmap(String base64) {
        try {
            byte[] decodedBytes = Base64.decode(base64, Base64.NO_WRAP);
            return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        } catch (Exception e) {
            return null;
        }
    }

    /* ===== DIFFUTIL ===== */
    private static final DiffUtil.ItemCallback<Employee> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Employee>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull Employee oldItem,
                        @NonNull Employee newItem
                ) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull Employee oldItem,
                        @NonNull Employee newItem
                ) {
                    return oldItem.equals(newItem);
                }
            };
}
