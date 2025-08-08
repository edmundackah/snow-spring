package com.example.snowbroker.client;

import com.example.snowbroker.config.AppProperties;
import com.example.snowbroker.mapper.SnowMapper;
import com.example.snowbroker.model.AssignmentGroup;
import com.example.snowbroker.model.ChangeRecord;
import com.example.snowbroker.model.Incident;
import com.example.snowbroker.model.snow.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SnowClientTest {

    @Mock
    private SnowAuthClient authClient;

    @Mock
    private SnowTableClient tableClient;

    @Mock
    private SnowMapper mapper;

    private AppProperties props;

    private SnowClient client;

    @BeforeEach
    void setup() {
        props = new AppProperties();
        props.setClientId("id");
        props.setClientSecret("secret");
        props.setUsername("user");
        props.setPassword("pass");

        client = new SnowClient(props, authClient, tableClient, mapper);
    }

    @Test
    void givenSnowChange_whenGetChangeRecord_shouldMap() {
        TokenResponse token = new TokenResponse();
        token.setAccessToken("t");
        when(authClient.getToken(org.mockito.ArgumentMatchers.anyString())).thenReturn(token);

        SnowChangeRecord rec = new SnowChangeRecord();
        rec.setNumber("CHG1");
        SnowResult<SnowChangeRecord> res = new SnowResult<>();
        res.setResult(List.of(rec));
        when(tableClient.getChangeRequest(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString())).thenReturn(res);

        ChangeRecord mapped = ChangeRecord.builder().number("CHG1").build();
        when(mapper.toChangeRecord(rec)).thenReturn(mapped);

        ChangeRecord out = client.getChangeRecord("CHG1");

        assertThat(out.getNumber()).isEqualTo("CHG1");
    }

    @Test
    void givenSnowIncident_whenGetIncident_shouldMap() {
        TokenResponse token = new TokenResponse();
        token.setAccessToken("t");
        when(authClient.getToken(org.mockito.ArgumentMatchers.anyString())).thenReturn(token);

        SnowIncident rec = new SnowIncident();
        rec.setNumber("INC1");
        SnowResult<SnowIncident> res = new SnowResult<>();
        res.setResult(List.of(rec));
        when(tableClient.getIncident(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString())).thenReturn(res);

        Incident mapped = Incident.builder().number("INC1").build();
        when(mapper.toIncident(rec)).thenReturn(mapped);

        Incident out = client.getIncident("INC1");

        assertThat(out.getNumber()).isEqualTo("INC1");
    }

    @Test
    void givenSnowGroup_whenGetAssignmentGroup_shouldMap() {
        TokenResponse token = new TokenResponse();
        token.setAccessToken("t");
        when(authClient.getToken(org.mockito.ArgumentMatchers.anyString())).thenReturn(token);

        SnowAssignmentGroup rec = new SnowAssignmentGroup();
        rec.setSysId("a");
        rec.setName("G");
        SnowResult<SnowAssignmentGroup> res = new SnowResult<>();
        res.setResult(List.of(rec));
        when(tableClient.getAssignmentGroup(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString())).thenReturn(res);

        AssignmentGroup mapped = AssignmentGroup.builder().sysId("a").name("G").build();
        when(mapper.toAssignmentGroup(rec)).thenReturn(mapped);

        AssignmentGroup out = client.getAssignmentGroup("a");

        assertThat(out.getName()).isEqualTo("G");
    }
}
