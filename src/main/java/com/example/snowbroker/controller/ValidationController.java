package com.example.snowbroker.controller;

import com.example.snowbroker.model.CredentialsResponse;
import com.example.snowbroker.model.ErrorResponse;
import com.example.snowbroker.model.ValidatedChangeRecord;
import com.example.snowbroker.model.ValidatedIncident;
import com.example.snowbroker.service.ValidationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@Validated
@RequiredArgsConstructor
@Tag(name = "Service Now Broker Service", description = "Broker API to validate change records and incidents against ServiceNow")
public class ValidationController {

    private final ValidationService validationService;

    @GetMapping("/change/{group}/{changeRecord}")
    @Operation(
            summary = "Returns metadata and validation status for a change record",
            description = "Validates supplied change record is in a valid state, within its scheduled window, and assigned to the requested group"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Change record details with validation result",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ValidatedChangeRecord.class),
                            examples = @ExampleObject(name = "Example",
                                    value = "{\n  \"valid\": true,\n  \"number\": \"CHG0001234\",\n  \"state\": \"-2\",\n  \"start_date\": \"2099-01-01 00:00:00\",\n  \"end_date\": \"2099-01-02 00:00:00\",\n  \"assignment_group\": { \"value\": \"abcd1234\" },\n  \"description\": \"Test change\",\n  \"short_description\": \"Test\"\n}"))),
            @ApiResponse(responseCode = "404", description = "Change not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "NotFound",
                                    value = "{\n  \"status\": 404,\n  \"error\": \"Not Found\",\n  \"description\": \"Couldn't find a change record with the supplied reference\"\n}"))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ServerError",
                                    value = "{\n  \"status\": 500,\n  \"error\": \"Internal Server Error\",\n  \"description\": \"There was an error\"\n}")))
    })
    public ResponseEntity<ValidatedChangeRecord> getChange(
            @Parameter(description = "The assignment group to validate against", required = true, example = "MyGroup")
            @PathVariable String group,
            @Parameter(description = "The change record number you wish to verify", required = true, example = "CHG0001234")
            @PathVariable String changeRecord) {
        return ResponseEntity.ok(validationService.fetchAndValidateChangeRecord(group, changeRecord));
    }

    @GetMapping("/validate/change/{group}/{changeRecord}")
    @Operation(summary = "Validate a change record and return S3 credentials if valid")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credentials result",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CredentialsResponse.class),
                            examples = @ExampleObject(name = "Example",
                                    value = "{\n  \"valid\": true,\n  \"credentials\": { \n    \"id\": \"AKIA...\",\n    \"key\": \"secret\"\n  }\n}"))),
            @ApiResponse(responseCode = "404", description = "Change not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "NotFound",
                                    value = "{\n  \"status\": 404,\n  \"error\": \"Not Found\",\n  \"description\": \"Couldn't find a change record with the supplied reference\"\n}"))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ServerError",
                                    value = "{\n  \"status\": 500,\n  \"error\": \"Internal Server Error\",\n  \"description\": \"There was an error\"\n}")))
    })
    public ResponseEntity<CredentialsResponse> validateChangeAndGetCreds(
            @Parameter(description = "The assignment group to validate against", required = true, example = "MyGroup")
            @PathVariable String group,
            @Parameter(description = "The change record number you wish to verify", required = true, example = "CHG0001234")
            @PathVariable String changeRecord) {
        return ResponseEntity.ok(validationService.validateChangeAndGetCreds(group, changeRecord));
    }

    @GetMapping("/incident/{incident}")
    @Operation(
            summary = "Returns incident metadata and validation status",
            description = "Validates supplied incident is open or in progress"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Provides details of the incident and whether it's valid",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ValidatedIncident.class),
                            examples = @ExampleObject(name = "Example",
                                    value = "{\n  \"valid\": true,\n  \"number\": \"INC123456\",\n  \"state\": \"1\",\n  \"assignment_group\": { \"value\": \"abcd1234\" },\n  \"description\": \"Test incident\",\n  \"short_description\": \"Test\"\n}"))),
            @ApiResponse(responseCode = "404", description = "Incident not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "NotFound",
                                    value = "{\n  \"status\": 404,\n  \"error\": \"Not Found\",\n  \"description\": \"Couldn't find an incident with the supplied reference\"\n}"))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ServerError",
                                    value = "{\n  \"status\": 500,\n  \"error\": \"Internal Server Error\",\n  \"description\": \"There was an error\"\n}")))
    })
    public ResponseEntity<ValidatedIncident> getIncident(
            @Parameter(description = "The incident number you wish to verify", required = true, example = "INC123456")
            @PathVariable String incident) {
        return ResponseEntity.ok(validationService.fetchAndValidateIncident(incident));
    }

    @GetMapping("/validate/incident/{incident}")
    @Operation(summary = "Validates an incident and returns S3 credentials if valid")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credentials result",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CredentialsResponse.class),
                            examples = @ExampleObject(name = "Example",
                                    value = "{\n  \"valid\": true,\n  \"credentials\": { \n    \"id\": \"AKIA...\",\n    \"key\": \"secret\"\n  }\n}"))),
            @ApiResponse(responseCode = "404", description = "Incident not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "NotFound",
                                    value = "{\n  \"status\": 404,\n  \"error\": \"Not Found\",\n  \"description\": \"Couldn't find an incident with the supplied reference\"\n}"))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ServerError",
                                    value = "{\n  \"status\": 500,\n  \"error\": \"Internal Server Error\",\n  \"description\": \"There was an error\"\n}")))
    })
    public ResponseEntity<CredentialsResponse> validateIncidentAndGetCreds(
            @Parameter(description = "The incident number you wish to verify", required = true, example = "INC123456")
            @PathVariable String incident) {
        return ResponseEntity.ok(validationService.validateIncidentAndGetCreds(incident));
    }
}


