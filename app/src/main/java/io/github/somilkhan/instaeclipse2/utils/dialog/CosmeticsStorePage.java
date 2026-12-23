package io.github.somilkhan.instaeclipse2.utils.dialog;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import io.github.somilkhan.instaeclipse2.BuildConfig;
import io.github.somilkhan.instaeclipse2.R;
import io.github.somilkhan.instaeclipse2.mods.extras.ChatBackdropHook;
import io.github.somilkhan.instaeclipse2.mods.ui.theme.IgColorRemapEngine;
import io.github.somilkhan.instaeclipse2.ui.cosmetics.CosmeticCatalog;
import io.github.somilkhan.instaeclipse2.ui.cosmetics.CosmeticStore;
import io.github.somilkhan.instaeclipse2.ui.cosmetics.Cosmetics;
import io.github.somilkhan.instaeclipse2.utils.i18n.I18n;
import io.github.somilkhan.instaeclipse2.utils.log.ModuleLog;
import io.github.somilkhan.instaeclipse2.utils.toast.IeToast;

/**
 * Cosmetics > Get more: the hosted cosmetics catalog (COSMETICS-CATALOG.md) as a grouped list with
 * a search field and kind chips. Each row shows the preview, the size and the licence, and one
 * button that follows the state: Download, Use, In use, Update. Holding a downloaded row (or its
 * "..." action) removes it. Downloads stay in Instagram's files and work offline; the list itself
 * comes from the cache when the catalog can't be reached, so downloaded items can still be used
 * and removed.
 */
public final class CosmeticsStorePage {

    private static final String TAG = "(Eclipse 2 | Cosmetics) ";

    /** Kind filters: chip label and the kinds it shows (empty = all). */
    private static final int[] CHIP_LABELS = {R.string.cos_kind_all, R.string.cos_kind_wallpapers, R.string.cos_kind_rings,
            R.string.cos_kind_chat, R.string.cos_kind_bars, R.string.cos_kind_typing, R.string.cos_kind_packs};
    private static final String[][] CHIP_KINDS = {
            {},
            {CosmeticCatalog.WALL_STATIC, CosmeticCatalog.WALL_MOVING, CosmeticCatalog.WALL_LIVE},
            {CosmeticCatalog.RING},
            {CosmeticCatalog.CHAT},
            {CosmeticCatalog.STORYBAR},
            {CosmeticCatalog.TYPING},
            {CosmeticCatalog.PACK},
    };
    public static final int FILTER_ALL = 0, FILTER_WALLPAPERS = 1;

    private final Activity act;
    private final IeDialog sheet;
    private final boolean dark;
    private final Runnable onChanged;
    private final LinearLayout chipRow, list;
    private final TextView status;
    private int filter;
    private String query = "";
    private List<CosmeticCatalog.Item> items = new ArrayList<>();
    private final Map<String, Bitmap> previews = new HashMap<>();
    private final Map<String, AtomicBoolean> running = new HashMap<>();
    private final Map<String, Integer> percent = new HashMap<>();
    private boolean offline;

