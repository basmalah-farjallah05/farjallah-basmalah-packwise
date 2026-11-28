package com.packwise.ai.rag;

import com.packwise.ai.rag.KnowledgeChunk.SuggestedItem;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

/**
 * RAG (Retrieval-Augmented Generation) local et sans service payant.
 *
 * 1. Indexation : au démarrage, chaque document Markdown de resources/knowledge est découpé
 *    en sections ; chaque section devient un vecteur TF-IDF (fréquence des mots pondérée
 *    par leur rareté dans le corpus).
 * 2. Récupération : la requête (destination, saison, activités...) est vectorisée de la même
 *    façon et comparée aux sections par similarité cosinus ; on garde les k meilleures.
 * 3. Génération : les passages récupérés alimentent les recommandations (objets "@objet" ajoutés
 *    à la valise, conseils affichés) et, si un LLM est configuré, le prompt envoyé au modèle.
 */
// ★ NOTION B7 — RAG local (TF-IDF)
//   Indexe les documents resources/knowledge/*.md et retrouve les passages les plus proches du voyage.
@Service
public class RagService {

    private static final Logger log = LoggerFactory.getLogger(RagService.class);

    /** Mots trop fréquents pour être discriminants. */
    private static final Set<String> STOP_WORDS = Set.of(
            "les", "des", "une", "est", "pour", "dans", "par", "sur", "aux", "avec", "que", "qui", "pas",
            "plus", "sont", "ses", "son", "leur", "elle", "ils", "vous", "votre", "vos", "nous", "tout",
            "tous", "toute", "mais", "ou", "et", "du", "de", "la", "le", "en", "au", "un", "ce", "cette",
            "peut", "etre", "avoir", "fait", "tres", "aussi", "comme", "sans", "entre", "souvent", "bien");

    private final List<KnowledgeChunk> chunks = new ArrayList<>();
    private final List<Map<String, Double>> vectors = new ArrayList<>();
    private final Map<String, Double> idf = new HashMap<>();

    @PostConstruct
    void load() throws IOException {
        Resource[] files = new PathMatchingResourcePatternResolver().getResources("classpath*:knowledge/*.md");
        List<KnowledgeChunk> loaded = new ArrayList<>();
        for (Resource f : files) {
            try (InputStream in = f.getInputStream()) {
                loaded.addAll(split(f.getFilename(), new String(in.readAllBytes(), StandardCharsets.UTF_8)));
            }
        }
        index(loaded);
        log.info("RAG : {} documents, {} sections indexées", files.length, chunks.size());
    }

    /** Construit l'index TF-IDF (méthode séparée pour pouvoir la tester avec un mini-corpus). */
    void index(List<KnowledgeChunk> corpus) {
        chunks.clear();
        vectors.clear();
        idf.clear();
        chunks.addAll(corpus);
        List<Map<String, Integer>> termCounts = corpus.stream().map(c -> count(tokenize(indexText(c)))).toList();
        // Document frequency : dans combien de sections chaque terme apparaît
        Map<String, Integer> df = new HashMap<>();
        termCounts.forEach(tc -> tc.keySet().forEach(t -> df.merge(t, 1, Integer::sum)));
        int n = corpus.size();
        df.forEach((term, freq) -> idf.put(term, Math.log((n + 1.0) / (freq + 1.0)) + 1.0));
        termCounts.forEach(tc -> vectors.add(tfIdf(tc)));
    }

    /**
     * Renvoie les k sections les plus proches de la requête (score cosinus >= minScore),
     * de la plus pertinente à la moins pertinente.
     */
    public List<ScoredChunk> retrieve(String query, int k, double minScore) {
        Map<String, Double> q = tfIdf(count(tokenize(query)));
        List<ScoredChunk> results = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            double score = cosine(q, vectors.get(i));
            if (score >= minScore) results.add(new ScoredChunk(chunks.get(i), score));
        }
        results.sort(Comparator.comparingDouble(ScoredChunk::score).reversed());
        return results.subList(0, Math.min(k, results.size()));
    }

    public int size() {
        return chunks.size();
    }

    public record ScoredChunk(KnowledgeChunk chunk, double score) {}

    // ------------------------------------------------------------------ découpage

    /** Découpe un document en sections "## ..." et extrait les lignes "@objet:". */
    static List<KnowledgeChunk> split(String filename, String content) {
        String title = filename;
        String tags = "";
        String country = "";
        String body = content;
        if (content.startsWith("---")) {
            int end = content.indexOf("---", 3);
            for (String line : content.substring(3, end).split("\\R")) {
                if (line.startsWith("title:")) title = line.substring(6).trim();
                if (line.startsWith("tags:")) tags = line.substring(5).trim();
                if (line.startsWith("country:")) country = line.substring(8).trim();
            }
            body = content.substring(end + 3);
        }
        List<KnowledgeChunk> result = new ArrayList<>();
        String section = null;
        StringBuilder text = new StringBuilder();
        List<SuggestedItem> items = new ArrayList<>();
        for (String raw : (body + "\n## (fin)").split("\\R")) {  // sentinelle pour clore la dernière section
            String line = raw.trim();
            if (line.startsWith("## ")) {
                if (section != null) {
                    result.add(new KnowledgeChunk(filename, title, country, tags, section, text.toString().trim(), List.copyOf(items)));
                }
                section = line.substring(3).trim();
                text.setLength(0);
                items.clear();
            } else if (line.startsWith("@objet:")) {
                String[] p = line.substring(7).split("\\|");
                items.add(new SuggestedItem(p[0].trim(), p[1].trim(), Integer.parseInt(p[2].trim()), Integer.parseInt(p[3].trim())));
            } else if (!line.isEmpty()) {
                text.append(line).append(' ');
            }
        }
        return result;
    }

    private static String indexText(KnowledgeChunk c) {
        // Titre, tags et titre de section sont ajoutés au texte pour peser davantage
        return c.title() + " " + c.tags() + " " + c.section() + " " + c.section() + " " + c.text();
    }

    // ------------------------------------------------------------------ TF-IDF

    /** Minuscules, suppression des accents, découpage en mots, mots vides retirés, pluriel simplifié. */
    static List<String> tokenize(String text) {
        String normalized = Normalizer.normalize(text.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        List<String> tokens = new ArrayList<>();
        for (String w : normalized.split("[^a-z0-9]+")) {
            if (w.length() < 3 || STOP_WORDS.contains(w)) continue;
            if (w.length() > 4 && (w.endsWith("s") || w.endsWith("x"))) w = w.substring(0, w.length() - 1);
            tokens.add(w);
        }
        return tokens;
    }

    private static Map<String, Integer> count(List<String> tokens) {
        Map<String, Integer> tc = new HashMap<>();
        tokens.forEach(t -> tc.merge(t, 1, Integer::sum));
        return tc;
    }

    private Map<String, Double> tfIdf(Map<String, Integer> termCounts) {
        Map<String, Double> v = new HashMap<>();
        termCounts.forEach((term, c) -> {
            Double w = idf.get(term);
            if (w != null) v.put(term, (1 + Math.log(c)) * w);  // tf logarithmique
        });
        return v;
    }

    private static double cosine(Map<String, Double> a, Map<String, Double> b) {
        if (a.isEmpty() || b.isEmpty()) return 0;
        double dot = 0;
        for (var e : a.entrySet()) dot += e.getValue() * b.getOrDefault(e.getKey(), 0.0);
        return dot / (norm(a) * norm(b));
    }

    private static double norm(Map<String, Double> v) {
        return Math.sqrt(v.values().stream().mapToDouble(x -> x * x).sum());
    }
}
