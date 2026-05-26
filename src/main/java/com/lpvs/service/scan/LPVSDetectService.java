/**
 * Copyright (c) 2022-2024, Samsung Electronics Co., Ltd. All rights reserved.
 *
 * Use of this source code is governed by a MIT license that can be
 * found in the LICENSE file.
 */
package com.lpvs.service.scan;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import com.lpvs.entity.report.LPVSReportBuilder;
import com.lpvs.entity.LPVSConflict;
import com.lpvs.service.LPVSGitHubConnectionService;
import com.lpvs.service.LPVSGitHubService;
import com.lpvs.service.LPVSLicenseService;
import com.lpvs.util.LPVSFileUtil;
import io.micrometer.common.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;
import com.lpvs.entity.LPVSFile;
import com.lpvs.entity.LPVSQueue;
import lombok.extern.slf4j.Slf4j;
import static com.lpvs.entity.report.LPVSReportBuilder.generatePdfFromHtml;
import static com.lpvs.entity.report.LPVSReportBuilder.saveHTMLToFile;

/**
 * Service class for detecting licenses in GitHub pull requests using a specified scanner.
 */
@Service
@Slf4j
public class LPVSDetectService {

    /**
     * Service responsible for establishing and managing connections to the GitHub API.
     */
    private LPVSGitHubConnectionService gitHubConnectionService;

    /**
     * Service responsible for license conflict analysis.
     */
    private LPVSLicenseService licenseService;

    /**
     * Service responsible for GitHub connection and operation.
     */
    private LPVSGitHubService gitHubService;

    /**
     * Service responsible for initialization of the scanner.
     */
    private LPVSScanService scanService;

    /**
     * Component responsible for the generation of HTML reports.
     */
    private LPVSReportBuilder reportBuilder;

    /**
     * Trigger value to start a single scan of a pull request (optional).
     */
    @Value("${github.pull.request:}")
    private String trigger;

    /**
     * Trigger value to start a single scan of local files or folder (optional).
     */
    @Value("${local.path:}")
    private String localPath;

    /**
     * Optional parameter to save html report to specified location.
     */
    @Value("${build.html.report:}")
    private String htmlReport;

    /**
     * Optional parameter to save pdf report to specified location.
     */
    @Value("${build.pdf.report:}")
    private String pdfReport;

    /**
     * Spring application context.
     */
    @Autowired
    ApplicationContext ctx;

    /**
     * Constructs an instance of LPVSDetectService with the specified parameters.
     *
     * @param scannerType             The type of license detection scanner.
     * @param isInternal              Flag indicating whether the scanner is internal or not.
     * @param gitHubConnectionService Service for connecting to the GitHub API.
     * @param licenseService          Service for license conflict analysis.
     * @param gitHubService           Service for GitHub connection and operation.
     * @param scanServiceFactory      Service for creating instance of the scanner.
     * @param reportBuilder           Service for generating HTML reports.
     */
    @Autowired
    public LPVSDetectService(@Value("${scanner:scanoss}") String scannerType, @Value("${internal:false}") boolean isInternal, LPVSGitHubConnectionService gitHubConnectionService, LPVSLicenseService licenseService, LPVSGitHubService gitHubService, LPVSScanServiceFactory scanServiceFactory, LPVSReportBuilder reportBuilder) {
        this.gitHubConnectionService = gitHubConnectionService;
        this.licenseService = licenseService;
        this.gitHubService = gitHubService;
        this.scanService = scanServiceFactory.createScanService(scannerType, isInternal);
        log.info("License detection scanner: " + scannerType);
        this.reportBuilder = reportBuilder;
    }

    /**
     * Event listener method triggered when the application is ready, runs a single license scan if triggered.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void runSingleScan() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Checks if the folder exists where the report will be saved.
     * @param reportPath the path to the report file
     * @return {@code true} if the folder exists and is a directory, otherwise {@code false}
     */
    private boolean checkFolderForReport(String reportPath) {
        File report = new File(HtmlUtils.htmlEscape(reportPath));
        String folderPath = report.getParent();
        if (folderPath == null) {
            folderPath = ".";
        }
        File folder = new File(folderPath);
        if (folder.exists() && folder.isDirectory()) {
            return true;
        }
        log.error("Error: The parent directory '" + folder.getPath() + "' does not exist.");
        return false;
    }

    /**
     * Creates a new LPVSQueue object with default values for a local scan.
     *
     * @return the new LPVSQueue object
     */
    private LPVSQueue getInternalQueueByLocalPath() {
        LPVSQueue queue = new LPVSQueue();
        queue.setDate(new Date());
        queue.setUserId("Single scan of local files run");
        queue.setReviewSystemType("local_scan");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd-HHmmss");
        String repoUrl = "local_scan_" + sdf.format(queue.getDate());
        queue.setRepositoryUrl(repoUrl);
        queue.setPullRequestUrl(repoUrl);
        return queue;
    }

    /**
     * Runs a license scan based on the selected scanner type.
     *
     * @param webhookConfig LPVSQueue configuration for the scan.
     * @param path          Local directory path for the scan.
     * @return List of LPVSFile objects representing the scan results.
     * @throws Exception if an error occurs during the scan.
     */
    public List<LPVSFile> runScan(LPVSQueue webhookConfig, String path) throws Exception {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
