package com.egga.absurdaccessibility;

import android.content.Context;
import android.content.SharedPreferences;

final class Prefs {
    static final String FILE = "absurd_accessibility";
    static final String BOXES_ENABLED = "boxes_enabled";
    static final String BOXES_COLS = "boxes_cols";
    static final String BOXES_ROWS = "boxes_rows";
    static final String BOXES_PRECISION = "boxes_precision";
    static final String BOXES_ZOOM = "boxes_zoom";
    static final String BOXES_LABELS = "boxes_labels";
    static final String BOXES_INFO = "boxes_info";

    private Prefs() {}

    static SharedPreferences get(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static int cols(Context c) { return get(c).getInt(BOXES_COLS, 2); }
    static int rows(Context c) { return get(c).getInt(BOXES_ROWS, 2); }
    static int precision(Context c) { return get(c).getInt(BOXES_PRECISION, 1); }
    static boolean zoom(Context c) { return get(c).getBoolean(BOXES_ZOOM, true); }
    static boolean labels(Context c) { return get(c).getBoolean(BOXES_LABELS, true); }
    static boolean info(Context c) { return get(c).getBoolean(BOXES_INFO, true); }
    static boolean boxesEnabled(Context c) { return get(c).getBoolean(BOXES_ENABLED, false); }
}
