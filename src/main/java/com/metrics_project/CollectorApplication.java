package com.metrics_project;

import com.metrics_project.client.AuthClient;
import com.metrics_project.client.slm.AttributesMode;
import com.metrics_project.config.ClientsProperties;
import com.metrics_project.service.ft.plans.FtIngestService;
import com.metrics_project.service.ft.runs.FtRunsDefectsIngestService;
import com.metrics_project.service.inno.InnoIngestService;
import com.metrics_project.service.slm.SlmIngestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Arrays;

@SpringBootApplication
@EnableConfigurationProperties(ClientsProperties.class)
public class CollectorApplication {
    private static final Logger log = LoggerFactory.getLogger(CollectorApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(CollectorApplication.class, args);
    }

    private boolean shouldRun(String[] args, String... allowedModes) {
        String mode = Arrays.stream(args)
                .filter(arg -> arg.startsWith("--mode="))
                .map(arg -> arg.substring("--mode=".length()))
                .findFirst()
                .orElse("all");

        for (String allowedMode : allowedModes) {
            if (allowedMode.equalsIgnoreCase(mode)) {
                return true;
            }
        }
        return false;
    }

    @Bean
    CommandLineRunner testDatabaseConnection(DataSource dataSource) {
        return args -> {
            if (!shouldRun(args, "defects", "all")) {
                return;
            }

            try (Connection conn = dataSource.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT current_database(), current_user")) {
                if (rs.next()) {
                    System.out.println("DB connection succeeded");
                    System.out.println("Database: " + rs.getString(1));
                    System.out.println("User: " + rs.getString(2));
                }
            } catch (Exception e) {
                System.err.println("DB connection error: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }

    @Bean
    CommandLineRunner runSlmIngest(
            AuthClient auth,
            SlmIngestService ingest,
            ClientsProperties clientsProperties
    ) {
        return args -> {
            if (!shouldRun(args, "defects", "all")) {
                return;
            }

            final int pageSize = 1000;
            final String query = "(area in ('PPWI','PPAP','PPAR','PPAN','PPARP', 'PPTS', 'TEAM', 'PULS', 'PPFW') and type='defect')";
            final String sort = "rank,asc";

            final var attributes = java.util.List.of(
                    "number", "name", "priority", "status",
                    "createDate", "updateDate", "dueDate",
                    "plannedDelivery_sfera", "fixDeadlineSLA",
                    "resolution", "detectionEnvironment_sfera", "detectedByTest",
                    "label", "estimation", "spent", 
                    "typeOfDefect", "type", "reasonMissingDefect",
                    "defectCreator_sfera", "customersGKI",
                    "area", "directLink", "systems", "createdBy", "techField"
            );

            var slm = clientsProperties.getSlm();
            String token = auth.loginSlm(slm.getUsername(), slm.getPassword());

            int total = ingest.ingestAll(
                    token,
                    pageSize,
                    query,
                    sort,
                    attributes,
                    AttributesMode.REPEATED
            );

            System.out.println("SLM ingest completed, total=" + total);
        };
    }

    @Bean
    CommandLineRunner runInnoDefectsIngest(
            InnoIngestService innoIngestService,
            ClientsProperties clientsProperties
    ) {
        return args -> {
            if (!shouldRun(args, "defects", "all")) {
                return;
            }

            var inno = clientsProperties.getInno();
            int total = innoIngestService.ingestAll(
                    inno.getUsername(),
                    inno.getPassword(),
                    1000
            );
            System.out.println("Inno vtb_defects ingest completed, total=" + total);
        };
    }

    @Bean
    CommandLineRunner runFtPlansIngest(
            FtIngestService svc,
            ClientsProperties clientsProperties
    ) {
        return args -> {
            if (!shouldRun(args, "testplan", "all")) {
                return;
            }

            var slm = clientsProperties.getSlm();
            int processed = svc.ingestAllPlans(
                    slm.getUsername(),
                    slm.getPassword(),
                    2000
            );
            System.out.println("FT plans ingested: " + processed);
        };
    }

    @Bean
    CommandLineRunner runFtRunsDefects(
            FtRunsDefectsIngestService svc,
            ClientsProperties clientsProperties
    ) {
        return args -> {
            if (!shouldRun(args, "testplan", "all")) {
                return;
            }

            var slm = clientsProperties.getSlm();
            int total = svc.ingestAllFailedCasesForAllRuns(
                    slm.getUsername(),
                    slm.getPassword(),
                    2000,
                    1000
            );
            System.out.println("Loaded cases: " + total);
        };
    }
}
