package org.gizlilikmerkezi;

import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import org.gizlilikmerkezi.core.ReportDoc;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/** Raporu Android'in yerleşik PdfDocument API'siyle PDF'e çizer (harici kütüphane yok). */
public final class PdfExport {
    private static final int W = 595, H = 842, M = 42;

    private PdfExport() {
    }

    private static List<String> wrap(String text, Paint p, float maxW) {
        List<String> out = new ArrayList<String>();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        for (String w : words) {
            String test = line.length() == 0 ? w : line + " " + w;
            if (p.measureText(test) <= maxW) {
                line = new StringBuilder(test);
            } else {
                if (line.length() > 0) out.add(line.toString());
                // çok uzun tek sözcük
                while (p.measureText(w) > maxW && w.length() > 1) {
                    int n = p.breakText(w, true, maxW, null);
                    if (n <= 0) break;
                    out.add(w.substring(0, n));
                    w = w.substring(n);
                }
                line = new StringBuilder(w);
            }
        }
        if (line.length() > 0) out.add(line.toString());
        if (out.isEmpty()) out.add("");
        return out;
    }

    public static void write(ReportDoc doc, OutputStream os) throws IOException {
        PdfDocument pdf = new PdfDocument();
        Paint title = new Paint(Paint.ANTI_ALIAS_FLAG);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextSize(20);
        title.setColor(Color.rgb(17, 17, 19));
        Paint sub = new Paint(Paint.ANTI_ALIAS_FLAG);
        sub.setTextSize(10);
        sub.setColor(Color.rgb(99, 99, 107));
        Paint head = new Paint(Paint.ANTI_ALIAS_FLAG);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        head.setTextSize(13);
        head.setColor(Color.rgb(21, 128, 61));
        Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
        body.setTextSize(10.5f);
        body.setColor(Color.rgb(17, 17, 19));
        Paint foot = new Paint(Paint.ANTI_ALIAS_FLAG);
        foot.setTextSize(8.5f);
        foot.setColor(Color.rgb(120, 120, 128));

        int pageNo = 1;
        PdfDocument.Page page = pdf.startPage(new PdfDocument.PageInfo.Builder(W, H, pageNo).create());
        android.graphics.Canvas c = page.getCanvas();
        float y = M + 8;
        c.drawText(doc.title, M, y, title);
        y += 18;
        for (String l : wrap(doc.subtitle, sub, W - 2 * M)) {
            c.drawText(l, M, y, sub);
            y += 13;
        }
        y += 12;
        for (ReportDoc.Section s : doc.sections) {
            if (y > H - M - 60) {
                c.drawText("Gizlilik Merkezi  •  Sayfa " + pageNo, M, H - 24, foot);
                pdf.finishPage(page);
                page = pdf.startPage(new PdfDocument.PageInfo.Builder(W, H, ++pageNo).create());
                c = page.getCanvas();
                y = M;
            }
            c.drawText(s.heading, M, y, head);
            y += 8;
            Paint rule = new Paint();
            rule.setColor(Color.rgb(217, 219, 224));
            c.drawLine(M, y, W - M, y, rule);
            y += 14;
            for (String raw : s.lines) {
                List<String> lines = wrap(raw, body, W - 2 * M - 12);
                for (int i = 0; i < lines.size(); i++) {
                    if (y > H - M - 20) {
                        c.drawText("Gizlilik Merkezi  •  Sayfa " + pageNo, M, H - 24, foot);
                        pdf.finishPage(page);
                        page = pdf.startPage(new PdfDocument.PageInfo.Builder(W, H, ++pageNo).create());
                        c = page.getCanvas();
                        y = M;
                    }
                    if (i == 0) c.drawText("•", M, y, body);
                    c.drawText(lines.get(i), M + 12, y, body);
                    y += 14;
                }
                y += 2;
            }
            y += 12;
        }
        c.drawText("Bu rapor yalnızca cihazınızda oluşturuldu; hiçbir sunucuya gönderilmedi.  •  Sayfa " + pageNo, M, H - 24, foot);
        pdf.finishPage(page);
        try {
            pdf.writeTo(os);
        } finally {
            pdf.close();
        }
    }
}
