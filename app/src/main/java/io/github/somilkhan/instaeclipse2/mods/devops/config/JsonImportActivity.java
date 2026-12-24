package io.github.somilkhan.instaeclipse2.mods.devops.config;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.io.InputStream;
import java.util.Scanner;

import io.github.somilkhan.instaeclipse2.R;

public class JsonImportActivity extends Activity {

    private static final int PICK_JSON_FILE = 1234;
    static final String ACTION_IMPORT_CONFIG = "io.github.somilkhan.instaeclipse2.ACTION_IMPORT_CONFIG";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Recreated while the picker is open: its result is delivered to this instance; a second
        // chooser on top would make the user pick twice.
        if (savedInstanceState != null) return;
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, io.github.somilkhan.instaeclipse2.utils.core.FilePick.JSON_MIMES);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, getString(R.string.json_select_config)), PICK_JSON_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == PICK_JSON_FILE) {
            if (resultCode == RESULT_OK && data != null) {
                Uri uri = data.getData();
                if (uri == null) {
                    io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(this, getString(R.string.json_cancelled), Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                if (!io.github.somilkhan.instaeclipse2.utils.core.FilePick.accepts(this, uri, io.github.somilkhan.instaeclipse2.utils.core.FilePick.JSON_EXTS)) {
                    io.github.somilkhan.instaeclipse2.utils.core.FilePick.wrongFile(this, ".json");
                    finish();
                    return;
                }
                try (InputStream inputStream = getContentResolver().openInputStream(uri)) {
                    String json = io.github.somilkhan.instaeclipse2.utils.ipc.BrokerPayload.readConfig(inputStream);
                    if (json.startsWith("{") && json.endsWith("}")) {
                        String targetPackage = getIntent().getStringExtra("target_package");
                        if (targetPackage == null || targetPackage.isEmpty()) {
                            io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(this, getString(R.string.json_target_not_specified), Toast.LENGTH_LONG).show();
                        } else {
                            String action = getIntent().getStringExtra("broadcast_action");
                            if (action == null || action.isEmpty()) action = ACTION_IMPORT_CONFIG;
                            // Exported activity: whoever starts it picks these extras, and the
                            // broadcast goes out with our signature permission. Allow only an
                            // Instagram variant and the two import actions.
                            if (!io.github.somilkhan.instaeclipse2.utils.ipc.CompanionBridge.isTrustedHost(this, targetPackage)
                                    || !(ACTION_IMPORT_CONFIG.equals(action)
                                    || "io.github.somilkhan.instaeclipse2.ACTION_RESTORE_SETTINGS".equals(action))) {
                                io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(this, getString(R.string.json_target_not_specified), Toast.LENGTH_LONG).show();
                                finish();
                                return;
                            }
                            Intent broadcast = new Intent(action);
                            broadcast.setPackage(targetPackage);
                            broadcast.putExtra("json_content", json);
                            if (ACTION_IMPORT_CONFIG.equals(action)) {
                                // Success only once Instagram confirms it wrote the file; a closed
                                // Instagram never received it.
                                android.content.Context app = getApplicationContext();
                                io.github.somilkhan.instaeclipse2.utils.ipc.HostCommands.sendConfig(this, broadcast, applied ->
                                        io.github.somilkhan.instaeclipse2.utils.toast.IeToast.relayFromCompanion(app, app.getString(
                                                applied == io.github.somilkhan.instaeclipse2.utils.ipc.HostCommands.Applied.DONE ? R.string.ig_toast_config_imported
                                                        : applied == io.github.somilkhan.instaeclipse2.utils.ipc.HostCommands.Applied.FAILED ? R.string.ig_toast_config_import_failed
                                                        : R.string.qa_ig_no_answer), Toast.LENGTH_LONG));
                            } else {
                                sendBroadcast(broadcast);
                                io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(this, getString(R.string.json_sent), Toast.LENGTH_SHORT).show();
                            }
                        }
                    } else {
                        io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(this, getString(R.string.json_not_valid), Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(this, getString(R.string.qa_json_too_large), Toast.LENGTH_LONG).show();
                }
            } else {
                io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(this, getString(R.string.json_cancelled), Toast.LENGTH_SHORT).show();
            }
        }
        finish();
    }

    private String readStream(InputStream inputStream) {
        Scanner scanner = new Scanner(inputStream, "UTF-8").useDelimiter("\\A");
        return scanner.hasNext() ? scanner.next() : "";
    }
}
