package app.template.extension.vinted;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

@SuppressWarnings("unused")
public final class SearchBrandBlacklistPatch {

    private static final String DEFAULT_OPTION_CLASS =
            "com.vinted.feature.catalog.filters.FilteringOption$DefaultFilteringOption";
    private static final String GROUP_OPTION_CLASS =
            "com.vinted.feature.catalog.filters.FilteringOption$GroupFilteringOption$ListFilterOptionGroup";

    private static final String PREFS_NAME = "morphe_vinted_brand_blacklist";
    private static final String PREFS_KEY = "brands";
    private static final String SHORTCUT_ID = "morphe_brand_blacklist";
    private static final String EXTRA_OPEN_DIALOG = "morphe_open_brand_blacklist";
    private static final long TWO_FINGER_HOLD_MS = 650L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static volatile Context appContext;
    private static volatile Set<String> cachedBrands;
    private static volatile boolean dialogShowing;

    // Two-finger hold gesture state (main thread only).
    private static boolean holdArmed;
    private static float startX0;
    private static float startY0;
    private static float startX1;
    private static float startY1;
    private static Runnable holdRunnable;

    private SearchBrandBlacklistPatch() {
    }

    /**
     * Injection point at start of MDActivity.onCreate(Bundle).
     */
    public static void onActivityCreate(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            appContext = activity.getApplicationContext();
            ensureLoaded(appContext);
            Intent intent = activity.getIntent();
            if (intent != null && intent.getBooleanExtra(EXTRA_OPEN_DIALOG, false)) {
                intent.removeExtra(EXTRA_OPEN_DIALOG);
                MAIN_HANDLER.post(() -> {
                    registerShortcut(activity);
                    showDialog(activity);
                });
            } else {
                MAIN_HANDLER.post(() -> registerShortcut(activity));
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Injection point at start of MDActivity.onNewIntent(Intent).
     */
    public static void onNewIntent(Activity activity, Intent intent) {
        if (activity == null) {
            return;
        }
        try {
            appContext = activity.getApplicationContext();
            maybeOpenFromIntent(activity, intent);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Injection point at start of MDActivity.dispatchTouchEvent(MotionEvent).
     * Opens the blacklist manager on a stationary 2-finger hold (~650 ms).
     */
    public static void onTouchEvent(Activity activity, MotionEvent event) {
        if (activity == null || event == null) {
            return;
        }
        try {
            if (appContext == null) {
                appContext = activity.getApplicationContext();
            }
            if (dialogShowing) {
                cancelHold();
                return;
            }
            int action = event.getActionMasked();
            int count = event.getPointerCount();
            if (action == MotionEvent.ACTION_POINTER_DOWN && count == 2) {
                startX0 = event.getX(0);
                startY0 = event.getY(0);
                startX1 = event.getX(1);
                startY1 = event.getY(1);
                holdArmed = true;
                cancelRunnableOnly();
                final Activity target = activity;
                holdRunnable = () -> {
                    holdArmed = false;
                    holdRunnable = null;
                    showDialog(target);
                };
                MAIN_HANDLER.postDelayed(holdRunnable, TWO_FINGER_HOLD_MS);
            } else if (action == MotionEvent.ACTION_MOVE && holdArmed) {
                if (count != 2) {
                    cancelHold();
                    return;
                }
                int slop = ViewConfiguration.get(activity).getScaledTouchSlop() * 2;
                if (Math.abs(event.getX(0) - startX0) > slop
                        || Math.abs(event.getY(0) - startY0) > slop
                        || Math.abs(event.getX(1) - startX1) > slop
                        || Math.abs(event.getY(1) - startY1) > slop) {
                    cancelHold();
                }
            } else if (action == MotionEvent.ACTION_POINTER_UP
                    || action == MotionEvent.ACTION_UP
                    || action == MotionEvent.ACTION_CANCEL
                    || count != 2) {
                cancelHold();
            }
        } catch (Throwable ignored) {
            cancelHold();
        }
    }

    private static void cancelRunnableOnly() {
        if (holdRunnable != null) {
            MAIN_HANDLER.removeCallbacks(holdRunnable);
            holdRunnable = null;
        }
    }

    private static void cancelHold() {
        holdArmed = false;
        cancelRunnableOnly();
    }

    private static void maybeOpenFromIntent(Activity activity, Intent intent) {
        if (intent == null || !intent.getBooleanExtra(EXTRA_OPEN_DIALOG, false)) {
            return;
        }
        intent.removeExtra(EXTRA_OPEN_DIALOG);
        MAIN_HANDLER.post(() -> showDialog(activity));
    }

    private static void registerShortcut(Activity activity) {
        try {
            ShortcutManager manager = activity.getSystemService(ShortcutManager.class);
            if (manager == null) {
                return;
            }
            Intent launch = new Intent(activity, activity.getClass());
            launch.setAction(Intent.ACTION_VIEW);
            launch.putExtra(EXTRA_OPEN_DIALOG, true);
            launch.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);

            ShortcutInfo shortcut = new ShortcutInfo.Builder(activity, SHORTCUT_ID)
                    .setShortLabel("Brand blacklist")
                    .setLongLabel("Manage blacklisted brands")
                    .setIntent(launch)
                    .build();

            List<ShortcutInfo> shortcuts = new ArrayList<>();
            for (ShortcutInfo existing : manager.getDynamicShortcuts()) {
                if (!SHORTCUT_ID.equals(existing.getId())) {
                    shortcuts.add(existing);
                }
            }
            shortcuts.add(shortcut);
            manager.setDynamicShortcuts(shortcuts);
        } catch (Throwable ignored) {
        }
    }

    public static void showDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || dialogShowing) {
            return;
        }
        appContext = activity.getApplicationContext();
        Set<String> working = new TreeSet<>(ensureLoaded(appContext));

        int pad = dp(activity, 16);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad / 2, pad, pad / 2);

        TextView help = new TextView(activity);
        help.setText("Exact brand name or ID (case-insensitive). Reopen the filter picker to apply.");
        help.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        help.setTextColor(Color.GRAY);
        help.setPadding(0, 0, 0, dp(activity, 10));
        root.addView(help);

        LinearLayout inputRow = new LinearLayout(activity);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);

