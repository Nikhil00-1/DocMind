package com.project.doc_mind.Service;

import com.project.doc_mind.dto.DocumentMetadataDto;
import com.project.doc_mind.dto.DocumentResponseDto;
import com.project.doc_mind.entity.DocumentMetadata;
import com.project.doc_mind.entity.DocumentStatus;
import com.project.doc_mind.entity.User;
import com.project.doc_mind.exception.DocumentProcessingException;
import com.project.doc_mind.exception.ResourceNotFoundException;
import com.project.doc_mind.repository.DocumentMetadataRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;

@Service
@RequiredArgsConstructor
public class DocumentMetadataService {

    private Logger log= LoggerFactory.getLogger(DocumentMetadataService.class);

    private final DocumentMetadataRepo documentMetadataRepo;
    private final JdbcTemplate jdbcTemplate;
    private final DocumentParserService documentParserService;
    private final DocumentIngestionService documentIngestionService;
    private final ModelMapper modelMapper;

    @Transactional
    public DocumentResponseDto uploadAndProcess(MultipartFile file, User user) {

        String fileName=file.getOriginalFilename()!= null ? file.getOriginalFilename(): "Document";
        String contentType=file.getContentType() !=null ? file.getContentType() : "application/octet-stream";

        DocumentMetadata documentMetadata= DocumentMetadata
                .builder()
                .filename(fileName)
                .contentType(contentType)
                .status(DocumentStatus.UPLOADING)
                .user(user)
                .fileSize(file.getSize())
                .build();

        documentMetadata = documentMetadataRepo.save(documentMetadata);
        List<Document> parsedDocs;
        int chunksCreated;
       try{
           //parse the document
           parsedDocs=documentParserService.parse(file);

           //ingest service
           chunksCreated=documentIngestionService.ingest(documentMetadata, parsedDocs);
       }catch(DocumentProcessingException e){
           log.info("Document metadata deleting due to fail processing");
           documentMetadataRepo.delete(documentMetadata);
           throw e;
       }
//       user.getDocumentMetadataSet().add

        return DocumentResponseDto.builder()
                .id(documentMetadata.getId())
                .fileName(documentMetadata.getFilename())
                .fileSize(documentMetadata.getFileSize())
                .chunksCreated(chunksCreated)
                .status(documentMetadata.getStatus())
                .userId(user.getId())
                .message("Document Successfully processed and indexed")
                .build();
    }


    public List<DocumentResponseDto> uploadMultipleDocuments(List<MultipartFile> files, User user) {

        List<DocumentResponseDto> responseDtos=new ArrayList<>();

        for(MultipartFile file:files){
            DocumentResponseDto result=this.uploadAndProcess(file, user);
            responseDtos.add(result);
        }

        return responseDtos;
    }

    public List<DocumentMetadataDto> getAllDocuments() {

        List<DocumentMetadata> allDocuments=documentMetadataRepo.findAllByOrderByCreatedAtDesc();

        return allDocuments.stream()
                .map(documentMetadata -> modelMapper.map(documentMetadata, DocumentMetadataDto.class))
                .toList();
    }

    public List<DocumentMetadataDto> getAllDocumentsByUser(User user){
        List<DocumentMetadata> allDocuments=documentMetadataRepo.findByUserOrderByCreatedAtDesc(user);
        return allDocuments.stream()
                .map(documentMetadata-> modelMapper.map(documentMetadata, DocumentMetadataDto.class))
                .toList();
    }

    public DocumentMetadataDto getDocumentById(UUID id) {
        DocumentMetadata documentMetadata=documentMetadataRepo.findById(id).orElseThrow(()-> new ResourceNotFoundException("Document with given if not found!!"));
        return modelMapper.map(documentMetadata, DocumentMetadataDto.class);
    }

    @Transactional
    public void deleteDocuments(UUID id) {
        DocumentMetadata documentMetadata=documentMetadataRepo.findById(id).orElseThrow(()-> new ResourceNotFoundException("Document with given if not found!!"));
        documentMetadataRepo.delete(documentMetadata);

        try{
            String deleteVectorSql="DELETE FROM vector_store WHERE metadata->>'documentId'=?";
            int deletedCount=jdbcTemplate.update(deleteVectorSql, id.toString());

            log.info("Deleted {} vector chunks for document id {}", deletedCount, id);
        }catch(Exception e){
            log.warn("Could not delete vectors from vector store directly: {}", e.getMessage());
        }
    }
}
