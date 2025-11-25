package com.rito.note.dao;

import com.rito.note.po.NoteType;
import com.rito.note.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class NoteTypeDao {
    /**
     * 通过用户ID查询类型集合
     *     1. 定义SQL语句
     *         String sql = "select typeId,typeName,userId from tb_note_type where userId = ? ";
     *     2. 设置参数列表
     *     3. 调用BaseDao的查询方法，返回集合
     *     4. 返回集合
     */
    public List<NoteType> selectTypeListByUserId(Integer userId){
        //1. 定义SQL语句
        String sql = "select typeId,typeName,userId from tb_note_type where userId = ?";
        //2. 设置参数列表
        List<Object> params = new ArrayList<>();
        params.add(userId);
        //3. 调用BaseDao的查询方法，返回集合
        List<NoteType> list = BaseDao.selectRows(sql,params,NoteType.class);
        //4. 返回集合
        return list;
    }

    public long findNoteCountByTypeId(String typeId) {
        String sql = "select count(1) from tb_note where typeId = ?";
        List<Object> params = new ArrayList<>();
        params.add(typeId);
        long count = (long)BaseDao.selectSingleValue(sql,params);
        return count;
    }
    public int deleteType(String typeId) {
        String sql = "delete from tb_note_type where typeId = ?";
        List<Object> params = new ArrayList<>();
        params.add(typeId);
        int row = BaseDao.executeUpdate(sql,params);
        return row;
    }

    /**
     * 添加或修改类型
     *      查询当前登录用户下，类型名称是否唯一
     * @param typeName
     * @param userid
     * @param typeId
     * @return
     */
    public Integer checkTypeName(String typeName, Integer userid, String typeId) {
        //1. 定义SQL语句
        String sql = "select * from tb_note_type where userId = ? and typeName = ?";
        //2. 设置参数列表
        List<Object> params = new ArrayList<>();
        params.add(userid);
        params.add(typeName);
        //3. 调用BaseDao的查询方法，返回集合
        NoteType noteType = (NoteType) BaseDao.selectRow(sql,params,NoteType.class);
        //4. 判断集合是否为空
        if(noteType == null){
            return 1;
        }else{
            //如果是修改操作，则需要判断是否是当前记录本身
            if(typeId.equals(noteType.getTypeId().toString())){
                return 1;
            }
        }
        return 0;
    }

    /**
     * 添加或修改类型
     *      添加方法，返回主键
     * @param typeName
     * @param userid
     * @return
     */
    public Integer addType(String typeName, Integer userid) {
        Integer key = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try{
            //获取连接
            conn = DBUtil.getConnection();
            //定义SQL语句
            String sql = "insert into tb_note_type(typeName,userId) values(?,?)";
            //预编译
            ps = conn.prepareStatement(sql,PreparedStatement.RETURN_GENERATED_KEYS);
            //设置参数
            ps.setString(1,typeName);
            ps.setInt(2,userid);
            //执行更新
            int row = ps.executeUpdate();
            //判断受影响的行数
            if(row>0){
                //获取返回主键的结果集
                rs = ps.getGeneratedKeys();
                //得到主键的值
                if(rs.next()){
                    key = rs.getInt(1);
                }
            }
        }catch(Exception e){
            e.printStackTrace();
        }finally {
            //关闭资源
            DBUtil.close(rs,ps,conn);
        }
        return key;
    }

    /**
     * 添加或修改类型
     *      修改方法，返回受影响的行数
     * @param typeName
     * @param typeId
     * @return
     */
    public Integer updateType(String typeName, String typeId) {
        //1. 定义SQL语句
        String sql = "update tb_note_type set typeName = ? where typeId = ?";
        //2. 设置参数列表
        List<Object> params = new ArrayList<>();
        params.add(typeName);
        params.add(typeId);
        //3. 调用BaseDao的查询方法，返回集合
        int row = BaseDao.executeUpdate(sql,params);
        return row;
    }
}
