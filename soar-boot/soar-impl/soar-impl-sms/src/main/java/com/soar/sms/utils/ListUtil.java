package com.soar.sms.utils;

import com.alibaba.fastjson.JSONArray;

import java.util.List;

public class ListUtil {
    public static String join(List<String> list, String delimiter){
        if(list==null || list.isEmpty()){
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for(String item : list){
            sb.append(delimiter).append(item);
        }
        String str = sb.toString();
        if(str.startsWith(delimiter)){
            str = str.substring(delimiter.length());
        }

        return str;
    }

    public static Object toJSONArray(List<String> phones) {
        if(phones==null){
            return new JSONArray();
        }
        JSONArray arr = new JSONArray();
        for(String item : phones){
            arr.add(item);
        }
        return arr;
    }

    public static Object asJSONArray(String value, int size) {
        JSONArray arr = new JSONArray();
        for(int i=0;i<size;i++){
            arr.add(value);
        }
        return arr;
    }
}
