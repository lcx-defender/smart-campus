package com.lcx.campus.domain.query;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * 分页查询参数
 * </p>
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Data
@NoArgsConstructor
public class PageQuery {
    private static final long DEFAULT_PAGE_NO = 1L;
    private static final long DEFAULT_PAGE_SIZE = 10L;
    private static final long MAX_PAGE_SIZE = 1000L;
    private static final String CREATE_TIME_FIELD = "createTime";
    private static final String CREATE_TIME_COLUMN = "create_time";

    /**
     * 当前页码
     */
    @TableField(exist = false)
    @ExcelIgnore
    private Integer pageNo;
    /**
     * 查询条数/每页显示条数
     */
    @TableField(exist = false)
    @ExcelIgnore
    private Integer pageSize;
    /**
     * 排序规则, key为字段名, value为true/false, true表示升序, false表示降序
     */
    @TableField(exist = false)
    @ExcelIgnore
    private Map<String, Boolean> sort;

    public <T> Page<T> toMpPage() {
        Page<T> page = Page.of(resolvePageNo(), resolvePageSize());
        if (sort != null) {
            Map<String, String> allowedSortColumns = resolveAllowedSortColumns();
            sort.forEach((k, v) -> {
                String column = allowedSortColumns.get(k);
                if (column != null) {
                    page.addOrder(v ? OrderItem.asc(column) : OrderItem.desc(column));
                }
            });
        } else {
            Class<?> clazz = this.getClass();
            boolean hasCreateTime = false;
            while (clazz != null && clazz != Object.class) {
                // 检查字段是否存在
                Field[] fields = clazz.getDeclaredFields();
                for (Field field : fields) {
                    TableField tableField = field.getAnnotation(TableField.class);
                    // 检查字段名或@TableField注解的value值是否为create_time
                    if (field.getName().equals(CREATE_TIME_FIELD) ||
                            (tableField != null && tableField.value().equals(CREATE_TIME_COLUMN))) {
                        hasCreateTime = true;
                        break;
                    }
                }
                if (hasCreateTime) {
                    break;
                }
                clazz = clazz.getSuperclass();
            }
            // 按照创建时间升序排列
            if (hasCreateTime) {
                page.addOrder(OrderItem.asc(CREATE_TIME_COLUMN));
            }
        }
        return page;
    }

    private long resolvePageNo() {
        if (pageNo == null || pageNo < 1) {
            return DEFAULT_PAGE_NO;
        }
        return pageNo;
    }

    private long resolvePageSize() {
        if (pageSize == null || pageSize < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }

    private Map<String, String> resolveAllowedSortColumns() {
        Map<String, String> columns = new HashMap<>();
        Class<?> clazz = this.getClass();
        while (clazz != null && clazz != Object.class) {
            for (Field field : clazz.getDeclaredFields()) {
                TableField tableField = field.getAnnotation(TableField.class);
                if (tableField != null && !tableField.exist()) {
                    continue;
                }
                String column = resolveColumnName(field, tableField);
                columns.put(field.getName(), column);
                columns.put(column, column);
            }
            clazz = clazz.getSuperclass();
        }
        return columns;
    }

    private String resolveColumnName(Field field, TableField tableField) {
        if (tableField != null && !tableField.value().isBlank()) {
            return tableField.value();
        }
        return camelToUnderline(field.getName());
    }

    private String camelToUnderline(String value) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isUpperCase(c)) {
                builder.append('_').append(Character.toLowerCase(c));
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }
}
