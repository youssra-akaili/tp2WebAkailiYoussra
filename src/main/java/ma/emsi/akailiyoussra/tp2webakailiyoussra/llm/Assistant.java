package ma.emsi.akailiyoussra.tp2webakailiyoussra.llm;

/**
 * Service IA : LangChain4j fournit l'implémentation de cette interface (AiServices).
 */
public interface Assistant {
    String chat(String prompt);
}