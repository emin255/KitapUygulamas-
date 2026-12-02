package com.example.kitapuygulamas;

import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PdfPageAdapter extends RecyclerView.Adapter<PdfPageAdapter.PageViewHolder> {

    private final PdfRenderer pdfRenderer;
    private final int pageWidth;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public PdfPageAdapter(PdfRenderer pdfRenderer, int pageWidth) {
        this.pdfRenderer = pdfRenderer;
        this.pageWidth = pageWidth;
    }

    @NonNull
    @Override
    public PageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pdf_page, parent, false);
        return new PageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PageViewHolder holder, int position) {
        holder.imageView.setImageBitmap(null);
        executor.execute(() -> {
            Bitmap bitmap = renderPage(position);
            mainHandler.post(() -> {
                if (holder.getAdapterPosition() == position) {
                    holder.imageView.setImageBitmap(bitmap);
                }
            });
        });
    }

    private synchronized Bitmap renderPage(int index) {
        try {
            PdfRenderer.Page page = pdfRenderer.openPage(index);
            int height = (int) ((float) pageWidth / page.getWidth() * page.getHeight());
            Bitmap bitmap = Bitmap.createBitmap(pageWidth, height, Bitmap.Config.ARGB_8888);
            bitmap.eraseColor(0xFFFFFFFF);
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
            page.close();
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public int getItemCount() {
        return pdfRenderer.getPageCount();
    }

    static class PageViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        PageViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.ivPdfPage);
        }
    }
}
