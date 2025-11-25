package com.rito.note.dao;

import com.rito.note.po.User;
import com.rito.note.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    public static User selectUserByName(String userName){
        User user = null;

        String sql = "select * from tb_user where userName = ?";

        List params = new ArrayList();
        params.add(userName);

        user = (User) BaseDao.selectRow(sql,params,User.class);
        return user;
    }
    public static User selectUserByName02(String userName){
        User user = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "select * from tb_user where userName = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1,userName);
            rs = ps.executeQuery();
            if(rs.next()){
                user = new User();
                user.setUserid(rs.getInt("userid"));
                user.setUserName(userName);
                user.setPassword(rs.getString("password"));
                user.setNick(rs.getString("nick"));
                user.setHead(rs.getString("head"));
                user.setMood(rs.getString("mood"));
                return user;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            DBUtil.close(rs,ps,conn);
        }
        return user;
    }

    /**
     * 通过昵称与用户ID查询用户对象
     *      1. 定义SQL语句
     *          通过用户ID查询除了当前登录用户之外是否有其他用户使用了该昵称
     *              指定昵称  nick （前台传递的参数）
     *              当前用户  userId （session作用域中的user对象）
     *              String sql = "select * from tb_user where nick = ? and userId != ?";
     *      2. 设置参数集合
     *      3. 调用BaseDao的查询方法
     */
    public static User selectUserByNickAndUserId(String nick,Integer userId){
        //1. 定义SQL语句
        String sql = "select * from tb_user where nick = ? and userId != ?";
        //2. 设置参数集合
        List<Object> params = new ArrayList<>();
        params.add(nick);
        params.add(userId);
        //3. 调用BaseDao的查询方法
        return (User) BaseDao.selectRow(sql,params,User.class);
    }

    /**
     *  通过用户ID修改用户信息
     *      1. 定义SQL语句
     *          String sql = "update tb_user set nick = ?, mood = ?, head = ? where userId = ? ";
     *      2. 设置参数集合
     *      3. 调用BaseDao的更新方法，返回受影响的行数
     *      4. 返回受影响的行数
     */
    public static int updateUser(User user){
        //1. 定义SQL语句
        String sql = "update tb_user set nick = ?, mood = ?, head = ? where userId = ? ";
        //2. 设置参数集合
        List<Object> params = new ArrayList<>();
        params.add(user.getNick());
        params.add(user.getMood());
        params.add(user.getHead());
        params.add(user.getUserid());
        //3. 调用BaseDao的更新方法，返回受影响的行数
        int row = BaseDao.executeUpdate(sql,params);
        return row;
    }
}
