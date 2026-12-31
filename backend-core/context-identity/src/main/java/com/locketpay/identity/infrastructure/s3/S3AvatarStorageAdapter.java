package com.locketpay.identity.infrastructure.s3;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.locketpay.identity.application.port.out.AvatarStoragePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectTaggingRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.Tag;
import software.amazon.awssdk.services.s3.model.Tagging;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class S3AvatarStorageAdapter implements AvatarStoragePort {

    private static final Logger log = LoggerFactory.getLogger(S3AvatarStorageAdapter.class);
    private static final Pattern AVATAR_KEY_PATTERN = Pattern.compile(
            "^avatars/[0-9a-f-]{36}/[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}\\.webp$"
    );
    private static final long MAX_AVATAR_BYTES = 524_288L;
    private static final long PRESIGN_POST_TTL_SECONDS = 90L;
    private static final String PENDING_TAGGING_XML =
            "<Tagging><TagSet><Tag><Key>status</Key><Value>pending</Value></Tag></TagSet></Tagging>";

    private static final DateTimeFormatter ISO_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'").withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter AMZ_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter DATE_STAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

    private final S3Client s3Client;
    private final AwsCredentialsProvider credentialsProvider;
    private final ObjectMapper objectMapper;
    private final String region;
    private final String avatarsBucket;

    public S3AvatarStorageAdapter(
            S3Client s3Client,
            AwsCredentialsProvider credentialsProvider,
            ObjectMapper objectMapper,
            @Value("${locketpay.aws.region}") String region,
            @Value("${locketpay.aws.avatars-bucket}") String avatarsBucket
    ) {
        this.s3Client = s3Client;
        this.credentialsProvider = credentialsProvider;
        this.objectMapper = objectMapper;
        this.region = region;
        this.avatarsBucket = avatarsBucket;
    }

    @Override
    public PresignedPostPolicy createPresignedUpload(UUID userId, String contentType, long contentLength) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(PRESIGN_POST_TTL_SECONDS);
        String avatarKey = "avatars/" + userId + "/" + UUID.randomUUID() + ".webp";

        AwsCredentials creds = credentialsProvider.resolveCredentials();
        String dateStamp = DATE_STAMP_FORMATTER.format(now);
        String amzDate = AMZ_DATE_FORMATTER.format(now);
        String credentialScope = dateStamp + "/" + region + "/s3/aws4_request";
        String xAmzCredential = creds.accessKeyId() + "/" + credentialScope;

        List<Object> conditions = new java.util.ArrayList<>(List.of(
                Map.of("bucket", avatarsBucket),
                Map.of("key", avatarKey),
                Map.of("Content-Type", "image/webp"),
                List.of("content-length-range", 1, MAX_AVATAR_BYTES),
                Map.of("tagging", PENDING_TAGGING_XML),
                Map.of("x-amz-algorithm", "AWS4-HMAC-SHA256"),
                Map.of("x-amz-credential", xAmzCredential),
                Map.of("x-amz-date", amzDate)
        ));
        if (creds instanceof AwsSessionCredentials sessionCreds) {
            conditions.add(Map.of("x-amz-security-token", sessionCreds.sessionToken()));
        }

        Map<String, Object> policyDoc = Map.of(
                "expiration", ISO_FORMATTER.format(expiresAt),
                "conditions", conditions
        );

        String policyBase64;
        try {
            byte[] policyJson = objectMapper.writeValueAsBytes(policyDoc);
            policyBase64 = Base64.getEncoder().encodeToString(policyJson);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize S3 POST policy", e);
        }

        byte[] signingKey = deriveSigningKey(creds.secretAccessKey(), dateStamp, region, "s3");
        String signature = HexFormat.of().formatHex(hmacSha256(signingKey, policyBase64));

        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("key", avatarKey);
        fields.put("Content-Type", "image/webp");
        fields.put("tagging", PENDING_TAGGING_XML);
        fields.put("Policy", policyBase64);
        fields.put("X-Amz-Algorithm", "AWS4-HMAC-SHA256");
        fields.put("X-Amz-Credential", xAmzCredential);
        fields.put("X-Amz-Date", amzDate);
        fields.put("X-Amz-Signature", signature);
        if (creds instanceof AwsSessionCredentials sessionCreds) {
            fields.put("X-Amz-Security-Token", sessionCreds.sessionToken());
        }

        String uploadUrl = "https://s3." + region + ".amazonaws.com/" + avatarsBucket;
        return new PresignedPostPolicy(uploadUrl, fields, avatarKey, expiresAt);
    }

    @Override
    public boolean verifyUploadedObjectAndActivateTag(UUID userId, String avatarKey) {
        String expectedPrefix = "avatars/" + userId + "/";
        if (avatarKey == null || !avatarKey.startsWith(expectedPrefix) || !AVATAR_KEY_PATTERN.matcher(avatarKey).matches()) {
            return false;
        }
        try {
            HeadObjectResponse head = s3Client.headObject(HeadObjectRequest.builder()
                    .bucket(avatarsBucket)
                    .key(avatarKey)
                    .build());
            if (!"image/webp".equalsIgnoreCase(head.contentType())) {
                return false;
            }
            if (head.contentLength() == null || head.contentLength() < 1 || head.contentLength() > MAX_AVATAR_BYTES) {
                return false;
            }
            s3Client.putObjectTagging(PutObjectTaggingRequest.builder()
                    .bucket(avatarsBucket)
                    .key(avatarKey)
                    .tagging(Tagging.builder()
                            .tagSet(Tag.builder().key("status").value("active").build())
                            .build())
                    .build());
            return true;
        } catch (S3Exception ex) {
            log.warn("Avatar verification failed for key={}: {}", avatarKey, ex.awsErrorDetails() != null ? ex.awsErrorDetails().errorCode() : ex.getMessage());
            return false;
        }
    }

    private static byte[] deriveSigningKey(String secretKey, String dateStamp, String regionName, String serviceName) {
        byte[] kSecret = ("AWS4" + secretKey).getBytes(StandardCharsets.UTF_8);
        byte[] kDate = hmacSha256(kSecret, dateStamp);
        byte[] kRegion = hmacSha256(kDate, regionName);
        byte[] kService = hmacSha256(kRegion, serviceName);
        return hmacSha256(kService, "aws4_request");
    }

    private static byte[] hmacSha256(byte[] key, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Failed to compute AWS4 HMAC", e);
        }
    }
}
