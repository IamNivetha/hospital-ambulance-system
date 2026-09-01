package com.lifeline.lifeline_service.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.storage.dto.CloudinaryUploadResult;
import com.lifeline.lifeline_service.storage.exception.FileStorageException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class CloudinaryStorageServiceImpl
        implements CloudinaryStorageService {

    private final Cloudinary cloudinary;

    private final CloudinaryProperties cloudinaryProperties;


    // ================================================================
    // ALLOWED MIME TYPES
    // ================================================================

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(

            // Images
            "image/jpeg",
            "image/png",
            "image/webp",

            // PDF
            "application/pdf",

            // Microsoft Word
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",

            // Microsoft PowerPoint
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation"
    );


    // ================================================================
    // ALLOWED EXTENSIONS
    // ================================================================

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg",
            "jpeg",
            "png",
            "webp",
            "pdf",
            "doc",
            "docx",
            "ppt",
            "pptx"
    );


    // ================================================================
    // SAFE CLOUDINARY FOLDER CHARACTERS
    // ================================================================

    private static final Pattern SAFE_SEGMENT =
            Pattern.compile("[^a-zA-Z0-9_-]");


    // ================================================================
    // UPLOAD FILE
    // ================================================================

    @Override
    public CloudinaryUploadResult uploadFile(
            String category,
            String entityId,
            String documentType,
            MultipartFile file
    ) {

        // ------------------------------------------------------------
        // Validate file
        // ------------------------------------------------------------

        validate(file);


        // ------------------------------------------------------------
        // Determine Cloudinary resource type
        // ------------------------------------------------------------

        String resourceType =
                determineResourceType(
                        file.getContentType()
                );


        // ------------------------------------------------------------
        // Build Cloudinary folder
        // ------------------------------------------------------------

        String folder =
                cloudinaryProperties.getRootFolder()
                        + "/"
                        + sanitizeSegment(
                        category,
                        "misc"
                )
                        + "/"
                        + sanitizeSegment(
                        entityId,
                        "unknown"
                )
                        + "/documents/"
                        + sanitizeSegment(
                        documentType,
                        "other"
                ).toLowerCase(Locale.ROOT);


        // ------------------------------------------------------------
        // Generate unique public ID
        // ------------------------------------------------------------

        String publicId =
                UUID.randomUUID().toString();


        try {

            // --------------------------------------------------------
            // Cloudinary upload options
            // --------------------------------------------------------

            Map<String, Object> options =
                    ObjectUtils.asMap(

                            "folder",
                            folder,

                            "public_id",
                            publicId,

                            "resource_type",
                            resourceType,

                            "use_filename",
                            false,

                            "unique_filename",
                            false,

                            "overwrite",
                            false
                    );


            // --------------------------------------------------------
            // Upload file
            // --------------------------------------------------------

            Map<String, Object> result =
                    cloudinary.uploader()
                            .upload(
                                    file.getBytes(),
                                    options
                            );


            // --------------------------------------------------------
            // Read Cloudinary public ID
            // --------------------------------------------------------

            String returnedPublicId =
                    result.get("public_id") != null
                            ? result.get("public_id").toString()
                            : null;


            // --------------------------------------------------------
            // Read secure URL
            // --------------------------------------------------------

            String secureUrl =
                    result.get("secure_url") != null
                            ? result.get("secure_url").toString()
                            : null;


            // --------------------------------------------------------
            // Read format
            // --------------------------------------------------------

            String format =
                    result.get("format") != null
                            ? result.get("format").toString()
                            : getExtension(
                            file.getOriginalFilename()
                    );


            // --------------------------------------------------------
            // Read file size
            // --------------------------------------------------------

            Long bytes = null;

            if (result.get("bytes") != null) {

                bytes =
                        Long.parseLong(
                                result.get("bytes").toString()
                        );
            }


            // --------------------------------------------------------
            // Return upload result
            // --------------------------------------------------------

            return CloudinaryUploadResult.builder()
                    .publicId(returnedPublicId)
                    .secureUrl(secureUrl)
                    .format(format)
                    .bytes(bytes)
                    .resourceType(resourceType)
                    .build();


        } catch (IOException ex) {

            ex.printStackTrace();

            throw new FileStorageException(
                    "Failed to read uploaded file: "
                            + ex.getMessage(),
                    ex
            );


        } catch (Exception ex) {

            /*
             * IMPORTANT:
             *
             * Keep the original Cloudinary exception.
             *
             * This helps us see the real Cloudinary problem
             * in the IntelliJ console.
             */

            ex.printStackTrace();

            throw new FileStorageException(
                    "Failed to upload file to Cloudinary: "
                            + ex.getClass().getName()
                            + " - "
                            + ex.getMessage(),
                    ex
            );
        }
    }


    // ================================================================
    // DELETE FILE
    // ================================================================

    @Override
    public void deleteFile(
            String publicId
    ) {

        if (publicId == null
                || publicId.isBlank()) {

            return;
        }


        // ------------------------------------------------------------
        // Try IMAGE resource
        // ------------------------------------------------------------

        try {

            Map<String, Object> imageResult =
                    cloudinary.uploader()
                            .destroy(
                                    publicId,
                                    ObjectUtils.asMap(
                                            "resource_type",
                                            "image"
                                    )
                            );


            String result =
                    imageResult.get("result") != null
                            ? imageResult
                            .get("result")
                            .toString()
                            : "";


            if ("ok".equalsIgnoreCase(result)) {

                return;
            }

        } catch (Exception ignored) {

            // If image delete fails,
            // try raw resource.
        }


        // ------------------------------------------------------------
        // Try RAW resource
        // ------------------------------------------------------------

        try {

            Map<String, Object> rawResult =
                    cloudinary.uploader()
                            .destroy(
                                    publicId,
                                    ObjectUtils.asMap(
                                            "resource_type",
                                            "raw"
                                    )
                            );


            String result =
                    rawResult.get("result") != null
                            ? rawResult
                            .get("result")
                            .toString()
                            : "";


            if ("ok".equalsIgnoreCase(result)
                    || "not found"
                    .equalsIgnoreCase(result)) {

                return;
            }


            throw new FileStorageException(
                    "Failed to delete file from Cloudinary: "
                            + publicId
            );


        } catch (FileStorageException ex) {

            throw ex;


        } catch (Exception ex) {

            throw new FileStorageException(
                    "Failed to delete file from Cloudinary: "
                            + publicId,
                    ex
            );
        }
    }


    // ================================================================
    // VALIDATE FILE
    // ================================================================

    private void validate(
            MultipartFile file
    ) {

        // ------------------------------------------------------------
        // Null check
        // ------------------------------------------------------------

        if (file == null) {

            throw new BadRequestException(
                    "File is required"
            );
        }


        // ------------------------------------------------------------
        // Empty file check
        // ------------------------------------------------------------

        if (file.isEmpty()) {

            throw new BadRequestException(
                    "File must not be empty"
            );
        }


        // ------------------------------------------------------------
        // File size check
        // ------------------------------------------------------------

        if (file.getSize()
                > cloudinaryProperties
                .getMaxFileSizeBytes()) {

            long maxMb =
                    cloudinaryProperties
                            .getMaxFileSizeBytes()
                            / (1024 * 1024);


            throw new BadRequestException(
                    "File exceeds maximum allowed size of "
                            + maxMb
                            + "MB"
            );
        }


        // ------------------------------------------------------------
        // Content type
        // ------------------------------------------------------------

        String contentType =
                file.getContentType();


        if (contentType == null
                || contentType.isBlank()) {

            throw new BadRequestException(
                    "File content type could not be determined"
            );
        }


        contentType =
                contentType
                        .toLowerCase(Locale.ROOT)
                        .trim();


        // ------------------------------------------------------------
        // Check allowed MIME type
        // ------------------------------------------------------------

        if (!ALLOWED_CONTENT_TYPES
                .contains(contentType)) {

            throw new BadRequestException(
                    "Unsupported content type: "
                            + contentType
            );
        }


        // ------------------------------------------------------------
        // File extension
        // ------------------------------------------------------------

        String extension =
                getExtension(
                        file.getOriginalFilename()
                );


        if (extension == null
                || !ALLOWED_EXTENSIONS
                .contains(extension)) {

            throw new BadRequestException(
                    "Unsupported file extension"
            );
        }


        // ------------------------------------------------------------
        // MIME type and extension compatibility
        // ------------------------------------------------------------

        if (!isCompatible(
                contentType,
                extension
        )) {

            throw new BadRequestException(
                    "File content type does not match "
                            + "its extension"
            );
        }
    }


    // ================================================================
    // DETERMINE CLOUDINARY RESOURCE TYPE
    // ================================================================

    private String determineResourceType(
            String contentType
    ) {

        if (contentType == null) {

            return "raw";
        }


        contentType =
                contentType
                        .toLowerCase(Locale.ROOT);


        // ------------------------------------------------------------
        // Images → image
        // ------------------------------------------------------------

        if (contentType.startsWith("image/")) {

            return "image";
        }


        // ------------------------------------------------------------
        // PDF / DOC / DOCX / PPT / PPTX → raw
        // ------------------------------------------------------------

        return "raw";
    }


    // ================================================================
    // MIME TYPE + EXTENSION CHECK
    // ================================================================

    private boolean isCompatible(
            String contentType,
            String extension
    ) {

        return switch (extension) {

            case "jpg", "jpeg" ->
                    contentType.equals(
                            "image/jpeg"
                    );

            case "png" ->
                    contentType.equals(
                            "image/png"
                    );

            case "webp" ->
                    contentType.equals(
                            "image/webp"
                    );

            case "pdf" ->
                    contentType.equals(
                            "application/pdf"
                    );

            case "doc" ->
                    contentType.equals(
                            "application/msword"
                    );

            case "docx" ->
                    contentType.equals(
                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                    );

            case "ppt" ->
                    contentType.equals(
                            "application/vnd.ms-powerpoint"
                    );

            case "pptx" ->
                    contentType.equals(
                            "application/vnd.openxmlformats-officedocument.presentationml.presentation"
                    );

            default ->
                    false;
        };
    }


    // ================================================================
    // GET FILE EXTENSION
    // ================================================================

    private String getExtension(
            String filename
    ) {

        if (filename == null
                || filename.isBlank()) {

            return null;
        }


        int lastDot =
                filename.lastIndexOf('.');


        if (lastDot == -1
                || lastDot == filename.length() - 1) {

            return null;
        }


        return filename
                .substring(lastDot + 1)
                .toLowerCase(Locale.ROOT);
    }


    // ================================================================
    // SANITIZE CLOUDINARY FOLDER SEGMENT
    // ================================================================

    private String sanitizeSegment(
            String value,
            String fallback
    ) {

        if (value == null
                || value.isBlank()) {

            return fallback;
        }


        String cleaned =
                SAFE_SEGMENT
                        .matcher(value.trim())
                        .replaceAll("");


        return cleaned.isBlank()
                ? fallback
                : cleaned;
    }
}