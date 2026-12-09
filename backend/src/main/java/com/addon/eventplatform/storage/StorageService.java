package com.addon.eventplatform.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * Abstraction over where uploaded files live. The app only depends on this
 * interface, so the local-disk implementation can be swapped for Cloudinary/S3
 * without touching any business code.
 */
public interface StorageService {

    /**
     * Store a file under a logical sub-folder (e.g. "org-logos", "event-banners").
     * @return the public URL path to reach it, e.g. "/uploads/org-logos/uuid.png".
     */
    String store(MultipartFile file, String subFolder);

    /** Store an image, rejecting non-image uploads. */
    String storeImage(MultipartFile file, String subFolder);

    /** Delete a previously stored file given its public URL path. No-op if missing. */
    void delete(String publicUrl);
}
