package com.lifeline.lifeline_service.storage;

import com.lifeline.lifeline_service.storage.dto.CloudinaryUploadResult;
import org.springframework.web.multipart.MultipartFile;

public interface CloudinaryStorageService {

    /**
     * Uploads a validated file to Cloudinary.
     *
     * Folder structure:
     *
     * lifeline/
     *   organizations/
     *     {organizationId}/
     *       documents/
     *         {documentType}/
     *           {uuid}
     *
     * Supported files:
     * - JPG
     * - JPEG
     * - PNG
     * - WEBP
     * - PDF
     * - DOC
     * - DOCX
     * - PPT
     * - PPTX
     */
    CloudinaryUploadResult uploadFile(
            String category,
            String entityId,
            String documentType,
            MultipartFile file
    );

    /**
     * Deletes a file from Cloudinary.
     */
    void deleteFile(String publicId);
}