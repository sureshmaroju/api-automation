package context;

import io.restassured.response.Response;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TestContext {
    private Response response;
    private String objectId;
    private String cleanupObjectId;
    private String deletedObjectId;
    private Object payload;
    private String itemName;
    private String cpuModel;
    private String price;
}
