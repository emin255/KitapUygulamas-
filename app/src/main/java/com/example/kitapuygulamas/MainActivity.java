package com.example.kitapuygulamas;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private BookAdapter adapter;
    private List<Book> bookList;
    private ProgressManager progressManager;
    private File booksDir;

    private final ActivityResultLauncher<String[]> filePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) importFile(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        progressManager = new ProgressManager(this);
        booksDir = new File(getFilesDir(), "books");
        if (!booksDir.exists()) booksDir.mkdirs();

        bookList = new ArrayList<>();
        adapter = new BookAdapter(bookList, progressManager, new BookAdapter.OnBookClickListener() {
            @Override
            public void onBookClick(Book book) {
                openBook(book);
            }

            @Override
            public boolean onBookLongClick(Book book) {
                showDeleteDialog(book);
                return true;
            }
        });

        RecyclerView recyclerView = findViewById(R.id.rvBooks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAddBook);
        fab.setOnClickListener(v -> filePickerLauncher.launch(
                new String[]{"application/pdf",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/msword"}
        ));

        loadBooks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooks();
    }

    private void loadBooks() {
        bookList.clear();
        File[] files = booksDir.listFiles();
        if (files != null) {
            for (File file : files) {
                String name = file.getName();
                String title = name.contains(".")
                        ? name.substring(0, name.lastIndexOf('.'))
                        : name;
                String ext = name.contains(".")
                        ? name.substring(name.lastIndexOf('.') + 1).toUpperCase()
                        : "";
                if (ext.equals("PDF") || ext.equals("DOCX") || ext.equals("DOC")) {
                    bookList.add(new Book(title, file.getAbsolutePath(), ext));
                }
            }
        }
        Collections.sort(bookList, (a, b) ->
                a.getTitle().compareToIgnoreCase(b.getTitle()));
        adapter.notifyDataSetChanged();
    }

    private void importFile(Uri uri) {
        try {
            String fileName = getFileNameFromUri(uri);
            if (fileName == null) fileName = "kitap_" + System.currentTimeMillis();

            File destFile = new File(booksDir, fileName);
            try (InputStream in = getContentResolver().openInputStream(uri);
                 FileOutputStream out = new FileOutputStream(destFile)) {
                byte[] buf = new byte[8192];
                int n;
                while (in != null && (n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
            }
            Toast.makeText(this, "\"" + fileName + "\" eklendi", Toast.LENGTH_SHORT).show();
            loadBooks();
        } catch (Exception e) {
            Toast.makeText(this, "Dosya eklenemedi: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String getFileNameFromUri(Uri uri) {
        if ("content".equals(uri.getScheme())) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex >= 0) return cursor.getString(nameIndex);
                }
            } catch (Exception ignored) {}
        }
        String path = uri.getLastPathSegment();
        return path != null ? path : "kitap_" + System.currentTimeMillis();
    }

    private void openBook(Book book) {
        Intent intent = new Intent(this, ReadingActivity.class);
        intent.putExtra("filePath", book.getFilePath());
        intent.putExtra("title", book.getTitle());
        intent.putExtra("fileType", book.getFileType());
        startActivity(intent);
    }

    private void showDeleteDialog(Book book) {
        new AlertDialog.Builder(this)
                .setTitle("Kitabı Sil")
                .setMessage("\"" + book.getTitle() + "\" silinsin mi?")
                .setPositiveButton("Sil", (d, w) -> {
                    new File(book.getFilePath()).delete();
                    loadBooks();
                    Toast.makeText(this, "Silindi", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("İptal", null)
                .show();
    }
}
