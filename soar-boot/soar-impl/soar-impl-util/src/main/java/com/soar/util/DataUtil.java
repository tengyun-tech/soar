package com.soar.util;

import com.soar.util.spring.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class DataUtil {
    private static final Logger log = LoggerFactory.getLogger(DataUtil.class);

    public static Object get(Object obj, String name) {
        return get(obj, name, null);
    }

    /**
     * 获取对象中的值
     *
     * @param obj  对象
     * @param name 属性
     * @return java.lang.Object
     * @author Tengyun Tech
     * @date 2024/3/5 14:44
     */
    public static Object get(Object obj, String name, String defaultValue) {
        if (obj == null || StringUtils.isEmpty(name)) {
            return defaultValue;
        }
        try {
            Method method = BeanUtils.getMethod(obj, getMethodName(name));
            Object val = method.invoke(obj);
            if (val == null || (String.class.isAssignableFrom(val.getClass()) && "".equals(val.toString()))) {
                return defaultValue;
            }
            return val;
        } catch (Exception e) {
            log.warn("读取对象属性失败: type={}, field={}",
                obj.getClass().getName(),
                name,
                e);
        }
        return defaultValue;
    }

    public static void set(Object obj, String key, Object val) {
        if (val == null) return;
        String fieldName = StringUtils.toCamelCase(key);
        try {
            Method setter = BeanUtils.getMethod(obj, setMethodName(fieldName), val.getClass());
            setter.invoke(obj, val);
            return;
        } catch (Exception ignore) {

        }
        try {
            Field field = BeanUtils.getField(obj,fieldName);
            field.set(obj, toType(val, field.getType()));
        } catch (NoSuchFieldException noSuchFieldException) {
            log.warn("字段不存在: type={}, field={}", obj.getClass().getName(), fieldName);
        } catch (Exception e) {
            log.warn("设置对象属性失败: type={}, field={}", obj.getClass().getName(), fieldName, e);
        }
    }

    public static <T> T toType(Object obj, Class<T> clz) {
        if (obj != null && "java.time.LocalDateTime".equals(obj.getClass().getName()) && "java.util.Date".equals(clz.getName())) {
            LocalDateTime dt = (LocalDateTime) obj;
            return (T) Date.from(dt.atZone(ZoneId.systemDefault()).toInstant());
        }
        return (T) obj;
    }

    /**
     * 通过属性名称构建get方法名称
     *
     * @param name
     * @return java.lang.String
     * @author Tengyun Tech
     * @date 2024/3/5 14:44
     */
    public static String getMethodName(String name) {
        return "get" + name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    /**
     * 通过属性名称构建set方法名称
     *
     * @param name
     * @return
     */
    public static String setMethodName(String name) {
        return "set" + name.substring(0, 1).toUpperCase() + name.substring(1);
    }
}
