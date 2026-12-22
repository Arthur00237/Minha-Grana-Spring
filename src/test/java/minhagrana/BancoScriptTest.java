package minhagrana;

import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Test;

/** Regressão do BUG-01: os scripts SQL declaram UTF-8 para não corromper os acentos. */
public class BancoScriptTest {

    private static String ler(String nome) throws Exception {
        return Files.readString(Path.of("banco", nome), StandardCharsets.UTF_8);
    }

    @Test
    public void schemaDeclaraCharsetDaConexaoAntesDosInserts() throws Exception {
        String sql = ler("schema.sql");
        int set = sql.indexOf("SET NAMES utf8mb4");
        assertTrue("falta SET NAMES utf8mb4", set >= 0);
        assertTrue(set < sql.indexOf("INSERT"));
    }

    @Test
    public void schemaDoBancoDeTesteTambemDeclara() throws Exception {
        assertTrue(ler("schema-teste.sql").contains("SET NAMES utf8mb4"));
    }
}
