package com.project.doc_mind.controller;

import com.project.doc_mind.Service.DocumentMetadataService;
import com.project.doc_mind.dto.ApiResponse;
import com.project.doc_mind.dto.DocumentMetadataDto;
import com.project.doc_mind.dto.DocumentResponseDto;
import com.project.doc_mind.entity.DocumentMetadata;
import com.project.doc_mind.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
@Tag(
        name = "Document Management",
        description = "Endpoints for uploading"
)
@AllArgsConstructor
public class DocumentController {

    private DocumentMetadataService documentMetadataService;

    @PostMapping(value="/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DocumentResponseDto>> uploadDocument(
            @RequestParam("file")MultipartFile file, Authentication authentication
            ){

        User user=(User) authentication.getPrincipal();

        DocumentResponseDto documentResponseDto= documentMetadataService.uploadAndProcess(file, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<DocumentResponseDto>builder()
                        .success(true)
                        .data(documentResponseDto)
                        .timestamp(LocalDateTime.now())
                        .message("Documents uploaded and indexed Successfully")
                        .build()
                );
    }

    @PostMapping(value="/upload-multiple",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(
            summary="Upload and index multiple documents simultaneously",
            description = "This api is used to upload and index multple documents"
    )
    public ResponseEntity<ApiResponse<List<DocumentResponseDto>>> uploadMultiple(
            @RequestParam("files") List<MultipartFile> files, Authentication authentication
    ){
        User user=(User) authentication.getPrincipal();

        List<DocumentResponseDto> responseDtos=documentMetadataService.uploadMultipleDocuments(files, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        ApiResponse.<List<DocumentResponseDto>> builder()
                                .message("Document uploaded successfully")
                                .success(true)
                                .timestamp(LocalDateTime.now())
                                .data(responseDtos)
                                .build()

                );
    }

    //Method for accessing documnets of currently logged in user
    @GetMapping("/user")
    @Operation(summary = "List all uploaded documnets and their indexing status of the logged user")
    public ResponseEntity<ApiResponse<List<DocumentMetadataDto>>> getAllDocumentOfLoggedInUser(
            Authentication authentication
    ){
        User user=(User) authentication.getPrincipal();
        java.util.List<DocumentMetadataDto> documents= documentMetadataService.getAllDocumentsByUser(user);

        return ResponseEntity.ok(
                ApiResponse
                        .<List<DocumentMetadataDto>> builder()
                        .message("All documents is here")
                        .success(true)
                        .timestamp(LocalDateTime.now())
                        .data(documents)
                        .build()
        );
    }


// Method for admin to access all the documents
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<DocumentMetadataDto>>> getAllDocuments(){
        java.util.List<DocumentMetadataDto> documents=documentMetadataService.getAllDocuments();
        return ResponseEntity.ok(
                ApiResponse
                        .<List<DocumentMetadataDto>> builder()
                        .message("All Documents Retrieved successfully")
                        .success(true)
                        .timestamp(LocalDateTime.now())
                        .data(documents)
                        .build()
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get metadata of specific document by ID")
    public ResponseEntity<ApiResponse<DocumentMetadataDto>> getDocumentById(@PathVariable UUID id){
        DocumentMetadataDto document=documentMetadataService.getDocumentById(id);
        return ResponseEntity.ok(
                ApiResponse.<DocumentMetadataDto> builder()
                        .message("Document Retrieved successfully")
                        .success(true)
                        .timestamp(LocalDateTime.now())
                        .data(document)
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a document and purge its vector embeddings from vector store")
    public ResponseEntity<ApiResponse<Void>> deleteDocuments(@PathVariable UUID id){
        documentMetadataService.deleteDocuments(id);

        return ResponseEntity.ok(
                        ApiResponse.<Void> builder()
                                .message("Document deleted sucessfully")
                                .success(true)
                                .timestamp(LocalDateTime.now())
                                .data(null)
                                .build()
        );
    }
}
