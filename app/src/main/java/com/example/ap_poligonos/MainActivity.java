package com.example.ap_poligonos;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polygon;
import com.google.android.gms.maps.model.PolygonOptions;

import android.graphics.Color;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private Polygon polygon;
    private final List<Marker> vertexMarkers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap map) {
        this.googleMap = map;
        LatLng centro = new LatLng(-17.7833, -63.1821); // Santa Cruz de la Sierra
        googleMap.addMarker(new MarkerOptions().position(centro).title("Santa Cruz de la Sierra"));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(centro, 12f));

        LatLng[] vertices = new LatLng[]{
                new LatLng(-17.7500, -63.2200),
                new LatLng(-17.7500, -63.1400),
                new LatLng(-17.8200, -63.1400),
                new LatLng(-17.8200, -63.2200)
        };

        // Crear marcadores de vértices arrastrables y guardarlos
        for (int i = 0; i < vertices.length; i++) {
            LatLng v = vertices[i];
            Marker marker = googleMap.addMarker(new MarkerOptions()
                    .position(v)
                    .title("Vértice " + (i + 1))
                    .draggable(true));
            if (marker != null) {
                vertexMarkers.add(marker);
            }
        }

        // Crear polígono inicial con estilo y puntos (no vacío)
        PolygonOptions areaSantaCruz = new PolygonOptions()
                .add(vertices)
                .strokeColor(Color.parseColor("#FF5722"))
                .strokeWidth(6f)
                .fillColor(Color.parseColor("#33FF5722"))
                .clickable(true);
        polygon = googleMap.addPolygon(areaSantaCruz);
        polygon.setTag("Área Santa Cruz");
        rebuildPolygonFromMarkers();

        googleMap.setOnPolygonClickListener(clicked -> {
            Object tag = clicked.getTag();
            String nombre = tag instanceof String ? (String) tag : "Polígono";
            Toast.makeText(this, nombre + " tocado", Toast.LENGTH_SHORT).show();
            int currentFill = clicked.getFillColor();
            int highlight = Color.parseColor("#66FF9800");
            clicked.setFillColor(currentFill == highlight ? Color.parseColor("#33FF5722") : highlight);
        });

        // Listener para arrastrar marcadores y actualizar el polígono
        googleMap.setOnMarkerDragListener(new GoogleMap.OnMarkerDragListener() {
            @Override
            public void onMarkerDragStart(Marker marker) { }

            @Override
            public void onMarkerDrag(Marker marker) { }

            @Override
            public void onMarkerDragEnd(Marker marker) {
                rebuildPolygonFromMarkers();
            }
        });

        // Listener para añadir nuevos vértices tocando el mapa
        googleMap.setOnMapClickListener(latLng -> {
            Marker marker = googleMap.addMarker(new MarkerOptions()
                    .position(latLng)
                    .title("Vértice " + (vertexMarkers.size() + 1))
                    .draggable(true));
            if (marker != null) {
                vertexMarkers.add(marker);
                rebuildPolygonFromMarkers();
            }
        });
    }

    private void rebuildPolygonFromMarkers() {
        if (polygon == null) {
            return;
        }
        List<LatLng> points = new ArrayList<>();
        for (Marker m : vertexMarkers) {
            points.add(m.getPosition());
        }
        if (points.size() >= 3) {
            polygon.setPoints(points);
        } else {
            polygon.setPoints(new ArrayList<>());
        }
    }

    public void addMarker(double latitude, double longitude, String title) {
        if (googleMap == null) {
            return;
        }
        LatLng position = new LatLng(latitude, longitude);
        Marker marker = googleMap.addMarker(new MarkerOptions()
                .position(position)
                .title(title)
                .draggable(true));
        if (marker != null) {
            vertexMarkers.add(marker);
            rebuildPolygonFromMarkers();
        }
    }
}