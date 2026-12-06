package com.rama.mako_zero.helpers;

import android.content.Intent;
import android.net.Uri;

public final class AppSettings {
    private AppSettings() {
    }

    public static Intent appDetails(String packageName) {
        Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.fromParts("package", packageName, null));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return intent;
    }
}
