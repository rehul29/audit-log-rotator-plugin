package com.audit_log_rotator.jenkins;

import jenkins.model.Jenkins;
import org.acegisecurity.Authentication;
import hudson.Extension;
import hudson.util.FormValidation;
import jenkins.model.GlobalConfiguration;
import net.sf.json.JSONObject;
import org.kohsuke.stapler.QueryParameter;
import org.kohsuke.stapler.StaplerRequest;

import java.io.File;
import java.time.ZoneId;
import java.util.logging.Logger;
import hudson.scheduler.CronTabList;

@Extension
public class AuditLogRotatorConfig extends GlobalConfiguration {
    private static final Logger LOGGER = Logger.getLogger(AuditLogRotatorConfig.class.getName());
    private String rotationCron = "H 0 * * *";
    private boolean uploadToS3 = false;
    private String s3Bucket;
    private String s3BucketPath = "jenkins-audit-logs";
    private String s3Region = "ap-south-1";
    private boolean logRotationEnabled = true;
    private static final String JENKINS_HOME = Jenkins.get().getRootDir().getAbsolutePath();
    private String logFilePath = JENKINS_HOME + "/logs/audit-1.log";
    public AuditLogRotatorConfig() {
        load();
    }

    public String getCurrentSystemTimezone() {
        return ZoneId.systemDefault().toString();
    }

    public static AuditLogRotatorConfig get() {
        return GlobalConfiguration.all().get(AuditLogRotatorConfig.class);
    }

    public boolean isLogRotationEnabled() {
        return logRotationEnabled;
    }

    public String getLogFilePath() {
        return logFilePath;
    }

    public void setLogRotationEnabled(boolean logRotationEnabled) {
        if(this.logRotationEnabled != logRotationEnabled)
            LOGGER.info("LogRotator: Setting audit log rotation enabled to: " + logRotationEnabled + " by user: " + getUserName());
        this.logRotationEnabled = logRotationEnabled;
    }

    private String getUserName() {
        Authentication auth = Jenkins.getAuthentication();
        String username = (auth != null) ? auth.getName() : "UNKNOWN";
        return username;
    }
    public void setLogFilePath(String logFilePath) {
        if(this.logFilePath == null || !this.logFilePath.equals(logFilePath))
            LOGGER.info("LogRotator: Setting audit log rotator's log file path to: " + logFilePath + " by user: " + getUserName());
        this.logFilePath = logFilePath;
    }

    public String getRotationCron() {
        return rotationCron;
    }

    public void setRotationCron(String rotationCron) {
        if(this.rotationCron == null || !this.rotationCron.equals(rotationCron))
            LOGGER.info("LogRotator: Setting audit log rotator's rotation cron to: " + rotationCron + " by user: " + getUserName());
        this.rotationCron = rotationCron;
    }

    public boolean isUploadToS3() {
        return uploadToS3;
    }

    public void setUploadToS3(boolean uploadToS3) {
        if(this.uploadToS3 != uploadToS3)
            LOGGER.info("LogRotator: Setting audit log rotator's upload to S3 to: " + uploadToS3 + " by user: " + getUserName());
        this.uploadToS3 = uploadToS3;
    }

    public String getS3Bucket() {
        return s3Bucket;
    }

    public void setS3Bucket(String s3Bucket) {
        if(this.s3Bucket == null || !this.s3Bucket.equals(s3Bucket))
            LOGGER.info("LogRotator: Setting audit log rotator's S3 bucket to: " + s3Bucket + " by user: " + getUserName());
        this.s3Bucket = s3Bucket;
    }

    public String getS3BucketPath() {
        return s3BucketPath;
    }

    public void setS3BucketPath(String s3BucketPath) {
        if(this.s3BucketPath == null || !this.s3BucketPath.equals(s3BucketPath))
            LOGGER.info("LogRotator: Setting audit log rotator's S3 bucket path to: " + s3BucketPath + " by user: " + getUserName());
        this.s3BucketPath = s3BucketPath;
    }

    public String getS3Region() {
        return s3Region;
    }

    public void setS3Region(String s3Region) {
        if(this.s3Region == null || !this.s3Region.equals(s3Region))
            LOGGER.info("LogRotator: Setting audit log rotator's S3 region to: " + s3Region + " by user: " + getUserName());
        this.s3Region = s3Region;
    }

    @Override
    public boolean configure(StaplerRequest req, JSONObject json) throws FormException {
        req.bindJSON(this, json);
        save();
        return true;
    }

        public FormValidation doCheckLogFilePath(@QueryParameter String value) {
        File f = new File(value);
        if (!f.getParentFile().canWrite()) {
            return FormValidation.warning("Jenkins might not be able to write to this directory.");
        }
        return FormValidation.ok();
    }
    public FormValidation doCheckRotationCron(@QueryParameter String value){
        if (value == null || value.trim().isEmpty()) {
            return FormValidation.error("Rotation cron expression cannot be empty.");
        }
        try {
            // Validate the cron expression
            CronTabList.create(value);
        } catch (Exception e) {
            return FormValidation.error("Invalid cron expression: " + e.getMessage());
        }
        return FormValidation.ok("Cron expression for log rotation. Current Timezone: " + getCurrentSystemTimezone());
    }
    public FormValidation doCheckS3Bucket(@QueryParameter String value) {
        if (value == null || value.trim().isEmpty()) {
            return FormValidation.warning("If Upload to S3 is true, S3 bucket name cannot be empty.");
        }
        return FormValidation.ok();
    }
    public FormValidation doCheckS3BucketPath(@QueryParameter String value) {
        if (value == null || value.trim().isEmpty()) {
            return FormValidation.warning("If Upload to S3 is true and S3 bucket path is empty, Logs will be uploaded to root of the S3 bucket.");
        }
        return FormValidation.ok();
    }
    public FormValidation doCheckS3Region(@QueryParameter String value) {
        if (value == null || value.trim().isEmpty()) {
            return FormValidation.warning("If Upload to S3 is true, S3 region cannot be empty.");
        }
        return FormValidation.ok();
    }

    public FormValidation doCheckLogRotationEnabled(@QueryParameter boolean value) {
        if (value) {
            return FormValidation.ok("Log Rotation Enabled.");
        } else {
            return FormValidation.warning("Log Rotation is disabled.");
        }
    }

    public FormValidation doCheckUploadToS3(@QueryParameter boolean value) {
        if (value) {
            return FormValidation.ok("Logs will be uploaded to S3 after rotation.");
        } else {
            return FormValidation.warning("Logs will not be uploaded to S3.");
        }
    }
}
