package io.github.somilkhan.instaeclipse2.ui.seekbar;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.transition.TransitionSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import io.github.somilkhan.instaeclipse2.R;
import io.github.somilkhan.instaeclipse2.ui.glass.Appearance;
import io.github.somilkhan.instaeclipse2.ui.glass.GlassDialogs;
import io.github.somilkhan.instaeclipse2.ui.kit.Row;
import io.github.somilkhan.instaeclipse2.ui.kit.RowGroup;
import io.github.somilkhan.instaeclipse2.ui.kit.SubScreenActivity;
import io.github.somilkhan.instaeclipse2.ui.kit.Ui;
import io.github.somilkhan.instaeclipse2.utils.core.CommonUtils;
import io.github.somilkhan.instaeclipse2.utils.core.CompanionPrefs;

/**
 * Characters (Cosmetics): the designs that move across Instagram. Sync on, one character drives
 * every place; Sync off, each place has its own. A chip row picks the place and the grid below
 * shows every option there as a large card with a live preview drawn by the same code Instagram's
 * copy uses; the chosen card is ringed. Previews off screen stop, battery saver shows still frames.
 */
public final class SeekBarStudioActivity extends SubScreenActivity {

    public static final String PREF = "reelSeekBarStyle";
    public static final String SYNC = "syncCharacters";

    private static final String TINT = "reelSeekBarTint";
    /** Per place: its own design (used while Sync is off), or -1 for the synced one. */
    private static final String[] PLACES = {"seekBarReels", "seekBarFeed", "seekBarRefresh", "seekBarLike", "seekBarStory", "seekBarChat", "seekBarRing", "seekBarVoice", "seekBarTyping"};
    private static final int[] PLACE_NAMES = {R.string.anim_place_reels, R.string.anim_place_feed, R.string.sb_place_refresh, R.string.sb_place_like, R.string.sb_place_story, R.string.anim_place_chat, R.string.sb_place_ring, R.string.sb_place_voice, R.string.sb_place_typing};
    /** Card preview heights per place, in dp (the cards are half the width of the old rows). */
    private static final int[] CARD_DP = {110, 140, 140, 150, 110, 150, 96, 72, 124};
    /** The double-tap like's place, and the switch that hands the like to Characters. */
    private static final int LIKE = 3;
    private static final String FOLLOWS = "likeFollowsCharacters";
    private static final String STATE_PLACE = "place";
    /** The story ring place, and its speed setting ("ringSpeed", or "ringSpeed_<design>" with Sync off). */
    private static final int RING = 6;
    private static final String SPEED = "ringSpeed";
    private LinearLayout speedBox;

    private int selected;
    private boolean sync;
    /** The place the grid shows. */
    private int place;
    private LinearLayout placeBox;
    private final java.util.List<FrameLayout> cards = new java.util.ArrayList<>();
    private final java.util.List<Integer> options = new java.util.ArrayList<>();
    private final java.util.List<View> previews = new java.util.ArrayList<>();
    private final java.util.List<SeekBarPreviewView> bars = new java.util.ArrayList<>();
    private TextView about;
    private Row pictureRow;

    @NonNull @Override
    protected CharSequence title() {
        return getString(R.string.cos_characters);
    }

    @Nullable @Override
    protected CharSequence note() {
        return getString(R.string.cos_studio_hint);
    }

    @Override
    protected void build(@NonNull LinearLayout screen, @Nullable Bundle state) {
        io.github.somilkhan.instaeclipse2.ui.cosmetics.CharacterPacks.attach(this);
        SharedPreferences prefs = CompanionPrefs.get(this);
        selected = SeekBarArt.clean(prefs.getInt(PREF, 0), 0);
        // Settings from before Sync: a place with its own design keeps it, with Sync off.
        sync = io.github.somilkhan.instaeclipse2.utils.feature.FeatureFlags.syncCharacters(prefs);
        if (!prefs.contains(SYNC)) CompanionPrefs.setFeature(this, SYNC, sync);
        CustomCharacter.crop(prefs.getInt(CustomCharacter.CROP_PREF, 0));
        CustomCharacter.stamp(prefs.getInt(CustomCharacter.PREF, 0));
        RingArt.SPEED = this::speedOf;
        if (state != null) place = Math.max(0, Math.min(PLACES.length - 1, state.getInt(STATE_PLACE, 0)));

        RowGroup top = Ui.section(screen, null);
        top.addView(new Row(this).title(R.string.anim_sync).support(R.string.anim_sync_desc)
                .toggle(sync, on -> {
                    sync = on;
                    CompanionPrefs.setFeature(this, SYNC, on);
                    fillPlace();
                }));
        Row tint = new Row(this).title(R.string.sb_tint).support(R.string.sb_tint_desc)
                .toggle(prefs.getBoolean(TINT, false), on -> {
                    CompanionPrefs.setFeature(this, TINT, on);
                    fillPlace();
                });
        if (Build.VERSION.SDK_INT < 33) tint.unsupported(R.string.sb_needs_13);
        top.addView(tint);

        LinearLayout.LayoutParams llp = Ui.matchWrap();
        llp.topMargin = Ui.dp(this, 20);
        screen.addView(Ui.label(this, getString(R.string.cos_show_in)), llp);
        screen.addView(chips(), Ui.matchWrap());

        placeBox = new LinearLayout(this);
        placeBox.setOrientation(LinearLayout.VERTICAL);
        screen.addView(placeBox, Ui.matchWrap());
        fillPlace();

        // A preview scrolled out of sight stops drawing; wake the ones that come back.
        screen.getViewTreeObserver().addOnScrollChangedListener(this::wake);
    }

