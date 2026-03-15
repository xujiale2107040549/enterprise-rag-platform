# API Documentation

## Gateway API (Java - Port 8080)

### Base URL
```
http://localhost:8080/api/v1
```

### 查询接口

#### POST /query
知识库问答

**Request:**
```json
{
    "query": "什么是混合检索？",
    "topK": 10,
    "useRerank": true,
    "useGraphRAG": false
}
```

**Response:**
```json
{
    "answer": "混合检索是...",
    "documents": [
        {
            "id": "doc001",
            "content": "...",
            "score": 0.95
        }
    ],
    "queryTimeMs": 150,
    "metadata": {
        "reranked": true,
        "graphEnhanced": false,
        "totalRetrieved": 10
    }
}
```

#### GET /query?q={query}&topK={k}
快速查询（简化接口）

---

### 文档管理

#### POST /documents/batch
批量索引文档

**Request:**
```json
[
    {
        "id": "doc001",
        "content": "文档内容...",
        "metadata": {"source": "product_manual"}
    }
]
```

#### GET /documents/{docId}
获取文档详情

#### DELETE /documents/{docId}
删除文档

#### GET /documents/stats
获取统计信息

---

## Python Services

### Retrieval Service (Port 8001)

#### POST /api/v1/retrieve
混合检索

#### POST /api/v1/index
索引文档

---

### Rerank Service (Port 8002)

#### POST /api/v1/rerank
文档重排

**Request:**
```json
{
    "query": "查询文本",
    "documents": [
        {"id": "doc001", "content": "..."}
    ],
    "topK": 10
}
```

---

### GraphRAG Service (Port 8003)

#### POST /api/v1/graph/enhance
图增强检索

#### POST /api/v1/graph/build
构建知识图谱

---

### Embedding Service (Port 8004)

#### POST /api/v1/embed/batch
批量生成嵌入向量

**Request:**
```json
{
    "texts": ["文本1", "文本2"],
    "model": "BAAI/bge-m3"
}
```

---

## 健康检查

所有服务都提供 `/health` 端点：

```bash
curl http://localhost:8080/api/v1/health
curl http://localhost:8001/health
curl http://localhost:8002/health
curl http://localhost:8003/health
curl http://localhost:8004/health
```
