# Utilisation de l'IA — TP 2 (application Web) — Youssra Akaili

Outil utilisé : Claude (Anthropic).

---

## 1. Dépendances du pom.xml

**Problème rencontré :** je ne savais pas quelles dépendances ajouter au pom.xml
du projet Web (PrimeFaces, LangChain4j, Gemini) ni avec quelles versions.

**Raison de l'utilisation de l'IA :** manque de temps pour chercher les dépendances moi-même.

**Prompt utilisé :** « passant maintenant a continuer le tp » (suite de la conversation
où l'IA m'avait déjà aidée pour les tests du TP 2).

**Réponse de l'IA (extrait) :** l'IA m'a donné le pom.xml complet : celui du TP 1
(jakarta.jakartaee-web-api 11.0.0, primefaces 16.0.0) plus langchain4j 1.22.0 et
langchain4j-google-genai 1.22.0-beta32, sans easy-rag, comme le demande l'énoncé.

**Ce que j'ai appris :** J'ai compris que le `pom.xml` indique à Maven quelles bibliothèques
télécharger pour mon projet, avec leurs versions et les autres bibliothèques dont elles ont besoin.
J'ai appris à choisir des versions compatibles entre les modules LangChain4j pour qu'ils
fonctionnent ensemble. Au test 4, j'ai vu qu'une version introuvable empêchait Maven de
télécharger la dépendance et bloquait la compilation.

---

## 2. Erreur de déploiement à cause de web.xml

**Problème rencontré :** le déploiement sur Payara échouait avec l'erreur
« Deployment descriptor file WEB-INF/web.xml … Content is not allowed in trailing section ».

**Raison de l'utilisation de l'IA :** je ne comprenais pas le message d'erreur.

**Prompt utilisé :** j'ai collé les logs de Payara contenant l'erreur.

**Réponse de l'IA (extrait) :** « il y a du texte après la balise de fermeture
</web-app> […] Ça arrive souvent quand on colle le web.xml du TP 0 à la suite de celui
créé par IntelliJ, au lieu de le remplacer. » L'IA m'a donné un web.xml complet
avec la welcome-file index.xhtml.

**Ce que j'ai appris :** J'ai compris que Payara refusait de déployer mon application parce
qu'il y avait du texte après `</web-app>`, la fermeture de l'unique balise racine du fichier XML.
J'ai aussi appris que `welcome-file-list` permet de choisir la page qui s'affiche quand j'ouvre
mon application sans préciser de page. Dans le TP 0, sans cette configuration, c'était
`index.jsp` qui s'affichait.

---

## 3. Erreur de package pour Bb.java

**Problème rencontré :** erreur « Package name '...jsf' does not correspond to the
file path '...llm' » dans Bb.java.

**Raison de l'utilisation de l'IA :** je n'avais pas compris d'où venait l'erreur.

**Prompt utilisé :** j'ai envoyé une capture d'écran d'IntelliJ avec l'erreur.

**Réponse de l'IA (extrait) :** « Bb.java a été créé dans le package llm au lieu du
package jsf […] la ligne package ...jsf; ne correspond pas au dossier llm. »
Solution : créer le package jsf et y déplacer Bb (Refactor).

**Ce que j'ai appris :** J'ai compris que le `package` correspond au chemin du fichier sous
`src/main/java`. Dans mon projet, `Bb.java` devait être dans
`ma/emsi/akailiyoussra/tp2webakailiyoussra/jsf`. J'ai utilisé Refactor pour déplacer la classe
afin qu'IntelliJ mette aussi à jour sa déclaration `package` et les imports dans les autres
classes qui l'utilisent.

---

## 4. Classe LlmClient

**Problème rencontré :** écrire la classe LlmClient (création du modèle, mémoire,
service IA avec AiServices, rôle système).

**Raison de l'utilisation de l'IA :** manque de temps. L'IA m'avait d'abord proposé
un squelette avec 5 lignes à compléter moi-même, mais j'ai demandé la version complète.

**Prompt utilisé :** « donner la version complete »

**Réponse de l'IA (extrait) :** code complet de LlmClient (@Dependent, Serializable),
avec en particulier :
- `this.chatMemory = MessageWindowChatMemory.withMaxMessages(20);`
- `AiServices.builder(Assistant.class).chatModel(model).chatMemory(chatMemory).build();`
- dans setSystemRole : `chatMemory.clear();` puis `chatMemory.add(SystemMessage.from(systemRole));`
- dans envoyerQuestion : `return assistant.chat(question);`

**Ce que j'ai appris :** J'ai compris que mon application envoie au LLM les messages de
`chatMemory` à chaque question. Pour lui transmettre la consigne de `systemRole`, j'ajoute son
texte à `chatMemory` comme message système. Au TP 2, c'est `chatMemory` qui garde l'historique.
J'utilise `chatMemory.clear()` avant d'ajouter le nouveau rôle, car sinon les anciens échanges
et l'ancien rôle pourraient encore être envoyés au LLM.

---

## 5. Méthode envoyer() du backing bean

**Problème rencontré :** adapter le backing bean du TP 0 pour utiliser LlmClient.

**Raison de l'utilisation de l'IA :** manque de temps.

**Prompt utilisé :** « fait » (après la création de LlmClient, pour passer à l'étape suivante).

**Réponse de l'IA (extrait) :** Bb.java complet. Changements par rapport au TP 0 :
injection de LlmClient à la place de GenerateurReponse ; au début de la conversation
(conversation vide), appel de llmClient.setSystemRole(roleSysteme) ; puis
reponse = llmClient.envoyerQuestion(question).

**Ce que j'ai appris :** J'ai compris que j'appelle `setSystemRole` seulement au début de la
conversation, car cette méthode vide `chatMemory` et effacerait les échanges précédents si je
l'appelais à chaque question. Quand je clique sur « Nouveau chat », `nouveauChat()` renvoie
`"index"`, ce qui ouvre une nouvelle vue avec une nouvelle instance de `Bb`. Comme `LlmClient`
est `@Dependent`, cette nouvelle instance de `Bb` reçoit son propre `LlmClient` avec une
mémoire vide.