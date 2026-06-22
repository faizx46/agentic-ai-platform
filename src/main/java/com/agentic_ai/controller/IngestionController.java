package com.agentic_ai.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class IngestionController {

    private final VectorStore vectorStore;

    @PostMapping("/ingest")
    public ResponseEntity<String> ingest(@RequestParam("file") MultipartFile file) throws IOException {
        // Step 1: read file
        //ByteArrayResource bcz TikaDocumentReader needs resource not MultipartFile file
        ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();// gets name of file
            }
        };

        TikaDocumentReader reader = new TikaDocumentReader(resource);//converts file into plain text
        List<Document> docs = reader.get();//text,file,metadata

        // Step 2: chunk into 512-token pieces
        TokenTextSplitter splitter = new TokenTextSplitter();//splitting text for better results
        List<Document> chunks = splitter.apply(docs);//Document=text,file,metadata,id

        // Step 3: embed + store in pgvector
        vectorStore.add(chunks);//infosys->-0.21 open ai helps convert text to embedding
        //Spring AI automatically sends this text to the OpenAI Embedding API.
        //OpenAI Embedding API adds each chunk in pg vector

        return ResponseEntity.ok("Ingested " + chunks.size() + " chunks from " + file.getOriginalFilename());
    }
}