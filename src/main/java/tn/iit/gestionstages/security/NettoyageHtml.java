package tn.iit.gestionstages.security;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StringDeserializer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.parser.Parser;
import org.jsoup.safety.Safelist;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.io.IOException;
import java.util.Set;

/** Retire les balises HTML des textes reçus en JSON (jamais des mots de passe). */
@Configuration
public class NettoyageHtml {
    private static final Set<String> SECRETS = Set.of("motDePasse", "ancien", "nouveau");

    @Bean
    Jackson2ObjectMapperBuilderCustomizer sansHtml() {
        return builder -> builder.deserializerByType(String.class, new StringDeserializer() {
            @Override
            public String deserialize(JsonParser p, DeserializationContext c) throws IOException {
                String v = super.deserialize(p, c);
                String champ = p.currentName();
                if (v == null || v.indexOf('<') < 0 || (champ != null && SECRETS.contains(champ))) {
                    return v;
                }
                String propre = Jsoup.clean(v, "", Safelist.none(), new Document.OutputSettings().prettyPrint(false));
                return Parser.unescapeEntities(propre, false);
            }
        });
    }
}
