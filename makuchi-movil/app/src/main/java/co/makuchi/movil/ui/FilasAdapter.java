package co.makuchi.movil.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import co.makuchi.movil.R;
import java.util.ArrayList;
import java.util.List;

/** Adaptador reutilizable para todas las listas de la app (productos, clientes, movimientos, carrito, panel). */
public class FilasAdapter extends RecyclerView.Adapter<FilasAdapter.Vista> {

    /** Acción al tocar una fila. */
    public interface AlTocar {
        void con(Fila fila, int posicion);
    }

    private final List<Fila> filas = new ArrayList<>();
    private final AlTocar alTocar;

    public FilasAdapter(AlTocar alTocar) {
        this.alTocar = alTocar;
    }

    public void mostrar(List<Fila> nuevas) {
        filas.clear();
        filas.addAll(nuevas);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Vista onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Vista(LayoutInflater.from(padre.getContext()).inflate(R.layout.item_fila, padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Vista vista, int posicion) {
        Fila fila = filas.get(posicion);
        vista.titulo.setText(fila.titulo);
        vista.detalle.setText(fila.detalle);
        vista.detalle.setVisibility(fila.detalle == null || fila.detalle.isEmpty() ? View.GONE : View.VISIBLE);
        vista.valor.setText(fila.valor);
        vista.valor.setTextColor(ContextCompat.getColor(vista.itemView.getContext(),
                fila.alerta ? R.color.mk_alerta : R.color.mk_primario));
        vista.itemView.setOnClickListener(v -> {
            int actual = vista.getBindingAdapterPosition();
            if (alTocar != null && actual != RecyclerView.NO_POSITION) {
                alTocar.con(filas.get(actual), actual);
            }
        });
    }

    @Override
    public int getItemCount() {
        return filas.size();
    }

    static class Vista extends RecyclerView.ViewHolder {
        final TextView titulo;
        final TextView detalle;
        final TextView valor;

        Vista(View item) {
            super(item);
            titulo = item.findViewById(R.id.textoTitulo);
            detalle = item.findViewById(R.id.textoDetalle);
            valor = item.findViewById(R.id.textoValor);
        }
    }
}
