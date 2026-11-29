package ma.emsi.akailiyoussra.tp2webakailiyoussra.llm;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.enterprise.context.Dependent;

import java.io.Serializable;

/**
 * Classe "métier" liée au LLM (Gemini), qui s'appuie sur LangChain4j.
 * Portée Dependent : l'instance est supprimée en même temps que le backing bean.
 */
@Dependent
public class LlmClient implements Serializable {

    /** Rôle système choisi par l'utilisateur. */
    private String systemRole;

    /** Service IA implémenté par LangChain4j. */
    private Assistant assistant;

    /** Mémoire qui garde l'historique de la conversation. */
    private ChatMemory chatMemory;

    public LlmClient() {
        // 1. Clé secrète lue dans la variable d'environnement
        String cle = System.getenv("GEMINI_KEY");

        // 2. Modèle qui représente le LLM
        ChatModel model = GoogleGenAiChatModel.builder()
                .apiKey(cle)
                .modelName("gemini-3.5-flash-lite")
                .build();

        // 3. Mémoire de 20 messages + assistant implémenté par LangChain4j
        this.chatMemory = MessageWindowChatMemory.withMaxMessages(20);
        this.assistant = AiServices.builder(Assistant.class)
                .chatModel(model)
                .chatMemory(chatMemory)
                .build();
    }

    /**
     * Fixe le rôle système : vide la mémoire (nouveau contexte)
     * puis y ajoute le rôle comme SystemMessage pour que le LLM en tienne compte.
     *
     * @param systemRole le rôle système choisi dans la liste déroulante.
     */
    public void setSystemRole(String systemRole) {
        this.systemRole = systemRole;
        this.chatMemory.clear();
        this.chatMemory.add(SystemMessage.from(systemRole));
    }

    /**
     * Envoie une question au LLM et retourne sa réponse.
     * L'historique est géré automatiquement par la mémoire de l'assistant.
     *
     * @param question la question de l'utilisateur.
     * @return la réponse du LLM.
     */
    public String envoyerQuestion(String question) {
        return this.assistant.chat(question);
    }
}