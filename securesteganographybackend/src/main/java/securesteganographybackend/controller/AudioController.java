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

import securesteganographybackend.service.AudioService;

@RestController
@RequestMapping("/audio")
@CrossOrigin(origins = "*")
public class AudioController {

    private final AudioService audioService;

    public AudioController(AudioService audioService) {
        this.audioService = audioService;
    }

    // =========================================================
    // TEST
    // =========================================================

    @GetMapping("/test")
    public String test() {
        return "Audio Controller Working Successfully";
    }

    // =========================================================
    // ENCRYPT + HIDE + DOWNLOAD
    // =========================================================

    @PostMapping("/upload")
    public ResponseEntity<Resource> uploadAudio(

            @RequestParam("file")
            MultipartFile file,

            @RequestParam("message")
            String message,

            @RequestParam("password")
            String password) {

        try {

            File encryptedAudio =
                    audioService.uploadAudio(
                            file,
                            message,
                            password
                    );

            Resource resource =
                    new FileSystemResource(
                            encryptedAudio
                    );

            String filename =
                    encryptedAudio.getName();

            return ResponseEntity.ok()
                    .contentType(
                            MediaType.APPLICATION_OCTET_STREAM
                    )
                    .contentLength(
                            encryptedAudio.length()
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
    public ResponseEntity<String> extractAudio(

            @RequestParam("file")
            MultipartFile file,

            @RequestParam("password")
            String password) {

        String result =
                audioService.extractAudio(
                        file,
                        password
                );

        return ResponseEntity.ok(result);
    }
}