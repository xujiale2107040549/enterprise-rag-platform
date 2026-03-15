"""
检索服务 - 混合检索 (BM25 + 向量)

端口: 8001
"""

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from typing import List, Dict, Optional
import time

app = FastAPI(
    title="Retrieval Service",
    description="混合检索服务：BM25 + 向量检索",
    version="1.0.0"
)


# 请求/响应模型
class RetrievalRequest(BaseModel):
    query: str
    top_k: int = 10
    method: str = "hybrid"  # "bm25", "vector", "hybrid"
    filters: Optional[Dict] = None


class RetrievedDocument(BaseModel):
    id: str
    content: str
    bm25_score: float = 0.0
    vector_score: float = 0.0
    combined_score: float = 0.0
    metadata: Optional[Dict] = None


class RetrievalResponse(BaseModel):
    documents: List[RetrievedDocument]
    retrieval_time_ms: float
    retrieval_method: str


# 检索器类
class HybridRetriever:
    """混合检索器"""
    
    def __init__(self):
        # TODO: 初始化 Qdrant 和 Meilisearch 客户端
        pass
    
    async def bm25_search(self, query: str, top_k: int) -> List[RetrievedDocument]:
        """BM25 全文检索"""
        # TODO: 实现 Meilisearch 检索
        return []
    
    async def vector_search(self, query: str, top_k: int) -> List[RetrievedDocument]:
        """向量检索"""
        # TODO: 实现 Qdrant 检索
        return []
    
    async def hybrid_search(self, query: str, top_k: int) -> List[RetrievedDocument]:
        """混合检索 (RRF 融合)"""
        # 并行执行两种检索
        import asyncio
        bm25_results, vector_results = await asyncio.gather(
            self.bm25_search(query, top_k * 2),
            self.vector_search(query, top_k * 2)
        )
        
        # RRF 融合
        return self._rrf_fusion(bm25_results, vector_results, top_k)
    
    def _rrf_fusion(
        self,
        bm25_results: List[RetrievedDocument],
        vector_results: List[RetrievedDocument],
        top_k: int,
        k: int = 60
    ) -> List[RetrievedDocument]:
        """倒数排名融合"""
        scores = {}
        doc_info = {}
        
        # BM25 分数
        for rank, doc in enumerate(bm25_results, 1):
            scores[doc.id] = scores.get(doc.id, 0) + 1 / (k + rank)
            doc_info[doc.id] = doc
        
        # 向量分数
        for rank, doc in enumerate(vector_results, 1):
            scores[doc.id] = scores.get(doc.id, 0) + 1 / (k + rank)
            if doc.id not in doc_info:
                doc_info[doc.id] = doc
        
        # 排序
        sorted_ids = sorted(scores.items(), key=lambda x: x[1], reverse=True)[:top_k]
        
        results = []
        for doc_id, score in sorted_ids:
            doc = doc_info[doc_id]
            doc.combined_score = score
            results.append(doc)
        
        return results


retriever = HybridRetriever()


# API 端点
@app.get("/health")
async def health():
    """健康检查"""
    return {"status": "healthy", "service": "retrieval"}


@app.post("/api/v1/retrieve", response_model=RetrievalResponse)
async def retrieve(request: RetrievalRequest):
    """
    检索接口
    
    - method: "bm25" | "vector" | "hybrid"
    """
    start_time = time.time()
    
    if request.method == "bm25":
        documents = await retriever.bm25_search(request.query, request.top_k)
    elif request.method == "vector":
        documents = await retriever.vector_search(request.query, request.top_k)
    else:
        documents = await retriever.hybrid_search(request.query, request.top_k)
    
    elapsed_ms = (time.time() - start_time) * 1000
    
    return RetrievalResponse(
        documents=documents,
        retrieval_time_ms=elapsed_ms,
        retrieval_method=request.method
    )


@app.post("/api/v1/index")
async def index_documents(documents: List[Dict]):
    """索引文档"""
    # TODO: 实现文档索引
    return {"indexed": len(documents)}


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8001)
