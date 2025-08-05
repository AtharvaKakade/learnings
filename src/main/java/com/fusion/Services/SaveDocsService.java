package com.fusion.Services;

import com.fusion.Global.ResponseUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class SaveDocsService {

    public void saveFile(Long clientID, MultipartFile file , String type) throws IOException {
        if (file.isEmpty()){
            ResponseEntity.ok(ResponseUtil.buildResponse("File Empty", HttpStatus.OK, null));
            return;
        }
        String BASE_URL = "";
        String uploadDir = BASE_URL + String.valueOf(clientID)+type;
        Files.createDirectories(Paths.get(uploadDir));

        String fileName = System.currentTimeMillis()+"_"+file.getOriginalFilename().replaceAll("\\s+", "_");
        Path filePath =  Paths.get(uploadDir, fileName);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        ResponseEntity.ok(ResponseUtil.buildResponse("Signe In Successfully", HttpStatus.OK, null));

    }
}
