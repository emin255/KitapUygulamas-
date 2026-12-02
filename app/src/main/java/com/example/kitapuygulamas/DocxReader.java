package com.example.kitapuygulamas;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class DocxReader {

    public static String extractText(String filePath) {
        StringBuilder result = new StringBuilder();
        ZipFile zipFile = null;
        try {
            zipFile = new ZipFile(filePath);
            ZipEntry entry = zipFile.getEntry("word/document.xml");
            if (entry == null) return "Geçersiz DOCX dosyası.";

            InputStream is = zipFile.getInputStream(entry);
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            XmlPullParser xpp = factory.newPullParser();
            xpp.setInput(is, "UTF-8");

            boolean inTextTag = false;

            int event;
            while ((event = xpp.next()) != XmlPullParser.END_DOCUMENT) {
                String name = xpp.getName();
                if (event == XmlPullParser.START_TAG) {
                    if ("t".equals(name)) {
                        inTextTag = true;
                    } else if ("br".equals(name) || "cr".equals(name)) {
                        result.append("\n");
                    }
                } else if (event == XmlPullParser.END_TAG) {
                    if ("t".equals(name)) {
                        inTextTag = false;
                    } else if ("p".equals(name)) {
                        result.append("\n\n");
                    }
                } else if (event == XmlPullParser.TEXT) {
                    if (inTextTag) {
                        result.append(xpp.getText());
                    }
                }
            }
            is.close();
        } catch (Exception e) {
            return "DOCX okunamadı: " + e.getMessage();
        } finally {
            if (zipFile != null) {
                try { zipFile.close(); } catch (Exception ignored) {}
            }
        }
        return result.toString().trim();
    }
}
