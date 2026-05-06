package com.example.sqlitecrud;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/*
 * MAD Lab Program
 * ─────────────────────────────────────────────────────────────────
 * Aim : Implement CRUD operations using SQLite Database in Android.
 *       Table  : students
 *       Fields : id (auto), name (text), mark (real)
 * ─────────────────────────────────────────────────────────────────
 */
public class MainActivity extends AppCompatActivity {

    // ── UI Views ──────────────────────────────────────────────────
    private EditText        etId, etName, etMark;
    private TextView        tvOutput;
    private Button          btnInsert, btnRead, btnUpdate, btnDelete;

    // ── DB Helper ─────────────────────────────────────────────────
    private DatabaseHelper  dbHelper;

    // ─── onCreate ─────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        // Bind Views
        etId       = findViewById(R.id.etId);
        etName     = findViewById(R.id.etName);
        etMark     = findViewById(R.id.etMark);
        tvOutput   = findViewById(R.id.tvOutput);
        btnInsert  = findViewById(R.id.btnInsert);
        btnRead    = findViewById(R.id.btnRead);
        btnUpdate  = findViewById(R.id.btnUpdate);
        btnDelete  = findViewById(R.id.btnDelete);

        // ── Button Listeners ──────────────────────────────────────

        // C – INSERT
        btnInsert.setOnClickListener(v -> insertRecord());

        // R – READ ALL
        btnRead.setOnClickListener(v -> readAllRecords());

        // U – UPDATE
        btnUpdate.setOnClickListener(v -> updateRecord());

        // D – DELETE
        btnDelete.setOnClickListener(v -> deleteRecord());
    }

    // ══════════════════════════════════════════════════════════════
    //  C – CREATE : Insert a new student record
    // ══════════════════════════════════════════════════════════════
    private void insertRecord() {
        String name = etName.getText().toString().trim();
        String markStr = etMark.getText().toString().trim();

        // Validation
        if (name.isEmpty() || markStr.isEmpty()) {
            Toast.makeText(this,
                "Please enter Name and Mark!", Toast.LENGTH_SHORT).show();
            return;
        }

        float mark = Float.parseFloat(markStr);
        long rowId = dbHelper.insertStudent(name, mark);

        if (rowId != -1) {
            Toast.makeText(this,
                "Record Inserted! ID = " + rowId, Toast.LENGTH_SHORT).show();
            tvOutput.setText("Inserted: ID=" + rowId
                + "  Name=" + name + "  Mark=" + mark);
            clearFields();
        } else {
            Toast.makeText(this,
                "Insertion Failed!", Toast.LENGTH_SHORT).show();
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  R – READ : Fetch and display all records
    // ══════════════════════════════════════════════════════════════
    private void readAllRecords() {
        Cursor cursor = dbHelper.getAllStudents();

        if (cursor.getCount() == 0) {
            Toast.makeText(this,
                "No Records Found!", Toast.LENGTH_SHORT).show();
            tvOutput.setText("No records in database.");
            cursor.close();
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-15s %-6s\n", "ID", "NAME", "MARK"));
        sb.append("──────────────────────────\n");

        while (cursor.moveToNext()) {
            int   id   = cursor.getInt(cursor.getColumnIndexOrThrow(
                                       DatabaseHelper.COL_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(
                                       DatabaseHelper.COL_NAME));
            float mark  = cursor.getFloat(cursor.getColumnIndexOrThrow(
                                       DatabaseHelper.COL_MARK));
            sb.append(String.format("%-5d %-15s %-6.1f\n", id, name, mark));
        }

        cursor.close();
        tvOutput.setText(sb.toString());
        Toast.makeText(this, "Records Fetched!", Toast.LENGTH_SHORT).show();
    }

    // ══════════════════════════════════════════════════════════════
    //  U – UPDATE : Update record by ID
    // ══════════════════════════════════════════════════════════════
    private void updateRecord() {
        String idStr   = etId.getText().toString().trim();
        String name    = etName.getText().toString().trim();
        String markStr = etMark.getText().toString().trim();

        // Validation
        if (idStr.isEmpty() || name.isEmpty() || markStr.isEmpty()) {
            Toast.makeText(this,
                "Enter ID, Name and Mark to Update!", Toast.LENGTH_SHORT).show();
            return;
        }

        int   id   = Integer.parseInt(idStr);
        float mark = Float.parseFloat(markStr);
        int   rows = dbHelper.updateStudent(id, name, mark);

        if (rows > 0) {
            Toast.makeText(this,
                "Record Updated Successfully!", Toast.LENGTH_SHORT).show();
            tvOutput.setText("Updated: ID=" + id
                + "  Name=" + name + "  Mark=" + mark);
            clearFields();
        } else {
            Toast.makeText(this,
                "Update Failed! ID not found.", Toast.LENGTH_SHORT).show();
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  D – DELETE : Delete record by ID
    // ══════════════════════════════════════════════════════════════
    private void deleteRecord() {
        String idStr = etId.getText().toString().trim();

        // Validation
        if (idStr.isEmpty()) {
            Toast.makeText(this,
                "Enter ID to Delete!", Toast.LENGTH_SHORT).show();
            return;
        }

        int id   = Integer.parseInt(idStr);
        int rows = dbHelper.deleteStudent(id);

        if (rows > 0) {
            Toast.makeText(this,
                "Record Deleted! ID = " + id, Toast.LENGTH_SHORT).show();
            tvOutput.setText("Deleted record with ID = " + id);
            clearFields();
        } else {
            Toast.makeText(this,
                "Delete Failed! ID not found.", Toast.LENGTH_SHORT).show();
        }
    }

    // ── Helper: Clear all input fields ────────────────────────────
    private void clearFields() {
        etId.setText("");
        etName.setText("");
        etMark.setText("");
    }
}
