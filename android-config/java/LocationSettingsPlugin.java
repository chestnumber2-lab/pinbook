package io.github.chestnumber2lab.pinbook;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.provider.Settings;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.location.LocationManagerCompat;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.Priority;

/**
 * Shows Android's standard "Turn on location?" dialog (the one Google Maps uses)
 * when device location is switched off.
 */
@CapacitorPlugin(name = "LocationSettings")
public class LocationSettingsPlugin extends Plugin {
    private ActivityResultLauncher<IntentSenderRequest> launcher;
    private PluginCall pending;

    @Override
    public void load() {
        launcher = getActivity().registerForActivityResult(
            new ActivityResultContracts.StartIntentSenderForResult(),
            result -> {
                if (pending == null) return;
                boolean ok = result.getResultCode() == Activity.RESULT_OK || isOn();
                answer(pending, ok);
                pending = null;
            }
        );
    }

    private boolean isOn() {
        LocationManager lm = (LocationManager) getContext().getSystemService(Context.LOCATION_SERVICE);
        return lm != null && LocationManagerCompat.isLocationEnabled(lm);
    }

    private void answer(PluginCall call, boolean enabled) {
        JSObject o = new JSObject();
        o.put("enabled", enabled);
        call.resolve(o);
    }

    @PluginMethod
    public void isEnabled(PluginCall call) {
        answer(call, isOn());
    }

    @PluginMethod
    public void enable(PluginCall call) {
        if (isOn()) { answer(call, true); return; }
        try {
            LocationRequest req = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000).build();
            LocationSettingsRequest settings = new LocationSettingsRequest.Builder()
                .addLocationRequest(req)
                .setAlwaysShow(true)
                .build();
            LocationServices.getSettingsClient(getActivity())
                .checkLocationSettings(settings)
                .addOnSuccessListener(r -> answer(call, true))
                .addOnFailureListener(e -> {
                    if (e instanceof ResolvableApiException) {
                        try {
                            pending = call;
                            launcher.launch(new IntentSenderRequest.Builder(
                                ((ResolvableApiException) e).getResolution()).build());
                            return;
                        } catch (Exception ignored) {
                            pending = null;
                        }
                    }
                    answer(call, isOn());
                });
        } catch (Exception e) {
            // No Google Play services on this phone
            answer(call, isOn());
        }
    }

    /** Fallback: open the system Location settings page. */
    @PluginMethod
    public void openSettings(PluginCall call) {
        Intent i = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getContext().startActivity(i);
        call.resolve();
    }
}
