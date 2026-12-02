package cn.campusjob.controller;

import cn.campusjob.util.AvatarFiles;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AvatarController {
    private final AvatarFiles files;

    public AvatarController(AvatarFiles files) {
        this.files = files;
    }

    @Operation(summary = "读取已上传的头像")
    @GetMapping("/uploads/{filename}")
    ResponseEntity<Resource> image(@PathVariable String filename) {
        var resource = files.open(filename);
        return ResponseEntity.ok().header("X-Content-Type-Options", "nosniff")
            .contentType(MediaTypeFactory.getMediaType(filename).orElse(MediaType.APPLICATION_OCTET_STREAM))
            .body(resource);
    }
}
