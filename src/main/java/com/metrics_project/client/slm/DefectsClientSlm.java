package com.metrics_project.client.slm;

import com.metrics_project.dto.slm.DefectPageSlm;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DefectsClientSlm {

    private final RestClient slm;

    public DefectsClientSlm(@Qualifier("restClient_slm") RestClient slm) {
        this.slm = slm;
    }

    public DefectPageSlm fetchDefectsPage(
            String token, int page, int size,
            String query, String sort,
            java.util.List<String> attributes,
            AttributesMode mode
    ) {
        return slm.get()
                .uri(uri -> {
                    var b = uri.path("/app/tasks/api/v1/entity-views")
                            .queryParam("query", query)
                            .queryParam("page", page)
                            .queryParam("size", size)
                            .queryParam("sort", sort);
                    if (attributes != null && !attributes.isEmpty()) {
                        if (mode == AttributesMode.COMMA_SEPARATED) {
                            b = b.queryParam("attributes", String.join(",", attributes));
                        } else {
                            b = b.queryParam("attributes", attributes.toArray());
                        }
                    }
                    return b.build();
                })
                .header("Authorization", "Bearer " + token)
                .header("Cookie", "ACCESS_TOKEN=" + token)
                .retrieve()
                .body(DefectPageSlm.class);
    }
}