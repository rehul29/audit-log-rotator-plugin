package com.audit_log_rotator.jenkins;

import hudson.init.InitMilestone;
import hudson.init.Initializer;
import java.util.logging.Logger;

public class AuditLogRotatorStartupListener {

    private static final Logger LOGGER = Logger.getLogger(AuditLogRotatorStartupListener.class.getName());

    @Initializer(after = InitMilestone.JOB_LOADED)
    public static void init() {
        LOGGER.info("LogRotator: Starting log rotation threads...");
        AuditLogRotator.start();
    }
}