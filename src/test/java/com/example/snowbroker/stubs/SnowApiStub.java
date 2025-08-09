package com.example.snowbroker.stubs;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@Slf4j
public class SnowApiStub {

    public static void stubOauthToken() {
        log.debug("Stubbing SNOW OAuth token endpoint");
        stubFor(post(urlPathEqualTo("/oauth_token.do"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(read("oauth-token.json"))));
    }

    public static void stubChangeFound(String number, String assignmentGroupSysId) {
        log.debug("Stubbing change_request found: {}", number);
        String template = read("change-found.json");
        String body = StringUtils.replaceEach(template,
                new String[]{"${NUMBER}", "${GROUP_SYSID}"},
                new String[]{number, assignmentGroupSysId});
        stubFor(get(urlPathEqualTo("/api/now/table/change_request"))
                .withQueryParam("number", equalTo(number))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody(body)));
    }

    public static void stubChangeNotFound(String number) {
        log.debug("Stubbing change_request not found: {}", number);
        String body = read("change-not-found.json");
        stubFor(get(urlPathEqualTo("/api/now/table/change_request"))
                .withQueryParam("number", equalTo(number))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody(body)));
    }

    public static void stubIncidentFound(String incidentNumber) {
        log.debug("Stubbing incident found: {}", incidentNumber);
        String template = read("incident-found.json");
        String body = StringUtils.replace(template, "${INCIDENT}", incidentNumber);
        stubFor(get(urlPathEqualTo("/api/now/table/incident"))
                .withQueryParam("number", equalTo(incidentNumber))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody(body)));
    }

    public static void stubIncidentNotFound(String incidentNumber) {
        log.debug("Stubbing incident not found: {}", incidentNumber);
        String body = read("incident-not-found.json");
        stubFor(get(urlPathEqualTo("/api/now/table/incident"))
                .withQueryParam("number", equalTo(incidentNumber))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody(body)));
    }

    public static void stubAssignmentGroup(String sysId, String name) {
        log.debug("Stubbing assignment group: {} -> {}", sysId, name);
        String template = read("assignment-group.json");
        String body = StringUtils.replaceEach(template,
                new String[]{"${SYS_ID}", "${NAME}"},
                new String[]{sysId, name});
        stubFor(get(urlPathEqualTo("/api/now/table/sys_user_group"))
                .withQueryParam("sys_id", equalTo(sysId))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody(body)));
    }

    private static String read(String resourceFile) {
        try {
            Path path = Path.of("src/test/resources/wiremock/" + resourceFile);
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read stub file: " + resourceFile, e);
        }
    }
}
