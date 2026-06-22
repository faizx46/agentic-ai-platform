package com.agentic_ai.service;


import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class RagService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public String ask(String question){

        //search pg vector for relevant chunks
        //spring ai converts question to embeddings and then pg vector compares those embedding with
        //stored ones
        List<Document> docs= vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(5)
                        .build()
        );

        //takes top 5 documents and joins them

        String context= docs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));


        if(context.isBlank()){
            return "No Relevant doc found.";
        }

        //gpt sees top 5 chunks and this prompt
        String prompt= """
                Answer the question using ONLY the context below.
                                If the answer is not in the context, say "I don't know".
                
                                Context:
                                %s
                
                                Question: %s
                """.formatted(context,question);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

}
