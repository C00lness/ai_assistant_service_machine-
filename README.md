AI Assistant Service (RAG + Tool Calling Agent)

Микросервис автономной ИИ-диагностики промышленного листогибочного оборудования (edge-узел, on-premise без доступа к облачным API).

Возможности

• RAG по технической документации: семантический чанкинг регламентов станка, генерация эмбеддингов (nomic-embed-text) и векторный поиск в PostgreSQL (pgvector, HNSW-индекс) через QuestionAnswerAdvisor.
• AI-агент (@Tool / Tool Calling): модель самостоятельно запрашивает контекст из соседнего микросервиса program-service (getActivePrograms, getProgramById), сопоставляет марку и толщину металла с допустимыми лимитами из документации и выносит вердикт.
• Structured Output: гарантированный маппинг ответа локальной LLM (qwen2.5:7b в Ollama) в строго типизированный Java record (DiagnosisResponse).
• HighLoad-ready: поддержка Java 21 Virtual Threads для неблокирующего ожидания I/O-операций при обращении к LLM и БД.

Технологический стек

• Java 21 (Virtual Threads), Spring Boot 3.4
• Spring AI 1.0.0 (Ollama, PgVector, QuestionAnswerAdvisor, @Tool)
• PostgreSQL 16 + pgvector
• Ollama (qwen2.5:7b, nomic-embed-text)
• Docker Compose, Maven

Быстрый старт (локально)

1. Поднять PostgreSQL (pgvector) и Ollama:bash
   docker-compose up -d
   docker exec -it ai_ollama ollama pull qwen2.5:7b
   docker exec -it ai_ollama ollama pull nomic-embed-text
   Используйте код с осторожностью.
2. Запустить Spring Boot приложение (порт 8083):bash
   mvn spring-boot:run
   Используйте код с осторожностью.
3. Отправить запрос на диагностику:bash
   curl -X POST "http://localhost:8083/api/ai/diagnose" \
   -H "Content-Type: application/json" \
   -d '{"errorCode": "E-101", "symptoms": "пресс остановился при гибке"}'
   Используйте код с осторожностью.

Roadmap

• [x] Локальный инференс на Ollama + векторное хранилище pgvector

• [x] Семантический чанкинг и RAG-поиск по регламенту станка

• [x] Tool Calling (@Tool) для анализа параметров активной программы гибки

• [x] Интеграция с api-gateway, проверка JWT через Keycloak и отправка событий аудита в Apache Kafka

• [x] Тесты на Testcontainers
