/*
 * SPDX-FileCopyrightText: 2026 The FundamentalOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.internal.telephony;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.content.Context;
import android.content.res.Resources;
import android.text.TextUtils;

/**
 * Maps the operator names reported by the modem and the SIM to translated names.
 *
 * <p>The network name the modem reports and the service provider name stored on the SIM are
 * fixed strings ("CMCC", "China Unicom") that do not follow the system language. When
 * {@code config_localized_carrier_names_enabled} is set, a network whose PLMN is listed in
 * {@code config_localized_carrier_name_plmns}, or a name that matches one of the aliases in
 * {@code config_localized_carrier_name_aliases}, is shown with the corresponding entry of
 * {@code config_localized_carrier_names}, which is translated like any other framework string.
 * Only display names are affected; the raw names used to match carrier ids and carrier
 * configurations stay untouched.
 */
public final class CarrierNameLocalizer {
    private CarrierNameLocalizer() {}

    /** Whether carrier names are localized on this device. */
    public static boolean isEnabled(@NonNull Context context) {
        return context.getResources().getBoolean(
                com.android.internal.R.bool.config_localized_carrier_names_enabled);
    }

    /**
     * Returns the localized name of the network identified by {@code plmn} (MCC followed by
     * MNC), or {@code null} when localization is disabled or the PLMN is not listed.
     */
    @Nullable
    public static String forPlmn(@NonNull Context context, @Nullable String plmn) {
        if (TextUtils.isEmpty(plmn) || !isEnabled(context)) {
            return null;
        }
        return lookup(context, com.android.internal.R.array.config_localized_carrier_name_plmns,
                plmn, /* ignoreCase= */ false);
    }

    /**
     * Returns the localized name for a raw operator or service provider name, or {@code null}
     * when localization is disabled or the name is not an alias of a listed carrier.
     */
    @Nullable
    public static String forName(@NonNull Context context, @Nullable CharSequence name) {
        if (TextUtils.isEmpty(name) || !isEnabled(context)) {
            return null;
        }
        return lookup(context,
                com.android.internal.R.array.config_localized_carrier_name_aliases,
                name.toString(), /* ignoreCase= */ true);
    }

    /**
     * Returns the localized name of a network, identified by its PLMN when that is listed and by
     * the reported {@code name} otherwise, or {@code null} when there is none.
     */
    @Nullable
    public static String forNetwork(@NonNull Context context, @Nullable String plmn,
            @Nullable CharSequence name) {
        String localizedName = forPlmn(context, plmn);
        return localizedName != null ? localizedName : forName(context, name);
    }

    @Nullable
    private static String lookup(Context context, int keysArrayId, String key,
            boolean ignoreCase) {
        Resources resources = context.getResources();
        String[] keys = resources.getStringArray(keysArrayId);
        String[] names = resources.getStringArray(
                com.android.internal.R.array.config_localized_carrier_names);
        String wanted = key.trim();
        for (int i = 0; i < Math.min(keys.length, names.length); i++) {
            for (String candidate : keys[i].split(",")) {
                candidate = candidate.trim();
                boolean matches = ignoreCase ? candidate.equalsIgnoreCase(wanted)
                        : candidate.equals(wanted);
                if (matches && !TextUtils.isEmpty(names[i])) {
                    return names[i];
                }
            }
        }
        return null;
    }
}
