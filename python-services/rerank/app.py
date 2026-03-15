"""
重排服务 - BGE-Reranker

端口: 8002
"""

from fastapi import FastAPI
from pydantic import BaseModel
from typing import List, Optional
import time
import torch
from transformers import AutoModelForSequenceClassification, AutoTokenizer

app = FastAPI(
    title="Rerank Service",
    description="重排服务：BGE-Reranker",
    version="1.0.0"
)


# 请求/响应模型
class Document(BaseModel):
    id: str
    content: str


class RerankRequest(BaseModel):
    query: str
    documents: List[Document]
    top_k: int = 10


class RerankedDocument(BaseModel):
    id: str
    content: str
    score: float
    rank: int


class RerankResponse(BaseModel):
    documents: List[RerankedDocument]
    rerank_time_ms: float


# 重排器类
class BGEReranker:
    """BGE Reranker"""
    
    def __init__(
        self,
        model_name: str = "BAAI/bge-reranker-v2-m3",
        device: str = None
    ):
        self.model_name = model_name
        self.device = device or ("cuda" if torch.cuda.is_available() else "cpu")
        self.model = None
        self.tokenizer = None
    
    def initialize(self):
        """初始化模型"""
        print(f"Loading model {self.model_name} on {self.device}...")
        self.tokenizer = AutoTokenizer.from_pretrained(self.model_name)
        self.model = AutoModelForSequenceClassification.from_pretrained(self.model_name)
        self.model.to(self.device)
        self.model.eval()
        print("Model loaded successfully")
    
    def rerank(
        self,
        query: str,
        documents: List[Document],
        top_k: int = 10
    ) -> List[RerankedDocument]:
        """重排文档"""
        if self.model is None:
            self.initialize()
        
        # 构建输入对
        pairs = [[query, doc.content] for doc in documents]
        
        # Tokenize
        inputs = self.tokenizer(
            pairs,
            padding=True,
            truncation=True,
            return_tensors="pt",
            max_length=512
        ).to(self.device)
        
        # 推理
        with torch.no_grad():
            scores = self.model(**inputs).logits.squeeze(-1)
            scores = scores.float().cpu().numpy()
        
        # 排序
        sorted_indices = scores.argsort()[::-1][:top_k]
        
        results = []
        for rank, idx in enumerate(sorted_indices, 1):
            doc = documents[idx]
            results.append(RerankedDocument(
                id=doc.id,
                content=doc.content,
                score=float(scores[idx]),
                rank=rank
            ))
        
        return results


reranker = BGEReranker()


# API 端点
@app.get("/health")
async def health():
    """健康检查"""
    return {"status": "healthy", "service": "rerank"}


@app.post("/api/v1/rerank", response_model=RerankResponse)
async def rerank(request: RerankRequest):
    """重排接口"""
    start_time = time.time()
    
    documents = reranker.rerank(
        request.query,
        request.documents,
        request.top_k
    )
    
    elapsed_ms = (time.time() - start_time) * 1000
    
    return RerankResponse(
        documents=documents,
        rerank_time_ms=elapsed_ms
    )


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8002)
