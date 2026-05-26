/**
 * Copyright (c) 2022-2025, Samsung Electronics Co., Ltd. All rights reserved.
 *
 * Use of this source code is governed by a MIT license that can be
 * found in the LICENSE file.
 */
package com.lpvs.service;

import com.lpvs.entity.*;
import com.lpvs.repository.LPVSLicenseConflictRepository;
import com.lpvs.repository.LPVSLicenseRepository;
import com.lpvs.util.LPVSExitHandler;
import com.lpvs.util.LPVSPayloadUtil;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.*;

/**
 * Service class for managing licenses and license conflicts.
 *
 * It provides methods to retrieve licenses from a database, check for license conflicts,
 * and handle license-related operations.
 */
@Service
@Slf4j
public class LPVSLicenseService {

    /**
     * Property name for specifying the source of license conflicts.
     */
    private static final String LICENSE_CONFLICT_SOURCE_PROP_NAME = "license_conflict";

    /**
     * Environment variable name for specifying the source of license conflicts.
     */
    private static final String LICENSE_CONFLICT_SOURCE_ENV_VAR_NAME = "LPVS_LICENSE_CONFLICT";

    /**
     * Default source of license conflicts.
     */
    private static final String LICENSE_CONFLICT_SOURCE_DEFAULT = "db";

    /**
     * Source of license conflicts.
     */
    public String licenseConflictsSource;

    /**
     * List of licenses loaded from the database.
     */
    private List<LPVSLicense> licenses = new ArrayList<>();

    /**
     * List of license conflicts loaded from the database.
     */
    private List<LPVSConflict<String, String>> licenseConflicts = new ArrayList<>();

    /**
     * Handler for exiting the application.
     */
    private LPVSExitHandler exitHandler;

    /**
     * URL of the source of the new licenses.
     */
    @Value("${license_source:}")
    private String osoriDbUrl;

    /**
     * Flag to indicate if this is an internal LPVS instance.
     */
    @Value("${internal:false}")
    private boolean internalMode;

    /**
     * The object used to make HTTP requests to the OSORI DB.
     */
    private OsoriConnection osoriConnection = new OsoriConnection();

    /**
     * Repository for accessing and managing LPVSLicense entities in the database.
     */
    @Autowired
    private LPVSLicenseRepository lpvsLicenseRepository;

    /**
     * Repository for accessing and managing LPVSLicenseConflict entities in the database.
     */
    @Autowired
    private LPVSLicenseConflictRepository lpvsLicenseConflictRepository;

    /**
     * Constructs an instance of LPVSLicenseService with the specified license conflicts source and exit handler.
     *
     * @param licenseConflictsSource Source of license conflicts.
     * @param exitHandler            Handler for exiting the application.
     */
    @Autowired
    public LPVSLicenseService(@Value("${" + LICENSE_CONFLICT_SOURCE_PROP_NAME + ":" + LICENSE_CONFLICT_SOURCE_DEFAULT + "}") String licenseConflictsSource, LPVSExitHandler exitHandler) {
        this.licenseConflictsSource = licenseConflictsSource;
        this.exitHandler = exitHandler;
        this.osoriConnection = new OsoriConnection();
    }

    /**
     * Load all license conflicts from the database.
     */
    private void loadLicenseConflicts() {
        List<LPVSLicenseConflict> conflicts = lpvsLicenseConflictRepository.findAll();
        for (LPVSLicenseConflict conflict : conflicts) {
            LPVSConflict<String, String> conf = new LPVSConflict<>(conflict.getConflictLicense().getSpdxId(), conflict.getRepositoryLicense().getSpdxId());
            if (!licenseConflicts.contains(conf)) {
                licenseConflicts.add(conf);
            }
        }
    }

