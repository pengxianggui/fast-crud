package io.github.pengxianggui.crud.query;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import io.github.pengxianggui.crud.join.JoinWrapperUtil;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * fast-table distinct 查询支持。
 *
 * @author pengxg
 * @date 2026/12/9
 */
public final class DistinctQuerySupport {

    private DistinctQuerySupport() {
    }

    /**
     * distinct 查询只用于生成筛选选项，空值不能作为有效选项，因此在 SQL 层排除。
     * 使用 fast-crud 的条件解析能力，可正确处理 DTO 字段、join 表别名和数据库列映射。
     *
     * @param wrapper  查询 wrapper
     * @param query    查询条件
     * @param dtoClazz 查询结果 DTO
     */
    public static <T> void appendNonNullFilters(MPJLambdaWrapper<T> wrapper, Query query, Class<?> dtoClazz) {
        List<Cond> conditions = buildNonNullFilters(query);
        if (CollectionUtil.isNotEmpty(conditions)) {
            JoinWrapperUtil.addConditions(wrapper, conditions, dtoClazz);
        }
    }

    static List<Cond> buildNonNullFilters(Query query) {
        if (!query.isDistinct() || CollectionUtil.isEmpty(query.getCols())) {
            return Collections.emptyList();
        }
        return query.getCols().stream()
                .filter(StrUtil::isNotBlank)
                .map(col -> Cond.of(col, Opt.NNULL, null))
                .collect(Collectors.toList());
    }
}
