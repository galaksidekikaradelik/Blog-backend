package az.itbrains.api.services;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

@Component
public class ContentSanitizer {
    private static final Safelist CONTENT_RULES = Safelist.relaxed()
            .addTags("h1", "h2", "h3", "h4", "pre", "code")
            .addAttributes("a", "target", "rel");

    public String sanitize(String value) {
        return Jsoup.clean(value == null ? "" : value, CONTENT_RULES);
    }
}
