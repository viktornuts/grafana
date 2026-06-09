package com.metrics_project.client.ft;

import com.metrics_project.dto.ft.plans.FtTestPlanPage;
import com.metrics_project.dto.ft.runs.FtTestRunCasePageDto;
import com.metrics_project.dto.ft.runs.FtTestRunPageDto;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class FtClient {

    private final RestClient slm;

    public FtClient(@Qualifier("restClient_slm") RestClient slm) {
        this.slm = slm;
    }

    public FtTestPlanPage fetchTestPlans(String token, int page, int size) {
        return slm.get()
                .uri(uri -> uri
                        .path("/app/testing/api/v1/projects/SFR_PPKMS/test-plans")
                        .queryParam("sort", "testedProduct,asc")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build()
                )
                .header("Authorization", "Bearer " + token)
                .header("Cookie", "ACCESS_TOKEN=" + token)
                .retrieve()
                .body(FtTestPlanPage.class);
    }

    public FtTestRunPageDto fetchTestRuns(String token, int page, int size) {
        return slm.get()
                .uri(uri -> uri
                        .path("/app/testing/api/v1/projects/SFR_PPKMS/test-runs")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .queryParam("sort", "number,desc")
                        .build()
                )
                .header("Authorization", "Bearer " + token)
                .header("Cookie", "ACCESS_TOKEN=" + token)
                .retrieve()
                .body(FtTestRunPageDto.class);
    }

    public FtTestRunCasePageDto fetchTestRunCases(String token, String testRunCode, int page, int size) {
        return slm.get()
                .uri(uri -> uri
                        .path("/app/testing/api/v1/test-runs/" + testRunCode + "/test-plan-cases")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build()
                )
                .header("Authorization", "Bearer " + token)
                .header("Cookie", "ACCESS_TOKEN=" + token)
                .retrieve()
                .body(FtTestRunCasePageDto.class);
    }
}
