package com.rito.note.service;

import cn.hutool.core.util.StrUtil;
import com.rito.note.dao.BaseDao;
import com.rito.note.dao.NoteDao;
import com.rito.note.po.Note;
import com.rito.note.po.NoteType;
import com.rito.note.util.Page;
import com.rito.note.vo.NoteVo;
import com.rito.note.vo.ResultInfo;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NoteService {
    NoteDao noteDao = new NoteDao();

    /**
     * 添加或修改云记
     *      1. 参数的非空判断
     *          如果为空，code=0，msg=xxx，result=note对象，返回resultInfo对象
     *      2. 设置回显对象 Note对象
     *      3. 调用Dao层，添加云记记录，返回受影响的行数
     *      4. 判断受影响的行数
     *          如果大于0，code=1
     *          如果不大于0，code=0，msg=xxx，result=note对象
     *      5. 返回resultInfo对象
     * @param typeId
     * @param title
     * @param content
     * @return
     */
    public ResultInfo<Note> addOrUpdate(String typeId, String title, String content, String noteId, String lon, String lat) {
        ResultInfo<Note> resultInfo = new ResultInfo<>();
        // 1. 参数的非空判断
        if(StrUtil.isBlank(typeId)){
            resultInfo.setCode(0);
            resultInfo.setMsg("请选择云记类型");
            return resultInfo;
        }
        if(StrUtil.isBlank(title)){
            resultInfo.setCode(0);
            resultInfo.setMsg("请输入云记标题");
            return resultInfo;
        }
        if(StrUtil.isBlank(content)){
            resultInfo.setCode(0);
            resultInfo.setMsg("请输入云记内容");
            return resultInfo;
        }

        //设置经纬度的默认，默认设置为北京 116.404,39.915
        if(lon== null||lat== null){
            lon = "116.404";
            lon = "39.915";
        }

        // 2. 设置回显对象 Note对象
        Note note = new Note();
        note.setTypeId(Integer.parseInt(typeId));
        note.setTitle(title);
        note.setContent(content);
        note.setLon(Float.parseFloat(lon));
        note.setLat(Float.parseFloat(lat));

        //判断云记ID是否为空
        if(StrUtil.isNotBlank(noteId)){
            note.setNoteId(Integer.parseInt(noteId));
        }

        resultInfo.setResult(note);
        // 3. 调用Dao层，添加云记记录，返回受影响的行数
        int row = noteDao.addOrUpdate(note);
        // 4. 判断受影响的行数
        if(row>0){
            resultInfo.setCode(1);
            resultInfo.setMsg("云记添加成功");
        }else{
            resultInfo.setCode(0);
            resultInfo.setMsg("云记添加失败");
            resultInfo.setResult(note);
        }
        return resultInfo;

    }

    /**
     * 分页查询云记列表
     *      1. 参数的非空校验
     *          如果分页参数为空，则设置默认值
     *      2. 查询当前登录用户的云记数量，返回总记录数 （long类型）
     *      3. 判断总记录数是否大于0
     *      4. 如果总记录数大于0，调用Page类的带参构造，得到其他分页参数的值，返回Page对象
     *      5. 查询当前登录用户下当前页的数据列表，返回note集合
     *      6. 将note集合设置到page对象中
     *      7. 返回Page对象
     * @param pageNumStr
     * @param pageSizeStr
     * @param userid
     * @param title 条件查询参数：标题
     * @return
     */
    public Page<Note> findNoteListByPage(String pageNumStr, String pageSizeStr, Integer userid, String title, String date,String typeId) {
        Integer pageNum = 1;
        Integer pageSize = 5;
        // 1. 参数的非空校验
        if(StrUtil.isNotBlank(pageNumStr)){
            pageNum = Integer.parseInt(pageNumStr);
        }
        if(StrUtil.isNotBlank(pageSizeStr)){
            pageSize = Integer.parseInt(pageSizeStr);
        }
        // 2. 查询当前登录用户的云记数量，返回总记录数
        long totalCount = noteDao.findNoteCount(userid,title,date,typeId);
        // 3. 判断总记录数是否大于0
        if(totalCount<0){
            return null;
        }
        // 4. 如果总记录数大于0，调用Page类的带参构造，得到其他分页参数的值，返回Page对象
        Page<Note> page = new Page<>(pageNum,pageSize,totalCount);
        // 5. 查询当前登录用户下当前页的数据列表，返回note集合
        Integer index = (pageNum-1) * pageSize;
        List<Note> noteList = noteDao.findNoteListByPage(index,pageSize,userid,title,date,typeId);
        // 6. 将note集合设置到page对象中
        page.setDataList(noteList);
        // 7. 返回Page对象
        return page;

    }

    /**
     * 通过日期分组查询当前登录用户下的云记数量
     * @param userid
     * @return
     */
    public List<NoteVo> findNoteCountByDate(Integer userid) {
        return noteDao.findNoteCountByDate(userid);
    }

    /**
     * 通过云记类别查询当前登录用户下的云记数量
     * @param userid
     * @return
     */
    public List<NoteVo> findNoteCountByType(Integer userid) {
        return noteDao.findNoteCountByType(userid);
    }


    /**
     * 通过ID查询云记
     *      1. 参数的非空判断
     *      2. 调用Dao层的查询，通过noteId查询note对象
     *      3. 返回note对象
     * @param noteId
     * @return
     */
    public Note findNoteById(String noteId) {
        // 1. 参数的非空判断
        if(StrUtil.isBlank(noteId)){
            return null;
        }
        // 2. 调用Dao层的查询，通过noteId查询note对象
        Note note = noteDao.findNoteById(noteId);
        // 3. 返回note对象
        return note;

    }

    /**
     * 删除云记
     *      1. 判断参数
     *      2. 调用Dao层的更新方法，返回受影响的行数
     *      3. 判断受影响的行数是否大于0
     *          如果大于0，返回1；否则返回0
     * @param noteId
     * @return
     */
    public Integer deleteNote(String noteId) {
        // 1. 判断参数
        if(StrUtil.isBlank(noteId)){
            return 0;
        }
        // 2. 调用Dao层的更新方法，返回受影响的行数
        int row = noteDao.deleteNoteById(noteId);
        // 3. 判断受影响的行数是否大于0
        if(row>0){
            return 1;
        }
        return 0;
    }

    public ResultInfo<Map<String, Object>> queryNoteCountByMonth(Integer userid) {
        ResultInfo<Map<String, Object>> resultInfo = new ResultInfo<>();
        //通过月份查询云记数量
        List<NoteVo> noteVos = noteDao.findNoteCountByDate(userid);
        //判断集合是否存在
        if(noteVos != null&& noteVos.size()>0){
            //得到月份
            List<String> monthList = new ArrayList<>();
            //得到云记数量集合
            List<Integer> noteCountList = new ArrayList<>();

            //遍历月份分组集合
            for (NoteVo noteVo : noteVos) {
                monthList.add(noteVo.getGroupName());
                noteCountList.add((int) noteVo.getNoteCount());
            }

            //准备Map对象，封装对应的月份和云记数量
            Map<String, Object> map = new HashMap<>();
            map.put("monthArray", monthList);
            map.put("dataArray", noteCountList);

            //将Map对象设置到ResultInfo对象中
            resultInfo.setCode(1);
            resultInfo.setResult(map);
        }

        return resultInfo;
    }

    /**
     * 查询用户发布云记时的坐标
     * @param userid
     * @return
     */
    public ResultInfo<List<Note>> queryNoteLonAndLat(Integer userid) {
        ResultInfo<List<Note>> resultInfo = new ResultInfo<>();

        //通过用户ID查询云记记录
        List<Note> noteList = noteDao.queryNoteLonAndLat(userid);

        //判断是否为空
        if(noteList != null && noteList.size()>0){
            resultInfo.setCode(1);
            resultInfo.setResult(noteList);
        }

        return resultInfo;
    }
}
