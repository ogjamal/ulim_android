package md.ulim.notariat;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;

public class RegistryDb extends SQLiteOpenHelper {
    public RegistryDb(Context context) {
        super(context, "birou_notarial.db", null, 1);
    }
    @Override
    public void onConfigure(SQLiteDatabase database) {
        database.setForeignKeyConstraintsEnabled(true);
    }
    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE clients (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL CHECK(length(trim(name)) BETWEEN 2 AND 80), phone TEXT NOT NULL)");
        database.execSQL("CREATE TABLE services (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL COLLATE NOCASE UNIQUE, fee INTEGER NOT NULL CHECK(fee BETWEEN 1 AND 9999999))");
        database.execSQL("CREATE TABLE operations (id INTEGER PRIMARY KEY AUTOINCREMENT, client_id INTEGER NOT NULL REFERENCES clients(id) ON DELETE RESTRICT, service_id INTEGER NOT NULL REFERENCES services(id) ON DELETE RESTRICT, day TEXT NOT NULL, copies INTEGER NOT NULL CHECK(copies BETWEEN 1 AND 20), unit_fee INTEGER NOT NULL CHECK(unit_fee BETWEEN 1 AND 9999999), urgent INTEGER NOT NULL CHECK(urgent IN (0,1)), archive INTEGER NOT NULL CHECK(archive IN (0,1)), done INTEGER NOT NULL CHECK(done IN (0,1)))");
        database.execSQL("CREATE INDEX by_client ON operations(client_id)");
        database.execSQL("CREATE INDEX by_service ON operations(service_id)");
        database.execSQL("CREATE VIEW ledger AS SELECT o.*, c.name AS client, s.name AS service, (o.unit_fee * o.copies + 5000 * o.urgent + 2000 * o.archive) AS total FROM operations o JOIN clients c ON c.id=o.client_id JOIN services s ON s.id=o.service_id");
        database.execSQL("INSERT INTO clients(name,phone) VALUES ('Ana Munteanu','060000001'),('Victor Rusu','060000002')");
        database.execSQL("INSERT INTO services(name,fee) VALUES ('Procură',18000),('Legalizare de copie',3500)");
        database.execSQL("INSERT INTO operations(client_id,service_id,day,copies,unit_fee,urgent,archive,done) VALUES (1,1,'2026-12-08',1,18000,1,0,0),(2,2,'2026-12-07',2,3500,0,1,1)");
    }
    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        // Schema inițială are versiunea 1.
    }
    public String money(int cents) {
        int rest = cents % 100;
        String suffix = String.valueOf(rest);
        if (rest < 10) { suffix = "0" + suffix; }
        return String.valueOf(cents / 100) + "," + suffix;
    }
    public int number(String sql) {
        Cursor result = getWritableDatabase().rawQuery(sql, null);
        int value = 0;
        if (result.moveToFirst()) { value = result.getInt(0); }
        result.close();
        return value;
    }
    public Cursor rows(String kind) {
        String sql = "SELECT id, name, phone FROM clients ORDER BY name COLLATE NOCASE, id";
        if (kind.equals("services")) { sql = "SELECT id, name, printf('%.2f MDL',fee / 100.0) FROM services ORDER BY name COLLATE NOCASE, id"; }
        if (kind.equals("operations")) { sql = "SELECT id, client, service, day, total, done FROM ledger ORDER BY day DESC, id DESC"; }
        return getWritableDatabase().rawQuery(sql, null);
    }
    public String table(String kind) {
        if (kind.equals("clients")) { return "clients"; }
        if (kind.equals("services")) { return "services"; }
        return "operations";
    }
    public Cursor record(String kind, int id) {
        String base = "SELECT id, name, phone FROM clients";
        if (kind.equals("services")) { base = "SELECT id, name, fee FROM services"; }
        if (kind.equals("operations")) { base = "SELECT id, client_id, service_id, day, copies, unit_fee, urgent, archive, done, client, service, total FROM ledger"; }
        return getWritableDatabase().rawQuery(base + " WHERE id=" + id, null);
    }
    public boolean inUse(String kind, int id) {
        if (kind.equals("operations")) { return false; }
        String column = "client_id";
        if (kind.equals("services")) { column = "service_id"; }
        return number("SELECT COUNT(*) FROM operations WHERE " + column + "=" + id) > 0;
    }
    public boolean remove(String kind, int id) {
        if (inUse(kind, id)) { return false; }
        SQLiteStatement statement = getWritableDatabase().compileStatement("DELETE FROM " + table(kind) + " WHERE id=?");
        statement.bindLong(1, id);
        int changed = statement.executeUpdateDelete();
        statement.close();
        return changed == 1;
    }
    public int saveContact(String kind, int id, String name, String value) {
        String col = "phone";
        if (kind.equals("services")) { col = "fee"; }
        String sql = "INSERT OR IGNORE INTO " + table(kind) + "(name," + col + ") VALUES (?,?)";
        if (id > 0) { sql = "UPDATE OR IGNORE " + table(kind) + " SET name=?, " + col + "=? WHERE id=" + id; }
        SQLiteStatement st = getWritableDatabase().compileStatement(sql);
        st.bindString(1, name);
        st.bindString(2, value);
        return apply(st, id);
    }
    public int saveOperation(int id, int client, int service, String day, int copies, int unit, int urgent, int archive, int done) {
        String sql = "INSERT INTO operations(client_id,service_id,day,copies,unit_fee,urgent,archive,done) VALUES (?,?,?,?,?,?,?,?)";
        if (id > 0) { sql = "UPDATE operations SET client_id=?,service_id=?,day=?,copies=?,unit_fee=?,urgent=?,archive=?,done=? WHERE id=" + id; }
        SQLiteStatement st = getWritableDatabase().compileStatement(sql);
        st.bindLong(1, client);
        st.bindLong(2, service);
        st.bindString(3, day);
        st.bindLong(4, copies);
        st.bindLong(5, unit);
        st.bindLong(6, urgent);
        st.bindLong(7, archive);
        st.bindLong(8, done);
        return apply(st, id);
    }
    public int apply(SQLiteStatement st, int id) {
        int saved = id;
        if (id == 0) { saved = (int) st.executeInsert(); }
        else { if (st.executeUpdateDelete() != 1) { saved = -1; } }
        st.close();
        return saved;
    }
}
