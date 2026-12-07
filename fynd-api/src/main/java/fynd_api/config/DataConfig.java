package fynd_api.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class DataConfig extends JsonDeserializer<LocalDate> {

    private static final DateTimeFormatter AMERICANO = DateTimeFormatter.ofPattern("M/d/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    @Override
    public LocalDate deserialize(JsonParser parser, DeserializationContext contexto) throws IOException {
        String valor = parser.getValueAsString();
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String texto = valor.trim();
        try {
            if (texto.contains("/")) {
                return LocalDate.parse(texto, AMERICANO);
            }
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw InvalidFormatException.from(parser, "Data inválida", texto, LocalDate.class);
        }
    } 
}
