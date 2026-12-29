package securesteganographybackend.service;

import java.io.File;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import securesteganographybackend.util.AESUtil;
import securesteganographybackend.util.AudioSteganographyUtil;

@Service
public class AudioService {

    // =========================================================
    // ENCRYPT + HIDE
    // =========================================================

    public File uploadAudio(
            MultipartFile file,
            String message,
            String password) throws Exception {

        if (file == null || file.isEmpty()) {

            throw new Exception(
                    "Please select an audio file."
            );
        }

        if (message == null ||
                message.trim().isEmpty()) {

            throw new Exception(
                    "Please enter a secret message."
            );
        }

        if (password == null ||
                password.trim().isEmpty()) {

            throw new Exception(
                    "Please enter a password."
            );
        }

        String originalFilename =
                file.getOriginalFilename();

        if (originalFilename == null ||
                originalFilename.trim().isEmpty()) {

            originalFilename = "audio.wav";
        }

        originalFilename =
                new File(originalFilename).getName();

        if (!originalFilename
                .toLowerCase()
                .endsWith(".wav")) {

            throw new Exception(
                    "Please select a WAV audio file."
            );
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

        // Save original WAV
        File originalAudio =
                new File(
                        uploadFolder,
                        "original_" +
                        originalFilename
                );

        file.transferTo(originalAudio);

        // AES encrypt the message
        String encryptedMessage =
                AESUtil.encrypt(
                        message,
                        password
                );

        // Output encrypted WAV
        File outputAudio =
                new File(
                        uploadFolder,
                        "encrypted_" +
                        originalFilename
                );

        // Hide encrypted message
        AudioSteganographyUtil.hideMessage(
                originalAudio,
                outputAudio,
                encryptedMessage
        );

        return outputAudio;
    }


    // =========================================================
    // EXTRACT + DECRYPT
    // =========================================================

    public String extractAudio(
            MultipartFile file,
            String password) {

        File temporaryAudio = null;

        try {

            if (file == null ||
                    file.isEmpty()) {

                return "Please select the encrypted audio.";
            }

            if (password == null ||
                    password.trim().isEmpty()) {

                return "Please enter a password.";
            }

            String filename =
                    file.getOriginalFilename();

            if (filename == null ||
                    filename.trim().isEmpty()) {

                filename = "encrypted_audio.wav";
            }

            filename =
                    new File(filename).getName();

            if (!filename
                    .toLowerCase()
                    .endsWith(".wav")) {

                return "Please select a WAV audio file.";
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

            // Temporary uploaded encrypted audio
            temporaryAudio =
                    new File(
                            uploadFolder,
                            "extract_" +
                            filename
                    );

            file.transferTo(temporaryAudio);

            // Extract encrypted message
            String encryptedMessage =
                    AudioSteganographyUtil.extractMessage(
                            temporaryAudio
                    );

            // AES decrypt
            return AESUtil.decrypt(
                    encryptedMessage,
                    password
            );

        } catch (Exception e) {

            e.printStackTrace();

            return "Extraction failed: "
                    + e.getMessage();

        } finally {

            if (temporaryAudio != null &&
                    temporaryAudio.exists()) {

                temporaryAudio.delete();
            }
        }
    }
}