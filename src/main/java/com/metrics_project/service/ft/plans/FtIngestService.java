package com.metrics_project.service.ft.plans;

import com.metrics_project.client.AuthClient;
import com.metrics_project.client.ft.FtClient;
import com.metrics_project.domain.ft.plans.FtTestPlanRepository;
import com.metrics_project.dto.ft.plans.FtTestPlanPage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FtIngestService {

    private final AuthClient auth;
    private final FtClient ft;
    private final FtTestPlanRepository repo;
    private final FtTestPlanMapper mapper;

    public FtIngestService(AuthClient auth, FtClient ft, FtTestPlanRepository repo, FtTestPlanMapper mapper) {
        this.auth = auth; this.ft = ft; this.repo = repo; this.mapper = mapper;
    }

    /** Возвращает сколько элементов обработано. */
    public int ingestAllPlans(String username, String password, int pageSize) {
        String token = auth.loginSlm(username, password);

        int page = 0, total = 0;
        while (true) {
            FtTestPlanPage p = ft.fetchTestPlans(token, page, pageSize);
            if (p == null || p.content() == null || p.content().isEmpty()) break;

            upsertBatchPlans(p);
            total += p.content().size();

            page++;
            if (page >= p.totalPages()) break;
        }
        return total;
    }

    @Transactional
    public void upsertBatchPlans(FtTestPlanPage p) {
        p.content().forEach(d -> {
            var e = repo.findByTestPlanCode(d.testPlanCode()).orElse(null);
            e = mapper.toEntity(d, e);
            // гарантируем NOT NULL start_date
            if (e.getStartDate() == null && e.getFinishDate() != null) {
                e.setStartDate(e.getFinishDate());
            }
            repo.save(e);
        });
        repo.flush();
    }
}
