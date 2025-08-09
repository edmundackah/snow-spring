package com.example.snowbroker.client;

import com.example.snowbroker.config.FeignClientConfig;
import com.example.snowbroker.model.snow.SnowAssignmentGroup;
import com.example.snowbroker.model.snow.SnowChangeRecord;
import com.example.snowbroker.model.snow.SnowIncident;
import com.example.snowbroker.model.snow.SnowResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "snowTableClient", url = "${snow.url}", configuration = FeignClientConfig.class)
public interface SnowTableClient {

    @GetMapping("${snow.endpoints.change-request:/api/now/table/change_request}")
    SnowResult<SnowChangeRecord> getChangeRequest(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth,
            @RequestParam("number") String number,
            @RequestParam("sysparm_limit") String limit,
            @RequestParam("sysparm_fields") String fields
    );

    @GetMapping("${snow.endpoints.incident:/api/now/table/incident}")
    SnowResult<SnowIncident> getIncident(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth,
            @RequestParam("number") String number,
            @RequestParam("sysparm_limit") String limit,
            @RequestParam("sysparm_fields") String fields
    );

    @GetMapping("${snow.endpoints.assignment-group:/api/now/table/sys_user_group}")
    SnowResult<SnowAssignmentGroup> getAssignmentGroup(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth,
            @RequestParam("sys_id") String sysId,
            @RequestParam("sysparm_limit") String limit,
            @RequestParam("sysparm_fields") String fields
    );
}