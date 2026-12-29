package securesteganographybackend.util;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class VideoSteganographyUtil {

    private static final String PREFIX = "SECURE_STEGO:";

    public static void hideMessage(
            File inputVideo,
            File outputVideo,
            String encryptedMessage) throws Exception {

        if (inputVideo == null || !inputVideo.exists()) {
            throw new IOException("Input video not found.");
        }

        if (encryptedMessage == null || encryptedMessage.isEmpty()) {
            throw new IOException("Encrypted message is empty.");
        }

        ProcessBuilder builder = new ProcessBuilder(
                "ffmpeg",
                "-y",
                "-i", inputVideo.getAbsolutePath(),
                "-map", "0",
                "-c", "copy",
                "-metadata", "comment=" + PREFIX + encryptedMessage,
                outputVideo.getAbsolutePath()
        );

        builder.redirectErrorStream(true);

        Process process = builder.start();

        String output = new String(
                process.getInputStream().readAllBytes()
        );

        boolean completed = process.waitFor(5, TimeUnit.MINUTES);

        if (!completed) {
            process.destroyForcibly();
            throw new IOException("FFmpeg processing timed out.");
        }

        if (process.exitValue() != 0) {
            throw new IOException("FFmpeg error: " + output);
        }

        if (!outputVideo.exists() || outputVideo.length() == 0) {
            throw new IOException("Encrypted video was not created.");
        }
    }

    public static String extractMessage(File videoFile) throws Exception {

        if (videoFile == null || !videoFile.exists()) {
            throw new IOException("Video file not found.");
        }

        ProcessBuilder builder = new ProcessBuilder(
                "ffprobe",
                "-v", "quiet",
                "-show_entries", "format_tags=comment",
                "-of", "default=noprint_wrappers=1:nokey=1",
                videoFile.getAbsolutePath()
        );

        builder.redirectErrorStream(true);

        Process process = builder.start();

        String output = new String(
                process.getInputStream().readAllBytes()
        ).trim();

        boolean completed = process.waitFor(2, TimeUnit.MINUTES);

        if (!completed) {
            process.destroyForcibly();
            throw new IOException("FFprobe processing timed out.");
        }

        if (process.exitValue() != 0) {
            throw new IOException("FFprobe failed: " + output);
        }

        if (!output.startsWith(PREFIX)) {
            throw new IOException("No hidden message found in this video.");
        }

        return output.substring(PREFIX.length()).trim();
    }
}