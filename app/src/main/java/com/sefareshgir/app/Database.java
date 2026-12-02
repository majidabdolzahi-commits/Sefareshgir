package com.sefareshgir.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Database layer for SefareshYar.
 * Version 2 uses additive migrations only: existing customers, products,
 * orders, payments and order items are preserved.
 */
public class Database extends SQLiteOpenHelper {

    private static final String DB_NAME = "sefareshgir.db";
    private static final int DB_VERSION = 2;

    public Database(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createCoreTables(db);
        seedCategories(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Never drop or recreate existing business tables here.
        createCoreTables(db);
        ensureColumn(db, "customers", "last_name", "TEXT DEFAULT ''");
        ensureColumn(db, "customers", "store_name", "TEXT DEFAULT ''");
        ensureColumn(db, "customers", "description", "TEXT DEFAULT ''");
        ensureColumn(db, "customers", "created_at", "TEXT DEFAULT ''");
        ensureColumn(db, "customers", "is_active", "INTEGER DEFAULT 1");

        ensureColumn(db, "products", "description", "TEXT DEFAULT ''");
        ensureColumn(db, "products", "barcode", "TEXT DEFAULT ''");
        ensureColumn(db, "products", "is_active", "INTEGER DEFAULT 1");

        ensureColumn(db, "orders", "subtotal", "INTEGER DEFAULT 0");
        ensureColumn(db, "orders", "discount", "INTEGER DEFAULT 0");
        ensureColumn(db, "orders", "discount_type", "TEXT DEFAULT 'amount'");
        ensureColumn(db, "orders", "visitor_name", "TEXT DEFAULT ''");

        ensureColumn(db, "order_items", "unit_type", "TEXT DEFAULT 'عدد'");
        ensureColumn(db, "order_items", "discount", "INTEGER DEFAULT 0");

        seedCategories(db);
        createIndexes(db);
    }

    private void createCoreTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "category TEXT," +
                "unit TEXT DEFAULT 'عدد'," +
                "per_carton INTEGER DEFAULT 1," +
                "buy_price INTEGER DEFAULT 0," +
                "piece_price INTEGER DEFAULT 0," +
                "carton_price INTEGER DEFAULT 0," +
                "stock_pieces INTEGER DEFAULT 0," +
                "photo TEXT," +
                "description TEXT DEFAULT ''," +
                "barcode TEXT DEFAULT ''," +
                "is_active INTEGER DEFAULT 1)");

        db.execSQL("CREATE TABLE IF NOT EXISTS customers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "phone TEXT," +
                "address TEXT," +
                "last_name TEXT DEFAULT ''," +
                "store_name TEXT DEFAULT ''," +
                "description TEXT DEFAULT ''," +
                "created_at TEXT DEFAULT ''," +
                "is_active INTEGER DEFAULT 1)");

        db.execSQL("CREATE TABLE IF NOT EXISTS orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "customer_id INTEGER," +
                "customer_name TEXT," +
                "created_at TEXT," +
                "total INTEGER DEFAULT 0," +
                "paid INTEGER DEFAULT 0," +
                "profit INTEGER DEFAULT 0," +
                "note TEXT," +
                "subtotal INTEGER DEFAULT 0," +
                "discount INTEGER DEFAULT 0," +
                "discount_type TEXT DEFAULT 'amount'," +
                "visitor_name TEXT DEFAULT '')");

        db.execSQL("CREATE TABLE IF NOT EXISTS order_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "order_id INTEGER," +
                "product_id INTEGER," +
                "product_name TEXT," +
                "quantity_pieces INTEGER," +
                "unit_price INTEGER," +
                "buy_price INTEGER," +
                "line_total INTEGER," +
                "unit_type TEXT DEFAULT 'عدد'," +
                "discount INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE IF NOT EXISTS payments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "order_id INTEGER," +
                "amount INTEGER," +
                "created_at TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS settings (" +
                "key TEXT PRIMARY KEY," +
                "value TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL UNIQUE," +
                "sort_order INTEGER DEFAULT 0," +
                "created_at TEXT DEFAULT '')");

