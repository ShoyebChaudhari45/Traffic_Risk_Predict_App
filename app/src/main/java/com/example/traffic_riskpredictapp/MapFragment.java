package com.example.traffic_riskpredictapp;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.JointType;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.List;
import java.util.Locale;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private String source, destination;
    private GoogleMap mMap;

    private MaterialButton btnOpenGoogleMaps;
    private TextView tvMapSource, tvMapDestination, tvEstimatedTime, tvDistance;

    private CircularProgressIndicator mapProgress;

    private Polyline routePolyline;
    private Marker sourceMarker, destinationMarker;

    private Handler handler = new Handler();
    private Runnable routeLoaderRunnable;

    private boolean isRouteLoaded = false;
    private boolean isFragmentActive = false;

    private static final int ROUTE_COLOR = 0xFF2196F3;
    private static final int ROUTE_WIDTH = 8;

    public static MapFragment newInstance(String src, String dest) {
        MapFragment fragment = new MapFragment();
        Bundle b = new Bundle();
        b.putString("source", src);
        b.putString("destination", dest);
        fragment.setArguments(b);
        return fragment;
    }

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {

        View view = inflater.inflate(R.layout.fragment_map, container, false);

        if (getArguments() != null) {
            source = getArguments().getString("source");
            destination = getArguments().getString("destination");
        }

        initializeViews(view);
        setupClickListeners();
        displayRouteInfo();
        setupMap();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        isFragmentActive = true;
    }

    @Override
    public void onPause() {
        super.onPause();
        isFragmentActive = false;
    }

    private void initializeViews(View view) {
        tvMapSource = view.findViewById(R.id.tvMapSource);
        tvMapDestination = view.findViewById(R.id.tvMapDestination);
        tvEstimatedTime = view.findViewById(R.id.tvEstimatedTime);
        tvDistance = view.findViewById(R.id.tvDistance);

        btnOpenGoogleMaps = view.findViewById(R.id.btnOpenGoogleMaps);
        mapProgress = view.findViewById(R.id.mapProgress);
    }

    private void setupMap() {
        SupportMapFragment mapFragment = (SupportMapFragment)
                getChildFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    private void setupClickListeners() {
        btnOpenGoogleMaps.setOnClickListener(v -> openGoogleMaps());
    }

    private void displayRouteInfo() {
        tvMapSource.setText(source != null ? source : "--");
        tvMapDestination.setText(destination != null ? destination : "--");

        mapProgress.setVisibility(View.VISIBLE);
        tvEstimatedTime.setText("Calculating…");
        tvDistance.setText("-- km");
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        if (mMap != null) {
            mMap.getUiSettings().setZoomControlsEnabled(false);
            mMap.getUiSettings().setCompassEnabled(true);
            mMap.getUiSettings().setMapToolbarEnabled(true);
            mMap.getUiSettings().setMyLocationButtonEnabled(false);
        }

        if (!isRouteLoaded) {
            loadRouteAsync();
            isRouteLoaded = true;
        }
    }

    private void loadRouteAsync() {
        routeLoaderRunnable = () -> new Thread(() -> {
            try {
                LatLng srcLat = getLocationFromName(source);
                LatLng destLat = getLocationFromName(destination);

                Thread.sleep(800);

                if (!isFragmentActive || getActivity() == null) return;

                getActivity().runOnUiThread(() -> {
                    mapProgress.setVisibility(View.GONE);

                    if (srcLat == null || destLat == null) {
                        showError("Unable to find location");
                        return;
                    }

                    addMarkers(srcLat, destLat);
                    drawRouteLine(srcLat, destLat);
                    zoomToRoute(srcLat, destLat);
                    updateRouteStats(srcLat, destLat);
                });

            } catch (Exception e) {
                if (isFragmentActive && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        mapProgress.setVisibility(View.GONE);
                        showError("Error loading route");
                    });
                }
            }
        }).start();

        handler.post(routeLoaderRunnable);
    }

    private void addMarkers(LatLng srcLat, LatLng destLat) {
        if (mMap == null) return;

        if (sourceMarker != null) sourceMarker.remove();
        if (destinationMarker != null) destinationMarker.remove();

        sourceMarker = mMap.addMarker(new MarkerOptions()
                .position(srcLat)
                .title("Start: " + source)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));

        destinationMarker = mMap.addMarker(new MarkerOptions()
                .position(destLat)
                .title("Destination: " + destination)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));
    }

    private void drawRouteLine(LatLng src, LatLng dest) {
        if (routePolyline != null) routePolyline.remove();

        routePolyline = mMap.addPolyline(new PolylineOptions()
                .add(src, dest)
                .width(ROUTE_WIDTH)
                .color(ROUTE_COLOR)
                .jointType(JointType.ROUND)
                .geodesic(true));
    }

    private void zoomToRoute(LatLng src, LatLng dest) {
        LatLngBounds bounds = new LatLngBounds.Builder()
                .include(src)
                .include(dest)
                .build();

        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 150), 1000, null);
    }

    private void updateRouteStats(LatLng src, LatLng dest) {
        double distance = calculateDistance(src, dest);
        int minutes = (int) Math.max(1, distance * 2);

        tvEstimatedTime.setText(minutes + " min");
        tvDistance.setText(String.format(Locale.getDefault(), "%.1f km", distance));
    }

    private double calculateDistance(LatLng a, LatLng b) {
        double lat1 = Math.toRadians(a.latitude);
        double lon1 = Math.toRadians(a.longitude);
        double lat2 = Math.toRadians(b.latitude);
        double lon2 = Math.toRadians(b.longitude);

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double h = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.pow(Math.sin(dLon / 2), 2);

        double c = 2 * Math.asin(Math.sqrt(h));
        return 6371 * c;
    }

    private LatLng getLocationFromName(String place) {
        if (place == null || place.isEmpty() || getContext() == null) return null;

        try {
            Geocoder geocoder = new Geocoder(getContext(), Locale.getDefault());
            List<Address> list = geocoder.getFromLocationName(place, 1);

            if (list != null && !list.isEmpty()) {
                Address a = list.get(0);
                return new LatLng(a.getLatitude(), a.getLongitude());
            }
        } catch (Exception ignored) {}

        return getSimulatedLocation(place);
    }

    private LatLng getSimulatedLocation(String place) {
        int hash = Math.abs(place.hashCode());
        return new LatLng(
                20 + (hash % 100) * 0.01,
                70 + ((hash / 100) % 100) * 0.01
        );
    }

    private void openGoogleMaps() {
        String url = "https://www.google.com/maps/dir/?api=1"
                + "&origin=" + Uri.encode(source)
                + "&destination=" + Uri.encode(destination)
                + "&travelmode=driving";

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(mapIntent);
    }

    private void showError(String msg) {
        Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        isFragmentActive = false;

        if (handler != null && routeLoaderRunnable != null)
            handler.removeCallbacks(routeLoaderRunnable);

        if (routePolyline != null) routePolyline.remove();
        if (sourceMarker != null) sourceMarker.remove();
        if (destinationMarker != null) destinationMarker.remove();

        super.onDestroyView();
    }
}
