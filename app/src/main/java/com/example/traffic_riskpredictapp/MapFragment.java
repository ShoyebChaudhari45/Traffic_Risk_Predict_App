package com.example.traffic_riskpredictapp;

import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;

import java.io.IOException;
import java.util.*;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    String source, destination;
    GoogleMap mMap;

    public MapFragment(String src, String dest) {
        this.source = src;
        this.destination = dest;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        return view;
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        LatLng srcLatLng = getLocationFromName(source);
        LatLng destLatLng = getLocationFromName(destination);

        if (srcLatLng != null) {
            mMap.addMarker(new MarkerOptions()
                    .position(srcLatLng)
                    .title("Source"));
        }

        if (destLatLng != null) {
            mMap.addMarker(new MarkerOptions()
                    .position(destLatLng)
                    .title("Destination"));
        }

        if (srcLatLng != null)
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(srcLatLng, 12));

        // Accident Zones (Demo Points)
        addAccidentZones();

        // Draw Route (Directions API needed)
        if (srcLatLng != null && destLatLng != null)
            drawRoutePolyline(srcLatLng, destLatLng);
    }


    // Convert address → LatLng
    private LatLng getLocationFromName(String place) {
        try {
            Geocoder geocoder = new Geocoder(getContext(), Locale.getDefault());
            List<Address> list = geocoder.getFromLocationName(place, 1);

            if (list != null && list.size() > 0) {
                double lat = list.get(0).getLatitude();
                double lon = list.get(0).getLongitude();
                return new LatLng(lat, lon);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


    // Add accident prone zones (example locations)
    private void addAccidentZones() {

        LatLng zone1 = new LatLng(19.0760, 72.8777); // Mumbai
        LatLng zone2 = new LatLng(18.5204, 73.8567); // Pune
        LatLng zone3 = new LatLng(28.7041, 77.1025); // Delhi

        CircleOptions circle1 = new CircleOptions()
                .center(zone1)
                .radius(500)   // meters
                .fillColor(0x44FF0000)
                .strokeColor(0xFFFF0000)
                .strokeWidth(2);

        CircleOptions circle2 = new CircleOptions()
                .center(zone2)
                .radius(500)
                .fillColor(0x44FF0000)
                .strokeColor(0xFFFF0000)
                .strokeWidth(2);

        CircleOptions circle3 = new CircleOptions()
                .center(zone3)
                .radius(500)
                .fillColor(0x44FF0000)
                .strokeColor(0xFFFF0000)
                .strokeWidth(2);

        mMap.addCircle(circle1);
        mMap.addCircle(circle2);
        mMap.addCircle(circle3);
    }


    // Draw simple polyline (dummy → real API needed)
    private void drawRoutePolyline(LatLng start, LatLng end) {

        PolylineOptions polyline = new PolylineOptions()
                .add(start)
                .add(end)
                .width(8)
                .color(0xFF0000FF); // Blue

        mMap.addPolyline(polyline);
    }
}
