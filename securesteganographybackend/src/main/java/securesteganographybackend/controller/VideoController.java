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

import securesteganographybackend.service.VideoService;

@RestController
@RequestMapping("/video")
@CrossOrigin(origins = "*")
public class VideoController {

    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    // =========================================================
    // TEST
    // =========================================================

    @GetMapping("/test")
    public String test() {
        return "Video Controller Working Successfully";
    }

    // =========================================================
    // ENCRYPT + HIDE + DOWNLOAD
    // =========================================================

    @PostMapping("/upload")
    public ResponseEntity<Resource> uploadVideo(

            @RequestParam("file")
            MultipartFile file,

            @RequestParam("message")
            String message,

            @RequestParam("password")
            String password) {

        try {

            File encryptedVideo =
                    videoService.uploadVideo(
                            file,
                            message,
                            password
                    );

            Resource resource =
                    new FileSystemResource(
                            encryptedVideo
                    );

            String filename =
                    encryptedVideo.getName();

            return ResponseEntity.ok()
                    .contentType(
                            MediaType.APPLICATION_OCTET_STREAM
                    )
                    .contentLength(
                            encryptedVideo.length()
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
    public ResponseEntity<String> extractVideo(

            @RequestParam("file")
            MultipartFile file,

            @RequestParam("password")
            String password) {

        String result =
                videoService.extractVideo(
                        file,
                        password
                );

        return ResponseEntity.ok(result);
    }
}