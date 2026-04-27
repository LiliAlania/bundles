package org.example.app.item;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("Language")
public record Language(
    @Id Integer languageID,
    String languageName
) {
    public static Language of(String languageName) {
        return new Language(null, languageName);
    }

    public Language withDetails(String languageName) {
        return new Language(languageID, languageName);
    }
}