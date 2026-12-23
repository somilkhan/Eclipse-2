package ps.reso.instaeclipse.mods.media;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import ps.reso.instaeclipse.utils.feature.FeatureFlags;

public class MediaMenuFeaturesTest {

    private boolean[] saved;

    @Before
    public void setUp() {
        saved = new boolean[] {FeatureFlags.enablePostDownload, FeatureFlags.enableReelDownload,
                FeatureFlags.copyMediaLink, FeatureFlags.offerCopyImage, FeatureFlags.offerMediaInfo,
                FeatureFlags.offerPlaybackSpeed};
        set(false, false, false, false, false, false);
    }

    @After
    public void tearDown() {
        set(saved[0], saved[1], saved[2], saved[3], saved[4], saved[5]);
    }

    private static void set(boolean post, boolean reel, boolean link, boolean image, boolean info,
                            boolean speed) {
        FeatureFlags.enablePostDownload = post;
        FeatureFlags.enableReelDownload = reel;
        FeatureFlags.copyMediaLink = link;
        FeatureFlags.offerCopyImage = image;
        FeatureFlags.offerMediaInfo = info;
        FeatureFlags.offerPlaybackSpeed = speed;
    }

    @Test
    public void nothingEnabled() {
        assertFalse(MediaMenuFeatures.anyPostMenuFeature());
        assertFalse(MediaMenuFeatures.anyReelMenuFeature());
        assertFalse(MediaMenuFeatures.anyMenuFeature());
    }

    @Test
    public void eachFeatureAloneOpensTheClickGate() {
        for (int i = 0; i < 6; i++) {
            boolean[] b = new boolean[6];
            b[i] = true;
            set(b[0], b[1], b[2], b[3], b[4], b[5]);
            assertTrue("flag " + i, MediaMenuFeatures.anyMenuFeature());
        }
    }

    @Test
    public void editCountsAloneOpensThePostMenuOnly() {
        FeatureFlags.postCountSpoof = true;
        try {
            assertTrue(MediaMenuFeatures.anyPostMenuFeature());
            assertTrue(MediaMenuFeatures.anyMenuFeature());
            assertFalse(MediaMenuFeatures.anyReelMenuFeature());
        } finally {
            FeatureFlags.postCountSpoof = false;
        }
    }

    @Test
    public void postOnlyFlagsDoNotOpenReelMenu() {
        FeatureFlags.enablePostDownload = true;
        FeatureFlags.offerCopyImage = true;
        assertFalse(MediaMenuFeatures.anyReelMenuFeature());
        FeatureFlags.enableReelDownload = true;
        assertTrue(MediaMenuFeatures.anyReelMenuFeature());
    }

    @Test
    public void ownerOnlyRowsMarkYourOwnPost() {
        for (String own : new String[]{"DELETE", "ARCHIVE", "EDIT"}) assertTrue(PostDownloadContextMenuHook.isOwnerOption(own));
        for (String any : new String[]{"QR_CODE", "SAVE", "REPORT", "DOWNLOAD", "", null}) assertFalse(PostDownloadContextMenuHook.isOwnerOption(any));
    }
}
