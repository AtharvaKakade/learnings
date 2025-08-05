package com.fusion.Controllers;

import com.fusion.Dtos.KYCUploadDTO;
import com.fusion.Global.ResponseUtil;
import com.fusion.Services.SaveDocsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/upload/file")
public class FileUploadController {

    @Autowired
    private SaveDocsService service;

    private final String BASE_DIR = "";
    public ResponseEntity<?> uploadDocuments(@RequestParam KYCUploadDTO uploadDTO){
        try{
            Long clientID = uploadDTO.getUserId();
            service.saveFile(clientID, uploadDTO.getPoi(), "POI");
            service.saveFile(clientID, uploadDTO.getPoa(), "POA");
            service.saveFile(clientID, uploadDTO.getPan(), "PAN");
            service.saveFile(clientID, uploadDTO.getPhoto(),"Photo");
            service.saveFile(clientID, uploadDTO.getBankDetails(), "Bank Details");
            service.saveFile(clientID, uploadDTO.getEmploymentProof(), "Employment Proof");
            service.saveFile(clientID, uploadDTO.getSignature(),"SIGNATURE");
            service.saveFile(clientID, uploadDTO.getTrc(),"Task Residency Certificate");

            MultipartFile[] additionalFiles = uploadDTO.getAdditionalDocs();

            for (int i = 0; i < additionalFiles.length; i++) {
                int n =0;
                service.saveFile(clientID, additionalFiles[i], "Additional Doc"+ ++i);
            }



        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Upload failed: " + e.getMessage());
        }

        return ResponseUtil.buildResponse("Signe In Successfully", HttpStatus.OK, null);

    }

}
