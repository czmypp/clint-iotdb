package com.amc.common.iotdb.condition;

import com.amc.common.iotdb.enums.SqlKeyword;
import com.amc.common.iotdb.excetion.IotDbException;
import com.amc.common.iotdb.support.SFunction;
import com.amc.common.iotdb.support.StringPool;
import com.amc.common.iotdb.util.FunctionUtil;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@SuppressWarnings("unused")
public class QueryCondition<T> {

    /**
     * 开始
     */
    private Integer limit;

    /**
     * 结束
     */
    private Integer offset;

    /**
     * 查询
     */
    private StringBuilder query = new StringBuilder();

    /**
     * 分组
     */
    private StringBuilder groupBy = new StringBuilder();

    /**
     * 排序
     */
    private StringBuilder orderBy = new StringBuilder();


    /**
     * 排序
     */
    private StringBuilder select = new StringBuilder();


    public void addQueryValue(Object value) {
        if (value instanceof String) {
            query.append(StringPool.QUOTE).append(value).append(StringPool.QUOTE);
        }
        if (value instanceof Double || value instanceof Float || value instanceof Integer || value instanceof Long) {
            query.append(value);
        }
    }


    /**
     * 等于
     *
     * @param condition 是否有效
     * @param column    属性
     * @param value     值
     * @return QueryCondition
     */
    public QueryCondition<T> eq(boolean condition, SFunction<T, ?> column, Object value) {
        if (condition) {
            this.saveAdd();
            String columnName = FunctionUtil.fnToFieldName(column);
            query.append(StringPool.SPACE).append(columnName).append(StringPool.SPACE)
                    .append(SqlKeyword.EQ.getSqlSegment()).append(StringPool.SPACE);
            addQueryValue(value);
        }
        return this;
    }

    /**
     * 等于
     *
     * @param column 属性
     * @param value  值
     * @return QueryCondition
     */
    public QueryCondition<T> eq(SFunction<T, ?> column, Object value) {
        return this.eq(true, column, value);
    }


    /**
     * 不等于
     *
     * @param condition 是否有效
     * @param column    属性
     * @param value     值
     * @return QueryCondition
     */
    public QueryCondition<T> ne(boolean condition, SFunction<T, ?> column, Object value) {
        if (condition) {
            this.saveAdd();
            String columnName = FunctionUtil.fnToFieldName(column);
            query.append(StringPool.SPACE).append(columnName).append(StringPool.SPACE)
                    .append(SqlKeyword.NE.getSqlSegment()).append(StringPool.SPACE)
            ;
            addQueryValue(value);
        }
        return this;
    }

    /**
     * 不等于
     *
     * @param column 属性
     * @param value  值
     * @return QueryCondition
     */
    public QueryCondition<T> ne(SFunction<T, ?> column, Object value) {
        return this.ne(true, column, value);
    }

    /**
     * 大于
     *
     * @param condition 是否有效
     * @param column    属性
     * @param value     值
     * @return QueryCondition
     */
    public QueryCondition<T> gt(boolean condition, SFunction<T, ?> column, Object value) {
        if (condition) {
            this.saveAdd();
            String columnName = FunctionUtil.fnToFieldName(column);
            query.append(StringPool.SPACE).append(columnName).append(StringPool.SPACE)
                    .append(SqlKeyword.GT.getSqlSegment()).append(StringPool.SPACE);
            addQueryValue(value);
        }
        return this;
    }

    /**
     * 大于
     *
     * @param column 属性
     * @param value  值
     * @return QueryCondition
     */
    public QueryCondition<T> gt(SFunction<T, ?> column, Object value) {
        return this.gt(true, column, value);
    }

    /**
     * 大于等于
     *
     * @param condition 是否有效
     * @param column    属性
     * @param value     值
     * @return QueryCondition
     */
    public QueryCondition<T> ge(boolean condition, SFunction<T, ?> column, Object value) {
        if (condition) {
            this.saveAdd();
            String columnName = FunctionUtil.fnToFieldName(column);
            query.append(StringPool.SPACE).append(columnName).append(StringPool.SPACE)
                    .append(SqlKeyword.GE.getSqlSegment()).append(StringPool.SPACE)
            ;
            addQueryValue(value);
        }
        return this;
    }

    /**
     * 大于等于
     *
     * @param column 属性
     * @param value  值
     * @return QueryCondition
     */
    public QueryCondition<T> ge(SFunction<T, ?> column, Object value) {
        return this.ge(true, column, value);
    }

    /**
     * 小于
     *
     * @param condition 是否有效
     * @param column    属性
     * @param value     值
     * @return QueryCondition
     */
    public QueryCondition<T> lt(boolean condition, SFunction<T, ?> column, Object value) {
        if (condition) {
            this.saveAdd();
            String columnName = FunctionUtil.fnToFieldName(column);
            query.append(StringPool.SPACE).append(columnName).append(StringPool.SPACE)
                    .append(SqlKeyword.LT.getSqlSegment()).append(StringPool.SPACE)
            ;
            addQueryValue(value);
        }
        return this;
    }

