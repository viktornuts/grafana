package com.metrics_project.service.inno;

import com.metrics_project.client.AuthClient;

import com.metrics_project.client.inno.DefectsClientInno;
import com.metrics_project.client.slm.AttributesMode;
import com.metrics_project.domain.inno.VtbDefectEntity;
import com.metrics_project.domain.inno.VtbDefectRepository;
import com.metrics_project.dto.inno.DefectInnoDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InnoIngestService {

    private final AuthClient authClient;
    private final DefectsClientInno client;
    private final VtbDefectRepository repo;
    private final InnoDefectMapper mapper;

    public InnoIngestService(AuthClient authClient,
                             DefectsClientInno client,
                             VtbDefectRepository repo,
                             InnoDefectMapper mapper) {
        this.authClient = authClient;
        this.client = client;
        this.repo = repo;
        this.mapper = mapper;
    }

    @Transactional
    public int ingestAll(String username, String password, int pageSize) {
        String token = authClient.loginInno(username, password);

        final String query = "area in ('PPWI', 'PPAP', 'PPAR', 'UARCH', 'COMMANDOS', 'PPQG', 'PPRC', 'PPTS', 'PPFW', 'PPWF') and type='defect' and detectionEnvironment in ('PREPROD','ИФТ','ПРОМ', 'СТ','HOTFIX', 'DEV','НТ')";
        final String sort  = "rank,asc";

        final var ATTRS = List.of(
                "number","name","priority","status",
                "createDate","updateDate",
                "area","detectionEnvironment","resolution",
                "label","systems","id","state","rank","createdBy","solving4LPlanTime","type","detectedInSystem",
                "serviceClass","actualSprint","archTaskReason","component","links","subSystems","streamConsumer",
                "streamOwner","projectConsumer","affectedInVersion","estimation","worklog"
        );

        final int[] total = {0};

        client.forEachPage(token, pageSize, query, sort, ATTRS, AttributesMode.REPEATED, page -> {
            upsertBatch(page);
            total[0] += page.size();
        });

        return total[0];
    }

    @Transactional
    public void upsertBatch(List<DefectInnoDto> page) {
        for (DefectInnoDto d : page) {
            if (d.number() == null || d.number().isBlank()) continue;

            VtbDefectEntity e = repo.findByNumber(d.number()).orElse(null);
            e = mapper.toEntity(d, e);
            repo.save(e);
        }
        repo.flush();
    }



}
