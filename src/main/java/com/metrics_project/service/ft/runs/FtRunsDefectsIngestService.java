package com.metrics_project.service.ft.runs;

import com.metrics_project.client.AuthClient;
import com.metrics_project.client.ft.FtClient;
import com.metrics_project.domain.ft.runs.FtTestRunDefectEntity;
import com.metrics_project.domain.ft.runs.FtTestRunDefectRepository;
import com.metrics_project.dto.ft.runs.FtTestRunPageDto;
import com.metrics_project.dto.ft.runs.FtTestRunDto;
import com.metrics_project.dto.ft.runs.FtTestRunCasePageDto;
import com.metrics_project.dto.ft.runs.FtTestRunCaseDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

@Service
public class FtRunsDefectsIngestService {

    private final AuthClient authClient;
    private final FtClient ftClient;
    private final FtTestRunDefectRepository repo;

    public FtRunsDefectsIngestService(AuthClient authClient,
                                      FtClient ftClient,
                                      FtTestRunDefectRepository repo) {
        this.authClient = authClient;
        this.ftClient = ftClient;
        this.repo = repo;
    }

    /**
     * Основной метод: логинимся, обходим все test runs, для каждого
     * забираем test-plan-cases и пишем все FAILED в БД.
     */
    public int ingestAllFailedCasesForAllRuns(String username, String password,
                                              int runPageSize, int casesPageSize) {
        // "хранилище" токена, чтобы можно было обновить его внутри вложенных вызовов
        final String[] tokenHolder = { authClient.loginSlm(username, password) };

        int page = 0;
        int totalInserted = 0;

        while (true) {
            FtTestRunPageDto runsPage;

            try {
                runsPage = ftClient.fetchTestRuns(tokenHolder[0], page, runPageSize);
            } catch (HttpClientErrorException.Unauthorized unauth) {
                // токен протух → берём новый
                System.out.println("FT RUNS: 401 Unauthorized при получении списка ранов, обновляем токен…");
                tokenHolder[0] = authClient.loginSlm(username, password);

                // один ретрай
                runsPage = ftClient.fetchTestRuns(tokenHolder[0], page, runPageSize);
            } catch (RestClientException e) {
                System.out.printf("FT RUNS: ошибка при получении списка ранов (page=%d): %s%n",
                        page, e.getMessage());
                break;
            }

            if (runsPage == null || runsPage.content() == null || runsPage.content().isEmpty()) {
                break;
            }

            System.out.printf("FT RUNS: page=%d, items=%d, totalPages=%d%n",
                    runsPage.page(), runsPage.content().size(), runsPage.totalPages());

            for (FtTestRunDto run : runsPage.content()) {
                String runCode  = run.testRunCode();
                String planCode = run.parentTestPlan() != null ? run.parentTestPlan().code() : null;
                if (runCode == null || runCode.isBlank()) continue;

                try {
                    totalInserted += ingestCasesForRunWithTokenHolder(tokenHolder, username, password,
                            planCode, runCode, casesPageSize);
                } catch (Exception e) {
                    System.out.printf(
                            "FT RUNS: ошибка при обработке run=%s, plan=%s → %s%n",
                            runCode, planCode, e.getMessage()
                    );
                }
            }

            page++;
            if (runsPage.totalPages() != null && page >= runsPage.totalPages()) {
                break;
            }
        }

        return totalInserted;
    }

