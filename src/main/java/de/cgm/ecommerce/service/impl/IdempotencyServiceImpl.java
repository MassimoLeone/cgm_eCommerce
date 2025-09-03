package de.cgm.ecommerce.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.cgm.ecommerce.service.IdempotencyService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@Service
public class IdempotencyServiceImpl implements IdempotencyService {

    private final NamedParameterJdbcTemplate jdbc;
    private final ObjectMapper om;

    public IdempotencyServiceImpl(NamedParameterJdbcTemplate jdbc, ObjectMapper om) {
        this.jdbc = jdbc;
        this.om = om;
    }

    @Override
    public String hashBody(Object body) {
        try {
            String json = (body instanceof String s) ? s : om.writeValueAsString(body);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(json.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Stored find(String key) {
        var sql = """
                select status_code, response::text as body
                from idempotency_keys where key = :k
                """;
        var rows = jdbc.query(sql, Map.of("k", key), (rs, i) -> new Stored(rs.getInt("status_code"), rs.getString("body")));
        return rows.isEmpty() ? null : rows.getFirst();
    }

    @Override
    public void store(String key, String reqHash, int status, Object body) {
        var sql = """
                insert into idempotency_keys(key, request_hash, status_code, response)
                values (:k,:h,:s, to_jsonb(:b::json))
                """;

        try {
            jdbc.update(sql, new MapSqlParameterSource().addValue("k", key).addValue("h", reqHash).addValue("s", status).addValue("b", toJson(body)));
        } catch (DuplicateKeyException e) {
            // If someone raced, ignore; caller should re-read the stored record
        }
    }

    @Override
    public boolean collision(String key, String reqHash) {
        var sql = "select 1 from idempotency_keys where key=:k and request_hash<>:h";
        return Boolean.TRUE.equals(jdbc.query(sql, Map.of("k", key, "h", reqHash), rs -> rs.next() ? Boolean.TRUE : Boolean.FALSE));
    }

    private String toJson(Object obj) {
        try { return (obj instanceof String s) ? s : om.writeValueAsString(obj); } catch (Exception e) { throw new RuntimeException(e); }
    }

}

