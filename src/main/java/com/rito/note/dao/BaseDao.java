package com.rito.note.dao;

import com.rito.note.util.DBUtil;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;

public class BaseDao {
    public static int executeUpdate(String sql, List< Object> params){
        int row = 0;
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            if(params != null && params.size() > 0){
                for(int i = 0;i<params.size();i++){
                    ps.setObject(i+1,params.get(i));
                }
            }
            row = ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(ps,conn);
        }


        return row;
    }

    public static Object selectSingleValue(String sql, List< Object> params){
        Object object = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            if(params != null && params.size() > 0){
                for(int i = 0;i<params.size();i++){
                    ps.setObject(i+1,params.get(i));
                }
                rs = ps.executeQuery();
                if(rs.next()){
                    object = rs.getObject(1);
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            DBUtil.close(rs,ps,conn);
        }
        return object;

    }
    public static List selectRows(String sql, List< Object> params , Class cls){
        List list = new ArrayList();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            if(params != null && params.size() > 0){
                for(int i = 0;i<params.size();i++){
                    ps.setObject(i+1,params.get(i));
                }
            }
            rs = ps.executeQuery();
            ResultSetMetaData rsmd = rs.getMetaData();
            int cloumnCount = rsmd.getColumnCount();
            while(rs.next()){
                Object obj = cls.newInstance();
                for(int i = 1;i<=cloumnCount;i++){
                    String columnName = rsmd.getColumnLabel(i);
                    Field field = cls.getDeclaredField(columnName);
                    String setMethod = "set"+columnName.substring(0,1).toUpperCase()+columnName.substring(1);
                    Method method = cls.getDeclaredMethod(setMethod,field.getType());
                    Object value = rs.getObject(columnName);
                    method.invoke(obj,value);
                }
                list.add(obj);
            }
            return list;

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs,ps,conn);
        }
        return list;
    }

    public static Object selectRow(String sql, List< Object> params , Class cls){
        List list = selectRows(sql,params,cls);
        Object obj = null;
        if(list != null && list.size() > 0){
            obj = list.get(0);
        }
        return obj;
    }

}
