package minhagrana.web.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.Properties;
import minhagrana.web.api.dto.NovaReceitaDto;
import org.junit.Test;

/** Regressão do BUG-04: valor em centavos com casas decimais não pode ser truncado em silêncio. */
public class ConfiguracaoJsonTest {

    private static ObjectMapper mapperComAConfiguracaoDoProjeto() throws Exception {
        Properties p = new Properties();
        try (InputStream in = getClass0().getResourceAsStream("/application.properties")) {
            p.load(in);
        }
        boolean aceita = Boolean.parseBoolean(p.getProperty("spring.jackson.deserialization.accept-float-as-int", "true"));
        return new ObjectMapper().configure(DeserializationFeature.ACCEPT_FLOAT_AS_INT, aceita);
    }

    private static Class<?> getClass0() {
        return ConfiguracaoJsonTest.class;
    }

    @Test
    public void application_propertiesRecusaDecimalEmCampoInteiro() throws Exception {
        try {
            mapperComAConfiguracaoDoProjeto().readValue(
                    "{\"descricao\":\"a\",\"valorCent\":10.5,\"dataISO\":\"2026-12-01\",\"origem\":\"o\"}", NovaReceitaDto.class);
            fail("10.5 em valorCent deveria ser recusado");
        } catch (com.fasterxml.jackson.core.JsonProcessingException esperado) {
            // ok: no Spring isso vira HttpMessageNotReadableException -> HTTP 400
        }
    }

    @Test
    public void inteiroContinuaAceito() throws Exception {
        NovaReceitaDto dto = mapperComAConfiguracaoDoProjeto().readValue(
                "{\"descricao\":\"a\",\"valorCent\":1050,\"dataISO\":\"2026-12-01\",\"origem\":\"o\"}", NovaReceitaDto.class);
        assertEquals(Long.valueOf(1050), dto.valorCent());
    }
}
