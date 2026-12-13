package com.example.directorioempleados;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.directorioempleados.databinding.ActivityMapaBinding;
import com.example.directorioempleados.model.Empleado;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/** Mapa con un marcador por empleado; al tocarlo se muestra su nombre y cargo. */
public class MapaActivity extends AppCompatActivity implements OnMapReadyCallback {

    private ActivityMapaBinding binding;
    private DatabaseReference empleadosRef;
    private GoogleMap mapa;
    private boolean cargando;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMapaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            irAlLogin();
            return;
        }

        binding.toolbarMapa.setNavigationOnClickListener(v -> finish());
        empleadosRef = FirebaseDatabase.getInstance().getReference("empleados");
        binding.textMapaVacio.setVisibility(View.GONE);

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment == null) {
            mostrarToast(getString(R.string.mapa_error));
            return;
        }
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mapa = googleMap;
        mapa.getUiSettings().setZoomControlsEnabled(true);
        mapa.getUiSettings().setMapToolbarEnabled(false);
        mapa.setOnMarkerClickListener(marcador -> {
            marcador.showInfoWindow();
            Toast.makeText(this,
                    getString(R.string.mapa_empleado, marcador.getTitle()),
                    Toast.LENGTH_SHORT).show();
            return true;
        });
        cargarEmpleados();
    }

    private void cargarEmpleados() {
        if (cargando) {
            return;
        }
        cargando = true;
        empleadosRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                cargando = false;
                if (mapa == null) {
                    return;
                }
                mapa.clear();

                List<Empleado> empleados = new ArrayList<>();
                for (DataSnapshot hijo : snapshot.getChildren()) {
                    Empleado empleado = hijo.getValue(Empleado.class);
                    if (empleado != null && empleado.tieneCoordenadas()) {
                        empleados.add(empleado);
                    }
                }

                if (empleados.isEmpty()) {
                    binding.textMapaVacio.setVisibility(View.VISIBLE);
                    Toast.makeText(MapaActivity.this, R.string.mapa_sin_empleados,
                            Toast.LENGTH_LONG).show();
                    return;
                }

                binding.textMapaVacio.setVisibility(View.GONE);

                LatLngBounds.Builder limites = LatLngBounds.builder();
                LatLng primera = null;
                for (Empleado empleado : empleados) {
                    LatLng posicion = new LatLng(empleado.getLatitud(), empleado.getLongitud());
                    if (primera == null) {
                        primera = posicion;
                    }
                    mapa.addMarker(new MarkerOptions()
                            .position(posicion)
                            .title(empleado.getNombre())
                            .snippet(empleado.getCargo()));
                    limites.include(posicion);
                }

                if (empleados.size() > 1) {
                    mapa.moveCamera(CameraUpdateFactory.newLatLngBounds(limites.build(), 140));
                } else if (primera != null) {
                    mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(primera, 15f));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                cargando = false;
                if (error.getCode() == DatabaseError.PERMISSION_DENIED) {
                    mostrarToast(getString(R.string.error_permiso));
                } else {
                    mostrarToast(getString(R.string.mapa_error_datos,
                            error.getMessage() == null
                                    ? getString(R.string.error_desconocido)
                                    : error.getMessage()));
                }
            }
        });
    }

    private void mostrarToast(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    private void irAlLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
