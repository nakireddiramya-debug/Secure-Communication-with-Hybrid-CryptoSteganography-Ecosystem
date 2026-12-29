package securesteganographybackend.util;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.imageio.ImageIO;

public class SteganographyUtil {

    private static final int LENGTH_BITS = 32;

    // =========================================================
    // HIDE MESSAGE
    // =========================================================

    public static void hideMessage(
            String inputImage,
            String outputImage,
            String message) throws IOException {

        File inputFile = new File(inputImage);
        File outputFile = new File(outputImage);

        BufferedImage image = ImageIO.read(inputFile);

        if (image == null) {
            throw new IOException("Unable to read input image.");
        }

        byte[] messageBytes =
                message.getBytes(StandardCharsets.UTF_8);

        long requiredBits =
                LENGTH_BITS +
                ((long) messageBytes.length * 8L);

        long availableBits =
                (long) image.getWidth() *
                (long) image.getHeight();

        if (requiredBits > availableBits) {
            throw new IOException(
                    "Image is too small for this message."
            );
        }

        BitWriter writer =
                new BitWriter(
                        image,
                        0,
                        0
                );

        // First store 32-bit message length
        writer.writeInt(messageBytes.length);

        // Then store message bytes
        for (byte value : messageBytes) {
            writer.writeByte(value);
        }

        /*
         * Always create a real PNG file.
         *
         * This is important because the hidden LSB data
         * must not be destroyed by JPEG compression.
         */
        boolean written =
                ImageIO.write(
                        image,
                        "png",
                        outputFile
                );

        if (!written) {
            throw new IOException(
                    "Unable to write encrypted PNG image."
            );
        }
    }


    // =========================================================
    // EXTRACT MESSAGE
    // =========================================================

    public static String extractMessage(
            String imagePath) throws IOException {

        File imageFile =
                new File(imagePath);

        BufferedImage image =
                ImageIO.read(imageFile);

        if (image == null) {
            throw new IOException(
                    "Unable to read encrypted image."
            );
        }

        long availableBits =
                (long) image.getWidth() *
                (long) image.getHeight();

        if (availableBits < LENGTH_BITS) {
            throw new IOException(
                    "Image does not contain a valid hidden message."
            );
        }

        BitReader reader =
                new BitReader(
                        image,
                        0,
                        0
                );

        int messageLength =
                reader.readInt();

        long maximumMessageLength =
                (availableBits - LENGTH_BITS) / 8L;

        /*
         * This check prevents corrupted/random images
         * from producing a huge byte array.
         */
        if (messageLength < 0 ||
                (long) messageLength >
                        maximumMessageLength) {

            throw new IOException(
                    "Invalid hidden message."
            );
        }

        byte[] messageBytes =
                new byte[messageLength];

        for (int i = 0;
             i < messageLength;
             i++) {

            messageBytes[i] =
                    reader.readByte();
        }

        return new String(
                messageBytes,
                StandardCharsets.UTF_8
        );
    }


    // =========================================================
    // BIT WRITER
    // =========================================================

    private static class BitWriter {

        private final BufferedImage image;

        private int x;
        private int y;

        BitWriter(
                BufferedImage image,
                int x,
                int y) {

            this.image = image;
            this.x = x;
            this.y = y;
        }

        void writeInt(int value) {

            for (int i = 31; i >= 0; i--) {

                int bit =
                        (value >>> i) & 1;

                writeBit(bit);
            }
        }

        void writeByte(byte value) {

            for (int i = 7; i >= 0; i--) {

                int bit =
                        (value >>> i) & 1;

                writeBit(bit);
            }
        }

        private void writeBit(int bit) {

            int rgb =
                    image.getRGB(x, y);

            /*
             * Change only the least significant bit
             * of the blue channel.
             */
            rgb =
                    (rgb & 0xFFFFFFFE) | bit;

            image.setRGB(
                    x,
                    y,
                    rgb
            );

            moveNext();
        }

        private void moveNext() {

            x++;

            if (x >= image.getWidth()) {

                x = 0;
                y++;
            }
        }
    }


    // =========================================================
    // BIT READER
    // =========================================================

    private static class BitReader {

        private final BufferedImage image;

        private int x;
        private int y;

        BitReader(
                BufferedImage image,
                int x,
                int y) {

            this.image = image;
            this.x = x;
            this.y = y;
        }

        int readInt() {

            int value = 0;

            for (int i = 0; i < 32; i++) {

                int bit =
                        readBit();

                value =
                        (value << 1) | bit;
            }

            return value;
        }

        byte readByte() {

            int value = 0;

            for (int i = 0; i < 8; i++) {

                int bit =
                        readBit();

                value =
                        (value << 1) | bit;
            }

            return (byte) value;
        }

        private int readBit() {

            int rgb =
                    image.getRGB(x, y);

            int bit =
                    rgb & 1;

            moveNext();

            return bit;
        }

        private void moveNext() {

            x++;

            if (x >= image.getWidth()) {

                x = 0;
                y++;
            }
        }
    }
}