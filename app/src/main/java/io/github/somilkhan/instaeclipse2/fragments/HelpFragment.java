package io.github.somilkhan.instaeclipse2.fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import io.github.somilkhan.instaeclipse2.MainActivity;
import io.github.somilkhan.instaeclipse2.R;
import io.github.somilkhan.instaeclipse2.ui.glass.GlassDialogs;
import io.github.somilkhan.instaeclipse2.ui.kit.Row;
import io.github.somilkhan.instaeclipse2.ui.kit.RowGroup;
import io.github.somilkhan.instaeclipse2.ui.kit.TabPage;
import io.github.somilkhan.instaeclipse2.ui.kit.Ui;
import io.github.somilkhan.instaeclipse2.ui.screens.AboutActivity;
import io.github.somilkhan.instaeclipse2.ui.screens.SupportActivity;
import io.github.somilkhan.instaeclipse2.ui.screens.DefaultLinksActivity;
import io.github.somilkhan.instaeclipse2.utils.core.RepoLinks;
import io.github.somilkhan.instaeclipse2.utils.patcher.PatcherActivity;

/** Answers to the usual problems, how to set things up, and where to ask. */
public class HelpFragment extends Fragment {


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        Context ctx = requireContext();
        TabPage page = new TabPage(ctx, getString(R.string.help));

        // How the menu inside Instagram opens: the Search tab is held (see UIHookManager.applySearchHook).
        Ui.section(page.screen, null).addView(new Row(ctx).icon(R.drawable.m3_menu).title(R.string.qa_menu_title)
                .support(R.string.qa_menu_sub));

        RowGroup wrong = Ui.section(page.screen, getString(R.string.help_wrong));
        question(wrong, R.string.help_crash, R.string.help_crash_body, R.string.help_open_logs, this::openLogs, true);
        question(wrong, R.string.help_not_loading, R.string.help_not_loading_body, R.string.patch_title,
                () -> open(PatcherActivity.class));
        question(wrong, R.string.help_one, R.string.help_one_body, 0, null);
        question(wrong, R.string.help_text, R.string.help_text_body, 0, null);
        question(wrong, R.string.help_stuck, R.string.help_stuck_body, R.string.help_telegram,
                () -> Ui.openUrl(ctx, RepoLinks.TELEGRAM_URL), true);

        RowGroup setup = Ui.section(page.screen, getString(R.string.help_setup));
        setup.addView(new Row(ctx).icon(R.drawable.m3_help).title(R.string.help_vector)
                .support(R.string.help_vector_sub).opens(() -> io.github.somilkhan.instaeclipse2.ui.screens.SetupActivity.showRootSteps(ctx)));
        setup.addView(new Row(ctx).icon(R.drawable.m3_lock).title(R.string.help_patch)
                .support(R.string.help_patch_sub).opens(() -> open(PatcherActivity.class)));
        setup.addView(new Row(ctx).icon(R.drawable.m3_link).title(R.string.links_title)
                .support(R.string.help_links_sub).opens(() -> open(DefaultLinksActivity.class)));
        setup.addView(new Row(ctx).icon(R.drawable.m3_tune).title(R.string.help_dev)
                .support(R.string.help_dev_sub)
                .opens(() -> answer(R.string.help_dev, R.string.help_dev_body, 0, null)));

        RowGroup community = Ui.section(page.screen, getString(R.string.help_community_label));
        community.addView(new Row(ctx).icon(R.drawable.ic_telegram_logo).title(R.string.help_telegram)
                .opens(() -> Ui.openUrl(ctx, RepoLinks.TELEGRAM_URL)));
        if (RepoLinks.hasDiscord()) {
            community.addView(new Row(ctx).icon(R.drawable.ic_discord_logo).title("Discord")
                    .opens(() -> Ui.openUrl(ctx, RepoLinks.DISCORD_URL)));
        } else {
            community.addView(new Row(ctx).icon(R.drawable.ic_discord_logo).title("Discord").support(R.string.discord_soon));
        }
        community.addView(new Row(ctx).icon(R.drawable.m3_warn).title(R.string.help_report)
                .opens(() -> Ui.openUrl(ctx, RepoLinks.reportUrl())));
        community.addView(new Row(ctx).icon(R.drawable.ic_ui_heart).title(R.string.about_support)
                .support(R.string.about_support_sub).opens(() -> open(SupportActivity.class)));
        community.addView(new Row(ctx).icon(R.drawable.m3_info).title(R.string.help_about_credits)
                .opens(() -> open(AboutActivity.class)));
        return page.root;
    }

    /** A link row when there is an address, else a greyed "Coming soon" row that does nothing. */
    private Row linkRow(Context ctx, int icon, CharSequence title, String url) {
        Row row = new Row(ctx).icon(icon).title(title);
        if (url.isEmpty()) {
            row.support(R.string.link_soon).setEnabled(false);
        } else {
            row.opens(() -> Ui.openUrl(ctx, url));
        }
        return row;
    }

    private void question(RowGroup group, @StringRes int question, @StringRes int answer,
                          @StringRes int action, @Nullable Runnable run) {
        question(group, question, answer, action, run, false);
    }

    /** @param sendLog the answer also offers to send the log, as Home's Send log row does */
    private void question(RowGroup group, @StringRes int question, @StringRes int answer,
                          @StringRes int action, @Nullable Runnable run, boolean sendLog) {
        group.addView(new Row(requireContext()).title(question)
                .opens(() -> answer(question, answer, action, run, sendLog)));
    }

    private void answer(@StringRes int title, @StringRes int body, @StringRes int action, @Nullable Runnable run) {
        answer(title, body, action, run, false);
    }

    private void answer(@StringRes int title, @StringRes int body, @StringRes int action, @Nullable Runnable run,
                        boolean sendLog) {
        MaterialAlertDialogBuilder b = GlassDialogs.builder(requireContext()).setTitle(title).setMessage(body)
                .setPositiveButton(android.R.string.ok, null);
        if (run != null) b.setNeutralButton(action, (d, w) -> run.run());
        if (sendLog) b.setNegativeButton(R.string.home_send_log, (d, w) -> {
            if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).sendLog();
        });
        b.show();
    }

    private void open(Class<?> screen) {
        startActivity(new Intent(requireContext(), screen));
    }

    private void openLogs() {
        if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).selectTab(R.id.nav_logs);
    }
}
