package com.example.kitapuygulamas;

public class Book {
    private final String title;
    private final String filePath;
    private final String fileType;

    public Book(String title, String filePath, String fileType) {
        this.title = title;
        this.filePath = filePath;
        this.fileType = fileType;
    }

    public String getTitle() { return title; }
    public String getFilePath() { return filePath; }
    public String getFileType() { return fileType; }
}
