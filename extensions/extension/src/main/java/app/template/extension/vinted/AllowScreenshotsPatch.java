package app.template.extension.vinted;

import android.view.Window;
import android.view.WindowManager;

@SuppressWarnings("unused")
public final class AllowScreenshotsPatch {

    private AllowScreenshotsPatch() {
    }

    /**
     * Injection point. Replaces targeted {@link Window#setFlags(int, int)} calls.
     */
    public static void setFlags(Window window, int flags, int mask) {
        int secure = WindowManager.LayoutParams.FLAG_SECURE;
        window.setFlags(flags & ~secure, mask | secure);
    }
}
