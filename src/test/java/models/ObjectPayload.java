package models;

import java.util.Map;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ObjectPayload {
    private String name;
    private Map<String, Object> data;
}
