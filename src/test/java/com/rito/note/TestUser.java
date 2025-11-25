package com.rito.note;

import com.rito.note.dao.BaseDao;
import com.rito.note.dao.UserDao;
import com.rito.note.po.User;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class TestUser {
    @Test
    public void testUser(){
        UserDao userDao = new UserDao();
        User user = userDao.selectUserByName("admin");
        System.out.println(user.getPassword());
    }

    @Test
    public void testAdd(){
        String sql = "insert into tb_user (username,password,nick,head,mood) values(?,?,?,?,?)";
        List params = new ArrayList();
        params.add("lisi");
        params.add("123456");
        params.add("lisi");
        params.add("lisi.jpg");
        params.add("hello world");
        int row = BaseDao.executeUpdate(sql,params);
        System.out.println(row);
    }
}
