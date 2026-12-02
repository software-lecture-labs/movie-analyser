package com.movieanalyser.config;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;
import jakarta.ws.rs.ext.ContextResolver;
import jakarta.ws.rs.ext.Provider;

/**
 * JAX-RS'in JSON yanıtlarında kullandığı JSON-B ayarı. Varsayılan ayar {@code null} alanları yazmaz;
 * bu yüzden aynı uç noktanın yanıtında bir alan bazen var bazen yok olurdu. {@code null} alanlar da
 * yazılınca yanıtların şekli her zaman aynı kalır.
 */
@Provider
public class JsonbConfigProvider implements ContextResolver<Jsonb> {

    // Jsonb iş parçacığı güvenlidir; her istek için yeniden oluşturmamak adına bir kez kurulur
    private final Jsonb jsonb = JsonbBuilder.create(new JsonbConfig().withNullValues(true));

    @Override
    public Jsonb getContext(Class<?> type) {
        return jsonb;
    }
}
