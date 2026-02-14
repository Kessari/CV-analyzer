package com.example.cvanalyzer.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/**
 * NetworkUtils - Utility class for network connectivity checking
 * 
 * Provides:
 * - Check if device is online
 * - Check if WiFi is connected
 * - Check if mobile data is connected
 * - LiveData for network state changes
 */
public class NetworkUtils {
    
    private final Context context;
    private final ConnectivityManager connectivityManager;
    private final MutableLiveData<Boolean> networkStateLiveData;
    
    public NetworkUtils(Context context) {
        this.context = context.getApplicationContext();
        this.connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        this.networkStateLiveData = new MutableLiveData<>();
        registerNetworkCallback();
    }
    
    /**
     * Check if device has active internet connection
     */
    public boolean isOnline() {
        if (connectivityManager == null) {
            return false;
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network network = connectivityManager.getActiveNetwork();
            if (network == null) {
                return false;
            }
            
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
            return capabilities != null && 
                   (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
        } else {
            // For older devices
            NetworkInfo activeNetwork = connectivityManager.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
        }
    }
    
    /**
     * Check if WiFi is connected
     */
    public boolean isWifiConnected() {
        if (connectivityManager == null) {
            return false;
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network network = connectivityManager.getActiveNetwork();
            if (network == null) {
                return false;
            }
            
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
            return capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        } else {
            NetworkInfo wifiInfo = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
            return wifiInfo != null && wifiInfo.isConnected();
        }
    }
    
    /**
     * Check if mobile data is connected
     */
    public boolean isMobileDataConnected() {
        if (connectivityManager == null) {
            return false;
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network network = connectivityManager.getActiveNetwork();
            if (network == null) {
                return false;
            }
            
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
            return capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
        } else {
            NetworkInfo mobileInfo = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
            return mobileInfo != null && mobileInfo.isConnected();
        }
    }
    
    /**
     * Get LiveData for network state changes
     */
    public LiveData<Boolean> getNetworkStateLiveData() {
        return networkStateLiveData;
    }
    
    /**
     * Register network callback for state changes
     */
    private void registerNetworkCallback() {
        if (connectivityManager == null) {
            return;
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            connectivityManager.registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network network) {
                    networkStateLiveData.postValue(true);
                }
                
                @Override
                public void onLost(Network network) {
                    networkStateLiveData.postValue(false);
                }
            });
        }
        
        // Set initial state
        networkStateLiveData.setValue(isOnline());
    }
    
    /**
     * Check if network connection is metered (may incur charges)
     */
    public boolean isActiveNetworkMetered() {
        if (connectivityManager == null) {
            return true;
        }
        return connectivityManager.isActiveNetworkMetered();
    }
    
    /**
     * Get connection type as string
     */
    public String getConnectionType() {
        if (isWifiConnected()) {
            return "WiFi";
        } else if (isMobileDataConnected()) {
            return "Mobile Data";
        } else {
            return "No Connection";
        }
    }
}
