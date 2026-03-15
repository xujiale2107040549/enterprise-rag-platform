# Development Roadmap

## Phase 1: 项目骨架 (Week 1-2) ✅

### 已完成
- [x] 项目结构设计
- [x] Java Spring Boot 网关搭建
- [x] Python FastAPI 服务框架
- [x] Docker Compose 配置
- [x] CI/CD 流水线

## Phase 2: 检索服务 (Week 3-4)

### Java 网关
- [ ] 完善 QueryOrchestrator 服务编排
- [ ] 实现 Feign Client 调用逻辑
- [ ] 添加 Resilience4j 熔断降级

### Python 检索服务
- [ ] Qdrant 向量检索实现
- [ ] Meilisearch BM25 检索实现
- [ ] 混合检索 RRF 融合

## Phase 3: 重排服务 (Week 5)

### Python 重排服务
- [ ] BGE-Reranker 模型加载
- [ ] 批量重排优化
- [ ] GPU 推理加速

## Phase 4: GraphRAG 服务 (Week 6-7)

### Python GraphRAG 服务
- [ ] LLM 实体抽取
- [ ] Neo4j 图谱存储
- [ ] 图遍历增强检索

## Phase 5: 评测系统 (Week 8)

### 评测模块
- [ ] 检索指标实现
- [ ] 生成指标实现
- [ ] 自动化评测流水线

## Phase 6: 前端 & 部署 (Week 9-10)

### 前端
- [ ] React/Vue 管理界面
- [ ] 问答演示界面
- [ ] 监控面板

### 部署
- [ ] Kubernetes 配置
- [ ] 监控告警
- [ ] 文档完善

---

## 技术亮点

### Java 部分
- Spring Boot 3.2 微服务架构
- OpenFeign 服务调用
- Resilience4j 熔断限流
- Spring Data JPA

### Python 部分
- FastAPI 异步服务
- BGE-M3 多语言嵌入
- BGE-Reranker 重排
- NetworkX/Neo4j 知识图谱

### 架构特点
- Java + Python 混合架构
- 微服务独立部署
- 完整的 CI/CD 流水线
- 可扩展的服务设计