        db.execSQL("CREATE TABLE IF NOT EXISTS visits (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "customer_id INTEGER NOT NULL," +
                "visited_at TEXT NOT NULL," +
                "result TEXT DEFAULT ''," +
                "note TEXT DEFAULT ''," +
                "has_order INTEGER DEFAULT 0)");

        db.execSQL("INSERT OR IGNORE INTO settings(key,value) VALUES " +
                "('store_name','فروشگاه من'),('store_phone','')");
        createIndexes(db);
    }

    private void createIndexes(SQLiteDatabase db) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_products_name ON products(name)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_customers_name ON customers(name)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_orders_date ON orders(created_at)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_orders_customer ON orders(customer_id)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_items_order ON order_items(order_id)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_visits_customer ON visits(customer_id)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_visits_date ON visits(visited_at)");
    }

    private void ensureColumn(SQLiteDatabase db, String table, String column, String definition) {
        Cursor cursor = null;
        boolean exists = false;
        try {
            cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null);
            int nameIndex = cursor.getColumnIndex("name");
            while (cursor.moveToNext()) {
                if (nameIndex >= 0 && column.equalsIgnoreCase(cursor.getString(nameIndex))) {
                    exists = true;
                    break;
                }
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        if (!exists) {
            db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }

    private void seedCategories(SQLiteDatabase db) {
        String[] names = {"مواد غذایی", "تنقلات", "نوشیدنی", "لبنیات", "کنسرو", "شوینده", "بهداشتی", "عمومی"};
        for (int i = 0; i < names.length; i++) {
            ContentValues values = new ContentValues();
            values.put("name", names[i]);
            values.put("sort_order", i);
            values.put("created_at", currentDate());
            db.insertWithOnConflict("categories", null, values, SQLiteDatabase.CONFLICT_IGNORE);
        }
    }

    private String currentDate() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
    }

    // -------------------- Products --------------------

    public long addProduct(String name, String category, int perCarton,
                           long buyPrice, long piecePrice, long cartonPrice, int stock) {
        return addProduct(name, category, perCarton, buyPrice, piecePrice,
                cartonPrice, stock, "", "", "");
    }

    public long addProduct(String name, String category, int perCarton,
                           long buyPrice, long piecePrice, long cartonPrice,
                           int stock, String photo, String description, String barcode) {
        if (name == null || name.trim().isEmpty() || perCarton <= 0 || stock < 0 ||
                buyPrice < 0 || piecePrice < 0 || cartonPrice < 0) return -1;
        ContentValues values = new ContentValues();
        values.put("name", name.trim());
        values.put("category", category == null || category.trim().isEmpty() ? "عمومی" : category.trim());
        values.put("per_carton", perCarton);
        values.put("buy_price", buyPrice);
        values.put("piece_price", piecePrice);
        values.put("carton_price", cartonPrice);
        values.put("stock_pieces", stock);
        values.put("photo", photo == null ? "" : photo);
        values.put("description", description == null ? "" : description);
        values.put("barcode", barcode == null ? "" : barcode);
        values.put("is_active", 1);
        return getWritableDatabase().insert("products", null, values);
    }

    public boolean updateProduct(long id, String name, String category, int perCarton,
                                 long buyPrice, long piecePrice, long cartonPrice,
                                 int stock, String photo, String description, String barcode) {
        if (id <= 0 || name == null || name.trim().isEmpty() || perCarton <= 0 || stock < 0 ||
                buyPrice < 0 || piecePrice < 0 || cartonPrice < 0) return false;
        ContentValues values = new ContentValues();
        values.put("name", name.trim());
        values.put("category", category == null ? "عمومی" : category.trim());
        values.put("per_carton", perCarton);
        values.put("buy_price", buyPrice);
        values.put("piece_price", piecePrice);
        values.put("carton_price", cartonPrice);
        values.put("stock_pieces", stock);
        values.put("photo", photo == null ? "" : photo);
        values.put("description", description == null ? "" : description);
        values.put("barcode", barcode == null ? "" : barcode);
        return getWritableDatabase().update("products", values, "id=? AND is_active=1",
                new String[]{String.valueOf(id)}) == 1;
    }

    public boolean updateProductPhoto(long id, String photo) {
        ContentValues values = new ContentValues();
        values.put("photo", photo == null ? "" : photo);
        return getWritableDatabase().update("products", values, "id=?",
                new String[]{String.valueOf(id)}) == 1;
    }

    public boolean deleteProduct(long id) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("is_active", 0);
        return db.update("products", values, "id=?", new String[]{String.valueOf(id)}) == 1;
    }

    public Cursor products() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM products WHERE is_active=1 ORDER BY name COLLATE NOCASE", null);
    }

    public Cursor searchProducts(String query) {
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        return getReadableDatabase().rawQuery(
                "SELECT * FROM products WHERE is_active=1 AND (name LIKE ? OR category LIKE ? OR barcode LIKE ?) ORDER BY name",
                new String[]{q, q, q});
    }

    // -------------------- Customers --------------------

    public long addCustomer(String name, String phone) {
        return addCustomer(name, "", "", phone, "", "");
    }

    public long addCustomer(String name, String lastName, String storeName,
                            String phone, String address, String description) {
        if (name == null || name.trim().isEmpty()) return -1;
        ContentValues values = new ContentValues();
        values.put("name", name.trim());
        values.put("last_name", lastName == null ? "" : lastName.trim());
        values.put("store_name", storeName == null ? "" : storeName.trim());
        values.put("phone", phone == null ? "" : phone.trim());
        values.put("address", address == null ? "" : address.trim());
        values.put("description", description == null ? "" : description.trim());
        values.put("created_at", currentDate());
        values.put("is_active", 1);
        return getWritableDatabase().insert("customers", null, values);
    }

    public boolean updateCustomer(long id, String name, String lastName, String storeName,
                                  String phone, String address, String description) {
        if (id <= 0 || name == null || name.trim().isEmpty()) return false;
        ContentValues values = new ContentValues();
        values.put("name", name.trim());
        values.put("last_name", lastName == null ? "" : lastName.trim());
        values.put("store_name", storeName == null ? "" : storeName.trim());
        values.put("phone", phone == null ? "" : phone.trim());
        values.put("address", address == null ? "" : address.trim());
        values.put("description", description == null ? "" : description.trim());
        return getWritableDatabase().update("customers", values, "id=? AND is_active=1",
                new String[]{String.valueOf(id)}) == 1;
    }

    public boolean deleteCustomer(long id) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM orders WHERE customer_id=?",
                new String[]{String.valueOf(id)});
        boolean hasOrders;
        try { hasOrders = c.moveToFirst() && c.getLong(0) > 0; }
        finally { c.close(); }
        if (!hasOrders) {
            return db.delete("customers", "id=?", new String[]{String.valueOf(id)}) == 1;
        }
        ContentValues values = new ContentValues();
        values.put("is_active", 0);
        return db.update("customers", values, "id=?", new String[]{String.valueOf(id)}) == 1;
    }

    public Cursor customers() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM customers WHERE is_active=1 ORDER BY name COLLATE NOCASE", null);
    }

    public Cursor searchCustomers(String query) {
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        return getReadableDatabase().rawQuery(
                "SELECT * FROM customers WHERE is_active=1 AND " +
                        "(name LIKE ? OR last_name LIKE ? OR store_name LIKE ? OR phone LIKE ? OR address LIKE ?) ORDER BY name",
                new String[]{q, q, q, q, q});
    }

    public Cursor customerOrders(long customerId) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM orders WHERE customer_id=? ORDER BY id DESC",
                new String[]{String.valueOf(customerId)});
    }

    // -------------------- Categories --------------------

    public long addCategory(String name) {
        if (name == null || name.trim().isEmpty()) return -1;
        ContentValues values = new ContentValues();
        values.put("name", name.trim());
        values.put("created_at", currentDate());
        return getWritableDatabase().insertWithOnConflict(
                "categories", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public boolean renameCategory(long id, String newName) {
        if (id <= 0 || newName == null || newName.trim().isEmpty()) return false;
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.query("categories", new String[]{"name"}, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        String oldName = null;
        try { if (c.moveToFirst()) oldName = c.getString(0); }
        finally { c.close(); }
        if (oldName == null) return false;
        db.beginTransaction();
        try {
            ContentValues category = new ContentValues();
            category.put("name", newName.trim());
            if (db.update("categories", category, "id=?", new String[]{String.valueOf(id)}) != 1) return false;
            ContentValues product = new ContentValues();
            product.put("category", newName.trim());
            db.update("products", product, "category=?", new String[]{oldName});
            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) { return false; }
        finally { db.endTransaction(); }
    }

    public boolean deleteCategory(long id) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.query("categories", new String[]{"name"}, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        String name = null;
        try { if (c.moveToFirst()) name = c.getString(0); }
        finally { c.close(); }
        if (name == null) return false;
        ContentValues product = new ContentValues();
        product.put("category", "عمومی");
        db.update("products", product, "category=?", new String[]{name});
        return db.delete("categories", "id=?", new String[]{String.valueOf(id)}) == 1;
    }

    public Cursor categories() {
        return getReadableDatabase().rawQuery("SELECT * FROM categories ORDER BY sort_order, name", null);
    }

    // -------------------- Orders and payments --------------------

    public Cursor orders() {
        return getReadableDatabase().rawQuery("SELECT * FROM orders ORDER BY id DESC", null);
    }

    public long createOrder(long customerId, List<CartLine> items, long paid) {
        return createOrder(customerId, items, paid, 0, "", "");
    }

    public long createOrder(long customerId, List<CartLine> items, long paid,
                            long discount, String note, String visitorName) {
        if (items == null || items.isEmpty() || paid < 0 || discount < 0) return -1;
        long subtotal = 0;
        long cost = 0;
        for (CartLine item : items) {
            if (item == null || item.qty <= 0 || item.price < 0 || item.buy < 0) return -1;
            long lineTotal = (long) item.qty * item.price;
            long lineCost = (long) item.qty * item.buy;
            if ((item.price > 0 && lineTotal / item.price != item.qty) ||
                    (item.buy > 0 && lineCost / item.buy != item.qty) ||
                    subtotal > Long.MAX_VALUE - lineTotal ||
                    cost > Long.MAX_VALUE - lineCost) return -1;
            subtotal += lineTotal;
            cost += lineCost;
        }
        if (discount > subtotal) return -1;
        long total = subtotal - discount;
        if (paid > total) return -1;

        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            String customerName = "مشتری متفرقه";
            if (customerId > 0) {
                Cursor customer = db.query("customers", new String[]{"name", "last_name", "store_name"},
                        "id=? AND is_active=1", new String[]{String.valueOf(customerId)}, null, null, null);
                try {
                    if (!customer.moveToFirst()) return -1;
                    String first = customer.getString(0);
                    String last = customer.getString(1);
                    String store = customer.getString(2);
                    customerName = ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
                    if (customerName.isEmpty()) customerName = "مشتری";
                    if (store != null && !store.trim().isEmpty()) customerName += " - " + store.trim();
                } finally { customer.close(); }
            }

            ContentValues order = new ContentValues();
            if (customerId > 0) order.put("customer_id", customerId); else order.putNull("customer_id");
            order.put("customer_name", customerName);
            order.put("created_at", currentDate());
            order.put("subtotal", subtotal);
            order.put("discount", discount);
            order.put("discount_type" ,discount);
