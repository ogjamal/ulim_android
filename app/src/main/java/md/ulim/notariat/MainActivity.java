package md.ulim.notariat;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;
import java.util.ArrayList;

public class MainActivity extends Screen implements View.OnClickListener, AdapterView.OnItemClickListener, CompoundButton.OnCheckedChangeListener {
    public EditText search;
    public Switch pending;
    public TextView headline;
    public TextView summary;
    public ListView list;
    public ArrayList<String> recordIds;
    public Button add;
    public Button filter;
    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) { kind = state.getString("kind"); }
        setTitle("Birou notarial");
        headline = label(plural(), 26);
        search = input("Caută după nume, serviciu sau dată", 1, 101);
        filter = button("Aplică filtrul", this);
        pending = new Switch(this);
        pending.setId(102);
        pending.setText("Doar operații în lucru");
        panel.addView(pending);
        summary = label("", 15);
        add = button("Adaugă", this);
        list = new ListView(this);
        panel.addView(list);
        list.setOnItemClickListener(this);
        pending.setOnCheckedChangeListener(this);
    }
    @Override
    public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("kind",kind);
    }
    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }
    @Override
    public void onRestoreInstanceState(Bundle state) {
        super.onRestoreInstanceState(state);
        refresh();
    }
    @Override
    public void onCheckedChanged(CompoundButton view, boolean checked) {
        refresh();
    }
    public void refresh() {
        headline.setText(plural());
        pending.setVisibility(8);
        if (kind.equals("operations")) { pending.setVisibility(0); }
        String query = norm(search.getText().toString().trim());
        Cursor rows = db.rows(kind);
        ArrayList<String> names = new ArrayList<>();
        recordIds = new ArrayList<>();
        long total = 0;
        while (rows.moveToNext()) {
            String name = rows.getString(1);
            String detail = rows.getString(2);
            boolean show = true;
            int cents = 0;
            if (kind.equals("operations")) {
                cents = rows.getInt(4);
                String status = "În lucru";
                if (rows.getInt(5) == 1) {
                    status = "Finalizată";
                    if (pending.isChecked()) { show = false; }
                }
                detail = detail + "  ·  " + rows.getString(3) + "\n" + status + "  ·  " + db.money(cents) + " MDL";
            }
            if (show && norm(name + " " + detail).contains(query)) {
                names.add(name + "\n" + detail);
                recordIds.add(rows.getString(0));
                total = total + cents;
            }
        }
        rows.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.registry_row, names);
        list.setAdapter(adapter);
        String info = String.valueOf(names.size()) + " înregistrări";
        if (kind.equals("operations")) { info = info + "   ·   Total " + totalMoney(total) + " MDL"; }
        if (names.size() == 0) { info = "Nicio înregistrare pentru selecția curentă."; }
        summary.setText(info);
    }
    public String totalMoney(long cents) {
        long whole = cents / 100;
        int rest = (int) (cents % 100);
        String suffix = String.valueOf(rest);
        if (rest < 10) { suffix = "0" + suffix; }
        return String.valueOf(whole) + "," + suffix;
    }
    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long rowId) {
        int selectedId = Integer.parseInt(recordIds.get(position).toString());
        open("DetailActivity", selectedId, 2);
    }
    @Override
    public void onClick(View view) {
        if (view == add) { open("EditorActivity", 0, 1); }
        else { refresh(); }
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add("Operații notariale");
        menu.add("Clienți");
        menu.add("Servicii");
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        String title = item.getTitle().toString();
        kind = "operations";
        if (title.equals("Clienți")) { kind = "clients"; }
        if (title.equals("Servicii")) { kind = "services"; }
        search.setText("");
        pending.setChecked(false);
        refresh();
        return true;
    }
    @Override
    public void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result == -1 && data != null) {
            String action = data.getStringExtra("action");
            int saved = data.getIntExtra("id",0);
            search.setText("");
            pending.setChecked(false);
            notifyUser(action + " · nr. " + saved);
            refresh();
        }
    }
}
