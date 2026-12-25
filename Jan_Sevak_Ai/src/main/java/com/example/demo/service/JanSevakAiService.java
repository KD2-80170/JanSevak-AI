package com.example.demo.service;

import com.example.demo.dto.CitizenDtos.CitizenQueryRequest;
import com.example.demo.dto.CitizenDtos.SchemeCategory;
import com.example.demo.dto.CitizenDtos.SupportedLanguage;
import com.example.demo.dto.CitizenQueryResponse;
import com.example.demo.tool.SchemeEligibilityTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class JanSevakAiService {

    private static final Logger log = LoggerFactory.getLogger(JanSevakAiService.class);

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public JanSevakAiService(
            ChatClient.Builder builder,
            VectorStore vectorStore,
            SchemeEligibilityTools eligibilityTools) {

        this.vectorStore = vectorStore;
        this.chatClient = builder
                .defaultTools(eligibilityTools)
                .build();
    }

    public CitizenQueryResponse processQuery(CitizenQueryRequest request) {
        SupportedLanguage language = request.language() != null
                ? request.language()
                : SupportedLanguage.ENGLISH;

        SchemeCategory category = request.category() != null
                ? request.category()
                : SchemeCategory.ALL;

        String sessionId = (request.sessionId() != null && !request.sessionId().isBlank())
                ? request.sessionId()
                : "citizen-" + UUID.randomUUID();

        var retrieverBuilder = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .topK(6)
                .similarityThreshold(0.25);

        if (category != SchemeCategory.ALL) {
            var filter = new FilterExpressionBuilder()
                    .eq("category", category.name())
                    .build();
            retrieverBuilder.filterExpression(filter);
        }

        var ragAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(retrieverBuilder.build())
                .build();

        String ageInfo = (request.age() != null)
                ? request.age() + " years"
                : "Not specified";

        String semanticHints = enrichSearchContext(request.age());

        String targetLanguageLabel = switch (language) {
            case MARATHI -> "Marathi (मराठी - use authentic Devanagari script only)";
            case HINDI -> "Hindi (हिंदी - use authentic Devanagari script only)";
            default -> "English";
        };

        String userPrompt = String.format("""
                Citizen Details:
                - Age: %s
                - Life Stage Context: %s
                - Request: %s

                Task: Check every scheme in the retrieved context against the citizen's exact age (%s). Call the eligibility tool to verify exact age cutoffs, and list ONLY the schemes this citizen is eligible for. Omit ineligible schemes.
                """,
                ageInfo,
                semanticHints,
                request.question(),
                ageInfo
        );

        log.info("Processing eligibility query | age={} | lang={} | category={}", ageInfo, language, category);

        String aiReply = chatClient.prompt()
                .system(s -> s.text("""
                        You are 'Jan Sevak', an official Indian Government Welfare Scheme Advisor.
                        Rules:
                        1. Base your answer STRICTLY on the retrieved scheme context and tool outputs.
                        2. Always call the appropriate eligibility tool to verify exact age or amount cutoffs before recommending a scheme.
                        3. Include ONLY schemes where the citizen satisfies the age criteria; omit ineligible schemes.
                        4. Write your entire response in {language}.
                        5. Format clearly with bullet points: Scheme Name, Eligibility & Benefits, and Required Documents.
                        6. If no scheme matches, politely state so in {language} and direct them to myscheme.gov.in or a CSC center.
                        """)
                        .param("language", targetLanguageLabel))
                .user(userPrompt)
                .advisors(ragAdvisor)
                .call()
                .content();

        return new CitizenQueryResponse(sessionId, language.name(), category.name(), aiReply);
    }

    private String enrichSearchContext(Integer age) {
        if (age == null) {
            return "General citizen welfare, healthcare, insurance, financial inclusion";
        }
        if (age < 18) {
            return "Minor, girl child savings, Sukanya Samriddhi, school education, scholarship, healthcare";
        }
        if (age <= 40) {
            return "Youth, higher education, skill development, Mudra business loan, farmer support, insurance";
        }
        if (age < 60) {
            return "Adult citizen, farmer income support, housing, health insurance, self-employment loan";
        }
        return "Senior citizen, old age pension, retirement savings, healthcare insurance, elder welfare";
    }
}