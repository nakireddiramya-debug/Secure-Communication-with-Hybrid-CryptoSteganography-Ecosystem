package securesteganographybackend.util;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class AudioSteganographyUtil {

    private static final int DATA_START = 48;

    // =========================================================
    // HIDE MESSAGE
    // =========================================================

    public static void hideMessage(
            File inputAudio,
            File outputAudio,
            String message)
            throws IOException {

        if (inputAudio == null ||
                !inputAudio.exists()) {

            throw new IOException(
                    "Unable to read input audio."
            );
        }

        if (message == null) {

            throw new IOException(
                    "Message cannot be null."
            );
        }

        byte[] audioBytes =
                Files.readAllBytes(
                        inputAudio.toPath()
                );

        byte[] messageBytes =
                message.getBytes(
                        StandardCharsets.UTF_8
                );

        int messageLength =
                messageBytes.length;

        long requiredBytes =
                (long) DATA_START
                +
                ((long) messageLength * 8L);

        if (requiredBytes >
                audioBytes.length) {

            throw new IOException(
                    "Message is too large for this audio file."
            );
        }

        // -------------------------------------------------
        // Store message length in bytes 44-47
        // -------------------------------------------------

        audioBytes[44] =
                (byte) (messageLength >> 24);

        audioBytes[45] =
                (byte) (messageLength >> 16);

        audioBytes[46] =
                (byte) (messageLength >> 8);

        audioBytes[47] =
                (byte) messageLength;


        int index =
                DATA_START;


        // -------------------------------------------------
        // Store message bits
        // -------------------------------------------------

        for (byte b : messageBytes) {

            for (int i = 7;
                 i >= 0;
                 i--) {

                int bit =
                        (b >> i) & 1;

                audioBytes[index] =
                        (byte) (
                                (audioBytes[index] & 0xFE)
                                | bit
                        );

                index++;
            }
        }


        Files.write(
                outputAudio.toPath(),
                audioBytes
        );
    }


    // =========================================================
    // EXTRACT MESSAGE
    // =========================================================

    public static String extractMessage(
            File audioFile)
            throws IOException {

        if (audioFile == null ||
                !audioFile.exists()) {

            throw new IOException(
                    "Unable to read audio."
            );
        }

        byte[] audioBytes =
                Files.readAllBytes(
                        audioFile.toPath()
                );


        if (audioBytes.length < DATA_START) {

            throw new IOException(
                    "Invalid WAV audio."
            );
        }


        // -------------------------------------------------
        // Read message length
        // -------------------------------------------------

        int messageLength =
                ((audioBytes[44] & 0xFF) << 24)
                |
                ((audioBytes[45] & 0xFF) << 16)
                |
                ((audioBytes[46] & 0xFF) << 8)
                |
                (audioBytes[47] & 0xFF);


        long maximumLength =
                (audioBytes.length - DATA_START)
                / 8L;


        if (messageLength < 0 ||
                (long) messageLength >
                        maximumLength) {

            throw new IOException(
                    "Invalid hidden message."
            );
        }


        byte[] messageBytes =
                new byte[messageLength];


        int index =
                DATA_START;


        // -------------------------------------------------
        // Read message bits
        // -------------------------------------------------

        for (int i = 0;
             i < messageLength;
             i++) {

            byte b = 0;


            for (int j = 0;
                 j < 8;
                 j++) {

                int bit =
                        audioBytes[index] & 1;

                b =
                        (byte) (
                                (b << 1)
                                | bit
                        );

                index++;
            }


            messageBytes[i] =
                    b;
        }


        return new String(
                messageBytes,
                StandardCharsets.UTF_8
        );
    }
}