package io.github.somilkhan.instaeclipse2.share;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Parcelable;

import io.github.somilkhan.instaeclipse2.utils.core.CommonUtils;

/**
 * Proves that a "download this shared link" intent really comes from the companion.
 *
 * <p>The companion attaches an immutable PendingIntent it created. Android reports a PendingIntent's
 * creator from the system side, so another app can't forge one that names the companion.
 *
 * <p>This doesn't prove that the user asked. The companion's share screen takes a link from any app, as
 * share screens do, and passes it on without a question, so another app can have a post downloaded. It
 * gets nothing back.
 */
public final class ShareProof {
    public static final String EXTRA = "io.github.somilkhan.instaeclipse2.SHARE_DOWNLOAD_PROOF";
    private static final String ACTION = "io.github.somilkhan.instaeclipse2.SHARE_DOWNLOAD_PROOF";

    private ShareProof() { }

    /** Companion side: adds the proof to an intent sent to Instagram. */
    public static Intent attach(Context companion, Intent toInstagram) {
        Intent marker = new Intent(ACTION).setPackage(companion.getPackageName());
        PendingIntent proof = PendingIntent.getBroadcast(companion, 0, marker,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return toInstagram.putExtra(EXTRA, proof);
    }

    /** Instagram side: true only when the intent carries a proof created by the companion. */
    public static boolean isFromCompanion(Context instagram, Intent intent) {
        if (intent == null) return false;
        Parcelable p;
        try {
            p = intent.getParcelableExtra(EXTRA);
        } catch (RuntimeException badParcel) {
            return false;
        }
        if (!(p instanceof PendingIntent)) return false;
        return CommonUtils.MY_PACKAGE_NAME.equals(((PendingIntent) p).getCreatorPackage())
                && io.github.somilkhan.instaeclipse2.utils.ipc.CompanionTrust.isGenuine(instagram);
    }
}
