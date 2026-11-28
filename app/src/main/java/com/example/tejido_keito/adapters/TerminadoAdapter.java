package com.example.tejido_keito.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tejido_keito.R;
import com.example.tejido_keito.models.TejidoTerminado;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador de la lista de "mis tejidos terminados". Muestra el nombre del patron,
 * la fecha en que se termino y un boton para quitarlo.
 */
public class TerminadoAdapter extends RecyclerView.Adapter<TerminadoAdapter.ViewHolder> {

    /**
     * Avisa a la pantalla que se toco el boton Quitar de un item.
     */
    public interface OnTerminadoListener {
        /**
         * Se llama al tocar el boton Quitar.
         *
         * @param tejido    tejido que se quiere quitar de la lista
         */
        void onQuitar(TejidoTerminado tejido);
    }

    private List<TejidoTerminado> tejidos = new ArrayList<>();
    private final OnTerminadoListener listener;

    /**
     * Crea el adaptador con una lista vacia
     *
     * @param listener  pantalla que reacciona al boton Quitar
     */
    public TerminadoAdapter(OnTerminadoListener listener) {
        this.listener = listener;
    }

    /**
     * Cambia la lista de tejidos y vuelve a dibujarla.
     *
     * @param tejidos   tejidos terminados que llegaron de Firebase
     */
    public void actualizar(List<TejidoTerminado> tejidos) {
        this.tejidos = tejidos;
        notifyDataSetChanged();
    }

    /**
     * Crea la vista de un item (item_terminado).
     *
     * @param parent   ViewGroup donde se va a agregar la vista.
     * @param viewType tipo de vista.
     * @return  ViewHolder con la vista del item
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_terminado, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Llena un item con el nombre, la fecha y las vueltas, y define el boton Quitar.
     *
     * @param holder   ViewHolder que hay que llenar.
     * @param position posicion del item en la lista.
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TejidoTerminado tejido = tejidos.get(position);

        holder.tvNombre.setText(tejido.getNombrePatron());
        holder.tvDetalle.setText("Terminado el " + tejido.getFecha()
                + " · " + tejido.getTotalVueltas() + " vueltas");

        holder.btnQuitar.setOnClickListener(v -> listener.onQuitar(tejido));
    }

    /**
     * Cantidad de tejidos de la lista.
     *
     * @return  cantidad de items
     */
    @Override
    public int getItemCount() {
        return tejidos.size();
    }

    /**
     * Guarda las vistas de un item.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        TextView tvDetalle;
        Button btnQuitar;

        /**
         * Busca las vistas del item.
         *
         * @param itemView  vista del item
         */
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreTerminado);
            tvDetalle = itemView.findViewById(R.id.tvDetalleTerminado);
            btnQuitar = itemView.findViewById(R.id.btnQuitarTerminado);
        }
    }
}