    /**
     * 小于
     *
     * @param column 属性
     * @param value  值
     * @return QueryCondition
     */
    public QueryCondition<T> lt(SFunction<T, ?> column, Object value) {
        return this.lt(true, column, value);
    }

    /**
     * 小于等于
     *
     * @param condition 是否有效
     * @param column    属性
     * @param value     值
     * @return QueryCondition
     */
    public QueryCondition<T> le(boolean condition, SFunction<T, ?> column, Object value) {
        if (condition) {
            this.saveAdd();
            String columnName = FunctionUtil.fnToFieldName(column);
            query.append(StringPool.SPACE).append(columnName).append(StringPool.SPACE)
                    .append(SqlKeyword.LE.getSqlSegment()).append(StringPool.SPACE)
            ;
            addQueryValue(value);
        }
        return this;
    }

    /**
     * 小于等于
     *
     * @param column 属性
     * @param value  值
     * @return QueryCondition
     */
    public QueryCondition<T> le(SFunction<T, ?> column, Object value) {
        return this.le(true, column, value);
    }

    /**
     * 包含
     *
     * @param condition 是否有效
     * @param column    属性
     * @param values    值
     * @return QueryCondition
     */
    public QueryCondition<T> in(boolean condition, SFunction<T, ?> column, Object... values) {
        if (condition) {
            this.saveAdd();
            String columnName = FunctionUtil.fnToFieldName(column);
            query.append(StringPool.SPACE).append(columnName).append(StringPool.SPACE)
                    .append(SqlKeyword.IN.getSqlSegment()).append(StringPool.LEFT_BRACKET);
            for (Object value : values) {
                addQueryValue(value);
                query.append(StringPool.COMMA);
            }
            query.deleteCharAt(query.length() - 1);
            query.append(StringPool.RIGHT_BRACKET);
        }
        return this;
    }

    /**
     * 包含
     *
     * @param column 属性
     * @param values 值
     * @return QueryCondition
     */
    public QueryCondition<T> in(SFunction<T, ?> column, Object... values) {
        return this.in(true, column, values);
    }

    /**
     * 不包含
     *
     * @param condition 是否有效
     * @param column    属性
     * @param values    值
     * @return QueryCondition
     */
    public QueryCondition<T> notIn(boolean condition, SFunction<T, ?> column, Object... values) {
        if (condition) {
            this.saveAdd();
            String columnName = FunctionUtil.fnToFieldName(column);
            query.append(StringPool.SPACE).append(columnName).append(StringPool.SPACE)
                    .append(SqlKeyword.NOT_IN.getSqlSegment())
                    .append(StringPool.LEFT_BRACKET);
            for (Object value : values) {
                addQueryValue(value);
                query.append(StringPool.COMMA);
            }
            query.deleteCharAt(query.length() - 1);
            query.append(StringPool.RIGHT_BRACKET);
        }
        return this;
    }

    /**
     * 不包含
     *
     * @param column 属性
     * @param values 值
     * @return QueryCondition
     */
    public QueryCondition<T> notIn(SFunction<T, ?> column, Object... values) {
        return this.notIn(true, column, values);
    }


    /**
     * 全匹配
     *
     * @param condition 是否有效
     * @param column    属性
     * @param value     值
     * @return QueryCondition
     */
    public QueryCondition<T> like(boolean condition, SFunction<T, ?> column, String value) {
        if (condition) {
            this.saveAdd();
            String columnName = FunctionUtil.fnToFieldName(column);
            query.append(StringPool.SPACE).append(columnName).append(StringPool.SPACE)
                    .append(SqlKeyword.LIKE.getSqlSegment())
                    .append(StringPool.SPACE)
                    .append(StringPool.LEFT_BRACKET)
                    .append(StringPool.SINGLE_QUOTE).append(StringPool.PERCENT).append(StringPool.SINGLE_QUOTE)
                    .append(StringPool.COMMA)
                    .append(StringPool.QUOTE).append(value).append(StringPool.QUOTE).append(StringPool.COMMA)
                    .append(StringPool.SINGLE_QUOTE).append(StringPool.PERCENT).append(StringPool.SINGLE_QUOTE)
                    .append(StringPool.RIGHT_BRACKET);
        }
        return this;
    }

    /**
     * 全匹配
     *
     * @param column 属性
     * @param value  值
     * @return QueryCondition
     */
    public QueryCondition<T> like(SFunction<T, ?> column, String value) {
        return this.like(true, column, value);
    }

    /**
     * 左匹配
     *
     * @param condition 是否有效
     * @param column    属性
     * @param value     值
     * @return QueryCondition
     */
    public QueryCondition<T> likeLeft(boolean condition, SFunction<T, ?> column, String value) {
        if (condition) {
            this.saveAdd();
            String columnName = FunctionUtil.fnToFieldName(column);
            query.append(StringPool.SPACE).append(columnName).append(SqlKeyword.LIKE.getSqlSegment())
                    .append(StringPool.SPACE).append(StringPool.LEFT_BRACKET)
                    .append(StringPool.SINGLE_QUOTE).append(StringPool.PERCENT)
                    .append(StringPool.SINGLE_QUOTE).append(StringPool.COMMA)
                    .append(StringPool.QUOTE).append(value).append(StringPool.QUOTE)
                    .append(StringPool.RIGHT_BRACKET);
        }
        return this;
    }

