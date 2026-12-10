package md.ulim.notariat;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Calendar;

public class EditorActivity extends Screen implements View.OnClickListener, DatePickerDialog.OnDateSetListener {
    public EditText name;
    public EditText value;
    public Spinner clients;
    public Spinner services;
    public ArrayList<String> clientIds;
    public ArrayList<String> serviceIds;
    public EditText copies;
    public Button dateButton;
    public CheckBox urgent;
    public CheckBox archive;
    public RadioButton done;
    public RadioButton pending;
    public Button save;
    public int year;
    public int month;
    public int day;
    public int previousService;
    public int previousFee;
    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        scroll();
        String heading = "Adăugare";
        if (id > 0) { heading = "Modificare"; }
        setTitle(heading + " · " + singular());
        if (kind.equals("operations")) { buildOperation(); }
        else {
            name = input("Denumirea serviciului", 97, 201);
            if (kind.equals("clients")) {
                name.setHint("Nume și prenume");
                ((TextView)panel.getChildAt(0)).setText("Numele clientului");
                value = input("Telefon (8–15 cifre, opțional prefixul +)", 3, 202);
            } else { value = input("Tarif unitar, MDL", 8194, 202); }
        }
        if (id > 0) { populate(); }
        if (state != null && kind.equals("operations")) {
            year = state.getInt("year",year);
            month = state.getInt("month",month);
            day = state.getInt("day",day);
            dateButton.setText(date());
        }
        save = button("Salvează",this);
        if (kind.equals("operations") && (clientIds.size() == 0 || serviceIds.size() == 0)) {
            save.setEnabled(false);
            label("Adaugă mai întâi cel puțin un client și un serviciu din meniul registrului.",16);
        }
    }
    public Spinner selector(String title, String category, ArrayList<String> ids, int controlId) {
        TextView caption = label(title,14);
        Spinner spinner = new Spinner(this);
        spinner.setId(controlId);
        caption.setLabelFor(controlId);
        Cursor rows = db.rows(category);
        ArrayList<String> names = new ArrayList<>();
        while (rows.moveToNext()) {
            names.add(rows.getString(1) + " · " + rows.getString(2));
            ids.add(rows.getString(0));
        }
        rows.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,getResources().getIdentifier("simple_spinner_item","layout","android"),names);
        adapter.setDropDownViewResource(getResources().getIdentifier("simple_spinner_dropdown_item","layout","android"));
        spinner.setAdapter(adapter);
        panel.addView(spinner);
        return spinner;
    }
    public void buildOperation() {
        clientIds = new ArrayList<>();
        serviceIds = new ArrayList<>();
        clients = selector("Client","clients",clientIds,203);
        services = selector("Serviciu și tarif de catalog","services",serviceIds,204);
        Calendar now = Calendar.getInstance();
        year = now.get(1);
        month = now.get(2) + 1;
        day = now.get(5);
        label("Data operației",14);
        dateButton = button(date(),this);
        copies = input("Număr de exemplare (1–20)",2,205);
        copies.setText("1");
        label("Opțiuni suplimentare",16);
        urgent = new CheckBox(this);
        urgent.setId(206);
        urgent.setText("Regim urgent (+50,00 MDL)");
        panel.addView(urgent);
        archive = new CheckBox(this);
        archive.setId(207);
        archive.setText("Arhivare (+20,00 MDL)");
        panel.addView(archive);
        label("Starea operației",16);
        RadioGroup status = new RadioGroup(this);
        pending = new RadioButton(this);
        pending.setId(208);
        pending.setText("În lucru");
        status.addView(pending);
        done = new RadioButton(this);
        done.setId(209);
        done.setText("Finalizată");
        status.addView(done);
        status.check(208);
        panel.addView(status);
    }
    public String two(int number) {
        if (number < 10) { return "0" + number; }
        return String.valueOf(number);
    }
    public String date() {
        return String.valueOf(year) + "-" + two(month) + "-" + two(day);
    }
    public void selectId(Spinner spinner, ArrayList<String> ids, int target) {
        int i = 0;
        while (i < ids.size()) {
            if (ids.get(i).toString().equals(String.valueOf(target))) { spinner.setSelection(i); return; }
            i = i + 1;
        }
    }
    public void populate() {
        Cursor row = db.record(kind,id);
        if (row.moveToFirst()) {
            if (kind.equals("operations")) {
                selectId(clients,clientIds,row.getInt(1));
                previousService = row.getInt(2);
                previousFee = row.getInt(5);
                selectId(services,serviceIds,previousService);
                String d = row.getString(3);
                year = Integer.parseInt(d.substring(0,4));
                month = Integer.parseInt(d.substring(5,7));
                day = Integer.parseInt(d.substring(8));
                dateButton.setText(date());
                copies.setText(row.getString(4));
                urgent.setChecked(row.getInt(6) == 1);
                archive.setChecked(row.getInt(7) == 1);
                if (row.getInt(8) == 1) { done.setChecked(true); }
            } else {
                name.setText(row.getString(1));
                if (kind.equals("services")) { value.setText(db.money(row.getInt(2))); }
                else { value.setText(row.getString(2)); }
            }
        } else { notifyUser("Înregistrarea nu mai există."); finish(); }
        row.close();
    }
    @Override
    public void onDateSet(DatePicker picker, int y, int m, int d) {
        year = y;
        month = m + 1;
        day = d;
        dateButton.setText(date());
    }
    @Override
    public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("year",year);
        state.putInt("month",month);
        state.putInt("day",day);
    }
    public int flag(CompoundButton view) {
        if (view.isChecked()) { return 1; }
        return 0;
    }
    public void invalid(EditText field, String reason) {
        field.setError(reason);
        field.requestFocus();
    }
    public int saveCatalog() {
        String title = name.getText().toString().trim();
        if (title.length() < 2 || title.length() > 80) { invalid(name,"Introdu între 2 și 80 de caractere."); return 0; }
        String data = value.getText().toString().trim();
        if (kind.equals("clients")) {
            if (!data.matches("[+]?[0-9]{8,15}")) { invalid(value,"Introdu între 8 și 15 cifre. Prefixul + este opțional."); return 0; }
        } else {
            if (!data.matches("[0-9]{1,5}([.,][0-9]{1,2})?")) { invalid(value,"Tarif între 0,01 și 99 999,99 MDL, cu cel mult două zecimale."); return 0; }
            String decimal = data.replace(",",".");
            int dot = decimal.indexOf(".");
            int cents = 0;
            if (dot < 0) { cents = Integer.parseInt(decimal) * 100; }
            else {
                String fraction = decimal.substring(dot + 1);
                if (fraction.length() == 1) { fraction = fraction + "0"; }
                cents = Integer.parseInt(decimal.substring(0,dot)) * 100 + Integer.parseInt(fraction);
            }
            if (cents < 1) { invalid(value,"Tariful trebuie să fie pozitiv."); return 0; }
            data = String.valueOf(cents);
        }
        int saved = db.saveContact(kind,id,title,data);
        if (saved < 1) { invalid(name,"Verifică denumirea. Serviciile trebuie să aibă denumiri distincte."); }
        return saved;
    }
    public int saveEntry() {
        int c = clients.getSelectedItemPosition();
        int s = services.getSelectedItemPosition();
        if (c < 0 || s < 0) { notifyUser("Selectează clientul și serviciul."); return 0; }
        String qty = copies.getText().toString().trim();
        if (!qty.matches("[0-9]{1,2}")) { invalid(copies,"Introdu un număr întreg între 1 și 20."); return 0; }
        int count = Integer.parseInt(qty);
        if (count < 1 || count > 20) { invalid(copies,"Intervalul permis este 1–20."); return 0; }
        int client = Integer.parseInt(clientIds.get(c).toString());
        int service = Integer.parseInt(serviceIds.get(s).toString());
        int unit = db.number("SELECT fee FROM services WHERE id=" + service);
        if (id > 0 && service == previousService) { unit = previousFee; }
        return db.saveOperation(id,client,service,date(),count,unit,flag(urgent),flag(archive),flag(done));
    }
    @Override
    public void onClick(View view) {
        if (view == dateButton) {
            DatePickerDialog dialog = new DatePickerDialog(this,this,year,month - 1,day);
            dialog.show();
            return;
        }
        int saved = 0;
        if (kind.equals("operations")) { saved = saveEntry(); }
        else { saved = saveCatalog(); }
        if (saved > 0) { respond("Înregistrare salvată",saved); }
    }
}