    /**
     * Initializes the LPVSLicenseService by loading licenses and license conflicts from the database.
     */
    @PostConstruct
    private void init() {
        licenseConflictsSource = (licenseConflictsSource == null || licenseConflictsSource.equals(LICENSE_CONFLICT_SOURCE_DEFAULT)) && System.getenv(LICENSE_CONFLICT_SOURCE_ENV_VAR_NAME) != null && !System.getenv(LICENSE_CONFLICT_SOURCE_ENV_VAR_NAME).isEmpty() ? System.getenv(LICENSE_CONFLICT_SOURCE_ENV_VAR_NAME) : licenseConflictsSource;
        if (licenseConflictsSource == null || licenseConflictsSource.isEmpty()) {
            log.error(LICENSE_CONFLICT_SOURCE_ENV_VAR_NAME + "(" + LICENSE_CONFLICT_SOURCE_PROP_NAME + ") is not set");
            exitHandler.exit(-1);
        } else {
            try {
                // 1. Load licenses from DB
                licenses = lpvsLicenseRepository.findAll();
                // print info
                log.info("LICENSES: loaded " + licenses.size() + " licenses from DB.");
                // 2. Load license conflicts
                licenseConflicts = new ArrayList<>();
                if (licenseConflictsSource.equalsIgnoreCase("db")) {
                    loadLicenseConflicts();
                    // print info
                    log.info("LICENSE CONFLICTS: loaded " + licenseConflicts.size() + " license conflicts from DB.");
                }
            } catch (Exception ex) {
                log.warn("LICENSES and LICENSE CONFLICTS are not loaded.");
                log.error(ex.getMessage());
                licenses = new ArrayList<>();
                licenseConflicts = new ArrayList<>();
            }
        }
    }

    /**
     * This method reloads licenses and license conflicts from database tables if the
     * licenses list in case of single scan triggered and used in memory database.
     */
    public void reloadFromTables() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Finds a license by SPDX identifier.
     *
     * @param name SPDX identifier of the license.
     * @return LPVSLicense object if found, otherwise null.
     */
    protected LPVSLicense findLicenseBySPDX(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Adds a license to the list of licenses.
     *
     * @param license The license to add.
     */
    protected void addLicenseToList(LPVSLicense license) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Finds a license by its name.
     *
     * @param name The name of the license.
     * @return LPVSLicense object if found, otherwise null.
     */
    protected LPVSLicense findLicenseByName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Gets a license object from the database using the specified license SPDX ID and license name.
     * @param licenseSpdxId The license SPDX ID to search for
     * @param licenseName The license name to use if the license is not found in the database
     * @return The license object that was found or created
     */
    public LPVSLicense getLicenseBySpdxIdAndName(String licenseSpdxId, Optional<String> licenseName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Search for a license with the given SPDX identifier in the OSORI database.
     *
     * @param licenseSpdxId The SPDX identifier of the license to search for.
     * @return The LPVSLicense object if the license is found in the OSORI database, otherwise null.
     */
    public LPVSLicense findLicenseInOsoriDB(String licenseSpdxId) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Search for a license using the given SPDX identifier and license name. It first tries to find the license by its
     * SPDX identifier, and if that fails, it checks by the license name and alternative names.
     *
     * @param licenseSpdxId The SPDX identifier of the license to search for.
     * @param licenseName   The name or alternative name of the license to search for.
     * @return The LPVSLicense object if the license is found, otherwise null.
     */
    public LPVSLicense findLicense(String licenseSpdxId, String licenseName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Adds a license conflict to the list of conflicts.
     *
     * @param license1 The first license in conflict.
     * @param license2 The second license in conflict.
     */
    public void addLicenseConflict(String license1, String license2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Finds license conflicts based on the provided scan results and repository information.
     *
     * @param webhookConfig Configuration related to the repository and webhook.
     * @param scanResults    List of scanned files.
     * @return List of license conflicts found.
     */
    public List<LPVSConflict<String, String>> findConflicts(LPVSQueue webhookConfig, List<LPVSFile> scanResults) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * The OsoriConnection class provides methods for creating a connection to the OSORI database.
     */
    public static class OsoriConnection {

        /**
         * Creates a connection to the OSORI database using the specified OSORI server and license SPDX identifier.
         *
         * @param osoriDbUrl     The URL of the OSORI server.
         * @param licenseSpdxId  The license SPDX identifier.
         * @param internalMode   Flag indicating whether to use internal or external API format.
         * @return A HttpURLConnection object representing the connection to the OSORI database.
         */
        public HttpURLConnection createConnection(String osoriDbUrl, String licenseSpdxId, boolean internalMode) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
