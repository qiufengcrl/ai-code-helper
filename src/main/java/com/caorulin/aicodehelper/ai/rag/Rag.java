package com.caorulin.aicodehelper.ai.rag;

import com.caorulin.aicodehelper.service.SystemConfigService;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 加载 RAG
 * 注意：RAG 功能现在由前端动态控制是否启用
 */
@Slf4j
@Configuration
public class Rag {

    @Autowired(required = false)
    private EmbeddingModel qwenEmbeddingModel;

    @Resource
    private EmbeddingStore<TextSegment> embeddingStore;

    @Resource
    private SystemConfigService systemConfigService;

    @Bean
    public ContentRetriever contentRetriever() {
        // 检查嵌入模型是否可用
        if (qwenEmbeddingModel == null) {
            log.error("嵌入模型未配置，无法启用 RAG");
            return null;
        }

        // 从数据库获取配置
        int maxSegmentSize = Integer.parseInt(systemConfigService.getConfigValue("rag.max-segment-size", "1000"));
        int segmentOverlap = Integer.parseInt(systemConfigService.getConfigValue("rag.segment-overlap", "200"));
        int maxResults = Integer.parseInt(systemConfigService.getConfigValue("rag.max-results", "5"));
        double minScore = Double.parseDouble(systemConfigService.getConfigValue("rag.min-score", "0.75"));
        String docsPath = systemConfigService.getConfigValue("rag.docs-path", "src/main/resources/docs");

        // ------ RAG ------
        // 1. 加载文档
        List<Document> documents = FileSystemDocumentLoader.loadDocuments(docsPath);
        log.info("加载文档数量：{}", documents.size());

        // 2. 检查是否已经处理过（通过搜索一个简单的查询来判断）
        if (isEmbeddingStoreNotEmpty()) {
            log.info("向量存储中已有数据，跳过文档加载和向量化过程");
        } else {
            log.info("向量存储为空，开始加载和向量化文档...");
            loadAndProcessDocuments(documents, maxSegmentSize, segmentOverlap);
        }

        // 3. 自定义内容查询器
        ContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(qwenEmbeddingModel)
                .maxResults(maxResults) // 最多 5 个检索结果
                .minScore(minScore) // 过滤掉分数小于 0.75 的结果
                .build();

        return contentRetriever;
    }

    /**
     * 检查向量存储是否已经有数据
     */
    private boolean isEmbeddingStoreNotEmpty() {
        try {
            // 尝试搜索一个简单的查询
            EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                    .queryEmbedding(qwenEmbeddingModel.embed("test").content())
                    .maxResults(1)
                    .build();
            EmbeddingSearchResult<TextSegment> result = embeddingStore.search(searchRequest);
            return result != null && result.matches() != null && !result.matches().isEmpty();
        } catch (Exception e) {
            log.debug("检查向量存储状态时出错：{}", e.getMessage());
            return false;
        }
    }

    /**
     * 加载和处理文档
     */
    private void loadAndProcessDocuments(List<Document> documents, int maxSegmentSize, int segmentOverlap) {
        // 文档切割：将每个文档按每段进行分割，最大 1000 字符，每次重叠最多 200 个字符
        DocumentByParagraphSplitter paragraphSplitter = new DocumentByParagraphSplitter(
                maxSegmentSize,
                segmentOverlap
        );

        // 自定义文档加载器
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(paragraphSplitter)
                // 为了提高搜索质量，为每个 TextSegment 添加文档名称
                .textSegmentTransformer(textSegment -> TextSegment.from(
                        textSegment.metadata().getString("file_name") + "\n" + textSegment.text(),
                        textSegment.metadata()
                ))
                // 使用指定的向量模型
                .embeddingModel(qwenEmbeddingModel)
                .embeddingStore(embeddingStore)
                .build();

        // 加载文档
        ingestor.ingest(documents);
        log.info("RAG 文档加载完成");
    }
}
