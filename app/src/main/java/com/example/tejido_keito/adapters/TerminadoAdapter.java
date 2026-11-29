package com.example.tejido_keito.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tejido_keito.R;
import com.example.tejido_keito.models.TejidoTerminado;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adaptador de la lista de "mis tejidos terminados". Muestra la imagen del patron, el nombre,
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
    private Map<Integer, Integer> imagenes = new HashMap<>();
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
     * Guarda las imagenes de los patrones para mostrarlas en cada item.
     *
     * @param imagenes  mapa con el id del patron y el id de su imagen en drawable
     */
    public void setImagenes(Map<Integer, Integer> imagenes) {
        this.imagenes = imagenes;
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
     * Llena un item con la imagen, el nombre, la fecha y las vueltas, y define el boton Quitar.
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

        // La imagen se busca con el id del patron (si no se encuentra, queda vacia)
        Integer imagenResId = imagenes.get(tejido.getPatronId());
        if (imagenResId != null && imagenResId != 0) {
            holder.ivTerminado.setImageResource(imagenResId);
        } else {
            holder.ivTerminado.setImageDrawable(null);
        }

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
        ImageView ivTerminado;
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
            ivTerminado = itemView.findViewById(R.id.ivTerminado);
            tvNombre = itemView.findViewById(R.id.tvNombreTerminado);
            tvDetalle = itemView.findViewById(R.id.tvDetalleTerminado);
            btnQuitar = itemView.findViewById(R.id.btnQuitarTerminado);
        }
    }
}