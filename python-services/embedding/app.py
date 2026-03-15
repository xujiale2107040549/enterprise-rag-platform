"""
嵌入服务 - BGE-M3

端口: 8004
"""

from fastapi import FastAPI
from pydantic import BaseModel
from typing import List, Optional
import time
from sentence_transformers import SentenceTransformer

app = FastAPI(
    title="Embedding Service",
    description="文本嵌入服务：BGE-M3",
    version="1.0.0"
)


# 请求/响应模型
class EmbeddingRequest(BaseModel):
    texts: List[str]
    model: Optional[str] = "BAAI/bge-m3"


class EmbeddingResponse(BaseModel):
    embeddings: List[List[float]]
    model: str
    dimension: int
    embedding_time_ms: float


# 嵌入器类
class Embedder:
    """文本嵌入器"""
    
    def __init__(self, model_name: str = "BAAI/bge-m3"):
        self.model_name = model_name
        self.model = None
    
    def initialize(self):
        """初始化模型"""
        print(f"Loading embedding model {self.model_name}...")
        self.model = SentenceTransformer(self.model_name)
        print("Embedding model loaded successfully")
    
    def embed(self, texts: List[str]) -> List[List[float]]:
        """生成嵌入向量"""
        if self.model is None:
            self.initialize()
        
        embeddings = self.model.encode(texts, normalize_embeddings=True)
        return embeddings.tolist()


embedder = Embedder()


# API 端点
@app.get("/health")
async def health():
    """健康检查"""
    return {"status": "healthy", "service": "embedding"}


@app.post("/api/v1/embed/batch", response_model=EmbeddingResponse)
async def embed_batch(request: EmbeddingRequest):
    """批量生成嵌入向量"""
    start_time = time.time()
    
    embeddings = embedder.embed(request.texts)
    
    elapsed_ms = (time.time() - start_time) * 1000
    
    return EmbeddingResponse(
        embeddings=embeddings,
        model=request.model,
        dimension=len(embeddings[0]) if embeddings else 0,
        embedding_time_ms=elapsed_ms
    )


@app.post("/api/v1/embed")
async def embed_single(text: str):
    """单个文本嵌入"""
    embeddings = embedder.embed([text])
    return {"embedding": embeddings[0]}


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8004)
