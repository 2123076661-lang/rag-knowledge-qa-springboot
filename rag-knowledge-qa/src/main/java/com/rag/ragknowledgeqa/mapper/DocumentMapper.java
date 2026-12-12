package com.rag.ragknowledgeqa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rag.ragknowledgeqa.entity.Document;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DocumentMapper extends BaseMapper<Document> {
}