    /**
     * Для одного testRunCode обходим его test-plan-cases и сохраняем только FAILED.
     */
    @Transactional
    public int ingestFailedCasesForRun(String token,
                                       String planCode,
                                       String runCode,
                                       int pageSize) {
        int page = 0;
        int inserted = 0;

        while (true) {
            FtTestRunCasePageDto casesPage;
            try {
                casesPage = ftClient.fetchTestRunCases(token, runCode, page, pageSize);
            } catch (HttpClientErrorException.NotFound nf) {
                System.out.printf(
                        "FT CASES: run=%s, plan=%s → 404 NOT FOUND, пропускаем этот run%n",
                        runCode, planCode
                );
                return inserted;
            } catch (HttpClientErrorException e) {
                System.out.printf(
                        "FT CASES: run=%s, plan=%s → Http %d (%s), пропускаем этот run%n",
                        runCode, planCode, e.getStatusCode().value(), e.getStatusText()
                );
                return inserted;
            } catch (RestClientException e) {
                System.out.printf(
                        "FT CASES: run=%s, plan=%s → ошибка клиента (%s), пропускаем этот run%n",
                        runCode, planCode, e.getMessage()
                );
                return inserted;
            }

            if (casesPage == null || casesPage.content() == null || casesPage.content().isEmpty()) {
                break;
            }

            for (FtTestRunCaseDto c : casesPage.content()) {


                String caseId = c.testCaseId();
                if (caseId == null || caseId.isBlank()) continue;

                FtTestRunDefectEntity e = repo
                        .findByTestRunIdAndTestCaseId(runCode, caseId)
                        .orElseGet(FtTestRunDefectEntity::new);

                e.setTestPlanId(planCode);
                e.setTestRunId(runCode);
                e.setTestCaseId(caseId);
                e.setTestCaseName(c.name());

                if (c.section() != null) {
                    e.setSectionId(c.section().id());
                    e.setSectionNameCode(c.section().name());
                } else {
                    e.setSectionId(null);
                    e.setSectionNameCode(null);
                }

                // берём "последний статус" из массива lastStatuses
                String lastStatus = null;
                if (c.lastStatuses() != null && !c.lastStatuses().isEmpty()) {
                    lastStatus = c.lastStatuses().get(c.lastStatuses().size() - 1);
                }
                e.setLastStatuses(lastStatus);

                repo.save(e);
                inserted++;
            }

            page++;
            if (casesPage.totalPages() != null && page >= casesPage.totalPages()) {
                break;
            }
        }

        repo.flush();
        return inserted;
    }

    //Обновляем токен если необходимо
    @Transactional
    public int ingestCasesForRunWithTokenHolder(String[] tokenHolder,
                                                String username,
                                                String password,
                                                String planCode,
                                                String runCode,
                                                int pageSize) {
        int page = 0;
        int inserted = 0;

        while (true) {
            FtTestRunCasePageDto casesPage;

            try {
                casesPage = ftClient.fetchTestRunCases(tokenHolder[0], runCode, page, pageSize);
            } catch (HttpClientErrorException.Unauthorized unauth) {
                System.out.printf(
                        "FT CASES: run=%s, plan=%s → 401 Unauthorized, обновляем токен…%n",
                        runCode, planCode
                );
                // получаем новый токен
                tokenHolder[0] = authClient.loginSlm(username, password);

                // один ретрай с новым токеном
                casesPage = ftClient.fetchTestRunCases(tokenHolder[0], runCode, page, pageSize);
            } catch (HttpClientErrorException.NotFound nf) {
                System.out.printf(
                        "FT CASES: run=%s, plan=%s → 404 NOT FOUND, пропускаем этот run%n",
                        runCode, planCode
                );
                return inserted;
            } catch (HttpClientErrorException e) {
                System.out.printf(
                        "FT CASES: run=%s, plan=%s → Http %d (%s), пропускаем этот run%n",
                        runCode, planCode, e.getStatusCode().value(), e.getStatusText()
                );
                return inserted;
            } catch (RestClientException e) {
                System.out.printf(
                        "FT CASES: run=%s, plan=%s → ошибка клиента (%s), пропускаем этот run%n",
                        runCode, planCode, e.getMessage()
                );
                return inserted;
            }

            if (casesPage == null || casesPage.content() == null || casesPage.content().isEmpty()) {
                break;
            }

            for (FtTestRunCaseDto c : casesPage.content()) {
                String caseId = c.testCaseId();
                if (caseId == null || caseId.isBlank()) continue;

                FtTestRunDefectEntity e = repo
                        .findByTestRunIdAndTestCaseId(runCode, caseId)
                        .orElseGet(FtTestRunDefectEntity::new);

                e.setTestPlanId(planCode);
                e.setTestRunId(runCode);
                e.setTestCaseId(caseId);
                e.setTestCaseName(c.name());

                if (c.section() != null) {
                    e.setSectionId(c.section().id());
                    e.setSectionNameCode(c.section().name());
                } else {
                    e.setSectionId(null);
                    e.setSectionNameCode(null);
                }

                // последний статус
                String lastStatus = null;
                if (c.lastStatuses() != null && !c.lastStatuses().isEmpty()) {
                    lastStatus = c.lastStatuses().get(c.lastStatuses().size() - 1);
                }
                e.setLastStatuses(lastStatus);

                repo.save(e);
                inserted++;
            }

            page++;
            if (casesPage.totalPages() != null && page >= casesPage.totalPages()) {
                break;
            }
        }

        repo.flush();
        return inserted;
    }
}
