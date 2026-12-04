package app.ducktail73.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.os.Bundle;

/** Home-screen car stereo. Rendering lives in {@link RadioUpdater}. */
public class RadioWidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        finishAfterUpdate(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle options) {
        finishAfterUpdate(context);
    }

    @Override
    public void onDeleted(Context context, int[] ids) {
        RadioUpdater.forget(context, ids);
    }

    /** Keeps the broadcast alive until the background render has been sent. */
    private void finishAfterUpdate(Context context) {
        final PendingResult result = goAsync();
        RadioUpdater.requestUpdate(context, true, new Runnable() {
            @Override
            public void run() {
                result.finish();
            }
        });
    }
}
