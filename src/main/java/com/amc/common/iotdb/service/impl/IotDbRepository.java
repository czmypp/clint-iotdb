package com.amc.common.iotdb.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.amc.common.iotdb.annotation.IotDbFieId;
import com.amc.common.iotdb.common.IoTDBRecord;
import com.amc.common.iotdb.condition.QueryCondition;
import com.amc.common.iotdb.config.IotDbProperties;
import com.amc.common.iotdb.constant.OperationConstant;
import com.amc.common.iotdb.constant.SqlConstant;
import com.amc.common.iotdb.enums.SqlKeyword;
import com.amc.common.iotdb.excetion.IotDbException;
import com.amc.common.iotdb.service.IotDbMapper;
import com.amc.common.iotdb.support.StringPool;
import com.amc.common.iotdb.vo.ColumnTypeVo;
import com.amc.common.iotdb.vo.IoPage;
import com.amc.common.iotdb.vo.Page;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.iotdb.isession.SessionDataSet;
import org.apache.iotdb.rpc.IoTDBConnectionException;
import org.apache.iotdb.rpc.StatementExecutionException;
import org.apache.iotdb.session.Session;
import org.apache.tsfile.enums.TSDataType;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class IotDbRepository<T> implements IotDbMapper<T> {

    @Resource
    private IotDbProperties iotDbProperties;

    private static Session session;


    public Session getSession() {
        try {
            if (session == null && iotDbProperties.getCondition()) {
                log.info("正在连接iotDb.......");
                if (iotDbProperties.getColonyEnable()) {
                    session = new Session(iotDbProperties.getNodeUrls()
                            , iotDbProperties.getUser()
                            , iotDbProperties.getPassword()
                            , iotDbProperties.getFetchSize());
                } else {
                    session = new Session(iotDbProperties.getIp()
                            , iotDbProperties.getPort()
                            , iotDbProperties.getUser()
                            , iotDbProperties.getPassword()
                            , iotDbProperties.getFetchSize());
                }
                session.open();
                // 设置时区
                session.setTimeZone("+08:00");
                log.info("连接iotDb成功.......");
            } else {
                return session;
            }
        } catch (Exception e) {
            log.error("连接iotDb失败.......");
        }
        return session;
    }


    @Override
    @SneakyThrows
    public boolean createDataBase(String dbName) {
        // CREATE DATABASE root.ln;
        String sql = "CREATE DATABASE " + dbName;
        SessionDataSet sessionDataSet;
        try {
            sessionDataSet = this.executeSql(sql);
            assert sessionDataSet != null;
            sessionDataSet.closeOperationHandle();
        } catch (Exception e) {
            return Boolean.FALSE;
        } finally {
            session.close();
        }
        return Boolean.TRUE;
    }

    public String getTableName(String tableName) {
        return iotDbProperties.getUser()
                + StringPool.DOT + iotDbProperties.getDatabase()
                + StringPool.DOT + tableName;
    }

    @Override
    public boolean createTableAndColumns(String tableName, List<String> columns, Class<T> clazz) {
        tableName = this.getTableName(tableName);
        ColumnTypeVo columnsAndType = this.getColumnsAndType(clazz);
        if (CollectionUtils.isEmpty(columns)) {
            columns = columnsAndType.getColumns();
        }
        if (!CollectionUtils.isEmpty(columns)) {
            for (String column : columns) {
                boolean check = checkColumnExit(tableName, column);
                if (check) {
                    continue;
                }
                String type = columnsAndType.getColumnTypeMap().get(column);
                String lastSql = getTypeAndEncoding(type);
                StringBuilder sql = new StringBuilder();
                sql.append("CREATE timeseries ").append(tableName).append(StringPool.DOT)
                        .append(column).append(StringPool.SPACE).append(lastSql)
                        .append(StringPool.SEMICOLON);
                try {
                    this.executeNonSql(sql.toString());
                } catch (Exception e) {
                    return Boolean.FALSE;
                }
            }

        }
        return Boolean.TRUE;
    }

    /**
     * 单个新增
     *
     * @param o 对象
     * @return boolean
     */
    @Override
    public boolean save(String tableName, T o) {
        tableName = this.getTableName(tableName);
        this.insertRecord(this.toRecord(tableName, o));
        return Boolean.TRUE;
    }

    /**
     * 批量新增
     *
     * @param list 对象集
     * @return boolean
     */
    @Override
    public boolean saveBatch(String tableName, List<T> list) {
        tableName = this.getTableName(tableName);
        List<IoTDBRecord> records = new ArrayList<>();
        String finalTableName = tableName;
        list.forEach(o -> records.add(this.toRecord(finalTableName, o)));
        if (ObjectUtils.isEmpty(iotDbProperties.getSaveSize())
                || iotDbProperties.getSaveSize() == 0) {
            iotDbProperties.setSaveSize(20000);
        }
        if (records.size() > iotDbProperties.getSaveSize()) {
            List<List<IoTDBRecord>> lists = splitList(records, iotDbProperties.getSaveSize());
            lists.forEach(this::insertRecords);
            return Boolean.TRUE;
        }
        this.insertRecords(records);
        return Boolean.TRUE;
    }

    /**
     * 计数
     *
     * @param tableName 表名称
     * @param condition 条件
     */
    @Override
    @SneakyThrows
    public Integer count(String tableName, QueryCondition condition) {
        tableName = this.getTableName(tableName);
        String sql = SqlConstant.SELECT + StringUtils.SPACE + SqlConstant.COUNT
                + StringUtils.SPACE + SqlConstant.FROM + StringUtils.SPACE + tableName;
        if (ObjectUtils.isNotEmpty(condition)) {
            String lastSql = getIoTdbCondition(condition, 0);
            sql += StringUtils.SPACE + lastSql;
        }
        try {
            SessionDataSet sessionDataSet = this.executeSql(sql);
            assert sessionDataSet != null;
            sessionDataSet.next();
            SessionDataSet.DataIterator dataIterator = sessionDataSet.iterator();
            return dataIterator.getInt(1);
        } catch (StatementExecutionException | IoTDBConnectionException e) {
            throw new IotDbException("查询条数异常：", e);
        } finally {
            session.close();
        }
    }

    /**
     * 删除
     *
     * @param tableName 表名称
     * @param condition 条件
     * @return boolean
     */
    @Override
    public boolean delete(String tableName, QueryCondition condition) {
        tableName = this.getTableName(tableName);
        String sql = SqlConstant.DELETE + StringUtils.SPACE + SqlConstant.FROM + StringUtils.SPACE + tableName;
        if (ObjectUtils.isNotEmpty(condition)) {
            String lastSql = getIoTdbCondition(condition, 0);
            sql += StringUtils.SPACE + lastSql;
        }
        try {
            this.executeNonSql(sql);
        } catch (Exception ignored) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * 计数
     *
     * @param tableName 表名
     */
    @Override
    public Integer count(String tableName) {
        return this.count(tableName, null);
    }


    /**
     * 列表查询
     *
     * @param tableName 表名称
     * @param condition 条件
     */
    @Override
    public List<T> list(String tableName, Class<T> clazz
            , QueryCondition condition) {
        tableName = this.getTableName(tableName);
        ColumnTypeVo columnsAndType = this.getColumnsAndType(clazz);
        Map<String, String> columnTypeMap = columnsAndType.getColumnTypeMap();
        String columnStr = condition.getSelect().toString();
        if (StringUtils.isBlank(columnStr)) {
            columnStr = StringPool.ASTERISK;
        }
        String sql = SqlConstant.SELECT + StringUtils.SPACE + columnStr
                + StringUtils.SPACE + SqlConstant.FROM + StringUtils.SPACE + tableName;
        if (ObjectUtils.isNotEmpty(condition)) {
            String lastSql = getIoTdbCondition(condition, 1);
            sql += StringUtils.SPACE + lastSql;
        }
        SessionDataSet sessionDataSet = this.executeSql(sql);
        List<T> list;
        List<String> columns = new ArrayList<>();
        if (StringUtils.isNotBlank(condition.getSelect().toString())) {
            columns = Arrays.asList(condition.getSelect().toString()
                    .split(StringPool.COMMA));
        }
        try {
            list = this.toObject(sessionDataSet, columns, tableName, columnTypeMap, clazz);
        } catch (Exception e) {
            throw new IotDbException("查询列表异常：", e);
        }
        return list;
    }

    /**
     * 列表查询
     *
     * @param tableName 表名称
     */
    @Override
    public List<T> list(String tableName, Class<T> clazz) {
        tableName = this.getTableName(tableName);
        return this.list(tableName, clazz, new QueryCondition());
    }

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
    @Override
    public IoPage<T> page(Page page, List<String> columns, String tableName
            , Class<T> clazz, QueryCondition condition) {
        tableName = this.getTableName(tableName);
        IoPage<T> ioPage = new IoPage<>();
        if (ObjectUtils.isEmpty(condition)) {
            condition = new QueryCondition();
        }
        int offset = (page.getPageNo() - 1) * page.getPageSize();
        // 总记录数
        int count = this.count(tableName, condition);
        condition.setLimit(page.getPageSize());
        condition.setOffset(offset);
        List<T> records = this.list(tableName, clazz, condition);
        ioPage.setRecords(records).setPageNo(page.getPageNo())
                .setTotalCount(count).setTotalPage(count / page.getPageSize())
                .setPageSize(page.getPageSize());
        return ioPage;
    }

    /**
     * 分页查询
     *
     * @param tableName 表名
     * @param page      分页参数
     * @param clazz     反射对象
     * @param condition 条件
     * @return IoPage
     */
    @Override
    public IoPage<T> page(Page page, String tableName
            , Class<T> clazz, QueryCondition condition) {
        tableName = this.getTableName(tableName);
        return this.page(page, null, tableName, clazz, condition);
    }

    /**
     * 分页查询
     *
     * @param tableName 表名
     * @param page      分页参数
     * @param clazz     反射对象
     * @return IoPage
     */
    @Override
    public IoPage<T> page(Page page, String tableName, Class<T> clazz) {
        tableName = this.getTableName(tableName);
        return this.page(page, null, tableName, clazz, null);
    }

    @Override
    public boolean checkTableExit(String tableName) {
        tableName = this.getTableName(tableName);
        return checkColumnExit(tableName, StringPool.ASTERISK);
    }

    @Override
    public boolean checkColumnExit(String tableName, String columnName) {
        String sql = "SHOW TIMESERIES" + StringPool.SPACE + tableName +
                StringPool.DOT + columnName + StringPool.SEMICOLON;
        try {
            SessionDataSet sessionDataSet = this.executeSql(sql);
            if (sessionDataSet == null) {
                return false;
            }
            if (sessionDataSet.next() != null) {
                return true;
            }
        } catch (StatementExecutionException | IoTDBConnectionException e) {
            throw new IotDbException(e);
        }
        return false;
    }

    /**
     * 批量插入
     *
     * @param records 类集合
     */
    private void insertRecords(List<IoTDBRecord> records) {
        session = getSession();
        if (ObjectUtils.isEmpty(session)) {
            return;
        }
        List<List<TSDataType>> strList = new ArrayList<>();
        records.forEach(record -> {
            List<TSDataType> types = new ArrayList<>();
            for (String str : record.getTypeList()) {
                types.add(convertTypeByEntity(str));
            }
            strList.add(types);
        });
        try {
            session.insertRecords(records.stream().map(IoTDBRecord::getDeviceId).collect(Collectors.toList())
                    , records.stream().map(IoTDBRecord::getTimestamp).collect(Collectors.toList())
                    , records.stream().map(IoTDBRecord::getMeasurementsList).collect(Collectors.toList())
                    , strList, records.stream().map(IoTDBRecord::getValuesList)
                            .collect(Collectors.toList()));
        } catch (Exception e) {
            log.error("IoTDB批量插入异常:{}", e.getMessage());
            throw new IotDbException("IoTDB批量插入异常:{}", e);
        }
    }

    public List<List<IoTDBRecord>> splitList(List<IoTDBRecord> originalList, int chunkSize) {
        List<List<IoTDBRecord>> result = new ArrayList<>();
        int size = originalList.size();
        for (int i = 0; i < size; i += chunkSize) {
            int end = Math.min(i + chunkSize, size);
            result.add(new ArrayList<>(originalList.subList(i, end)));
        }
        return result;
    }

    /**
     * 单个插入实体
     *
     * @param ioTDBRecord recordEntity
     */
    private void insertRecord(IoTDBRecord ioTDBRecord) {
        session = getSession();
        if (ObjectUtils.isEmpty(session)) {
            return;
        }
        try {
            List<TSDataType> strList = new ArrayList<>();
            for (String str : ioTDBRecord.getTypeList()) {
                strList.add(convertTypeByEntity(str));
            }
            session.insertRecord(ioTDBRecord.getDeviceId()
                    , ioTDBRecord.getTimestamp()
                    , ioTDBRecord.getMeasurementsList()
                    , strList, ioTDBRecord.getValuesList());
        } catch (Exception e) {
            log.error("IoTDB单个插入异常:{}", e.getMessage());
            throw new IotDbException("IoTDB单个插入异常:{}", e);
        }
    }

    /**
     * 执行sql
     *
     * @param sql sql
     * @return SessionDataSet
     */
    private SessionDataSet executeSql(String sql) {
        session = getSession();
        if (ObjectUtils.isEmpty(session)) {
            return null;
        }
        try {
            return session.executeQueryStatement(sql);
        } catch (Exception e) {
            log.error("sql 执行异常:error_msg: {}  sql:{}  session:{}", e.getMessage(), sql, JSON.toJSONString(session));
            throw new IotDbException("sql 执行异常:{}", e);
        }
    }

    /**
     * 执行sql
     *
     * @param sql sql
     */
    private void executeNonSql(String sql) {
        session = getSession();
        if (ObjectUtils.isEmpty(session)) {
            return;
        }
        try {
            session.executeNonQueryStatement(sql);
        } catch (Exception e) {
            throw new IotDbException("sql 执行异常:{}", e);
        }
    }

    /**
     * 实体数据类型转换
     *
     * @param type 属性类型
     * @return TSDataType
     */
    public static TSDataType convertTypeByEntity(String type) {
        if (type.toLowerCase().contains("string")) {
            return TSDataType.TEXT;
        }
        if (type.toLowerCase().contains("double")) {
            return TSDataType.DOUBLE;
        }
        if (type.toLowerCase().contains("float")) {
            return TSDataType.FLOAT;
        }
        if (type.toLowerCase().contains("integer")) {
            return TSDataType.INT32;
        }
        if (type.toLowerCase().contains("long")) {
            return TSDataType.INT64;
        }
        if (type.toLowerCase().contains("boolean")) {
            return TSDataType.BOOLEAN;
        }
        if (type.toLowerCase().contains("date")) {
            return TSDataType.INT64;
        }
        return null;
    }

    /**
     * 实体数据类型转换
     *
     * @param type 属性类型
     * @return TSDataType
     */
    public static String getTypeAndEncoding(String type) {
        String lastSql = StringUtils.EMPTY;
        if (type.toLowerCase().contains("string")) {
            lastSql = "TEXT encoding=PLAIN";
        }
        if (type.toLowerCase().contains("double")) {
            lastSql = "DOUBLE encoding=PLAIN";
        }
        if (type.toLowerCase().contains("float")) {
            lastSql = "FLOAT encoding=PLAIN";
        }
        if (type.toLowerCase().contains("integer")) {
            lastSql = "INT32 encoding=PLAIN";
        }
        if (type.toLowerCase().contains("long")) {
            lastSql = "INT64 encoding=PLAIN";
        }
        if (type.toLowerCase().contains("boolean")) {
            lastSql = "BOOLEAN encoding=PLAIN";
        }
        if (type.toLowerCase().contains("date")) {
            lastSql = "INT64 encoding=PLAIN";
        }
        return lastSql;

    }

    /**
     * 组装 操作sql
     *
     * @param operation 操作
     * @return String
     */
    @SuppressWarnings("ALL")
    public static String getOperation(String operation) {
        String ope = org.apache.commons.lang3.StringUtils.EMPTY;
        switch (operation) {
            case OperationConstant.EQ:
                ope = SqlKeyword.EQ.toString();
                break;
            case OperationConstant.NE:
                ope = SqlKeyword.NE.toString();
                break;
            case OperationConstant.LT:
                ope = SqlKeyword.LT.toString();
                break;
            case OperationConstant.LE:
                ope = SqlKeyword.LE.toString();
                break;
            case OperationConstant.GT:
                ope = SqlKeyword.GT.toString();
                break;
            case OperationConstant.GE:
                ope = SqlKeyword.GE.toString();
                break;
            case OperationConstant.LIKE:
                ope = SqlKeyword.LIKE.toString();
                break;
            case OperationConstant.NOT_LIKE:
                ope = SqlKeyword.NOT_LIKE.toString();
                break;
            case OperationConstant.IN:
                ope = SqlKeyword.IN.toString();
                break;
            case OperationConstant.NOT_IN:
                ope = SqlKeyword.NOT_IN.toString();
                break;
            default:
                break;
        }
        return ope;
    }


    /**
     * 数据转换
     *
     * @param sessionDataSet 返回结果
     * @param columns        属性集
     * @param tableName      表名称
     * @param columnTypeMap  属性类型集合
     * @param clazz          反射对象
     * @return List
     * @throws Exception 统一异常
     */
    public List<T> toObject(SessionDataSet sessionDataSet, List<String> columns, String tableName
            , Map<String, String> columnTypeMap, Class<T> clazz) throws Exception {
        if (CollectionUtils.isEmpty(columns)) {
            columns = getColumnsAndType(clazz).getColumns();
        }
        JSONArray jsonArray = new JSONArray();
        while (sessionDataSet.iterator().next()) {
            // 如果获取的数据量
            SessionDataSet.DataIterator dataIterator = sessionDataSet.iterator();
            JSONObject jsonObject = new JSONObject();
            for (String column : columns) {
                String type = columnTypeMap.get(column);
                if (type.contains("String") || type.contains("string")) {
                    String str = dataIterator.getString(tableName
                            + StringPool.DOT + column);
                    jsonObject.put(column, str);
                } else {
                    Object object = dataIterator.getObject(tableName
                            + StringPool.DOT + column);
                    jsonObject.put(column, object);
                }
            }
            jsonArray.add(jsonObject);
        }
        return JSONArray.parseArray(JSON.toJSONString(jsonArray), clazz);
    }

    /**
     * 组装条件
     *
     * @param condition 条件
     * @return String
     */
    public static String getIoTdbCondition(QueryCondition condition, Integer type) {
        StringBuilder sql = new StringBuilder();
        // where 条件
        if (condition.getQuery().length() > 0) {
            sql.append(SqlConstant.WHERE);
            sql.append(condition.getQuery());
        }
        if (type == 1) {
            // 分组
            if (condition.getGroupBy().length() > 0) {
                sql.append(condition.getGroupBy());
            }
            // 排序
            if (condition.getOrderBy().length() > 0) {
                sql.append(condition.getOrderBy());
            }
            // 分页
            if (ObjectUtils.isNotEmpty(condition.getLimit()) && ObjectUtils.isNotEmpty(condition.getOffset())) {
                sql.append(org.apache.commons.lang3.StringUtils.SPACE).append(SqlKeyword.LIMIT)
                        .append(org.apache.commons.lang3.StringUtils.SPACE).append(condition.getLimit())
                        .append(org.apache.commons.lang3.StringUtils.SPACE).append(SqlKeyword.OFFSET)
                        .append(StringUtils.SPACE).append(condition.getOffset());
            }
        }
        return sql.toString();
    }

    /**
     * 数据载入方法
     *
     * @return Record
     */
    public IoTDBRecord toRecord(String tableName, T object) {
        Class<?> aClass = object.getClass();
        IoTDBRecord ioTDBRecord = new IoTDBRecord();
        //当前时间
        ioTDBRecord.setDeviceId(tableName);
        List<String> measurements = new ArrayList<>();
        List<Object> records = new ArrayList<>();
        List<String> types = new ArrayList<>();
        Field[] declaredFields = aClass.getDeclaredFields();
        for (Field field : declaredFields) {
            IotDbFieId annotation = field.getAnnotation(IotDbFieId.class);
            if (annotation != null) {
                String name = annotation.value();
                if (!name.isEmpty()) {
                    measurements.add(name);
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(object);
                    if (name.equals("ts")) {
                        ioTDBRecord.setTimestamp((Long) value);
                    }
                    records.add(value);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
                types.add(field.getType().getName());
            }
        }
        if (measurements.isEmpty()) {
            throw new IotDbException("请在属性上添加 @IotDbFieId 注解");
        }
        return ioTDBRecord.setValuesList(records)
                .setMeasurementsList(measurements)
                .setTypeList(types);
    }


    /**
     * 反射获取属性对象信息
     *
     * @param clazz 反射类
     * @return ColumnTypeVo
     */
    public ColumnTypeVo getColumnsAndType(Class<T> clazz) {
        ColumnTypeVo columnTypeVo = new ColumnTypeVo();
        List<String> columns = new ArrayList<>();
        Map<String, String> columnTypeMap = new HashMap<>();
        Field[] declaredFields = clazz.getDeclaredFields();
        for (Field field : declaredFields) {
            IotDbFieId annotation = field.getAnnotation(IotDbFieId.class);
            if (annotation != null) {
                String column = annotation.value();
                if (!column.isEmpty()) {
                    columns.add(column);
                }
                columnTypeMap.put(column, field.getType().getName());
            }
        }
        return columnTypeVo.setColumns(columns).setColumnTypeMap(columnTypeMap);
    }


}
