package securesteganographybackend.controller;

import java.io.File;


import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import securesteganographybackend.service.ImageService;

@RestController
@RequestMapping("/image")
@CrossOrigin(origins = "*")
public class ImageController {

    private final ImageService imageService;

    public ImageController(
            ImageService imageService) {

        this.imageService =
                imageService;
    }


    // =========================================================
    // TEST
    // =========================================================

    @GetMapping("/test")
    public String test() {

        return "Image Controller Working Successfully";
    }


    // =========================================================
    // TEST ENCRYPTION
    // =========================================================

    @GetMapping("/encrypt")
    public ResponseEntity<String> encrypt() {

        String encrypted =
                imageService.encryptMessage(
                        "Hello Ramya"
                );

        return ResponseEntity.ok(
                encrypted
        );
    }


    // =========================================================
    // ENCRYPT + HIDE + DOWNLOAD
    // =========================================================

    @PostMapping("/upload")
    public ResponseEntity<Resource> uploadImage(

            @RequestParam("file")
            MultipartFile file,

            @RequestParam("message")
            String message,

            @RequestParam("password")
            String password) {

        try {

            File encryptedImage =
                    imageService.uploadImage(
                            file,
                            message,
                            password
                    );

            Resource resource =
                    new FileSystemResource(
                            encryptedImage
                    );

            String filename =
                    encryptedImage.getName();

            String contentType =
                    "image/png";

            return ResponseEntity.ok()
                    .contentType(
                            MediaType.parseMediaType(
                                    contentType
                            )
                    )
                    .contentLength(
                            encryptedImage.length()
                    )
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition
                                    .attachment()
                                    .filename(filename)
                                    .build()
                                    .toString()
                    )
                    .body(resource);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .badRequest()
                    .build();
        }
    }


    // =========================================================
    // EXTRACT + DECRYPT
    // =========================================================

    @PostMapping("/extract")
    public ResponseEntity<String> extractImage(

            @RequestParam("file")
            MultipartFile file,

            @RequestParam("password")
            String password) {

        String result =
                imageService.extractMessage(
                        file,
                        password
                );

        return ResponseEntity.ok(
                result
        );
    }
}