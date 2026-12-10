package md.ulim.notariat;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

public class DetailActivity extends Screen implements View.OnClickListener, DialogInterface.OnClickListener {
    public Button edit;
    public Button remove;
    public WebView sheet;
    public ImageView statusImage;
    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        setTitle("Fișă · " + singular());
        statusImage = new ImageView(this);
        // Pictograma arată starea curentă sau tipul fișei.
        panel.addView(statusImage);
        edit = button("Modifică",this);
        remove = button("Șterge",this);
        sheet = new WebView(this);
        sheet.setLayoutParams(new LinearLayout.LayoutParams(-1,-1));
        panel.addView(sheet);
    }
    public String field(String key, String value) {
        return "<div class='line'><dt>" + TextUtils.htmlEncode(key) + "</dt><dd>" + TextUtils.htmlEncode(value) + "</dd></div>";
    }
    public String page(String category, String title, String lines, String footer) {
        return "<!doctype html><html lang='ro'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><link rel='stylesheet' href='fisa.css'></head><body><main><header>" + TextUtils.htmlEncode(category) + " / " + id + "</header><h1>" + TextUtils.htmlEncode(title) + "</h1><dl>" + lines + "</dl><footer>" + footer + "</footer></main></body></html>";
    }
    @Override
    public void onResume() {
        super.onResume();
        Cursor row = db.record(kind,id);
        if (!row.moveToFirst()) { row.close(); finish(); return; }
        String title = row.getString(1);
        String icon = "ic_menu_myplaces";
        String iconText = "Fișă de client";
        String lines = "";
        String footer = "";
        if (kind.equals("operations")) {
            title = row.getString(10);
            icon = "ic_menu_recent_history";
            iconText = "Operație în lucru";
            String status = "În lucru";
            if (row.getInt(8) == 1) { status = "Finalizată"; icon = "checkbox_on_background"; iconText = "Operație finalizată"; }
            lines = field("Client",row.getString(9)) + field("Data",row.getString(3)) + field("Stare",status);
            lines = lines + field("Exemplare",row.getString(4)) + field("Tarif unitar",db.money(row.getInt(5)) + " MDL");
            if (row.getInt(6) == 1) { lines = lines + field("Regim urgent","+50,00 MDL"); }
            if (row.getInt(7) == 1) { lines = lines + field("Arhivare","+20,00 MDL"); }
            footer = "<span>Total operație</span><strong>" + db.money(row.getInt(11)) + " MDL</strong>";
        } else {
            if (kind.equals("services")) {
                icon = "ic_menu_agenda";
                iconText = "Fișă de serviciu";
                lines = field("Tarif de catalog",db.money(row.getInt(2)) + " MDL");
                int uses = db.number("SELECT COUNT(*) FROM operations WHERE service_id=" + id);
                footer = "<span>Operații asociate</span><strong>" + uses + "</strong>";
            } else {
                lines = field("Telefon",row.getString(2));
                int count = db.number("SELECT COUNT(*) FROM operations WHERE client_id=" + id);
                footer = "<span>Operații asociate</span><strong>" + count + "</strong>";
            }
        }
        row.close();
        statusImage.setImageResource(getResources().getIdentifier(icon,"drawable","android"));
        statusImage.setContentDescription(iconText);
        sheet.loadDataWithBaseURL("file:///android_asset/",page(singular(),title,lines,footer),"text/html","UTF-8",null);
    }
    @Override
    public void onClick(View view) {
        if (view == edit) { open("EditorActivity",id,3); return; }
        if (db.inUse(kind,id)) {
            notifyUser("Înregistrarea este folosită într-o operație. Modifică sau șterge mai întâi operația asociată.");
            return;
        }
        AlertDialog.Builder prompt = new AlertDialog.Builder(this);
        prompt.setTitle("Ștergi înregistrarea?");
        prompt.setMessage(singular() + " · nr. " + id + ". Ștergerea este definitivă.");
        prompt.setNegativeButton("Renunță",null);
        prompt.setPositiveButton("Șterge",this);
        prompt.show();
    }
    @Override
    public void onClick(DialogInterface dialog, int choice) {
        if (choice == -1) {
            if (db.remove(kind,id)) { respond("Înregistrare ștearsă",id); }
            else { notifyUser("Înregistrarea nu poate fi ștearsă."); }
        }
    }
    @Override
    public void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request,result,data);
        if (result == -1 && data != null) {
            id = data.getIntExtra("id",id);
            setResult(-1,data);
            notifyUser("Fișa a fost actualizată.");
        }
    }
}
