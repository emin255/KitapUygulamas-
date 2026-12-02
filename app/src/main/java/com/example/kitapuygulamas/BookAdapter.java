package com.example.kitapuygulamas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    public interface OnBookClickListener {
        void onBookClick(Book book);
        boolean onBookLongClick(Book book);
    }

    private final List<Book> books;
    private final ProgressManager progressManager;
    private final OnBookClickListener listener;

    public BookAdapter(List<Book> books, ProgressManager progressManager, OnBookClickListener listener) {
        this.books = books;
        this.progressManager = progressManager;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        holder.titleView.setText(book.getTitle());
        holder.typeView.setText(book.getFileType());

        int lastPage = progressManager.getPageProgress(book.getFilePath());
        int totalPages = progressManager.getTotalPages(book.getFilePath());
        if (totalPages > 0) {
            holder.progressView.setText((lastPage + 1) + " / " + totalPages + " sayfa");
        } else {
            holder.progressView.setText("Henüz okunmadı");
        }

        holder.itemView.setOnClickListener(v -> listener.onBookClick(book));
        holder.itemView.setOnLongClickListener(v -> listener.onBookLongClick(book));
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        TextView titleView, typeView, progressView;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            titleView = itemView.findViewById(R.id.tvBookTitle);
            typeView = itemView.findViewById(R.id.tvBookType);
            progressView = itemView.findViewById(R.id.tvBookProgress);
        }
    }
}
