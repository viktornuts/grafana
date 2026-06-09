package com.metrics_project.service.slm;

import com.metrics_project.client.slm.AttributesMode;
import com.metrics_project.client.slm.DefectsClientSlm;
import com.metrics_project.domain.slm.SlmDefectRepository;
import com.metrics_project.dto.slm.DefectPageSlm;
import com.metrics_project.dto.slm.DefectSlmDto;
import com.metrics_project.service.slm.SlmDefectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SlmIngestService {

    private final DefectsClientSlm client;
    private final SlmDefectRepository repo;
    private final SlmDefectMapper mapper;

    public SlmIngestService(DefectsClientSlm client, SlmDefectRepository repo, SlmDefectMapper mapper) {
        this.client = client;
        this.repo = repo;
        this.mapper = mapper;
    }

    /** Инжест с атрибутами: крутит страницы и делает upsert */
    public int ingestAll(String bearer, int pageSize,
                         String query, String sort,
                         List<String> attributes, AttributesMode mode) {
        int page = 0;
        int total = 0;

        while (true) {
            DefectPageSlm resp = client.fetchDefectsPage(bearer, page, pageSize, query, sort, attributes, mode);
            if (resp == null || resp.content() == null || resp.content().isEmpty()) break;

            upsertBatch(resp.content());
            total += resp.content().size();

            page++;
            // если сервер отдаёт totalPages — используем это, чтобы не дергать лишнего
            if (resp.totalPages() != null && page >= resp.totalPages()) break;
        }

        return total;
    }

    /** Upsert одной страницы */
    @Transactional
    public void upsertBatch(List<DefectSlmDto> page) {
        for (var d : page) {
            if (d.number() == null || d.number().isBlank()) continue;
            var e = repo.findByNumber(d.number()).orElse(null);
            e = mapper.toEntity(d, e);
            repo.save(e);
        }
        repo.flush();
    }
}