        EditText input = new EditText(activity);
        input.setHint("e.g. Shein, Temu");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inputRow.addView(input, inputParams);

        Button addButton = new Button(activity);
        addButton.setText("Add");
        inputRow.addView(addButton);
        root.addView(inputRow);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(0, dp(activity, 8), 0, 0);
        scroll.addView(listContainer);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 260));
        root.addView(scroll, scrollParams);

        Runnable[] rebuildRef = new Runnable[1];
        rebuildRef[0] = () -> {
            listContainer.removeAllViews();
            if (working.isEmpty()) {
                TextView empty = new TextView(activity);
                empty.setText("No blacklisted brands yet.");
                empty.setTextColor(Color.GRAY);
                empty.setPadding(0, dp(activity, 12), 0, 0);
                listContainer.addView(empty);
                return;
            }
            for (String entry : working) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(0, dp(activity, 2), 0, dp(activity, 2));

                TextView label = new TextView(activity);
                label.setText(entry);
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                row.addView(label, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                Button remove = new Button(activity);
                remove.setText("Remove");
                remove.setOnClickListener(v -> {
                    working.remove(entry);
                    saveBrands(appContext, working);
                    rebuildRef[0].run();
                });
                row.addView(remove);
                listContainer.addView(row);
            }
        };

        Runnable addAction = () -> {
            String normalized = normalize(input.getText().toString());
            if (normalized.isEmpty()) {
                return;
            }
            if (working.add(normalized)) {
                saveBrands(appContext, working);
                rebuildRef[0].run();
                input.setText("");
            } else {
                Toast.makeText(activity, "Already blacklisted", Toast.LENGTH_SHORT).show();
            }
        };

        addButton.setOnClickListener(v -> addAction.run());
        input.setOnEditorActionListener((v, actionId, ev) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addAction.run();
                return true;
            }
            return false;
        });

        rebuildRef[0].run();

        dialogShowing = true;
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Brand blacklist")
                .setView(root)
                .setPositiveButton("Done", null)
                .setNeutralButton("Clear all", (d, w) -> {
                    working.clear();
                    saveBrands(appContext, working);
                    Toast.makeText(activity, "Blacklist cleared", Toast.LENGTH_SHORT).show();
                })
                .setOnDismissListener(d -> dialogShowing = false)
                .create();
        dialog.show();
    }

    /**
     * Injection point called at start of FilteringOptionViewEntityKt.toFilteringOptionViewEntity(List).
     */
    public static List<Object> filterOptions(List<Object> options) {
        if (options == null || options.isEmpty()) {
            return options;
        }
        Set<String> blacklist = getBrands();
        if (blacklist.isEmpty()) {
            return options;
        }
        try {
            return filterList(options, blacklist);
        } catch (Throwable ignored) {
            return options;
        }
    }

    private static Set<String> getBrands() {
        Set<String> current = cachedBrands;
        if (current != null) {
            return current;
        }
        return ensureLoaded(appContext);
    }

    private static synchronized Set<String> ensureLoaded(Context ctx) {
        if (cachedBrands != null) {
            return cachedBrands;
        }
        if (ctx == null) {
            return Collections.emptySet();
        }
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            Set<String> stored = prefs.getStringSet(PREFS_KEY, null);
            Set<String> normalized = new HashSet<>();
            if (stored != null) {
                for (String s : stored) {
                    String n = normalize(s);
                    if (!n.isEmpty()) {
                        normalized.add(n);
                    }
                }
            }
            cachedBrands = Collections.unmodifiableSet(normalized);
            return cachedBrands;
        } catch (Throwable ignored) {
            return Collections.emptySet();
        }
    }

    private static synchronized void saveBrands(Context ctx, Set<String> brands) {
        Set<String> copy = new HashSet<>();
        for (String s : brands) {
            String n = normalize(s);
            if (!n.isEmpty()) {
                copy.add(n);
            }
        }
        cachedBrands = Collections.unmodifiableSet(copy);
        if (ctx == null) {
            return;
        }
        try {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putStringSet(PREFS_KEY, new HashSet<>(copy))
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static int dp(Context ctx, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics()));
    }

    private static List<Object> filterList(List<Object> options, Set<String> blacklist) {
        List<Object> result = new ArrayList<>(options.size());
        boolean changed = false;

        for (Object item : options) {
            if (item == null) {
                result.add(null);
                continue;
            }
            String className = item.getClass().getName();
            if (DEFAULT_OPTION_CLASS.equals(className)) {
                if (isBlacklisted(item, blacklist)) {
                    changed = true;
                } else {
                    result.add(item);
                }
            } else if (GROUP_OPTION_CLASS.equals(className)) {
                if (isBlacklisted(item, blacklist)) {
                    changed = true;
                } else {
                    Object updated = filterGroup(item, blacklist);
                    if (updated != item) {
                        changed = true;
                    }
                    result.add(updated);
                }
            } else {
                result.add(item);
            }
        }
        return changed ? result : options;
    }

    @SuppressWarnings("unchecked")
    private static Object filterGroup(Object group, Set<String> blacklist) {
        try {
            Class<?> cls = group.getClass();
            Field optionsField = cls.getField("options");
            Object rawChildren = optionsField.get(group);
            if (!(rawChildren instanceof List<?>)) {
                return group;
            }
            List<Object> children = (List<Object>) rawChildren;
            List<Object> filtered = filterList(children, blacklist);
            if (filtered == children) {
                return group;
            }

            Constructor<?> ctor = findGroupConstructor(cls);
            if (ctor == null) {
                return group;
            }
            return ctor.newInstance(
                    cls.getField("id").get(group),
                    cls.getField("title").get(group),
                    cls.getField("description").get(group),
                    cls.getField("itemsCount").get(group),
                    filtered,
                    cls.getField("suffix").get(group),
                    cls.getField("banner").get(group)
            );
        } catch (Throwable ignored) {
            return group;
        }
    }

    private static Constructor<?> findGroupConstructor(Class<?> cls) {
        for (Constructor<?> ctor : cls.getConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 7
                    && params[0] == String.class
                    && params[1] == String.class
                    && params[2] == String.class
                    && params[3] == Integer.class
                    && params[4] == List.class) {
                return ctor;
            }
        }
        return null;
    }

    private static boolean isBlacklisted(Object option, Set<String> blacklist) {
        return matchesField(option, "title", blacklist) || matchesField(option, "id", blacklist);
    }

    private static boolean matchesField(Object option, String fieldName, Set<String> blacklist) {
        try {
            Object value = option.getClass().getField(fieldName).get(option);
            if (value instanceof String) {
                String normalized = normalize((String) value);
                return !normalized.isEmpty() && blacklist.contains(normalized);
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}
