package com.example.kitapuygulamas;

import android.graphics.pdf.PdfRenderer;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReadingActivity extends AppCompatActivity {

    private String filePath;
    private String fileType;
    private ProgressManager progressManager;

    private RecyclerView pdfRecyclerView;
    private ScrollView docxScrollView;
    private TextView docxTextView;
    private TextView tvPageInfo;

    private PdfRenderer pdfRenderer;
    private ParcelFileDescriptor pfd;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reading);

        filePath = getIntent().getStringExtra("filePath");
        String title = getIntent().getStringExtra("title");
        fileType = getIntent().getStringExtra("fileType");

        progressManager = new ProgressManager(this);

        Toolbar toolbar = findViewById(R.id.toolbarReading);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        pdfRecyclerView = findViewById(R.id.rvPdfPages);
        docxScrollView = findViewById(R.id.svDocx);
        docxTextView = findViewById(R.id.tvDocxContent);
        tvPageInfo = findViewById(R.id.tvPageInfo);

        if ("PDF".equals(fileType)) {
            openPdf();
        } else {
            openDocx();
        }
    }

    private void openPdf() {
        pdfRecyclerView.setVisibility(View.VISIBLE);
        docxScrollView.setVisibility(View.GONE);

        try {
            File file = new File(filePath);
            pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
            pdfRenderer = new PdfRenderer(pfd);

            int totalPages = pdfRenderer.getPageCount();
            progressManager.saveTotalPages(filePath, totalPages);

            int displayWidth = getResources().getDisplayMetrics().widthPixels;
            PdfPageAdapter pdfAdapter = new PdfPageAdapter(pdfRenderer, displayWidth);
            LinearLayoutManager layoutManager = new LinearLayoutManager(this);
            pdfRecyclerView.setLayoutManager(layoutManager);
            pdfRecyclerView.setAdapter(pdfAdapter);

            int savedPage = progressManager.getPageProgress(filePath);
            if (savedPage > 0 && savedPage < totalPages) {
                pdfRecyclerView.scrollToPosition(savedPage);
            }

            updatePdfPageInfo(savedPage + 1, totalPages);

            pdfRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                    int firstVisible = layoutManager.findFirstVisibleItemPosition();
                    if (firstVisible >= 0) {
                        progressManager.savePageProgress(filePath, firstVisible);
                        updatePdfPageInfo(firstVisible + 1, totalPages);
                    }
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "PDF açılamadı: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void updatePdfPageInfo(int current, int total) {
        tvPageInfo.setText(current + " / " + total + " sayfa");
    }

    private void openDocx() {
        pdfRecyclerView.setVisibility(View.GONE);
        docxScrollView.setVisibility(View.VISIBLE);
        tvPageInfo.setVisibility(View.GONE);

        docxTextView.setText("Yükleniyor...");

        executor.execute(() -> {
            String text = DocxReader.extractText(filePath);
            runOnUiThread(() -> {
                docxTextView.setText(text);
                int savedScroll = progressManager.getScrollProgress(filePath);
                if (savedScroll > 0) {
                    docxScrollView.post(() -> docxScrollView.scrollTo(0, savedScroll));
                }
            });
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if ("DOCX".equals(fileType) || "DOC".equals(fileType)) {
            progressManager.saveScrollProgress(filePath, docxScrollView.getScrollY());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
        if (pdfRenderer != null) {
            try { pdfRenderer.close(); } catch (Exception ignored) {}
        }
        if (pfd != null) {
            try { pfd.close(); } catch (Exception ignored) {}
        }
    }
}
