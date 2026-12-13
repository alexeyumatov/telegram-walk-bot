package walkbot.bot;

public final class Markup {

    private static final String TAG_PATTERN = "<[^>]+>";

    private Markup() {
    }

    public static String bold(String text) {
        return "<b>" + escape(text) + "</b>";
    }

    public static String italic(String text) {
        return "<i>" + escape(text) + "</i>";
    }

    public static String code(String text) {
        return "<code>" + escape(text) + "</code>";
    }

    // без экранирования telegram отклонит сообщение, если в тексте встретится < или &
    public static String escape(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public static String toPlainText(String markup) {
        return markup.replaceAll(TAG_PATTERN, "")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&");
    }
}
