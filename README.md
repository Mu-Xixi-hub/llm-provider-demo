# 多 LLM Provider Registry 可运行示例

这是一个 Spring Boot 3.3.5 + Java 17 项目，实现：

- 多 Provider 的增删改查与默认 Provider 切换
- 默认、Plain、Voice 三种隔离的客户端配方
- ChatClient/EmbeddingClient 的 `ConcurrentHashMap` 缓存与热刷新
- DB 优先、`application.yml` 首次启动播种
- Embedding 模型防呆与 `/v1` 路径兼容
- H2 内存数据库和无需 API Key 的 `mock` Provider

API Key 暂时明文保存在 H2，仅在查询接口中返回 `******`；生产使用前应补充加密。

## 启动

要求：JDK 17、Maven 3.9+。

```bash
mvn spring-boot:run
```

运行测试：

```bash
mvn test
```

## 最快接口测试

```bash
curl http://localhost:8080/api/llm/providers

curl -X POST http://localhost:8080/api/llm/chat \
  -H "Content-Type: application/json" \
  -d '{"providerId":"mock","recipe":"plain","message":"你好"}'

curl -X POST http://localhost:8080/api/llm/embed \
  -H "Content-Type: application/json" \
  -d '{"providerId":"mock","text":"Spring AI"}'

curl http://localhost:8080/api/llm/cache

curl -X POST http://localhost:8080/api/llm/reload
```

H2 控制台：http://localhost:8080/h2-console

- JDBC URL：`jdbc:h2:mem:llm_demo`
- 用户名：`sa`
- 密码：留空

## 接入真实模型

先通过 `POST /api/llm/providers` 新增并启用 Provider。例如 DeepSeek：

```json
{
  "id": "deepseek",
  "displayName": "DeepSeek",
  "baseUrl": "https://api.deepseek.com",
  "apiKey": "你的Key",
  "model": "deepseek-chat",
  "embeddingModel": null,
  "embeddingDimensions": null,
  "supportsEmbedding": false,
  "temperature": 0.7,
  "enabled": true
}
```

随后调用 `/api/llm/chat`，把 `providerId` 改为 `deepseek`。
