package gr.hua.dit.project.mycitygov.core.port;

import java.util.Optional;

/**
 * Port to external file storage service (e.g., S3/MinIO).
 */
public interface FileStoragePort {

    /**
     * Uploads a file (mock implementation uses a byte array/stream).
     * @param filename The desired filename (e.g., "request-123.pdf").
     * @param data The file content.
     * @return The URL/path where the file was stored.
     */
    String uploadFile(final String filename, final byte[] data);

    /**
     * Gets a file's content (mock implementation).
     * @param fileUrl The URL/path of the file.
     * @return The file content as a byte array, if found.
     */
    Optional<byte[]> getFile(final String fileUrl);
}