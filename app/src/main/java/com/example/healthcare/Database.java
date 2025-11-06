package com.example.healthcare;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;

public class Database extends SQLiteOpenHelper {
    private static final String TAG = "DATABASE_DEBUG";
    private static final String DATABASE_NAME = "healthcare";
    private static final int DATABASE_VERSION = 1;

    // Table names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_CART = "cart";
    private static final String TABLE_ORDERPLACE = "orderplace";

    public Database(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            db.execSQL("CREATE TABLE " + TABLE_USERS + " (username TEXT PRIMARY KEY, email TEXT UNIQUE, password TEXT)");
            db.execSQL("CREATE TABLE " + TABLE_CART + " (username TEXT, product TEXT, price FLOAT, otype TEXT)");
            db.execSQL("CREATE TABLE " + TABLE_ORDERPLACE + " (username TEXT, fullname TEXT, address TEXT, contactno TEXT, pincode INT, date TEXT, time TEXT, amount FLOAT, otype TEXT)");
            Log.d(TAG, "Database tables created successfully");
        } catch (SQLException e) {
            Log.e(TAG, "Error creating database tables", e);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERPLACE);
            onCreate(db);
            Log.d(TAG, "Database upgraded successfully");
        } catch (SQLException e) {
            Log.e(TAG, "Error upgrading database", e);
        }
    }

    public boolean register(String username, String email, String password) {
        if (username == null || email == null || password == null ||
            username.trim().isEmpty() || email.trim().isEmpty() || password.trim().isEmpty()) {
            Log.e(TAG, "Registration failed: Invalid input parameters");
            return false;
        }

        SQLiteDatabase db = null;
        try {
            // First check if username or email already exists
            db = getReadableDatabase();
            Cursor cursor = db.query(TABLE_USERS, 
                new String[]{"username", "email"}, 
                "username=? OR email=?", 
                new String[]{username.trim(), email.trim()}, 
                null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                Log.e(TAG, "Registration failed: Username or email already exists");
                cursor.close();
                return false;
            }
            if (cursor != null) cursor.close();

            // Proceed with registration
            ContentValues cv = new ContentValues();
            cv.put("username", username.trim());
            cv.put("email", email.trim());
            cv.put("password", password.trim());

            db = getWritableDatabase();
            long result = db.insert(TABLE_USERS, null, cv);
            
            if (result != -1) {
                Log.d(TAG, "Registration successful for username: " + username);
                return true;
            } else {
                Log.e(TAG, "Registration failed: Database insert returned -1");
                return false;
            }
        } catch (SQLException e) {
            Log.e(TAG, "Error registering user", e);
            return false;
        } finally {
            if (db != null) db.close();
        }
    }

    public int login(String username, String password) {
        if (username == null || password == null ||
            username.trim().isEmpty() || password.trim().isEmpty()) {
            Log.e(TAG, "Login failed: Invalid input parameters");
            return 0;
        }

        SQLiteDatabase db = null;
        Cursor c = null;
        try {
            db = getReadableDatabase();
            String[] columns = {"username", "password"};
            String selection = "username=? AND password=?";
            String[] selectionArgs = {username.trim(), password.trim()};
            
            c = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
            
            int result = c.moveToFirst() ? 1 : 0;
            Log.d(TAG, "Login attempt for username: " + username + ", Result: " + (result == 1 ? "Success" : "Failed"));
            return result;
        } catch (SQLException e) {
            Log.e(TAG, "Error during login", e);
            return 0;
        } finally {
            if (c != null) c.close();
            if (db != null) db.close();
        }
    }

    public boolean addCart(String username, String product, float price, String otype) {
        if (username == null || product == null || otype == null ||
            username.trim().isEmpty() || product.trim().isEmpty() || otype.trim().isEmpty()) {
            return false;
        }

        SQLiteDatabase db = null;
        try {
            ContentValues cv = new ContentValues();
            cv.put("username", username.trim());
            cv.put("product", product.trim());
            cv.put("price", price);
            cv.put("otype", otype.trim());

            db = getWritableDatabase();
            long result = db.insert(TABLE_CART, null, cv);
            return result != -1;
        } catch (SQLException e) {
            Log.e(TAG, "Error adding to cart", e);
            return false;
        } finally {
            if (db != null) db.close();
        }
    }

    public int checkCart(String username, String product) {
        if (username == null || product == null ||
            username.trim().isEmpty() || product.trim().isEmpty()) {
            return 0;
        }

        SQLiteDatabase db = null;
        Cursor c = null;
        try {
            db = getReadableDatabase();
            c = db.rawQuery(
                    "SELECT * FROM " + TABLE_CART + " WHERE username=? AND product=?",
                    new String[]{username.trim(), product.trim()}
            );
            return c.moveToFirst() ? 1 : 0;
        } catch (SQLException e) {
            Log.e(TAG, "Error checking cart", e);
            return 0;
        } finally {
            if (c != null) c.close();
            if (db != null) db.close();
        }
    }

    public boolean removeCart(String username, String otype) {
        if (username == null || otype == null ||
            username.trim().isEmpty() || otype.trim().isEmpty()) {
            return false;
        }

        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            int result = db.delete(TABLE_CART, "username=? AND otype=?",
                    new String[]{username.trim(), otype.trim()});
            return result > 0;
        } catch (SQLException e) {
            Log.e(TAG, "Error removing from cart", e);
            return false;
        } finally {
            if (db != null) db.close();
        }
    }

    public ArrayList<String> getCartData(String username, String otype) {
        ArrayList<String> arr = new ArrayList<>();
        if (username == null || otype == null ||
            username.trim().isEmpty() || otype.trim().isEmpty()) {
            return arr;
        }

        SQLiteDatabase db = null;
        Cursor c = null;
        try {
            db = getReadableDatabase();
            c = db.rawQuery(
                    "SELECT * FROM " + TABLE_CART + " WHERE username=? AND otype=?",
                    new String[]{username.trim(), otype.trim()}
            );

            if (c.moveToFirst()) {
                do {
                    String product = c.getString(1);
                    String price = c.getString(2);
                    arr.add(product + ":" + price);
                } while (c.moveToNext());
            }
            return arr;
        } catch (SQLException e) {
            Log.e(TAG, "Error getting cart data", e);
            return arr;
        } finally {
            if (c != null) c.close();
            if (db != null) db.close();
        }
    }

    public boolean addOrder(String username, String fullname, String address, String contact,
                          int pincode, String date, String time, float price, String otype) {
        if (username == null || fullname == null || address == null || contact == null ||
            date == null || time == null || otype == null ||
            username.trim().isEmpty() || fullname.trim().isEmpty() || address.trim().isEmpty() ||
            contact.trim().isEmpty() || date.trim().isEmpty() || time.trim().isEmpty() ||
            otype.trim().isEmpty()) {
            return false;
        }

        SQLiteDatabase db = null;
        try {
            ContentValues cv = new ContentValues();
            cv.put("username", username.trim());
            cv.put("fullname", fullname.trim());
            cv.put("address", address.trim());
            cv.put("contactno", contact.trim());
            cv.put("pincode", pincode);
            cv.put("date", date.trim());
            cv.put("time", time.trim());
            cv.put("amount", price);
            cv.put("otype", otype.trim());

            db = getWritableDatabase();
            long result = db.insert(TABLE_ORDERPLACE, null, cv);
            return result != -1;
        } catch (SQLException e) {
            Log.e(TAG, "Error adding order", e);
            return false;
        } finally {
            if (db != null) db.close();
        }
    }

    public ArrayList<String> getOrderData(String username) {
        ArrayList<String> arr = new ArrayList<>();
        if (username == null || username.trim().isEmpty()) {
            return arr;
        }

        SQLiteDatabase db = null;
        Cursor c = null;
        try {
            db = getReadableDatabase();
            c = db.rawQuery(
                    "SELECT * FROM " + TABLE_ORDERPLACE + " WHERE username=?",
                    new String[]{username.trim()}
            );

            if (c.moveToFirst()) {
                do {
                    arr.add(
                            c.getString(1) + "$" +
                            c.getString(2) + "$" +
                            c.getString(3) + "$" +
                            c.getString(4) + "$" +
                            c.getString(5) + "$" +
                            c.getString(6) + "$" +
                            c.getString(7) + "$" +
                            c.getString(8)
                    );
                } while (c.moveToNext());
            }
            return arr;
        } catch (SQLException e) {
            Log.e(TAG, "Error getting order data", e);
            return arr;
        } finally {
            if (c != null) c.close();
            if (db != null) db.close();
        }
    }

    public int checkAppointmentExists(String username, String fullname, String address,
                                    String contact, String date, String time) {
        if (username == null || fullname == null || address == null || contact == null ||
            date == null || time == null ||
            username.trim().isEmpty() || fullname.trim().isEmpty() || address.trim().isEmpty() ||
            contact.trim().isEmpty() || date.trim().isEmpty() || time.trim().isEmpty()) {
            return 0;
        }

        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = getReadableDatabase();
            cursor = db.rawQuery(
                    "SELECT * FROM " + TABLE_ORDERPLACE +
                    " WHERE username=? AND fullname=? AND address=? AND contactno=? AND date=? AND time=? AND otype=?",
                    new String[]{
                            username.trim(), fullname.trim(), address.trim(),
                            contact.trim(), date.trim(), time.trim(), "appointment"
                    }
            );
            return cursor.getCount();
        } catch (SQLException e) {
            Log.e(TAG, "Error checking appointment", e);
            return 0;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }
}
