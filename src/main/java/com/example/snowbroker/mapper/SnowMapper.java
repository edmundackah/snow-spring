package com.example.snowbroker.mapper;

import com.example.snowbroker.model.AssignmentGroup;
import com.example.snowbroker.model.ChangeRecord;
import com.example.snowbroker.model.Incident;
import com.example.snowbroker.model.RefValue;
import com.example.snowbroker.model.snow.SnowAssignmentGroup;
import com.example.snowbroker.model.snow.SnowChangeRecord;
import com.example.snowbroker.model.snow.SnowIncident;
import org.mapstruct.Mapper;
import org.mapstruct.Builder;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface SnowMapper {

    default ChangeRecord toChangeRecord(SnowChangeRecord src) {
        if (src == null) return null;
        RefValue ag = src.getAssignmentGroup() != null ? RefValue.builder().value(src.getAssignmentGroup().getValue()).build() : null;
        return ChangeRecord.builder()
                .number(src.getNumber())
                .startDate(src.getStartDate())
                .endDate(src.getEndDate())
                .assignmentGroup(ag)
                .state(src.getState())
                .description(src.getDescription())
                .shortDescription(src.getShortDescription())
                .build();
    }

    default Incident toIncident(SnowIncident src) {
        if (src == null) return null;
        RefValue ag = src.getAssignmentGroup() != null ? RefValue.builder().value(src.getAssignmentGroup().getValue()).build() : null;
        return Incident.builder()
                .number(src.getNumber())
                .assignmentGroup(ag)
                .state(src.getState())
                .description(src.getDescription())
                .shortDescription(src.getShortDescription())
                .build();
    }

    default AssignmentGroup toAssignmentGroup(SnowAssignmentGroup src) {
        if (src == null) return null;
        return AssignmentGroup.builder()
                .sysId(src.getSysId())
                .name(src.getName())
                .build();
    }
}


