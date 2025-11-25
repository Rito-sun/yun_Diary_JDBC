package com.rito.note.dao;

import cn.hutool.core.util.StrUtil;
import com.rito.note.po.Note;
import com.rito.note.vo.NoteVo;

import java.util.ArrayList;
import java.util.List;

public class NoteDao {
    /**
     * 添加或修改云记
     *      添加云记，返回受影响的行数
     * @param note
     * @return
     */
    public int addOrUpdate(Note note) {
        String sql = "";
        List<Object> params = new ArrayList<>();
        params.add(note.getTypeId());
        params.add(note.getTitle());
        params.add(note.getContent());

        //判断noteId是否为空；如果为空则为添加操作；如果不为空则为修改操作
        if(note.getNoteId() == null){
            sql = "insert into tb_note(typeId,title,content,pubTime,lon,lat) values(?,?,?,now(),?,?)";
            params.add(note.getLon());
            params.add(note.getLat());
        }else{
            sql = "update tb_note set typeId=?,title=?,content=?,pubTime=now() where noteId=?";
            params.add(note.getNoteId());
        }

        int row = BaseDao.executeUpdate(sql,params);
        return row;
    }

    /**
     * 查询当前登录用户的云记数量，返回总记录数
     *
     * @param userid
     * @return
     */
    public long findNoteCount(Integer userid, String title, String date,String typeId) {
        // 1. 定义sql语句
        String sql = "SELECT count(1) FROM tb_note n INNER JOIN tb_note_type t ON n.typeId=t.typeId WHERE t.userId=?";
        // 2. 创建参数列表
        List<Object> params = new ArrayList<>();
        params.add(userid);

        //判断条件查询的参数是否为空(如果条件查询的参数不为空，则拼接sql语句，并设置所需要的参数）
        if(StrUtil.isNotBlank(title)){
            //拼接sql语句
            sql += " and title like concat('%',?,'%')";
            //设置参数
            params.add(title);
        }
        if(!StrUtil.isBlank(date)){
            //拼接sql语句
            sql += " and DATE_FORMAT(pubTime,'%Y年%m月')=?";
            //设置参数
            params.add(date);
        }
        if(!StrUtil.isBlank(typeId)){
            //拼接sql语句
            sql += " and n.typeId=?";
            //设置参数
            params.add(typeId);
        }

        // 3. 调用BaseDao的查询方法，返回结果
        long count = (long) BaseDao.selectSingleValue(sql,params);
        return count;
    }

    /**
     * 查询当前登录用户下当前页的数据列表，返回note集合
     * @param index
     * @param pageSize
     * @param userid
     * @return
     */
    public List<Note> findNoteListByPage(Integer index, Integer pageSize, Integer userid, String title, String date, String typeId) {
        // 1. 定义sql语句
        String sql = "SELECT noteId,title,pubTime FROM tb_note n INNER JOIN tb_note_type t ON n.typeId=t.typeId WHERE t.userId=?";
        // 2. 创建参数列表
        List<Object> params = new ArrayList<>();
        params.add(userid);

        //判断条件查询的参数是否为空(如果条件查询的参数不为空，则拼接sql语句，并设置所需要的参数）
        if(!StrUtil.isBlank(title)){
            //拼接sql语句
            sql += " and title like concat('%',?,'%')";
            //设置参数
            params.add(title);
        }
        if(!StrUtil.isBlank(date)){
            //拼接sql语句
            sql += " and DATE_FORMAT(pubTime,'%Y年%m月')=?";
            //设置参数
            params.add(date);
        }
        if(!StrUtil.isBlank(typeId)){
            //拼接sql语句
            sql += " and n.typeId=?";
            //设置参数
            params.add(typeId);
        }

        //拼接分页的sql语句(limit语句需要写到最后)
        sql += " order by pubTime DESC LIMIT ?,?";

        params.add(index);
        params.add(pageSize);
        // 3. 调用BaseDao的查询方法，返回结果
        List<Note> noteList = BaseDao.selectRows(sql,params,Note.class);
        return noteList;
    }

    /**
     * 通过日期分组查询当前登录用户下的云记数量
     * @param userid
     * @return
     */
    public List<NoteVo> findNoteCountByDate(Integer userid) {
        //定义sql语句
        String sql = "SELECT count(1) noteCount,DATE_FORMAT(n.pubTime,'%Y年%m月') groupName FROM tb_note n INNER JOIN tb_note_type t ON n.typeId=t.typeId WHERE t.typeId=? GROUP BY groupName ORDER BY groupName DESC";
        //创建参数列表
        List<Object> params = new ArrayList<>();
        params.add(userid);
        //调用Dao层，返回noteVo集合
        List<NoteVo> list = BaseDao.selectRows(sql,params,NoteVo.class);

        return list;
    }

    /**
     * 通过云记类别查询当前登录用户下的云记数量
     * @param userid
     * @return
     */
    public List<NoteVo> findNoteCountByType(Integer userid) {
        //定义sql语句
        String sql = "SELECT count(noteId) noteCount,t.typeId,t.typeName groupName FROM tb_note n RIGHT JOIN tb_note_type t ON n.typeId=t.typeId WHERE userId=? GROUP BY t.typeId ORDER BY noteCount DESC";
        //创建参数列表
        List<Object> params = new ArrayList<>();
        params.add(userid);
        //调用Dao层，返回noteVo集合
        List<NoteVo> list = BaseDao.selectRows(sql,params,NoteVo.class);

        return list;
    }

    /**
     * 通过ID查询云记对象
     * @param noteId
     * @return
     */
    public Note findNoteById(String noteId) {
        // 1. 创建sql语句
        String sql = "select noteId,title,content,n.typeId,pubTime,typeName from tb_note n INNER JOIN tb_note_type t on n.typeId=t.typeId where noteId = ?";
        // 2. 创建参数列表
        List<Object> params = new ArrayList<>();
        params.add(noteId);
        // 3. 调用BaseDao的查询方法，返回note对象
        Note note = (Note) BaseDao.selectRow(sql,params,Note.class);
        return note;
    }

    /**
     *  通过noteId删除云记记录，返回受影响的行数
     * @param noteId
     * @return
     */
    public int deleteNoteById(String noteId) {
        //定义sql语句
        String sql = "delete from tb_note where noteId = ?";
        //创建参数列表
        List<Object> params = new ArrayList<>();
        params.add(noteId);
        //调用BaseDao的查询方法，返回受影响的行数
        int row = BaseDao.executeUpdate(sql,params);
        return row;
    }

    /**
     * 通过用户ID查询云记列表
     * @param userid
     * @return
     */
    public List<Note> queryNoteLonAndLat(Integer userid) {
        //定义sql语句
        String sql = "select lon,lat from tb_note n INNER JOIN tb_note_type t on n.typeId=t.typeId where t.userId = ?";
        // 创建参数列表
        List<Object> params = new ArrayList<>();
        params.add(userid);
        //调用BaseDao的查询方法，返回note集合
        List<Note> list = BaseDao.selectRows(sql,params,Note.class);
        return list;
    }
}
