package com.programacion.taller3.config;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SanitizingVectorStore implements VectorStore {

    private final VectorStore delegate;

    public SanitizingVectorStore(VectorStore delegate) {
        this.delegate = delegate;
    }

    @Override
    public void add(List<Document> documents) {
        List<Document> limpios = documents.stream()
                .map(doc -> new Document(doc.getId(), doc.getText(), sanitizar(doc.getMetadata())))
                .collect(Collectors.toList());
        delegate.add(limpios);
    }

    private Map<String, Object> sanitizar(Map<String, Object> metadata) {
        Map<String, Object> limpio = new HashMap<>();
        for (var entry : metadata.entrySet()) {
            Object valor = entry.getValue();
            if (valor instanceof String || valor instanceof Number || valor instanceof Boolean) {
                limpio.put(entry.getKey(), valor);
            } else if (valor != null) {
                limpio.put(entry.getKey(), valor.toString());
            }
        }
        return limpio;
    }

    @Override
    public void delete(List<String> idList) {
        delegate.delete(idList);
    }

    @Override
    public void delete(Filter.Expression filterExpression) {
        delegate.delete(filterExpression);
    }

    @Override
    public List<Document> similaritySearch(SearchRequest request) {
        return delegate.similaritySearch(request);
    }
}