    private CosmeticsStorePage(Activity act, int filter, Runnable onChanged) {
        this.act = act;
        this.filter = filter;
        this.onChanged = onChanged;
        this.dark = Cosmetics.dark(act);
        sheet = new IeDialog(act);
        sheet.title(t(R.string.cos_store_title)).message(t(R.string.cos_store_hint));
        EditText search = sheet.input(t(R.string.cos_store_search));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                query = s.toString().trim().toLowerCase(Locale.ROOT);
                fillList();
            }
        });
        chipRow = IgColorRemapEngine.withBypass(() -> new LinearLayout(sheet.ctx));
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        HorizontalScrollView hs = IgColorRemapEngine.withBypass(() -> new HorizontalScrollView(sheet.ctx));
        hs.setHorizontalScrollBarEnabled(false);
        hs.addView(chipRow);
        hs.setPadding(0, sheet.dp(8), 0, sheet.dp(4));
        sheet.view(hs);
        status = text(t(R.string.cos_store_loading), 14, sheet.sub, false);
        status.setPadding(sheet.dp(4), sheet.dp(8), sheet.dp(4), sheet.dp(8));
        sheet.view(status);
        list = IgColorRemapEngine.withBypass(() -> new LinearLayout(sheet.ctx));
        list.setOrientation(LinearLayout.VERTICAL);
        sheet.view(list);
        sheet.onDismiss(() -> {
            for (AtomicBoolean c : running.values()) c.set(true);
            if (onChanged != null) onChanged.run();
        });
        buildChips();
    }

    /** Opens the store; {@code filter} picks the first chip ({@link #FILTER_ALL}, {@link #FILTER_WALLPAPERS}). */
    public static void show(Activity act, int filter, Runnable onChanged) {
        CosmeticsStorePage p = new CosmeticsStorePage(act, filter, onChanged);
        p.sheet.show();
        p.load();
    }

    private String t(int id) { return I18n.t(act, id); }

    private void load() {
        new Thread(() -> {
            CosmeticCatalog.Catalog c = CosmeticCatalog.available() ? CosmeticCatalog.load(act, true) : null;
            List<CosmeticCatalog.Item> all = new ArrayList<>();
            Map<String, CosmeticCatalog.Item> byId = new LinkedHashMap<>();
            if (c != null) for (CosmeticCatalog.Item it : c.items) byId.put(it.id, it);
            // Downloads the catalog no longer lists (or offline): still shown, so they can be used and removed.
            for (CosmeticCatalog.Item it : CosmeticStore.installedItems(act)) if (!byId.containsKey(it.id)) byId.put(it.id, it);
            all.addAll(byId.values());
            boolean off = c == null;
            act.runOnUiThread(() -> {
                if (!sheet.isShowing()) return;
                items = all;
                offline = off;
                fillList();
                loadPreviews(all);
            });
        }, "ie-cosmetics-catalog").start();
    }

    private void loadPreviews(List<CosmeticCatalog.Item> all) {
        new Thread(() -> {
            for (CosmeticCatalog.Item it : all) {
                if (!sheet.isShowing()) return;
                Bitmap b = null;
                try {
                    b = CosmeticCatalog.preview(act, it);
                } catch (Throwable t) {
                    ModuleLog.line(TAG + "preview " + it.id + ": " + t);
                }
                if (b == null) continue;
                Bitmap done = b;
                act.runOnUiThread(() -> {
                    previews.put(it.id, done);
                    View row = list.findViewWithTag("row:" + it.id);
                    if (row != null && row.findViewWithTag("pv") instanceof ImageView iv) iv.setImageBitmap(done);
                });
            }
        }, "ie-cosmetics-previews").start();
    }

    // ── chips ──

    private void buildChips() {
        chipRow.removeAllViews();
        for (int i = 0; i < CHIP_LABELS.length; i++) {
            final int k = i;
            boolean on = filter == k;
            TextView c = text(t(CHIP_LABELS[i]), 14, on ? sheet.onAccent : sheet.text, true);
            c.setBackground(sheet.round(on ? sheet.accent : sheet.field, 16));
            c.setPadding(sheet.dp(14), sheet.dp(7), sheet.dp(14), sheet.dp(7));
            c.setSelected(on);
            c.setOnClickListener(v -> {
                filter = k;
                buildChips();
                fillList();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(sheet.dp(8));
            chipRow.addView(c, lp);
        }
    }

    private boolean matches(CosmeticCatalog.Item it) {
        String[] kinds = CHIP_KINDS[filter];
        if (kinds.length > 0) {
            boolean any = false;
            for (String k : kinds) any |= k.equals(it.kind);
            if (!any) return false;
        }
        if (query.isEmpty()) return true;
        if (it.title.toLowerCase(Locale.ROOT).contains(query) || it.author.toLowerCase(Locale.ROOT).contains(query)) return true;
        for (String tag : it.tags) if (tag.contains(query)) return true;
        return kindLabel(it.kind).toLowerCase(Locale.ROOT).contains(query);
    }

    // ── list ──

    private void fillList() {
        list.removeAllViews();
        List<CosmeticCatalog.Item> mine = new ArrayList<>(), more = new ArrayList<>();
        for (CosmeticCatalog.Item it : items) {
            if (!matches(it)) continue;
            (CosmeticStore.isInstalled(act, it.id) ? mine : more).add(it);
        }
        if (items.isEmpty()) {
            status.setText(t(offline ? R.string.cos_store_offline : R.string.cos_store_empty));
            status.setVisibility(View.VISIBLE);
            return;
        }
        if (offline) {
            status.setText(t(R.string.cos_store_offline));
            status.setVisibility(View.VISIBLE);
        } else {
            status.setVisibility(View.GONE);
        }
        if (!mine.isEmpty()) group(t(R.string.cos_store_downloaded), mine);
        if (!more.isEmpty()) group(t(R.string.cos_store_catalog), more);
        if (mine.isEmpty() && more.isEmpty()) {
            TextView none = text(t(R.string.cos_store_no_match), 14, sheet.sub, false);
            none.setPadding(sheet.dp(4), sheet.dp(12), sheet.dp(4), sheet.dp(12));
            list.addView(none);
        }
        long used = CosmeticStore.usedBytes(act);
        if (used > 0) {
            TextView u = text(String.format(t(R.string.cos_store_used), android.text.format.Formatter.formatShortFileSize(act, used)), 13, sheet.sub, false);
            u.setPadding(sheet.dp(4), sheet.dp(12), sheet.dp(4), sheet.dp(4));
            list.addView(u);
        }
    }

    private void group(String title, List<CosmeticCatalog.Item> rows) {
        TextView h = text(title, 14, sheet.sub, true);
        h.setPaddingRelative(sheet.dp(16), sheet.dp(14), sheet.dp(16), sheet.dp(6));
        list.addView(h);
        LinearLayout g = IgColorRemapEngine.withBypass(() -> new LinearLayout(sheet.ctx));
        g.setOrientation(LinearLayout.VERTICAL);
        g.setBackground(sheet.round(sheet.field, 26));
        g.setClipToOutline(true);
        for (int i = 0; i < rows.size(); i++) {
            if (i > 0) {
                View line = new View(sheet.ctx);
                line.setBackgroundColor(sheet.line);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, sheet.dp(0.5f)));
                lp.setMarginStart(sheet.dp(92));
                g.addView(line, lp);
            }
            g.addView(row(rows.get(i)));
        }
        list.addView(g);
    }

    private View row(CosmeticCatalog.Item it) {
        boolean installed = CosmeticStore.isInstalled(act, it.id);
        boolean update = installed && CosmeticStore.hasUpdate(act, it);
        boolean used = installed && Cosmetics.isUsed(act, it, dark);
        boolean tooNew = CosmeticCatalog.needsNewerModule(it.minModule, BuildConfig.VERSION_NAME);
        boolean needs13 = Build.VERSION.SDK_INT < 33 && !CosmeticCatalog.WALL_STATIC.equals(it.kind)
                && !CosmeticCatalog.WALL_MOVING.equals(it.kind);
        return IgColorRemapEngine.withBypass(() -> {
            LinearLayout row = new LinearLayout(sheet.ctx);
            row.setTag("row:" + it.id);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(sheet.dp(88));
            row.setPaddingRelative(sheet.dp(12), sheet.dp(10), sheet.dp(12), sheet.dp(10));

            ImageView pv = new ImageView(sheet.ctx);
            pv.setTag("pv");
            pv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            pv.setBackground(sheet.round(sheet.dark ? 0xFF2A2A2E : 0xFFE6E6EA, 14));
            pv.setClipToOutline(true);
            pv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            Bitmap b = previews.get(it.id);
            if (b != null) pv.setImageBitmap(b);
            pv.setOnClickListener(v -> showPreview(it));
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(sheet.dp(64), sheet.dp(64));
            plp.setMarginEnd(sheet.dp(14));
            row.addView(pv, plp);

            LinearLayout col = new LinearLayout(sheet.ctx);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView name = text(it.title, 16, used ? sheet.accent : sheet.text, true);
            name.setMaxLines(2);
            col.addView(name);
            String size = android.text.format.Formatter.formatShortFileSize(sheet.ctx, it.downloadSize());
            String line = kindLabel(it.kind) + "  ·  " + size;
            TextView sub = text(line, 13, sheet.sub, false);
            col.addView(sub);
            String credit = String.format(t(R.string.cos_store_by), it.author) + "  ·  " + it.licence;
            if (tooNew) credit = t(R.string.cos_store_needs_newer);
            else if (needs13) credit = t(R.string.cos_store_needs_13);
            TextView cr = text(credit, 13, sheet.sub, false);
            cr.setMaxLines(2);
            col.addView(cr);
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

            TextView btn;
            AtomicBoolean run = running.get(it.id);
            if (run != null) {
                Integer pc = percent.get(it.id);
                btn = button(pc == null ? "…" : pc + "%", false);
                btn.setContentDescription(t(R.string.cos_store_cancel));
                btn.setOnClickListener(v -> run.set(true));
                btn.setTag("btn:" + it.id);
            } else if (tooNew) {
                btn = null;
            } else if (!installed) {
                btn = button(t(R.string.cos_btn_download), true);
                btn.setOnClickListener(v -> download(it));
            } else if (update) {
                btn = button(t(R.string.cos_btn_update), true);
                btn.setOnClickListener(v -> download(it));
            } else if (used) {
                btn = button(t(R.string.cos_btn_in_use), false);
                btn.setOnClickListener(v -> {
                    Cosmetics.stop(act, it, dark);
                    applied();
                });
                btn.setContentDescription(t(R.string.cos_btn_stop));
            } else {
                btn = button(t(R.string.cos_btn_use), true);
                btn.setEnabled(!needs13 || it.isWallpaper());
                btn.setOnClickListener(v -> {
                    Cosmetics.use(act, it, dark);
                    applied();
                });
            }
            if (btn != null) {
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, sheet.dp(36));
                blp.setMarginStart(sheet.dp(10));
                row.addView(btn, blp);
            }
            if (installed && run == null) {
                ImageView more = new ImageView(sheet.ctx);
                more.setImageDrawable(I18n.drawable(sheet.ctx, R.drawable.ic_delete));
                more.setImageTintList(ColorStateList.valueOf(sheet.sub));
                more.setPadding(sheet.dp(8), sheet.dp(8), sheet.dp(8), sheet.dp(8));
                more.setContentDescription(t(R.string.cos_btn_remove));
                more.setOnClickListener(v -> confirmRemove(it));
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(sheet.dp(40), sheet.dp(40));
                mlp.setMarginStart(sheet.dp(4));
                row.addView(more, mlp);
            }
            row.setContentDescription(it.title + ", " + line + ", " + credit);
            return row;
        });
    }

    private TextView button(String label, boolean filled) {
        TextView b = text(label, 14, filled ? sheet.onAccent : sheet.text, true);
        b.setGravity(Gravity.CENTER);
        b.setMinWidth(sheet.dp(76));
        b.setPadding(sheet.dp(14), 0, sheet.dp(14), 0);
        b.setBackground(sheet.round(filled ? sheet.accent : sheet.dark ? 0xFF3A3A3F : 0xFFDCDCE0, 18));
        b.setClickable(true);
        b.setFocusable(true);
        return b;
    }

    private void applied() {
        Cosmetics.changed();
        ChatBackdropHook.refresh();
        fillList();
    }

    private void download(CosmeticCatalog.Item it) {
        AtomicBoolean cancel = new AtomicBoolean();
        running.put(it.id, cancel);
        percent.remove(it.id);
        fillList();
        new Thread(() -> {
            String error = null;
            try {
                CosmeticStore.download(act, it, (done, total) -> {
                    int pc = total <= 0 ? 0 : (int) Math.min(99, done * 100 / total);
                    act.runOnUiThread(() -> {
                        Integer old = percent.put(it.id, pc);
                        if (old != null && old == pc) return;
                        // only the button's text changes: rebuilding the list on every percent is slow
                        View v = list.findViewWithTag("btn:" + it.id);
                        if (v instanceof TextView tv) tv.setText(pc + "%");
                    });
                }, cancel);
            } catch (SecurityException e) {
                error = t(R.string.cos_store_bad_file);
                ModuleLog.line(TAG + "refused " + it.id + ": " + e.getMessage());
            } catch (Throwable e) {
                if (!cancel.get()) error = t(R.string.cos_store_failed);
                ModuleLog.line(TAG + "download " + it.id + ": " + e);
            }
            String err = error;
            act.runOnUiThread(() -> {
                running.remove(it.id);
                percent.remove(it.id);
                Cosmetics.changed();
                if (err != null) IeToast.makeText(act, err, Toast.LENGTH_LONG).show();
                else if (!cancel.get()) ChatBackdropHook.refresh();
                if (sheet.isShowing()) fillList();
            });
        }, "ie-cosmetics-download").start();
    }

    private void confirmRemove(CosmeticCatalog.Item it) {
        IeDialog d = new IeDialog(act);
        d.title(it.title).message(t(R.string.cos_store_remove_body));
        d.secondary(t(R.string.cos_store_keep), null);
        d.primary(t(R.string.cos_btn_remove), () -> new Thread(() -> {
            // Removing also ends its use (or the next start would download it again); the
            // place goes back to its own look.
            act.runOnUiThread(() -> {
                Cosmetics.stop(act, it, true);
                Cosmetics.stop(act, it, false);
            });
            CosmeticStore.remove(act, it.id);
            act.runOnUiThread(this::applied);
        }, "ie-cosmetics-remove").start());
        d.show();
    }

    private void showPreview(CosmeticCatalog.Item it) {
        Bitmap b = previews.get(it.id);
        IeDialog d = new IeDialog(act);
        d.title(it.title);
        if (b != null) {
            ImageView iv = IgColorRemapEngine.withBypass(() -> new ImageView(d.ctx));
            iv.setAdjustViewBounds(true);
            iv.setImageBitmap(b);
            iv.setBackground(d.round(0x00000000, 20));
            iv.setClipToOutline(true);
            d.view(iv);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(kindLabel(it.kind)).append("  ·  ")
                .append(android.text.format.Formatter.formatShortFileSize(act, it.downloadSize())).append('\n')
                .append(String.format(t(R.string.cos_store_by), it.author)).append("  ·  ").append(it.licence);
        if (!it.tags.isEmpty()) sb.append('\n').append(String.join(", ", it.tags));
        d.message(sb.toString());
        d.secondary(t(R.string.cos_store_close), null);
        d.show();
    }

    private String kindLabel(String kind) {
        switch (kind) {
            case CosmeticCatalog.WALL_STATIC: return t(R.string.cos_k_picture);
            case CosmeticCatalog.WALL_MOVING: return t(R.string.cos_k_video);
            case CosmeticCatalog.WALL_LIVE: return t(R.string.cos_k_live);
            case CosmeticCatalog.RING: return t(R.string.cos_k_ring);
            case CosmeticCatalog.CHAT: return t(R.string.cos_k_chat);
            case CosmeticCatalog.STORYBAR: return t(R.string.cos_k_bar);
            case CosmeticCatalog.TYPING: return t(R.string.cos_k_typing);
            case CosmeticCatalog.PACK: return t(R.string.cos_k_pack);
            default: return kind;
        }
    }

    private TextView text(String s, float sp, int color, boolean medium) {
        return IgColorRemapEngine.withBypass(() -> {
            TextView v = new TextView(sheet.ctx);
            v.setText(s);
            v.setTextSize(sp);
            v.setTextColor(color);
            if (medium) v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            return v;
        });
    }
}
