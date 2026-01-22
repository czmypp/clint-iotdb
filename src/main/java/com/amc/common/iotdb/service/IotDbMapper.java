package com.amc.common.iotdb.service;

import com.amc.common.iotdb.condition.QueryCondition;
import com.amc.common.iotdb.vo.IoPage;
import com.amc.common.iotdb.vo.Page;

import java.util.List;


@SuppressWarnings("ALL")
public interface IotDbMapper<T> {

    /**
     * 创建数据库
     *
     * @param dbName 数据库名称
     * @return boolean
     */
    boolean createDataBase(String dbName);

    /**
     * 创建表和字段
     *
     * @param tableName 表名
     * @param clazz     反射对象
     * @return boolean
     */
    boolean createTableAndColumns(String tableName, List<String> columns
            , Class<T> clazz);

    /**
     * 单个新增
     *
     * @param o 对象
     * @return boolean
     */
    boolean save(String tableName, T o);

    /**
     * 批量新增
     *
     * @param list 对象集
     * @return boolean
     */
    boolean saveBatch(String tableName, List<T> list);

    /**
     * 计数
     *
     * @param tableName 表名称
     * @param condition 条件
     */
    Integer count(String tableName, QueryCondition condition);

    /**
     * 删除
     *
     * @param tableName 表名称
     * @param condition 条件
     * @return boolean
     */
    boolean delete(String tableName, QueryCondition condition);

    /**
     * 计数
     *
     * @param tableName 表名
     */
    Integer count(String tableName);


    /**
     * 列表查询
     *
     * @param tableName 表名称
     * @param condition 条件
     */
    List<T> list(String tableName, Class<T> clazz, QueryCondition condition);

    /**
     * 列表查询
     *
     * @param tableName 表名称
     */
    List<T> list(String tableName, Class<T> clazz);


    /**
     * 分页查询
     *
     * @param tableName 表名
     * @param columns   属性
     * @param page      分页参数
     * @param clazz     反射对象
     * @param condition 条件
     * @return IoPage
     */
    IoPage<T> page(Page page, List<String> columns, String tableName
            , Class<T> clazz, QueryCondition condition);

    /**
     * 分页查询
     *
     * @param tableName 表名
     * @param page      分页参数
     * @param clazz     反射对象
     * @param condition 条件
     * @return IoPage
     */
    IoPage<T> page(Page page, String tableName
            , Class<T> clazz, QueryCondition condition);

    /**
     * 分页查询
     *
     * @param tableName 表名
     * @param page      分页参数
     * @param clazz     反射对象
     * @return IoPage
     */
    IoPage<T> page(Page page, String tableName, Class<T> clazz);

    /**
     * 检查表是否存在
     *
     * @param tableName 表名称
     * @return boolean
     */
    boolean checkTableExit(String tableName);

    /**
     * 检查属性是否存在
     *
     * @param tableName 表名称
     * @return boolean
     */
    boolean checkColumnExit(String tableName, String columnName);
}
