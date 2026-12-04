package com.alibaba.druid.sql.dialect.mysql.ast;

/**
 * 列举 mysql 方言节点的 FullTextType 取值，包括 CHARFILTER、TOKENIZER、TOKENFILTER 等。
 *
 * @author lijun.cailj 2018/8/14
 */
public enum FullTextType {
    CHARFILTER,
    TOKENIZER,
    TOKENFILTER,
    ANALYZER,
    DICTIONARY
}
