/**
 * Copyright (c) 2022-2024, Samsung Electronics Co., Ltd. All rights reserved.
 *
 * Use of this source code is governed by a MIT license that can be
 * found in the LICENSE file.
 */
package com.lpvs.entity.enums;

/**
 * Represents the actions that can be performed on a pull request in the LPVS system.
 * Each action corresponds to a specific event in the lifecycle of a pull request.
 */
public enum LPVSPullRequestAction {

    /**
     * Represents the action of opening a pull request.
     */
    OPEN("opened"),
    /**
     * Represents the action of reopening a closed pull request.
     */
    REOPEN("reopened"),
    /**
     * Represents the action of closing a pull request.
     */
    CLOSE("closed"),
    /**
     * Represents the action of updating a pull request.
     */
    UPDATE("synchronize"),
    /**
     * Represents the action of triggering a rescan of a pull request.
     */
    RESCAN("rescan"),
    /**
     * Represents the action of triggering a manual single scan of a pull request.
     */
    SINGLE_SCAN("single-scan"),
    /**
     * Represents the action of triggering a scan of a pull request by automation bot.
     */
    BOT_SCAN("bot-scan"),
    /**
     * Represents the action of triggering a scan of a repository branch.
     */
    REPO_SCAN("repo-scan");

    /**
     * The string representation of the pull request action.
     */
    private final String type;

    /**
     * Constructs an LPVSPullRequestAction with the specified type.
     *
     * @param type The string representation of the pull request action.
     */
    LPVSPullRequestAction(final String type) {
        this.type = type;
    }

    /**
     * Gets the string representation of the pull request action.
     *
     * @return The string representation of the pull request action.
     */
    public String getPullRequestAction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Converts a string representation of a pull request action to the corresponding enum constant.
     *
     * @param action The string representation of the pull request action.
     * @return The corresponding LPVSPullRequestAction enum constant, or null if not found.
     */
    public static LPVSPullRequestAction convertFrom(String action) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
