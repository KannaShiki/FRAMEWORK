package app.util;

/** Echappement HTML pour les JSP : <%= Html.e(p.getNom()) %> */
public class Html {

    private Html() {
    }

    public static String e(Object o) {

        if (o == null) {
            return "";
        }

        String s = o.toString();
        StringBuilder sb = new StringBuilder(s.length() + 16);

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&': sb.append("&amp;"); break;
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                default: sb.append(c);
            }
        }

        return sb.toString();
    }
}
