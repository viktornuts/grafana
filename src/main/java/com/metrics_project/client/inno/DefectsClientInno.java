package com.metrics_project.client.inno;



import com.metrics_project.client.slm.AttributesMode;
import com.metrics_project.dto.inno.DefectInnoDto;
import com.metrics_project.dto.inno.DefectPageInno;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.function.Consumer;

@Component
public class DefectsClientInno {

    private final RestClient inno;

    public DefectsClientInno(@Qualifier("restClient_inno") RestClient inno) {
        this.inno = inno;
    }

    public DefectPageInno fetchPage(
            String bearer,
            int page,
            int size,
            String query,
            String sort,
            List<String> attributes,
            AttributesMode mode
    ) {
        return inno.get()
                .uri(uri -> {
                    var b = uri
                            .path("/app/tasks/api/v1/entity-views")
                            .queryParam("page", page)
                            .queryParam("size", size);

                    if (query != null && !query.isBlank()) {
                        b.queryParam("query", query);
                    }
                    if (sort != null && !sort.isBlank()) {
                        b.queryParam("sort", sort);
                    }

                    if (attributes != null && !attributes.isEmpty()) {
                        if (mode == AttributesMode.REPEATED) {
                            for (String a : attributes) {
                                b.queryParam("attributes", a);
                            }
                        } else {
                            b.queryParam("attributes", String.join(",", attributes));
                        }
                    }

                    return b.build();
                })
                .header("Authorization", "Bearer " + bearer)
                .header("Cookie", "ACCESS_TOKEN=" + bearer)
                .retrieve()
                .body(DefectPageInno.class);
    }

    public void forEachPage(
            String bearer,
            int pageSize,
            String query,
            String sort,
            List<String> attributes,
            AttributesMode mode,
            Consumer<List<DefectInnoDto>> consumer
    ) {
        int page = 0;
        while (true) {
            DefectPageInno resp = fetchPage(bearer, page, pageSize, query, sort, attributes, mode);
            if (resp == null || resp.content() == null || resp.content().isEmpty()) break;

            consumer.accept(resp.content());

            page++;
            if (resp.totalPages() != null && page >= resp.totalPages()) break;
        }
    }
}
