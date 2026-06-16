package com.voghion.promo.service;

import com.voghion.promo.model.FloorComponentType;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PageDslValidator {

    private final Set<String> legalTypes = java.util.Arrays.stream(FloorComponentType.values())
            .map(Enum::name)
            .collect(Collectors.toSet());

    public void validate(Map<String, Object> pageDsl) {
        if (pageDsl == null || pageDsl.isEmpty()) {
            throw badRequest("dsl can not be empty");
        }
        Object schemaVersion = pageDsl.get("schemaVersion");
        if (!(schemaVersion instanceof String) || ((String) schemaVersion).trim().isEmpty()) {
            throw badRequest("dsl.schemaVersion is required");
        }
        Object floorsObj = pageDsl.get("floors");
        if (!(floorsObj instanceof List)) {
            throw badRequest("dsl.floors must be array");
        }
        List<?> floors = (List<?>) floorsObj;
        if (floors.isEmpty()) {
            throw badRequest("dsl.floors can not be empty");
        }
        for (int i = 0; i < floors.size(); i++) {
            Object floorObj = floors.get(i);
            if (!(floorObj instanceof Map)) {
                throw badRequest("dsl.floors[" + i + "] must be object");
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> floor = (Map<String, Object>) floorObj;
            requireString(floor, "floorId", "dsl.floors[" + i + "].floorId is required");
            String type = requireString(floor, "type", "dsl.floors[" + i + "].type is required");
            if (!legalTypes.contains(type)) {
                throw badRequest("dsl.floors[" + i + "].type is invalid");
            }
            Object config = floor.get("config");
            if (!(config instanceof Map)) {
                throw badRequest("dsl.floors[" + i + "].config must be object");
            }
        }
    }

    private String requireString(Map<String, Object> obj, String key, String message) {
        Object value = obj.get(key);
        if (!(value instanceof String) || ((String) value).trim().isEmpty()) {
            throw badRequest(message);
        }
        return ((String) value).trim();
    }

    private ResponseStatusException badRequest(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }
}
