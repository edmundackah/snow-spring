package com.example.snowbroker.karate;

import com.intuit.karate.junit5.Karate;

class ParityTestRunner {

    @Karate.Test
    Karate change() {
        return Karate.run("ChangeRecordValidation", "ChangeRecordCredentials")
                .relativeTo(getClass());
    }

    @Karate.Test
    Karate incident() {
        return Karate.run("IncidentValidation", "IncidentCredentials")
                .relativeTo(getClass());
    }
}
