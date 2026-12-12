package org.gizlilikmerkezi.core;

import java.util.ArrayList;
import java.util.List;

/** Dışa aktarılabilir rapor modeli: metin, Markdown ve HTML üretir (PDF Android katmanında çizilir). */
public final class ReportDoc {
    public static final class Section {
        public final String heading;
        public final List<String> lines = new ArrayList<String>();

        Section(String heading) {
            this.heading = heading;
        }

        public Section line(String s) {
            lines.add(s);
            return this;
        }
    }

    public final String title;
    public final String subtitle;
    public final List<Section> sections = new ArrayList<Section>();

    public ReportDoc(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
    }

    public Section section(String heading) {
        Section s = new Section(heading);
        sections.add(s);
        return s;
    }

    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append(title).append('\n').append(subtitle).append("\n\n");
        for (Section s : sections) {
            sb.append(s.heading.toUpperCase(new java.util.Locale("tr", "TR"))).append('\n');
            for (String l : s.lines) sb.append(" - ").append(l).append('\n');
            sb.append('\n');
        }
        sb.append("Gizlilik Merkezi: bu rapor yalnızca cihazınızda oluşturuldu; hiçbir sunucuya gönderilmedi.\n");
        return sb.toString();
    }

    public String toMarkdown() {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(title).append("\n\n_").append(subtitle).append("_\n\n");
        for (Section s : sections) {
            sb.append("## ").append(s.heading).append("\n\n");
            for (String l : s.lines) sb.append("- ").append(l).append('\n');
            sb.append('\n');
        }
        sb.append("---\nGizlilik Merkezi: bu rapor yalnızca cihazınızda oluşturuldu; hiçbir sunucuya gönderilmedi.\n");
        return sb.toString();
    }

    public static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    public String toHtml() {
        StringBuilder sb = new StringBuilder();
        sb.append("<!doctype html><html lang=\"tr\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>")
                .append(esc(title)).append("</title><style>body{font-family:sans-serif;max-width:760px;margin:24px auto;padding:0 16px;color:#111}h1{font-size:24px}h2{font-size:17px;margin-top:28px;border-bottom:1px solid #ddd;padding-bottom:4px}li{margin:4px 0}.s{color:#666}</style></head><body>");
        sb.append("<h1>").append(esc(title)).append("</h1><p class=\"s\">").append(esc(subtitle)).append("</p>");
        for (Section s : sections) {
            sb.append("<h2>").append(esc(s.heading)).append("</h2><ul>");
            for (String l : s.lines) sb.append("<li>").append(esc(l)).append("</li>");
            sb.append("</ul>");
        }
        sb.append("<p class=\"s\">Gizlilik Merkezi: bu rapor yalnızca cihazınızda oluşturuldu; hiçbir sunucuya gönderilmedi.</p></body></html>");
        return sb.toString();
    }
}