    @Override
    protected void onDestroy() {
        RingArt.SPEED = st -> 100;
        CardStills.cancelPending();
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt(STATE_PLACE, place);
    }

    private final android.graphics.Rect seen = new android.graphics.Rect();

    /**
     * The page scrolled: the previews pause until it rests (no card redraws its scene while the
     * finger moves the page), and cards that come back on screen start again.
     */
    private void wake() {
        PlacePreviewView.scrolled();
        CardStills.scrolling();
        if (pressed >= 0 && !(pressed < options.size() && options.get(pressed) == chosen())) {
            int k = pressed;                                     // the finger became a scroll: that card goes still again
            pressed = -1;
            showStill(k);
        }
        for (View v : previews) {
            // No hardware layers here: drawing the designs into layers doubles the GPU programs
            // and the S20 then compiles them again and again while scrolling.
            if (!v.isAttachedToWindow() || !v.getGlobalVisibleRect(seen) || PlacePreviewView.waiting(v)) continue;
            if (v instanceof ViewGroup g) {
                for (int i = 0; i < g.getChildCount(); i++) g.getChildAt(i).invalidate();
            } else {
                v.invalidate();
            }
        }
    }

    /** Compiles the shown designs in the background, top of the grid first, so the cards open without a freeze. */
    private void warm() {
        int[] styles = new int[options.size()];
        for (int k = 0; k < styles.length; k++) styles[k] = options.get(k) < 0 ? designOf(place) : options.get(k);
        PlacePreviewView.warm(place, styles);
    }

    /** One chip per place; the checked one is the place the grid shows. */
    private View chips() {
        android.widget.HorizontalScrollView scroll = new android.widget.HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        com.google.android.material.chip.ChipGroup group = new com.google.android.material.chip.ChipGroup(this);
        group.setSingleLine(true);
        group.setSingleSelection(true);
        group.setSelectionRequired(true);
        group.setChipSpacingHorizontal(Ui.dp(this, 8));
        for (int i = 0; i < PLACES.length; i++) {
            com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(this);
            chip.setText(PLACE_NAMES[i]);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(true);
            chip.setId(View.generateViewId());
            chip.setChecked(i == place);
            int at = i;
            chip.setOnCheckedChangeListener((b, on) -> {
                if (!on || place == at) return;
                place = at;
                fillPlace();
            });
            group.addView(chip);
            if (i == place) scroll.post(() -> scroll.requestChildRectangleOnScreen(group,
                    new Rect(chip.getLeft(), 0, chip.getRight(), chip.getHeight()), true));
        }
        scroll.addView(group);
        return scroll;
    }

    /** The design a place draws right now. */
    private int designOf(int at) {
        int own = SeekBarArt.clean(CompanionPrefs.get(this).getInt(PLACES[at], -1), -1);
        int style = !sync && own >= 0 && own <= SeekBarArt.COUNT ? own : selected;
        return SeekBarArt.available(style) ? style : 0;
    }

    /** The option that is ringed: the character (Sync on), or this place's own choice (-1 = the character). */
    private int chosen() {
        if (sync) return selected;
        int own = SeekBarArt.clean(CompanionPrefs.get(this).getInt(PLACES[place], -1), -1);
        return own < 0 || own > SeekBarArt.COUNT || place == LIKE && own == 0 ? -1 : own;
    }

