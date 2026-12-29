package securesteganographybackend.service;

import java.io.File;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import securesteganographybackend.util.AESUtil;
import securesteganographybackend.util.SteganographyUtil;

@Service
public class ImageService {

    public File uploadImage(
            MultipartFile file,
            String message,
            String password) throws Exception {

        if (file == null || file.isEmpty()) {
            throw new Exception("Please select an image.");
        }

        if (message == null || message.trim().isEmpty()) {
            throw new Exception("Please enter a secret message.");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new Exception("Please enter a password.");
        }

        String projectPath =
                System.getProperty("user.dir");

        File uploadFolder =
                new File(
                        projectPath,
                        "uploads"
                );

        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        String originalFilename =
                file.getOriginalFilename();

        if (originalFilename == null ||
                originalFilename.trim().isEmpty()) {

            originalFilename = "image.png";
        }

        originalFilename =
                new File(originalFilename).getName();

        // Save original temporarily
        File originalImage =
                new File(
                        uploadFolder,
                        "original_" + originalFilename
                );

        file.transferTo(originalImage);

        // Encrypt message
        String encryptedMessage =
                AESUtil.encrypt(
                        message,
                        password
                );

        /*
         * IMPORTANT:
         * Always create PNG output.
         */
        String baseName =
                originalFilename;

        int dot =
                baseName.lastIndexOf('.');

        if (dot > 0) {
            baseName =
                    baseName.substring(0, dot);
        }

        File outputImage =
                new File(
                        uploadFolder,
                        "encrypted_" +
                        baseName +
                        ".png"
                );

        // Hide encrypted message
        SteganographyUtil.hideMessage(
                originalImage.getAbsolutePath(),
                outputImage.getAbsolutePath(),
                encryptedMessage
        );

        return outputImage;
    }


    public String extractMessage(
            MultipartFile file,
            String password) {

        File temporaryImage = null;

        try {

            if (file == null || file.isEmpty()) {
                return "Please select the encrypted image.";
            }

            if (password == null ||
                    password.trim().isEmpty()) {

                return "Please enter a password.";
            }

            String projectPath =
                    System.getProperty("user.dir");

            File uploadFolder =
                    new File(
                            projectPath,
                            "uploads"
                    );

            if (!uploadFolder.exists()) {
                uploadFolder.mkdirs();
            }

            String filename =
                    file.getOriginalFilename();

            if (filename == null ||
                    filename.trim().isEmpty()) {

                filename = "encrypted_image.png";
            }

            filename =
                    new File(filename).getName();

            temporaryImage =
                    new File(
                            uploadFolder,
                            "extract_" + filename
                    );

            file.transferTo(temporaryImage);

            String encryptedMessage =
                    SteganographyUtil.extractMessage(
                            temporaryImage.getAbsolutePath()
                    );

            return AESUtil.decrypt(
                    encryptedMessage,
                    password
            );

        } catch (Exception e) {

            e.printStackTrace();

            return "Extraction failed: "
                    + e.getMessage();

        } finally {

            if (temporaryImage != null &&
                    temporaryImage.exists()) {

                temporaryImage.delete();
            }
        }
    }


    public String encryptMessage(
            String message) {

        try {

            return AESUtil.encrypt(
                    message,
                    "test123"
            );

        } catch (Exception e) {

            return "Encryption failed";
        }
    }


    public String decryptMessage(
            String encryptedMessage) {

        try {

            return AESUtil.decrypt(
                    encryptedMessage,
                    "test123"
            );

        } catch (Exception e) {

            return "Decryption failed";
        }
    }
}