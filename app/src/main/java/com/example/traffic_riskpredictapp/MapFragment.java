package com.example.traffic_riskpredictapp;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;

import java.util.List;
import java.util.Locale;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private String source, destination;
    private GoogleMap mMap;
    private Button btnOpenMaps;

    // ---- SAFE FACTORY METHOD ----
    public static MapFragment newInstance(String src, String dest) {
        MapFragment fragment = new MapFragment();
        Bundle b = new Bundle();
        b.putString("source", src);
        b.putString("destination", dest);
        fragment.setArguments(b);
        return fragment;
    }

    // ---- ON CREATE VIEW ----
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_map, container, false);

        source = getArguments().getString("source");
        destination = getArguments().getString("destination");

        btnOpenMaps = view.findViewById(R.id.btnOpenGoogleMaps);
        btnOpenMaps.setOnClickListener(v -> openGoogleMaps());

        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        return view;
    }

    // ---- MAP READY ----
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Load markers + route in background thread
        loadRouteAsync();
    }

    // ---- ASYNC ROUTE METHOD: NO ANR ----
    private void loadRouteAsync() {
        new Thread(() -> {
            LatLng srcLat = getLocationFromName(source);
            LatLng destLat = getLocationFromName(destination);

            requireActivity().runOnUiThread(() -> {
                if (mMap == null) return;

                // Add markers
                if (srcLat != null) {
                    mMap.addMarker(new MarkerOptions().position(srcLat).title("Source"));
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(srcLat, 10));
                }

                if (destLat != null) {
                    mMap.addMarker(new MarkerOptions().position(destLat).title("Destination"));
                }

                // Draw route
                if (srcLat != null && destLat != null) {
                    PolylineOptions polyline = new PolylineOptions()
                            .add(srcLat)
                            .add(destLat)
                            .width(8)
                            .color(0xFF1A73E8); // Material blue

                    mMap.addPolyline(polyline);
                }
            });
        }).start();
    }

    // ---- GEOCODER (SAFE, NON-BLOCKING) ----
    private LatLng getLocationFromName(String place) {
        try {
            Geocoder geocoder = new Geocoder(getContext(), Locale.getDefault());
            List<Address> list = geocoder.getFromLocationName(place, 1);

            if (list != null && !list.isEmpty()) {
                return new LatLng(list.get(0).getLatitude(), list.get(0).getLongitude());
            }
        } catch (Exception ignored) { }
        return null;
    }

    // ---- OPEN GOOGLE MAPS ----
    private void openGoogleMaps() {
        String uri = "https://www.google.com/maps/dir/?api=1"
                + "&origin=" + source.replace(" ", "+")
                + "&destination=" + destination.replace(" ", "+")
                + "&travelmode=driving";

        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            intent.setPackage("com.google.android.apps.maps");
            startActivity(intent);
        } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
        }
    }
}