    /** Sets the top margin whatever the parent's layout params are (Linear or Frame). */
    private void topMargin(View v, int dp) {
        android.view.ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof android.view.ViewGroup.MarginLayoutParams)
            ((android.view.ViewGroup.MarginLayoutParams) lp).topMargin = Ui.dp(this, dp);
    }

    /** Everything under the chips: notes for this place, then the grid. */
    private void fillPlace() {
        placeBox.removeAllViews();
        cards.clear();
        options.clear();
        previews.clear();
        bars.clear();
        stills.clear();
        lives.clear();
        pressed = -1;
        CardStills.cancelPending();
        SharedPreferences prefs = CompanionPrefs.get(this);
        boolean igLike = place == LIKE && !prefs.getBoolean(FOLLOWS, true);

        if (place == RING) {
            speedBox = new LinearLayout(this);
            speedBox.setOrientation(LinearLayout.VERTICAL);
            placeBox.addView(speedBox, Ui.matchWrap());
            fillSpeed();
        } else {
            speedBox = null;
        }
        if (place == LIKE) {
            RowGroup g = Ui.section(placeBox, null);
            topMargin(g, 12);
            g.addView(new Row(this).title(R.string.sb_like_follows).support(R.string.sb_like_follows_desc)
                    .toggle(prefs.getBoolean(FOLLOWS, true), on -> {
                        CompanionPrefs.setFeature(this, FOLLOWS, on);
                        fillPlace();
                    }));
            if (igLike) Ui.note(g, getString(R.string.cos_like_in_instagram));
        }
        if (place == PlacePreviewView.STORY || place == PlacePreviewView.TYPING) {
            String key = lookKey();
            RowGroup g = Ui.section(placeBox, null);
            ((LinearLayout.LayoutParams) g.getLayoutParams()).topMargin = Ui.dp(this, 12);
            g.addView(new Row(this).title(R.string.sb_look).support(R.string.sb_look_desc)
                    .end(getString(LOOKS[lookOf(prefs, key)])).opens(this::chooseLook));
            if (lookOf(prefs, key) == StoryBarArt.LOOK_PLAIN) {   // Instagram draws it: nothing to pick, nothing runs
                Ui.note(g, getString(R.string.sb_look_plain_note));
                return;
            }
        }
        if (place == PlacePreviewView.FEED && !prefs.getBoolean("feedVideoSeekBar", false)) {
            RowGroup g = Ui.section(placeBox, null);
            topMargin(g, 12);
            Ui.note(g, getString(R.string.sb_place_feed_off));
        }

        LinearLayout.LayoutParams llp = Ui.matchWrap();
        llp.topMargin = Ui.dp(this, 20);
        placeBox.addView(Ui.label(this, sync ? getString(R.string.anim_character) : getString(PLACE_NAMES[place])), llp);

        java.util.Map<Integer, Integer> heads = new java.util.HashMap<>();   // option -> the pack heading shown before it (-1: a new row, no heading)
        for (int g = 0; g < PACKS.length; g++) {
            boolean first = true;
            if (g == 1 && !sync) {                       // "Same as the character" opens the row after Your own
                heads.put(-1, -1);
                options.add(-1);
                first = false;
            }
            for (int i : PACKS[g]) {
                if (!SeekBarArt.available(i) || !sync && place == LIKE && i == 0) continue;   // Instagram's like is the switch's off
                if (first) heads.put(i, PACK_NAMES[g] != 0 ? PACK_NAMES[g] : -1);
                first = false;
                options.add(i);
            }
        }
        boolean night = Appearance.isNight(this);
        int columns = getResources().getConfiguration().screenWidthDp >= 600 ? 3 : 2;
        int gap = Ui.dp(this, 12);
        int now = chosen();
        LinearLayout row = null;
        LinearLayout box = placeBox;                                        // the open or closed pack the cards go in
        int col = 0;
        for (int k = 0; k < options.size(); k++) {
            Integer head = heads.get(options.get(k));
            if (head != null && k > 0) {                                    // each pack starts on a new row under its heading
                padRow(row, col, columns, gap);
                col = 0;
                box = placeBox;
            }
            if (head != null && head > 0) {
                LinearLayout.LayoutParams hlp = Ui.matchWrap();
                hlp.topMargin = Ui.dp(this, k > 0 ? 20 : 12);
                LinearLayout pack = new LinearLayout(this);
                pack.setOrientation(LinearLayout.VERTICAL);
                boolean open = openPacks.contains(head) || packHas(options, heads, k, now);
                if (open) openPacks.add(head);
                placeBox.addView(packHeader(getString(head), head, pack, open), hlp);
                pack.setVisibility(open ? View.VISIBLE : View.GONE);
                placeBox.addView(pack, Ui.matchWrap());
                box = pack;
            }
            if (col % columns == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = Ui.matchWrap();
                if (box.getChildCount() > 0 || box == placeBox && k > 0) rlp.topMargin = gap;
                box.addView(row, rlp);
            }
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (col % columns > 0) clp.setMarginStart(gap);
            row.addView(card(options.get(k), night, igLike), clp);
            col++;
        }
        padRow(row, col, columns, gap);

        about = Ui.text(this, R.style.TextAppearance_IE_M3_Support, "");
        about.setTextColor(Appearance.color(this, com.google.android.material.R.attr.colorOnSurfaceVariant));
        about.setPaddingRelative(Ui.dp(this, 4), Ui.dp(this, 16), Ui.dp(this, 4), 0);
        placeBox.addView(about, Ui.matchWrap());
        RowGroup pic = Ui.section(placeBox, null);
        pictureRow = new Row(this).title(R.string.sb_pic_change).support(R.string.sb_pic_kinds).opens(this::pickPicture);
        pic.addView(pictureRow);
        pic.addView(new Row(this).title(R.string.sb_pic_position).opens(this::positionPicture));
        mark();
        warm();
        placeBox.post(this::wake);
    }

    /** The story bar's and typing dots' look: 3D, flat or Instagram's own (StoryBarArt.LOOK_*). */
    private static final int[] LOOKS = {R.string.sb_look_3d, R.string.sb_look_flat, R.string.sb_look_plain};

    private String lookKey() {
        return place == PlacePreviewView.STORY ? "storyBarLook" : "typingLook";
    }

    static int lookOf(SharedPreferences prefs, String key) {
        int v = prefs.getInt(key, StoryBarArt.LOOK_3D);
        return v >= 0 && v < LOOKS.length ? v : StoryBarArt.LOOK_3D;
    }

    private void chooseLook() {
        String key = lookKey();
        String[] labels = new String[LOOKS.length];
        for (int i = 0; i < LOOKS.length; i++) labels[i] = getString(LOOKS[i]);
        GlassDialogs.builder(this).setTitle(R.string.sb_look)
                .setSingleChoiceItems(labels, lookOf(CompanionPrefs.get(this), key), (d, w) -> {
                    savePlace(key, w);
                    d.dismiss();
                    fillPlace();
                }).show();
    }

    /** The grid's packs in order, each under its heading (0 = none): every design id appears once. */
    private static final int[][] PACKS = {
            {CustomCharacter.STYLE},
            {0},
            {1, 2, 4, 5, 7, 8, 9, 14, 15, 17, 28, 29},
            {3, 6, 10, 11, 12, 13, 16, 18, 19},
            {21, 22, 23, 24, 25, 26, 27},
            {38, 39, 40, 41, 42, 43, 44, 45}};
    private static final int[] PACK_NAMES = {R.string.sb_pack_yours, 0, R.string.sb_pack_cartoons, R.string.sb_pack_effects,
            R.string.sb_pack_countries, R.string.sb_pack_vibes};

    /** The packs and their headings, for other grids (chat wallpapers). Don't change the arrays. */
    public static int[][] packs() { return PACKS; }

    public static int[] packNames() { return PACK_NAMES; }

    /** Keeps the last cards of a row the same width as the others. */
    private void padRow(LinearLayout row, int count, int columns, int gap) {
        if (row != null) for (int k = count % columns; k > 0 && k < columns; k++) {
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, 1, 1f);
            clp.setMarginStart(gap);
            row.addView(new View(this), clp);
        }
    }

    /** Packs the person opened (by heading), kept while the screen is open. */
    private final java.util.Set<Integer> openPacks = new java.util.HashSet<>();
    /** Per card: its still picture, and its live preview while it is chosen or pressed (else null). */
    private final java.util.List<android.widget.ImageView> stills = new java.util.ArrayList<>();
    private final java.util.List<View> lives = new java.util.ArrayList<>();
    /** The card under the finger, or -1. */
    private int pressed = -1;
    /** Bumped when a card waits to go live, so only the newest wait goes on. */
    private int liveWait, liveFor = -1, liveTries;

    /** Whether the pack that starts at option k holds the chosen option (it opens by itself). */
    private static boolean packHas(java.util.List<Integer> options, java.util.Map<Integer, Integer> heads, int k, int now) {
        for (int j = k; j < options.size(); j++) {
            if (j > k && heads.get(options.get(j)) != null) break;
            if (options.get(j) == now) return true;
        }
        return false;
    }

    /** A pack's heading that opens and closes it; a closed pack has no cards drawn at all. */
    private View packHeader(String title, int head, LinearLayout pack, boolean open) {
        LinearLayout h = new LinearLayout(this);
        h.setOrientation(LinearLayout.HORIZONTAL);
        h.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = Ui.label(this, title);
        label.setPaddingRelative(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0);
        h.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        android.widget.ImageView arrow = new android.widget.ImageView(this);
        arrow.setImageResource(R.drawable.ic_ui_expand_more);
        arrow.setImageTintList(android.content.res.ColorStateList.valueOf(
                Appearance.color(this, com.google.android.material.R.attr.colorOnSurfaceVariant)));
        arrow.setRotation(open ? 180f : 0f);
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int s = Ui.dp(this, 24);
        h.addView(arrow, new LinearLayout.LayoutParams(s, s));
        h.setMinimumHeight(Ui.dp(this, 48));
        h.setPadding(0, 0, Ui.dp(this, 4), Ui.dp(this, 4));
        android.util.TypedValue tv = new android.util.TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, tv, true);
        h.setBackgroundResource(tv.resourceId);
        h.setClickable(true);
        h.setFocusable(true);
        h.setContentDescription(title);
        androidx.core.view.ViewCompat.setAccessibilityHeading(h, true);
        androidx.core.view.ViewCompat.setStateDescription(h, getString(open ? R.string.sb_pack_open : R.string.sb_pack_closed));
        h.setOnClickListener(v -> {
            boolean on = pack.getVisibility() != View.VISIBLE;
            if (on) openPacks.add(head);
            else openPacks.remove(head);
            pack.setVisibility(on ? View.VISIBLE : View.GONE);
            arrow.animate().rotation(on ? 180f : 0f).setDuration(160).start();
            androidx.core.view.ViewCompat.setStateDescription(h, getString(on ? R.string.sb_pack_open : R.string.sb_pack_closed));
            placeBox.post(this::wake);
        });
        return h;
    }

    /** The design a card shows. */
    private int styleOf(int option) {
        int style = option < 0 ? designOf(place) : option;
        if (!sync && option < 0) style = SeekBarArt.available(selected) ? selected : 0;
        return style;
    }

    /** One large card: a still picture of this option in this place (live while chosen or pressed), ringed when chosen, the name under it. */
    private View card(int option, boolean night, boolean dim) {
        int style = styleOf(option);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int index = cards.size();

        FrameLayout frame = new FrameLayout(this) {
            @Override public boolean onInterceptTouchEvent(android.view.MotionEvent e) {
                return true;                                     // the whole card is one button
            }

            @Override public boolean dispatchTouchEvent(android.view.MotionEvent e) {
                int a = e.getActionMasked();
                if (a == android.view.MotionEvent.ACTION_DOWN && isClickable()) {
                    pressed = index;
                    showLive(index);                             // the card under the finger moves
                } else if ((a == android.view.MotionEvent.ACTION_UP || a == android.view.MotionEvent.ACTION_CANCEL) && pressed == index) {
                    postDelayed(() -> {
                        if (pressed == index) pressed = -1;
                        if (index < options.size() && options.get(index) != chosen() && pressed != index) showStill(index);
                    }, 900);
                }
                return super.dispatchTouchEvent(e);
            }
        };
        int ring = Ui.dp(this, 3);
        frame.setPadding(ring + Ui.dp(this, 2), ring + Ui.dp(this, 2), ring + Ui.dp(this, 2), ring + Ui.dp(this, 2));
        android.widget.ImageView still = new android.widget.ImageView(this);
        still.setScaleType(android.widget.ImageView.ScaleType.FIT_XY);
        still.setBackground(stage(night));
        still.setClipToOutline(true);
        still.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int h = Ui.dp(this, CARD_DP[place]);
        String key = stillKey(style, night);
        int at = place;
        boolean hosted = packPlace(style);
        if (hosted) {
            // its ring and chat are a pack: the card's picture is the catalog one (a saved still could be
            // drawn before the pack compiles); the chosen or pressed card shows it live
            still.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            loadPackPreview(still, style);
        } else {
            still.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                if (r - l > 0 && (r - l != or - ol || b - t != ob - ot))
                    CardStills.show(still, key, r - l, b - t, () -> stillPreview(at, style, night));
            });
        }
        frame.addView(still, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h));
        if (waitsForPack(style)) frame.addView(packBadge(style), new FrameLayout.LayoutParams(Ui.dp(this, 30), Ui.dp(this, 30), Gravity.TOP | Gravity.END));
        stills.add(still);
        lives.add(null);
        frame.setClickable(!dim);
        frame.setFocusable(!dim);
        frame.setOnClickListener(v -> pick(option));
        if (dim) box.setAlpha(0.4f);
        box.addView(frame, Ui.matchWrap());

        String label = option < 0 ? getString(R.string.sb_place_same) : getString(SeekBarArt.NAMES[option]);
        TextView name = Ui.text(this, R.style.TextAppearance_IE_M3_Support, label);
        name.setTextColor(Appearance.color(this, com.google.android.material.R.attr.colorOnSurface));
        name.setGravity(Gravity.CENTER_HORIZONTAL);
        name.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        name.setMaxLines(2);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        name.setPadding(Ui.dp(this, 4), Ui.dp(this, 6), Ui.dp(this, 4), 0);
        box.addView(name, Ui.matchWrap());
        frame.setContentDescription(label + ", " + getString(PLACE_NAMES[place]));
        cards.add(frame);
        return box;
    }

    private GradientDrawable stage(boolean night) {
        GradientDrawable stage = new GradientDrawable();
        stage.setColor(PlacePreviewView.stage(place, night));
        stage.setCornerRadius(Ui.dp(this, 18));
        return stage;
    }

    /** What a still picture depends on: a change to any of these draws a new one. */
    private String stillKey(int style, boolean night) {
        SharedPreferences prefs = CompanionPrefs.get(this);
        StringBuilder k = new StringBuilder("p").append(place).append("_s").append(style).append(night ? "_n" : "_d");
        if (place == PlacePreviewView.STORY || place == PlacePreviewView.TYPING) k.append("_l").append(lookOf(prefs, lookKey()));
        if (place == PlacePreviewView.REELS && prefs.getBoolean(TINT, false)) k.append("_t");
        if (place == RING) k.append("_v").append(speedOf(style));   // ring speed changes the frame the still shows
        if (style == CustomCharacter.STYLE) k.append("_c").append(prefs.getInt(CustomCharacter.PREF, 0)).append('.').append(prefs.getInt(CustomCharacter.CROP_PREF, 0));
        return k.toString();
    }

    /** A detached preview held at one moment of its loop, for its still picture. */
    private View stillPreview(int at, int style, boolean night) {
        if (isDestroyed() || at != place) return null;
        View v = PlacePreviewView.make(this, at, style, night);
        if (v instanceof SeekBarPreviewView bar) bar.tinted(CompanionPrefs.get(this).getBoolean(TINT, false));
        v.setBackground(stage(night));
        PlacePreviewView.freeze(v, STILL_AT_MS);
        return v;
    }

    /** The moment of each loop a still shows: the character is in view and the design at work. */
    private static final long STILL_AT_MS = 2600;

    /** Puts the live preview on card k (chosen, or under the finger). */
    private void showLive(int k) {
        if (k < 0 || k >= cards.size() || lives.get(k) != null) return;
        if (waitsForPack(styleOf(options.get(k)))) return;      // the catalog picture stays until the pack is here
        if (liveFor != k) {
            liveFor = k;
            liveTries = 0;
        }
        if (liveTries++ < 40 && !PlacePreviewView.readyOrHurry(place, styleOf(options.get(k)))) {   // at most ~5 s
            // Still compiling: the card keeps its still picture and goes live once the program is there.
            int at = place, gen = ++liveWait;
            placeBox.postDelayed(() -> {
                if (at != place || gen != liveWait || isDestroyed() || k >= options.size()) return;
                if (pressed == k || options.get(k) == chosen()) showLive(k);
            }, 120);
            return;
        }
        boolean night = Appearance.isNight(this);
        View preview = PlacePreviewView.make(this, place, styleOf(options.get(k)), night);
        if (preview instanceof SeekBarPreviewView bar) {
            bar.tinted(CompanionPrefs.get(this).getBoolean(TINT, false));
            bars.add(bar);
        }
        preview.setBackground(stage(night));
        preview.setClipToOutline(true);
        preview.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        previews.add(preview);
        lives.set(k, preview);
        cards.get(k).addView(preview, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, CARD_DP[place])));
    }

    /** Card k back to its still picture: its live preview is removed, nothing of it runs. */
    private void showStill(int k) {
        if (k < 0 || k >= cards.size()) return;
        View live = lives.get(k);
        if (live == null) return;
        lives.set(k, null);
        previews.remove(live);
        if (live instanceof SeekBarPreviewView bar) bars.remove(bar);
        cards.get(k).removeView(live);
    }

    /** Rings the chosen card and names what it does. */
    /** Story rings: where the speed is kept, one for all (Sync on) or per character (Sync off). */
    private String speedKey() {
        return sync ? SPEED : SPEED + "_" + designOf(RING);
    }

    /** Ring speed in percent for a design, read the way Instagram's copy reads it (0 = still). */
    private int speedOf(int style) {
        SharedPreferences prefs = CompanionPrefs.get(this);
        int all = prefs.getInt(SPEED, 100);
        if (sync) return all;
        int own = prefs.getInt(SPEED + "_" + style, -1);
        return own >= 0 ? own : all;
    }

    /** The speed slider and the still switch for the ring place; rebuilt when the character changes. */
    private void fillSpeed() {
        if (speedBox == null) return;
        speedBox.removeAllViews();
        int now = sync ? speedOf(selected) : speedOf(designOf(RING));
        boolean still = now <= 0;
        float x = still ? 1f : Math.max(0.25f, Math.min(3f, Math.round(now / 25f) * 0.25f));
        RowGroup g = Ui.section(speedBox, null);
        ((LinearLayout.LayoutParams) g.getLayoutParams()).topMargin = Ui.dp(this, 12);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, 0, 0, Ui.dp(this, 4));
        Row row = new Row(this).title(R.string.sb_ring_speed)
                .end(still ? getString(R.string.sb_ring_still_short) : getString(R.string.sb_ring_speed_value, speedText(x)));
        box.addView(row, Ui.matchWrap());
        com.google.android.material.slider.Slider slider = new com.google.android.material.slider.Slider(this);
        slider.setValueFrom(0.25f);
        slider.setValueTo(3f);
        slider.setStepSize(0.25f);
        slider.setValue(x);
        slider.setEnabled(!still);
        slider.setContentDescription(getString(R.string.sb_ring_speed));
        slider.setLabelFormatter(v -> getString(R.string.sb_ring_speed_value, speedText(v)));
        slider.addOnChangeListener((sl, v, user) -> {
            if (!user) return;
            row.end(getString(R.string.sb_ring_speed_value, speedText(v)));
            savePlace(speedKey(), Math.round(v * 100f));
        });
        LinearLayout.LayoutParams lp = Ui.matchWrap();
        lp.setMargins(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0);
        box.addView(slider, lp);
        g.addView(box);
        g.addView(new Row(this).title(R.string.sb_ring_still).support(R.string.sb_ring_still_desc)
                .toggle(still, on -> {
                    savePlace(speedKey(), on ? 0 : Math.round(slider.getValue() * 100f));
                    slider.setEnabled(!on);
                    row.end(on ? getString(R.string.sb_ring_still_short) : getString(R.string.sb_ring_speed_value, speedText(slider.getValue())));
                }));
    }

    private static String speedText(float v) {
        String t = String.format(java.util.Locale.getDefault(), "%.2f", v);
        while (t.endsWith("0")) t = t.substring(0, t.length() - 1);
        if (t.endsWith(".") || t.endsWith(",")) t = t.substring(0, t.length() - 1);
        return t;
    }

    private void mark() {
        if (place == RING) fillSpeed();
        int now = chosen();
        int primary = Appearance.color(this, androidx.appcompat.R.attr.colorPrimary);
        int outline = Appearance.color(this, com.google.android.material.R.attr.colorOutlineVariant);
        for (int k = 0; k < cards.size(); k++) {
            boolean on = options.get(k) == now;
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(Ui.dp(this, 23));
            g.setColor(Color.TRANSPARENT);
            g.setStroke(Ui.dp(this, on ? 3 : 1), on ? primary : outline);
            FrameLayout card = cards.get(k);
            if (on) showLive(k);
            else if (k != pressed) showStill(k);
            card.setForeground(g);
            card.setSelected(on);
            String label = options.get(k) < 0 ? getString(R.string.sb_place_same) : getString(SeekBarArt.NAMES[options.get(k)]);
            card.setContentDescription(label + ", " + getString(PLACE_NAMES[place]) + (on ? ", " + getString(R.string.sb_selected) : ""));
        }
        int style = now < 0 ? (SeekBarArt.available(selected) ? selected : 0) : now;
        CharSequence words = getString(SeekBarArt.NAMES[style]) + ": " + getString(SeekBarArt.DESCS[style]);
        if (now < 0) words = getString(R.string.anim_following) + " \u00b7 " + words;
        about.setText(words);
        boolean pic = style == CustomCharacter.STYLE && CustomCharacter.has(this);
        ((View) pictureRow.getParent()).setVisibility(pic ? View.VISIBLE : View.GONE);
    }

    /** A card tapped: the character (Sync on) or this place's own design. */
    private void pick(int option) {
        if (option == CustomCharacter.STYLE && !CustomCharacter.has(this)) {
            pickPicture();
            return;
        }
        if (option > 0 && waitsForPack(option)) fetchPack(option);
        if (sync) {
            choose(option);
            return;
        }
        savePlace(PLACES[place], option);
        if (place == 0 && option > 0) needReelBar();
        mark();
    }

    private void savePlace(String key, int value) {
        CompanionPrefs.get(this).edit().putInt(key, value).commit();
        CompanionPrefs.makeReadable(this);
        CommonUtils.broadcastToInstagram(this, new Intent("io.github.somilkhan.instaeclipse2.ACTION_UPDATE_PREF_INT")
                .putExtra("key", key).putExtra("value", value));
    }

    /** A design is drawn on Instagram's own Reels bar, so make sure the bar is there. */
    private void needReelBar() {
        if (!CompanionPrefs.get(this).getBoolean("forceReelScrubber", false)) CompanionPrefs.setFeature(this, "forceReelScrubber", true);
    }

    private static final int PICK_PICTURE = 7301;

    /** Opens the gallery for "Your picture"; no permission needed, the picker hands us the one file. */
    private void pickPicture() {
        try {
            startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*")
                    .addCategory(Intent.CATEGORY_OPENABLE), PICK_PICTURE);
        } catch (android.content.ActivityNotFoundException e) {
            Ui.toast(this, R.string.sb_pic_failed);
        }
    }

    @Override
    protected void onActivityResult(int request, int result, @Nullable Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_PICTURE || result != RESULT_OK || data == null || data.getData() == null) return;
        android.net.Uri uri = data.getData();
        new Thread(() -> {
            int error = CustomCharacter.save(getApplicationContext(), uri);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (error != 0) {
                    Ui.toast(this, error);
                    return;
                }
                applyCrop(0);
                if (sync) choose(CustomCharacter.STYLE);
                else {
                    savePlace(PLACES[place], CustomCharacter.STYLE);
                    fillPlace();
                }
                positionPicture();
            });
        }, "IE-character-save").start();
    }

    /** Saves the part of the picture to use and tells every place (and Instagram) to load it again. */
    private void applyCrop(int crop) {
        CustomCharacter.crop(crop);
        savePlace(CustomCharacter.CROP_PREF, crop);
        int stamp = (int) (System.currentTimeMillis() / 1000L);
        if (stamp == CompanionPrefs.get(this).getInt(CustomCharacter.PREF, 0)) stamp++;
        CustomCharacter.stamp(stamp);
        savePlace(CustomCharacter.PREF, stamp);
    }

    /** The crop screen: move and zoom the picture in a square; the part in the square is used. */
    private void positionPicture() {
        new Thread(() -> {
            android.graphics.drawable.Drawable d = CustomCharacter.forEditing(getApplicationContext());
            runOnUiThread(() -> {
                if (d == null || isFinishing() || isDestroyed()) return;
                int now = CompanionPrefs.get(this).getInt(CustomCharacter.CROP_PREF, 0);
                int scrim = Appearance.color(this, com.google.android.material.R.attr.colorSurfaceContainerHighest);
                PictureCropView crop = new PictureCropView(this, d, now,
                        Appearance.color(this, androidx.appcompat.R.attr.colorPrimary),
                        (scrim & 0x00FFFFFF) | 0xB0000000);
                LinearLayout box = new LinearLayout(this);
                box.setOrientation(LinearLayout.VERTICAL);
                int pad = Ui.dp(this, 20);
                box.setPadding(pad, Ui.dp(this, 8), pad, 0);
                TextView hint = Ui.text(this, R.style.TextAppearance_IE_M3_Support, getString(R.string.sb_pic_position_hint));
                hint.setTextColor(Appearance.color(this, com.google.android.material.R.attr.colorOnSurfaceVariant));
                box.addView(hint, Ui.matchWrap());
                LinearLayout.LayoutParams clp = Ui.matchWrap();
                clp.topMargin = Ui.dp(this, 12);
                box.addView(crop, clp);
                new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.sb_pic_position)
                        .setView(box)
                        .setPositiveButton(R.string.sb_pic_use, (dlg, w) -> {
                            applyCrop(crop.crop());
                            fillPlace();
                        })
                        .setNeutralButton(R.string.sb_pic_whole, (dlg, w) -> {
                            applyCrop(0);
                            fillPlace();
                        })
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
            });
        }, "IE-character-edit").start();
    }

    // ---- characters whose ring and chat scene are a hosted pack (CharacterPacks) ----

    /** True when this place draws a hosted pack of the design (Android 13+, Ring and Chat). */
    private boolean packPlace(int style) {
        return Build.VERSION.SDK_INT >= 33 && (place == RING || place == PlacePreviewView.CHAT)
                && io.github.somilkhan.instaeclipse2.ui.cosmetics.CharacterPacks.hosted(style);
    }

    /** {@link #packPlace} and the pack isn't downloaded yet. */
    private boolean waitsForPack(int style) {
        return packPlace(style) && !io.github.somilkhan.instaeclipse2.ui.cosmetics.CharacterPacks.ready(this, style);
    }

    private final java.util.Set<Integer> fetching = new java.util.HashSet<>();
    private static final android.util.SparseArray<android.graphics.Bitmap> PACK_PREVIEWS = new android.util.SparseArray<>();
    private static final java.util.concurrent.ExecutorService PACK_BG = java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ie-pack-studio");
        t.setDaemon(true);
        return t;
    });

    private void loadPackPreview(ImageView still, int style) {
        android.graphics.Bitmap have;
        synchronized (PACK_PREVIEWS) {
            have = PACK_PREVIEWS.get(style);
        }
        if (have != null) {
            still.setImageBitmap(have);
            return;
        }
        android.content.Context app = getApplicationContext();
        PACK_BG.execute(() -> {
            android.graphics.Bitmap b;
            synchronized (PACK_PREVIEWS) {
                b = PACK_PREVIEWS.get(style);
            }
            if (b == null) {
                try {
                    b = io.github.somilkhan.instaeclipse2.ui.cosmetics.CharacterPacks.preview(app, style);
                } catch (Throwable ignored) {
                }
                if (b != null) synchronized (PACK_PREVIEWS) {
                    PACK_PREVIEWS.put(style, b);
                }
            }
            android.graphics.Bitmap done = b;
            if (done != null) runOnUiThread(() -> {
                if (!isDestroyed()) still.setImageBitmap(done);
            });
        });
    }

    /** A round download mark in the card's corner; it spins while the pack downloads. */
    private View packBadge(int style) {
        ImageView b = new ImageView(this);
        b.setImageResource(R.drawable.ic_download);
        int pad = Ui.dp(this, 6);
        b.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Appearance.color(this, com.google.android.material.R.attr.colorSurfaceContainerHighest));
        b.setBackground(bg);
        b.setImageTintList(ColorStateList.valueOf(Appearance.color(this, androidx.appcompat.R.attr.colorPrimary)));
        b.setContentDescription(getString(R.string.cos_get_download));
        if (fetching.contains(style)) b.setAlpha(0.5f);
        return b;
    }

    /** Downloads a design's pack (the user picked it: no metered-network question), then redraws the cards. */
    private void fetchPack(int style) {
        if (!fetching.add(style)) return;
        android.content.Context app = getApplicationContext();
        PACK_BG.execute(() -> {
            boolean ok = false;
            try {
                ok = io.github.somilkhan.instaeclipse2.ui.cosmetics.CharacterPacks.download(app, style);
            } catch (Throwable t) {
                io.github.somilkhan.instaeclipse2.utils.log.ModuleLog.line("(InstaEclipse | Studio) pack " + style + ": " + t);
            }
            boolean done = ok;
            runOnUiThread(() -> {
                fetching.remove(style);
                if (isDestroyed()) return;
                if (!done) {
                    io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(this, getString(R.string.cos_store_failed),
                            android.widget.Toast.LENGTH_LONG).show();
                }
                fillPlace();
                mark();
            });
        });
        fillPlace();
        mark();
    }

    private void choose(int style) {
        if (style == selected) return;
        selected = style;
        savePlace(PREF, style);
        if (style > 0 && (sync || CompanionPrefs.get(this).getInt(PLACES[0], -1) < 0)) needReelBar();
        mark();
    }
}
