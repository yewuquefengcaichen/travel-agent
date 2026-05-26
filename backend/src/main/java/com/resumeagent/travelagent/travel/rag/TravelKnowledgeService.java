package com.resumeagent.travelagent.travel.rag;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.resumeagent.travelagent.travel.TravelPlanRequest;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;

@Service
public class TravelKnowledgeService {

    private static final String KNOWLEDGE_PATH = "classpath*:travel-knowledge/*.md";
    private final List<KnowledgeDocument> documents;

    public TravelKnowledgeService() {
        this.documents = loadDocuments();
    }

    public List<TravelKnowledgeSnippet> retrieve(TravelPlanRequest request) {
        String query = String.join(" ",
                request.destination(),
                request.interests(),
                request.companions(),
                request.travelStyle(),
                request.budget()
        ).toLowerCase(Locale.ROOT);

        return documents.stream()
                .map(document -> score(document, query))
                .filter(snippet -> snippet.score() > 0)
                .sorted(Comparator.comparingInt(TravelKnowledgeSnippet::score).reversed())
                .limit(4)
                .toList();
    }

    private TravelKnowledgeSnippet score(KnowledgeDocument document, String query) {
        int score = 0;
        String normalized = document.content().toLowerCase(Locale.ROOT);
        for (String token : query.split("[\\s、,，；;]+")) {
            if (StringUtils.hasText(token) && normalized.contains(token)) {
                score += 2;
            }
        }
        if (normalized.contains("预算") && query.contains("元")) {
            score += 1;
        }
        if (normalized.contains("雨天") && (query.contains("雨") || query.contains("重庆") || query.contains("贵阳"))) {
            score += 2;
        }
        return new TravelKnowledgeSnippet(document.sourceName(), trim(document.content()), score);
    }

    private List<KnowledgeDocument> loadDocuments() {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        try {
            Resource[] resources = resolver.getResources(KNOWLEDGE_PATH);
            return List.of(resources).stream()
                    .map(this::readDocument)
                    .toList();
        } catch (IOException ex) {
            return List.of();
        }
    }

    private KnowledgeDocument readDocument(Resource resource) {
        try {
            String content = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            return new KnowledgeDocument(resource.getFilename() == null ? "unknown" : resource.getFilename(), content);
        } catch (IOException ex) {
            return new KnowledgeDocument("unreadable", "");
        }
    }

    private String trim(String content) {
        String normalized = content.replaceAll("\\s+", " ").trim();
        return normalized.length() <= 420 ? normalized : normalized.substring(0, 420) + "...";
    }

    private record KnowledgeDocument(String sourceName, String content) {
    }
}
