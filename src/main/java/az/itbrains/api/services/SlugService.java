package az.itbrains.api.services;

import org.springframework.stereotype.Component;
import java.text.Normalizer;
import java.util.Locale;

@Component
public class SlugService {
    public String slugify(String value) {
        String normalized = Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
        return normalized.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
