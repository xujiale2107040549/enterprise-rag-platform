# Enterprise RAG Platform

> 企业级知识库问答系统：Java 网关 + Python AI 服务

## 架构设计

```
┌─────────────────────────────────────────────────────────────┐
│                      前端 (React/Vue)                        │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                  Java Spring Boot 网关层                      │
│  - API 路由、鉴权、限流                                        │
│  - 请求编排、结果聚合                                          │
│  - 文档管理、用户管理                                          │
└─────────────────────────────────────────────────────────────┘
                              │
          ┌───────────────────┼───────────────────┐
          ▼                   ▼                   ▼
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│  Python 服务 A   │  │  Python 服务 B   │  │  Python 服务 C   │
│    检索服务      │  │    重排服务      │  │   GraphRAG服务   │
│  - BM25+向量     │  │  - BGE-Reranker │  │  - 知识图谱      │
└─────────────────┘  └─────────────────┘  └─────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                      存储层                                   │
│  Qdrant (向量) │ Elasticsearch (全文) │ Neo4j (图谱)         │
└─────────────────────────────────────────────────────────────┘
```

## 技术栈

### Java 网关层
| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.2.x | 主框架 |
| Spring Cloud | 2023.x | 微服务支持 |
| Spring Security | 6.x | 鉴权 |
| Resilience4j | 3.x | 熔断限流 |
| OpenFeign | 4.x | 服务调用 |
| Redis | 7.x | 缓存 |

### Python AI 层
| 技术 | 版本 | 用途 |
|------|------|------|
| FastAPI | 0.109+ | 服务框架 |
| Qdrant Client | 1.7+ | 向量检索 |
| Sentence Transformers | 2.3+ | 嵌入模型 |
| FlagEmbedding | 1.2+ | BGE 系列模型 |
| NetworkX / Neo4j | - | 知识图谱 |

### 存储层
| 技术 | 用途 |
|------|------|
| Qdrant | 向量数据库 |
| Elasticsearch | 全文检索 |
| Neo4j | 知识图谱 |
| PostgreSQL | 业务数据 |
| Redis | 缓存 |

## 项目结构

```
enterprise-rag-platform/
├── java-gateway/                    # Java Spring Boot 网关
│   ├── src/main/java/
│   │   └── com/enterprise/rag/
│   │       ├── controller/          # REST API
│   │       ├── service/             # 业务逻辑
│   │       ├── client/              # Python 服务调用
│   │       ├── config/              # 配置
│   │       ├── entity/              # 实体
│   │       ├── dto/                 # 数据传输对象
│   │       └── exception/           # 异常处理
│   ├── pom.xml
│   └── Dockerfile
│
├── python-services/                 # Python AI 服务
│   ├── retrieval/                   # 检索服务 (8001)
│   ├── rerank/                      # 重排服务 (8002)
│   ├── graphrag/                    # GraphRAG 服务 (8003)
│   ├── embedding/                   # 嵌入服务 (8004)
│   └── evaluation/                  # 评测服务 (8005)
│
├── frontend/                        # 前端界面
├── docs/                            # 文档
├── scripts/                         # 工具脚本
├── docker-compose.yml               # 容器编排
└── README.md
```

## 快速开始

### 环境要求
- JDK 17+
- Python 3.10+
- Docker & Docker Compose

### 启动服务

```bash
# 克隆项目
git clone https://github.com/xujiale2107040549/enterprise-rag-platform.git
cd enterprise-rag-platform

# 启动所有服务
docker-compose up -d

# Java 网关: http://localhost:8080
# 检索服务: http://localhost:8001
# 重排服务: http://localhost:8002
# GraphRAG: http://localhost:8003
```

## API 文档

### 查询接口

```bash
POST /api/v1/query
Content-Type: application/json

{
    "query": "什么是混合检索？",
    "topK": 10,
    "useRerank": true,
    "useGraphRAG": false
}
```

### 索引文档

```bash
POST /api/v1/documents/batch
Content-Type: application/json

[
    {
        "id": "doc001",
        "content": "文档内容...",
        "metadata": {"source": "product_manual"}
    }
]
```

## 开发计划

- [x] 项目架构设计
- [ ] Java 网关层搭建
- [ ] Python 检索服务
- [ ] Python 重排服务
- [ ] Python GraphRAG 服务
- [ ] 前端界面
- [ ] Docker 部署
- [ ] CI/CD 流水线

## License

MIT License

## 作者

xujiale2107040549
