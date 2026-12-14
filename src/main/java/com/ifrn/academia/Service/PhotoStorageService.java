package com.ifrn.academia.Service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Iterator;
import java.util.UUID;

@Service
public class PhotoStorageService {

    private final Path folder = Paths.get("uploads", "photos").toAbsolutePath();

    public String save(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Selecione uma imagem.");
        }
        if (file.getSize() > 2 * 1024 * 1024) {
            throw new IllegalArgumentException("A imagem deve ter no máximo 2 MB.");
        }
        String name = UUID.randomUUID() + "." + detectExtension(file);
        Files.createDirectories(folder);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, folder.resolve(name));
        }
        return "/uploads/photos/" + name;
    }

    public void delete(String path) throws IOException {
        if (path != null) {
            Files.deleteIfExists(folder.resolve(Paths.get(path).getFileName()));
        }
    }

    // olha o conteúdo do arquivo, não só o nome
    private String detectExtension(MultipartFile file) throws IOException {
        try (InputStream in = file.getInputStream();
             ImageInputStream image = ImageIO.createImageInputStream(in)) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(image);
            if (readers.hasNext()) {
                String format = readers.next().getFormatName().toLowerCase();
                if (format.equals("jpeg")) return "jpg";
                if (format.equals("png")) return "png";
            }
        }
        throw new IllegalArgumentException("Envie apenas imagens JPG ou PNG.");
    }
}