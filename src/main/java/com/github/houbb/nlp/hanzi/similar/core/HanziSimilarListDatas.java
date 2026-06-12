package com.github.houbb.nlp.hanzi.similar.core;

import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilarListData;
import com.github.houbb.nlp.hanzi.similar.support.data.DbHanziSimilarListData;

/**
 * 汉字相似列表实现
 * @since 1.3.0
 */
public final class HanziSimilarListDatas {

    private HanziSimilarListDatas(){}

    /**
     * 默认策略
     * @return 实现
     * @since 1.3.0
     */
    public static IHanziSimilarListData defaults() {
        return new HanziSimilarListData();
    }

    /**
     * 数据库策略
     * @return 数据库实现的 Builder
     * @since 1.4.0
     */
    public static DbHanziSimilarListData.Builder db() {
        return DbHanziSimilarListData.newBuilder();
    }

}
