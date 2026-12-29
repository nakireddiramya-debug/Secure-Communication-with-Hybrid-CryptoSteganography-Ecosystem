package securesteganographybackend.service;

import java.io.File;
import java.io.IOException;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import securesteganographybackend.util.AESUtil;
import securesteganographybackend.util.VideoSteganographyUtil;

@Service
public class VideoService {

    public File uploadVideo(
            MultipartFile file,
            String message,
            String password) throws Exception {

        if (file == null || file.isEmpty()) {
            throw new Exception("Please select a video file.");
        }

        if (message == null || message.trim().isEmpty()) {
            throw new Exception("Please enter a secret message.");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new Exception("Please enter a password.");
        }

        String filename = file.getOriginalFilename();

        if (filename == null || filename.trim().isEmpty()) {
            filename = "video.mp4";
        }

        filename = new File(filename).getName();

        if (!filename.toLowerCase().endsWith(".mp4")) {
            throw new Exception("Please select an MP4 video.");
        }

        File uploadFolder = new File(
                System.getProperty("user.dir"),
                "uploads"
        );

        if (!uploadFolder.exists() && !uploadFolder.mkdirs()) {
            throw new IOException("Unable to create uploads folder.");
        }

        // Use a unique name to avoid overwriting previous uploads.
        String uniqueName = System.currentTimeMillis() + "_" + filename;

        File originalVideo = new File(
                uploadFolder,
                "original_" + uniqueName
        );

        File outputVideo = new File(
                uploadFolder,
                "encrypted_" + uniqueName
        );

        try {
            file.transferTo(originalVideo);

            String encryptedMessage = AESUtil.encrypt(
                    message,
                    password
            );

            VideoSteganographyUtil.hideMessage(
                    originalVideo,
                    outputVideo,
                    encryptedMessage
            );

            if (!outputVideo.exists() || outputVideo.length() == 0) {
                throw new IOException("Encrypted video was not created.");
            }

            return outputVideo;

        } finally {
            if (originalVideo.exists()) {
                originalVideo.delete();
            }
        }
    }

    public String extractVideo(
            MultipartFile file,
            String password) {

        File temporaryVideo = null;

        try {

            if (file == null || file.isEmpty()) {
                return "Please select the encrypted video.";
            }

            if (password == null || password.trim().isEmpty()) {
                return "Please enter a password.";
            }

            String filename = file.getOriginalFilename();

            if (filename == null || filename.trim().isEmpty()) {
                filename = "encrypted_video.mp4";
            }

            filename = new File(filename).getName();

            if (!filename.toLowerCase().endsWith(".mp4")) {
                return "Please select an MP4 video.";
            }

            File uploadFolder = new File(
                    System.getProperty("user.dir"),
                    "uploads"
            );

            if (!uploadFolder.exists() && !uploadFolder.mkdirs()) {
                return "Unable to create uploads folder.";
            }

            temporaryVideo = File.createTempFile(
                    "extract_",
                    ".mp4",
                    uploadFolder
            );

            file.transferTo(temporaryVideo);

            System.out.println("VIDEO EXTRACTION STARTED");
            System.out.println("File: " + temporaryVideo.getAbsolutePath());
            System.out.println("File size: " + temporaryVideo.length());

            String encryptedMessage =
                    VideoSteganographyUtil.extractMessage(temporaryVideo);

            if (encryptedMessage == null || encryptedMessage.trim().isEmpty()) {
                return "No hidden message found in this video.";
            }

            System.out.println("Encrypted message extracted successfully.");
            System.out.println("Encrypted message length: " + encryptedMessage.length());

            String decryptedMessage = AESUtil.decrypt(
                    encryptedMessage,
                    password
            );

            System.out.println("Video message decrypted successfully.");

            return decryptedMessage;

        } catch (Exception e) {

            e.printStackTrace();

            return "Extraction failed: " + e.getMessage();

        } finally {

            if (temporaryVideo != null && temporaryVideo.exists()) {
                if (!temporaryVideo.delete()) {
                    System.out.println("Warning: Temporary video could not be deleted.");
                }
            }
        }
    }
}