package com.rag.ragknowledgeqa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rag.ragknowledgeqa.entity.DocumentChunk;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DocumentChunkMapper extends BaseMapper<DocumentChunk> {
}