package md.ulim.notariat;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

public class Screen extends Activity {
    public RegistryDb db;
    public LinearLayout root;
    public LinearLayout panel;
    public String kind;
    public int id;
    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        db = new RegistryDb(this);
        kind = getIntent().getStringExtra("kind");
        if (kind == null) { kind = "operations"; }
        id = getIntent().getIntExtra("id", 0);
        setContentView(R.layout.screen);
        root = (LinearLayout) findViewById(R.id.content);
        panel = root;
    }
    @Override
    public void onDestroy() {
        db.close();
        super.onDestroy();
    }
    public void scroll() {
        ScrollView area = new ScrollView(this);
        root.addView(area);
        panel = new LinearLayout(this);
        panel.setOrientation(1);
        area.addView(panel);
    }
    public String plural() {
        if (kind.equals("clients")) { return "Clienți"; }
        if (kind.equals("services")) { return "Servicii"; }
        return "Operații notariale";
    }
    public String singular() {
        if (kind.equals("clients")) { return "Client"; }
        if (kind.equals("services")) { return "Serviciu"; }
        return "Operație";
    }
    public TextView label(String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(Color.parseColor("#183D40"));
        view.setTextSize(size);
        panel.addView(view);
        return view;
    }
    public Button button(String text, View.OnClickListener listener) {
        Button view = new Button(this);
        view.setText(text);
        view.setOnClickListener(listener);
        panel.addView(view);
        return view;
    }
    public EditText input(String title, int inputType, int controlId) {
        TextView caption = label(title, 14);
        EditText view = new EditText(this);
        view.setId(controlId);
        caption.setLabelFor(controlId);
        view.setInputType(inputType);
        view.setSingleLine(true);
        panel.addView(view);
        return view;
    }
    public void notifyUser(String text) {
        Toast.makeText(this, text, 0).show();
    }
    public void open(String target, int recordId, int request) {
        Intent intent = new Intent();
        intent.setClassName(this, getPackageName() + "." + target);
        intent.putExtra("id", recordId);
        intent.putExtra("kind", kind);
        startActivityForResult(intent, request);
    }
    public void respond(String action, int recordId) {
        Intent result = new Intent();
        result.putExtra("action", action);
        result.putExtra("id", recordId);
        result.putExtra("kind", kind);
        setResult(-1, result);
        finish();
    }
    public String norm(String text) {
        String s = text.toLowerCase(Locale.getDefault());
        return s.replace("ă","a").replace("â","a").replace("î","i").replace("ș","s").replace("ş","s").replace("ț","t").replace("ţ","t");
    }
}
