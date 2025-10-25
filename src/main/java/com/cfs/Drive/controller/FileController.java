package com.cfs.Drive.controller;

import com.cfs.Drive.entity.File;
import com.cfs.Drive.service.FileStorageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "http://localhost:3000")
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;


    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file,
                                             @RequestParam(value = "parentFolderId",required = false) Long parentFolderId)
    {
        try{
            String response = fileStorageService.saveFile(file,parentFolderId);
            return ResponseEntity.ok(response);
        }
        catch (Exception e){
            return ResponseEntity.status(500).body("File upload failed!");
        }
    }


    //api to download file
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downLoadFile(@PathVariable Long id)
    {
        try{
          //mysql meta data
            File fileEntity = fileStorageService.getFileById(id);
            Path path = Paths.get(fileEntity.getPath()) ;
            Resource resource = new UrlResource(path.toUri());
            return ResponseEntity.ok().header("content-Disposition",
                    "attachment; filename=\""+fileEntity.getName() + "\"")
                    .body(resource);
        }
        catch (Exception e)
        {
           return ResponseEntity.status(404).build();
        }
    }

    @GetMapping("/list")
    public ResponseEntity<List<File>> listFiles (@RequestParam(value="parentFolderId",required = false) Long parentFolderId)
    {
        List<File>  files;
        if (parentFolderId==null)
        {
            files = fileStorageService.getFilesOfFolder(null);
        }
        else {
            files = fileStorageService.getFilesOfFolder(parentFolderId);
        }
        return ResponseEntity.ok(files);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteFile(@PathVariable Long id)
    {
        try{
            //will take path from mysql
            File fileEntity = fileStorageService.getFileById(id);

            //will make path and delete from disk
            Path path = Paths.get(fileEntity.getPath());
            Files.deleteIfExists(path);
            fileStorageService.deleteById(id);
            return ResponseEntity.ok("File deleted successfully");
        }
        catch (Exception e)
        {
            return ResponseEntity.status(500).body("Failed to delete file");
        }
    }



}
