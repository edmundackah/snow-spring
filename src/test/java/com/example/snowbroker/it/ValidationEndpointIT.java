package com.example.snowbroker.it;

import com.example.snowbroker.stubs.SnowApiStub;
import io.restassured.RestAssured;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.test.context.ActiveProfiles;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWireMock(port = 0)
public class ValidationEndpointIT {

    @LocalServerPort
    private int port;

    @BeforeEach
    public void setup() {
        RestAssured.baseURI = StringUtils.join("http://localhost:", port);
        // Common stubs used by all scenarios
        SnowApiStub.stubOauthToken();
    }

    @Test
    public void givenValidChange_whenGetChange_shouldReturn200AndValidTrue() {
        final String GROUP = "MyGroup";
        final String CHG = "CHG0001";

        SnowApiStub.stubChangeFound(CHG, "abcd");
        SnowApiStub.stubAssignmentGroup("abcd", GROUP);

        given()
                .pathParam("group", GROUP)
                .pathParam("changeRecord", CHG)
                .when()
                .get("/change/{group}/{changeRecord}")
                .then()
                .statusCode(200)
                .body("valid", equalTo(true))
                .body("number", equalTo(CHG));
    }

    @Test
    public void givenUnknownChange_whenGetChange_shouldReturn404() {
        final String GROUP = "MyGroup";
        final String CHG = "CHG404";

        SnowApiStub.stubChangeNotFound(CHG);

        given()
                .pathParam("group", GROUP)
                .pathParam("changeRecord", CHG)
                .when()
                .get("/change/{group}/{changeRecord}")
                .then()
                .statusCode(404)
                .body("error", equalTo("Not Found"))
                .body("status", equalTo(404))
                .body("description", notNullValue());
    }

    @Test
    public void givenValidIncident_whenGetIncident_shouldReturn200AndValidTrue() {
        final String INC = "INC123";

        SnowApiStub.stubIncidentFound(INC);

        given()
                .pathParam("incident", INC)
                .when()
                .get("/incident/{incident}")
                .then()
                .statusCode(200)
                .body("valid", equalTo(true))
                .body("number", equalTo(INC));
    }

    @Test
    public void givenUnknownIncident_whenGetIncident_shouldReturn404() {
        final String INC = "INC404";

        SnowApiStub.stubIncidentNotFound(INC);

        given()
                .pathParam("incident", INC)
                .when()
                .get("/incident/{incident}")
                .then()
                .statusCode(404)
                .body("error", equalTo("Not Found"))
                .body("status", equalTo(404))
                .body("description", notNullValue());
    }

    @Test
    public void givenValidChange_whenValidateChange_shouldReturnCredentials() {
        final String GROUP = "MyGroup";
        final String CHG = "CHG0002";

        SnowApiStub.stubChangeFound(CHG, "efgh");
        SnowApiStub.stubAssignmentGroup("efgh", GROUP);

        given()
                .pathParam("group", GROUP)
                .pathParam("changeRecord", CHG)
                .when()
                .get("/validate/change/{group}/{changeRecord}")
                .then()
                .statusCode(200)
                .body("valid", equalTo(true))
                .body("credentials.id", notNullValue());
    }

    @Test
    public void givenValidIncident_whenValidateIncident_shouldReturnCredentials() {
        final String INC = "INC777";

        SnowApiStub.stubIncidentFound(INC);

        given()
                .pathParam("incident", INC)
                .when()
                .get("/validate/incident/{incident}")
                .then()
                .statusCode(200)
                .body("valid", equalTo(true))
                .body("credentials.id", notNullValue());
    }
}