    /**
     * 左匹配
     *
     * @param column 属性
     * @param value  值
     * @return QueryCondition
     */
    public QueryCondition<T> likeLeft(SFunction<T, ?> column, String value) {
        return this.likeLeft(true, column, value);
    }

    /**
     * 右匹配
     *
     * @param condition 是否有效
     * @param column    属性
     * @param value     值
     * @return QueryCondition
     */
    public QueryCondition<T> likeRight(boolean condition, SFunction<T, ?> column, String value) {
        if (condition) {
            this.saveAdd();
            String columnName = FunctionUtil.fnToFieldName(column);
            query.append(StringPool.SPACE).append(columnName).append(SqlKeyword.LIKE.getSqlSegment())
                    .append(StringPool.SPACE).append(StringPool.LEFT_BRACKET)
                    .append(StringPool.QUOTE).append(value).append(StringPool.QUOTE)
                    .append(StringPool.COMMA)
                    .append(StringPool.SINGLE_QUOTE).append(StringPool.PERCENT)
                    .append(StringPool.SINGLE_QUOTE).append(StringPool.RIGHT_BRACKET);
        }
        return this;
    }

    /**
     * 右匹配
     *
     * @param column 属性
     * @param value  值
     * @return QueryCondition
     */
    public QueryCondition<T> likeRight(SFunction<T, ?> column, String value) {
        return this.likeRight(true, column, value);
    }


    public void saveAdd() {
        if (query.length() > 0) {
            query.append(StringPool.SPACE).append(SqlKeyword.AND.getSqlSegment()).append(StringPool.SPACE);
        }
    }

    /**
     * 排序
     *
     * @param asc     是否升序
     * @param columns 属性列
     * @return QueryCondition
     */
    @SuppressWarnings("All")
    public final QueryCondition<T> orderBy(boolean asc, String... columns) {
        if (columns.length == 0) {
            throw new IotDbException("请至少选择一个排序属性");
        } else {
            orderBy.append(StringPool.SPACE).append(SqlKeyword.ORDER_BY.getSqlSegment());
        }
        SqlKeyword orderByStr = SqlKeyword.ASC;
        if (!asc) {
            orderByStr = SqlKeyword.DESC;
        }
        for (String column : columns) {
            orderBy.append(StringPool.SPACE).append(column).append(StringPool.SPACE)
                    .append(orderByStr.getSqlSegment())
                    .append(StringPool.COMMA);
        }
        orderBy.deleteCharAt(orderBy.length() - 1);
        return this;
    }

    /**
     * 排序
     *
     * @param asc     是否升序
     * @param columns 属性列
     * @return QueryCondition
     */
    @SafeVarargs
    @SuppressWarnings("All")
    public final QueryCondition<T> orderBy(boolean asc, SFunction<T, ?>... columns) {
        if (columns.length == 0) {
            throw new IotDbException("请至少选择一个排序属性");
        } else {
            orderBy.append(StringPool.SPACE).append(SqlKeyword.ORDER_BY.getSqlSegment());
        }
        SqlKeyword orderByStr = SqlKeyword.ASC;
        if (!asc) {
            orderByStr = SqlKeyword.DESC;
        }
        for (SFunction column : columns) {
            String columnName = FunctionUtil.fnToFieldName(column);
            orderBy.append(StringPool.SPACE).append(columnName).append(StringPool.SPACE)
                    .append(orderByStr.getSqlSegment())
                    .append(StringPool.COMMA);
        }
        orderBy.deleteCharAt(orderBy.length() - 1);
        return this;
    }

    /**
     * 正序排序
     *
     * @param columns 属性列
     * @return QueryCondition
     */
    @SafeVarargs
    public final QueryCondition<T> orderByAsc(SFunction<T, ?>... columns) {
        return this.orderBy(true, columns);
    }

    /**
     * 倒叙排序
     *
     * @param columns 属性列
     * @return QueryCondition
     */
    @SafeVarargs
    public final QueryCondition<T> orderByDesc(SFunction<T, ?>... columns) {
        return this.orderBy(false, columns);
    }


    /**
     * 分组
     *
     * @param column 属性列
     * @return QueryCondition
     */
    public QueryCondition<T> groupBy(SFunction<T, ?> column) {
        String columnName = FunctionUtil.fnToFieldName(column);
        groupBy.append(StringPool.SPACE).append(SqlKeyword.ORDER_BY.getSqlSegment())
                .append(StringPool.SPACE).append(columnName);
        return this;
    }

    /**
     * 查询的列
     *
     * @param columns 列函数
     * @return QueryCondition
     */
    @SafeVarargs
    public final QueryCondition<T> select(SFunction<T, ?>... columns) {
        if (columns.length > 0) {
            for (SFunction<T, ?> column : columns) {
                String columnName = FunctionUtil.fnToFieldName(column);
                select.append(columnName).append(StringPool.COMMA);
            }
            select.deleteCharAt(select.length() - 1);
        }
        return this;
    }
}
