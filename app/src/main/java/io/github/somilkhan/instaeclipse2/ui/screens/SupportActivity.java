package io.github.somilkhan.instaeclipse2.ui.screens;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;

import io.github.somilkhan.instaeclipse2.R;
import io.github.somilkhan.instaeclipse2.ui.kit.RowGroup;
import io.github.somilkhan.instaeclipse2.ui.kit.SubScreenActivity;
import io.github.somilkhan.instaeclipse2.ui.kit.Ui;
import io.github.somilkhan.instaeclipse2.utils.core.RepoLinks;

/** The support page and the way to the names of people who tipped. */
public final class SupportActivity extends SubScreenActivity {

    @NonNull @Override protected CharSequence title() { return getString(R.string.about_support); }

    @Override
    protected void build(@NonNull LinearLayout screen, @Nullable Bundle state) {
        RowGroup group = Ui.section(screen, null);
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        int pad = Ui.dp(this, 16);
        card.setPadding(pad, pad, pad, pad);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_ui_heart);
        logo.setImageTintList(android.content.res.ColorStateList.valueOf(
                io.github.somilkhan.instaeclipse2.ui.glass.Appearance.color(this,
                        com.google.android.material.R.attr.colorOnSurfaceVariant)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48));
        lp.setMarginEnd(pad);
        card.addView(logo, lp);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(Ui.text(this, R.style.TextAppearance_IE_M3_Status, getString(R.string.about_support)), Ui.matchWrap());
        texts.addView(Ui.text(this, R.style.TextAppearance_IE_M3_Support, getString(R.string.about_support_sub)), Ui.matchWrap());
        card.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        group.addView(card, Ui.matchWrap());

        Ui.mainAction(screen, getString(R.string.supporters_open), () -> Ui.openUrl(this, RepoLinks.SUPPORT_URL));
        MaterialButton names = Ui.button(this, getString(R.string.supporters_title), false,
                () -> startActivity(new Intent(this, SupportersActivity.class)));
        names.setMinHeight(Ui.dp(this, 56));
        LinearLayout.LayoutParams nlp = Ui.matchWrap();
        nlp.topMargin = Ui.dp(this, 8);
        screen.addView(names, nlp);
    }
}
