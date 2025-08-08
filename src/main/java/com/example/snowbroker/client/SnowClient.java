package com.example.snowbroker.client;

import com.example.snowbroker.config.AppProperties;
import com.example.snowbroker.exception.SnowException;
import com.example.snowbroker.model.AssignmentGroup;
import com.example.snowbroker.model.ChangeRecord;
import com.example.snowbroker.model.Incident;
import com.example.snowbroker.mapper.SnowMapper;
import com.example.snowbroker.model.snow.TokenResponse;
import com.example.snowbroker.model.snow.SnowAssignmentGroup;
import com.example.snowbroker.model.snow.SnowChangeRecord;
import com.example.snowbroker.model.snow.SnowIncident;
import com.example.snowbroker.model.snow.SnowResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class SnowClient {

    private final AppProperties properties;
    private final SnowAuthClient snowAuthClient;
    private final SnowTableClient snowTableClient;
    private final SnowMapper mapper;

    public String getOauthToken() {
        String form = "grant_type=password&client_id=" + properties.getClientId()
                + "&client_secret=" + properties.getClientSecret()
                + "&username=" + properties.getUsername()
                + "&password=" + properties.getPassword();
        TokenResponse res = snowAuthClient.getToken(form);
        if (res == null || res.getAccessToken() == null) {
            throw new SnowException(502, "Bad Gateway", "Failed to acquire ServiceNow OAuth token");
        }
        return res.getAccessToken();
    }

    private String bearer() { return "Bearer " + getOauthToken(); }

    public ChangeRecord getChangeRecord(String changeRecord) {
        SnowResult<SnowChangeRecord> res = snowTableClient.getChangeRequest(
                bearer(), changeRecord, "1",
                "number,state,start_date,end_date,assignment_group,description,short_description");
        List<ChangeRecord> list = res.getResult().stream().map(mapper::toChangeRecord).toList();
        if (list.isEmpty()) {
            throw new SnowException(404, "Not Found", "Couldn't find a change record with the supplied reference");
        }
        return list.get(0);
    }

    public Incident getIncident(String number) {
        SnowResult<SnowIncident> res = snowTableClient.getIncident(
                bearer(), number, "1", "number,state,assignment_group,description,short_description");
        List<Incident> list = res.getResult().stream().map(mapper::toIncident).toList();
        if (list.isEmpty()) {
            throw new SnowException(404, "Not Found", "Couldn't find an incident with the supplied reference");
        }
        return list.get(0);
    }

    public AssignmentGroup getAssignmentGroup(String sysId) {
        SnowResult<SnowAssignmentGroup> res = snowTableClient.getAssignmentGroup(
                bearer(), sysId, "1", "sys_id,name");
        List<AssignmentGroup> list = res.getResult().stream().map(mapper::toAssignmentGroup).toList();
        if (list.isEmpty()) {
            throw new SnowException(404, "Not Found", "Couldn't find an entry for the associated assignment group");
        }
        return list.get(0);
    }
}


