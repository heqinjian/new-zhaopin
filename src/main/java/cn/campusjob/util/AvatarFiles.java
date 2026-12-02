package cn.campusjob.util;

import cn.campusjob.exception.ApiException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class AvatarFiles {
    public static final String URL_PREFIX = "/uploads/";
    private static final long BYTE_LIMIT = 2 * 1024 * 1024;
    private static final Map<String, String> EXTENSIONS = Map.of("png", "png", "jpeg", "jpg", "gif", "gif");
    private final Path directory;

    public AvatarFiles(@Value("${campus.upload-dir}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    public String write(MultipartFile file) {
        if (file.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, "请选择图片");
        if (file.getSize() > BYTE_LIMIT) throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "头像不能超过 2 MiB");
        String extension = imageExtension(file);
        String filename = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(directory);
            file.transferTo(directory.resolve(filename));
            return filename;
        } catch (IOException ex) {
            discard(filename);
            throw new IllegalStateException("无法保存头像", ex);
        }
    }

    public Resource open(String filename) {
        if (!validName(filename)) throw new ApiException(HttpStatus.NOT_FOUND, "头像不存在");
        Path path = directory.resolve(filename);
        if (!Files.isRegularFile(path)) throw new ApiException(HttpStatus.NOT_FOUND, "头像不存在");
        return new FileSystemResource(path);
    }

    public static boolean validName(String filename) {
        return filename.matches("[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}\\.(png|jpg|gif)");
    }

    public void discard(String filename) {
        try {
            Files.deleteIfExists(directory.resolve(filename));
        } catch (IOException ignored) {
            // A failed cleanup cannot make an unregistered file part of a resume.
        }
    }

    private String imageExtension(MultipartFile file) {
        try (var stream = file.getInputStream(); var image = ImageIO.createImageInputStream(stream)) {
            if (image == null) throw invalidImage();
            var readers = ImageIO.getImageReaders(image);
            if (!readers.hasNext()) throw invalidImage();
            var reader = readers.next();
            try {
                reader.setInput(image, true, true);
                String extension = EXTENSIONS.get(reader.getFormatName().toLowerCase(Locale.ROOT));
                if (extension == null || reader.getWidth(0) > 2400 || reader.getHeight(0) > 2400) throw invalidImage();
                reader.read(0);
                return extension;
            } finally {
                reader.dispose();
            }
        } catch (IOException | IllegalArgumentException ex) {
            throw invalidImage();
        }
    }

    private ApiException invalidImage() {
        return new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "请上传边长不超过 2400 像素的有效 PNG、JPEG 或 GIF 图片");
    }
}
