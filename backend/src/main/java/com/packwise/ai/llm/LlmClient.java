package com.packwise.ai.llm;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Client LLM FACULTATIF (API Claude d'Anthropic, SDK Java officiel).
 *
 * - Sans clé (LLM_API_KEY vide, cas par défaut) : isEnabled() renvoie false et PackWise
 *   fonctionne en mode local : les conseils sont les passages documentaires récupérés par le RAG,
 *   affichés tels quels et clairement indiqués comme tels. Aucune IA générative n'est utilisée.
 * - Avec une clé : les passages RAG et les instructions des Skills sont envoyés au modèle,
 *   qui rédige une synthèse.
 */
@Component
public class LlmClient {

    private static final Logger log = LoggerFactory.getLogger(LlmClient.class);

    private final String model;
    private final AnthropicClient client;

    public LlmClient(@Value("${llm.api-key:}") String apiKey, @Value("${llm.model}") String model) {
        this.model = model;
        this.client = apiKey == null || apiKey.isBlank() ? null : AnthropicOkHttpClient.builder().apiKey(apiKey).build();
        log.info(client == null ? "LLM désactivé : mode local (RAG sans IA générative)" : "LLM activé : modèle " + model);
    }

    public boolean isEnabled() {
        return client != null;
    }

    public String getModel() {
        return model;
    }

    /** Envoie une requête au modèle et renvoie le texte de la réponse. */
    public String complete(String system, String userPrompt) {
        if (client == null) throw new IllegalStateException("LLM non configuré");
        MessageCreateParams params = MessageCreateParams.builder()
                .model(model)
                .maxTokens(2000L)
                .system(system)
                .outputConfig(OutputConfig.builder().effort(OutputConfig.Effort.LOW).build())
                .addUserMessage(userPrompt)
                .build();
        Message response = client.messages().create(params);
        return response.content().stream()
                .flatMap(block -> block.text().stream())
                .map(t -> t.text())
                .collect(Collectors.joining("\n"));
    }
}
