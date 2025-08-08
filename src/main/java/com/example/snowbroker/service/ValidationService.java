package com.example.snowbroker.service;

import com.example.snowbroker.exception.SnowException;
import com.example.snowbroker.model.*;
import com.example.snowbroker.client.SnowClient;
import com.example.snowbroker.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class ValidationService {

    private final SnowClient snowClient;

    private static final DateTimeFormatter SNOW_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ssXXXXX");

    public ValidatedChangeRecord validateChangeRecord(ChangeRecord body, String group) {
        ValidatedChangeRecord result = convert(body);
        try {
            validateChangeRecordStateAndDates(body);
            validateAssignmentGroup(body, group);
            result.setValid(true);
        } catch (SnowException e) {
            result.setValid(false);
            result.setInvalidReason(e.getDescription());
            throw e;
        }
        return result;
    }

    public ValidatedIncident validateIncident(Incident body) {
        ValidatedIncident result = convert(body);
        try {
            validateIncidentState(body);
            result.setValid(true);
        } catch (SnowException e) {
            result.setValid(false);
            result.setInvalidReason(e.getDescription());
            throw e;
        }
        return result;
    }

    public ValidatedChangeRecord fetchAndValidateChangeRecord(String group, String changeRecord) {
        ChangeRecord cr = snowClient.getChangeRecord(changeRecord);
        ValidatedChangeRecord validated = convert(cr);
        try {
            validateChangeRecordStateAndDates(cr);
            validateAssignmentGroup(cr, group);
            validated.setValid(true);
        } catch (SnowException e) {
            validated.setValid(false);
            validated.setInvalidReason(e.getDescription());
            throw e;
        }
        return validated;
    }

    public CredentialsResponse validateChangeAndGetCreds(String group, String changeRecord) {
        ChangeRecord cr = snowClient.getChangeRecord(changeRecord);
        validateChangeRecordStateAndDates(cr);
        validateAssignmentGroup(cr, group);
        return credentials();
    }

    public ChangeRecord fetchRawChangeRecord(String changeRecord) {
        return snowClient.getChangeRecord(changeRecord);
    }

    public ValidatedIncident fetchAndValidateIncident(String incidentNumber) {
        Incident incident = snowClient.getIncident(incidentNumber);
        ValidatedIncident validated = convert(incident);
        try {
            validateIncidentState(incident);
            validated.setValid(true);
        } catch (SnowException e) {
            validated.setValid(false);
            validated.setInvalidReason(e.getDescription());
            throw e;
        }
        return validated;
    }

    public CredentialsResponse validateIncidentAndGetCreds(String incidentNumber) {
        Incident incident = snowClient.getIncident(incidentNumber);
        validateIncidentState(incident);
        return credentials();
    }

    public Incident fetchRawIncident(String incidentNumber) {
        return snowClient.getIncident(incidentNumber);
    }

    private void validateChangeRecordStateAndDates(ChangeRecord cr) {
        if (!("-2".equals(cr.getState()) || "-1".equals(cr.getState()) || "".equals(cr.getState()) || "-8".equals(cr.getState()))) {
            throw new SnowException(403, "Forbidden", "The requested change record is not in a valid state for deployment");
        }

        // SNOW dates were parsed with dayjs in Node; here we parse with java.time
        // Note: SNOW time strings might not include timezone. Fallback parsing without zone.
        try {
            OffsetDateTime start = parseSnowDate(cr.getStartDate());
            OffsetDateTime end = parseSnowDate(cr.getEndDate());
            OffsetDateTime now = OffsetDateTime.now();
            if (now.isBefore(start)) {
                throw new SnowException(403, "Forbidden", "The requested change record is not active yet. It will start at " + start);
            }
            if (now.isAfter(end)) {
                throw new SnowException(403, "Forbidden", "The requested change record expired at " + end);
            }
        } catch (SnowException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Failed to parse SNOW dates: start='{}' end='{}'", cr.getStartDate(), cr.getEndDate());
        }
    }

    private void validateAssignmentGroup(ChangeRecord cr, String group) {
        AssignmentGroup ag = snowClient.getAssignmentGroup(cr.getAssignmentGroup().getValue());
        if (ag == null) {
            throw new SnowException(404, "Not Found", "Couldn't find an entry for the associated assignment group");
        }
        if (!ag.getName().equals(group)) {
            throw new SnowException(403, "Forbidden", "The requested change record is not assigned to " + group + ". It is assigned to " + ag.getName());
        }
    }

    private void validateIncidentState(Incident incident) {
        if (!("1".equals(incident.getState()) || "2".equals(incident.getState()))) {
            throw new SnowException(403, "Forbidden", "The requested change record is not in a valid state for deployment");
        }
    }

    private OffsetDateTime parseSnowDate(String value) {
        try {
            return OffsetDateTime.parse(value);
        } catch (Exception ignored) {
        }
        return OffsetDateTime.parse(value + "+00:00", SNOW_DATE_FORMAT);
    }

    private CredentialsResponse credentials() {
        CredentialsResponse.Credentials creds = CredentialsResponse.Credentials.builder()
                .id(System.getProperty("prod.s3.access-key-id", System.getenv().getOrDefault("PROD_S3_ACCESS_KEY_ID", "")))
                .key(System.getProperty("unencrypted.all.prod.s3.access-key", System.getenv().getOrDefault("UNENCRYPTED__ALL__PROD_S3_ACCESS_KEY", "")))
                .build();
        return CredentialsResponse.builder().valid(true).credentials(creds).build();
    }

    private ValidatedChangeRecord convert(ChangeRecord cr) {
        ValidatedChangeRecord v = new ValidatedChangeRecord();
        v.setNumber(cr.getNumber());
        v.setStartDate(cr.getStartDate());
        v.setEndDate(cr.getEndDate());
        v.setAssignmentGroup(cr.getAssignmentGroup());
        v.setState(cr.getState());
        v.setDescription(cr.getDescription());
        v.setShortDescription(cr.getShortDescription());
        return v;
    }

    private ValidatedIncident convert(Incident i) {
        ValidatedIncident v = new ValidatedIncident();
        v.setNumber(i.getNumber());
        v.setAssignmentGroup(i.getAssignmentGroup());
        v.setState(i.getState());
        v.setDescription(i.getDescription());
        v.setShortDescription(i.getShortDescription());
        return v;
    }
}


