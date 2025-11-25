package com.rito.note.web;

import cn.hutool.core.util.StrUtil;
import com.rito.note.po.Note;
import com.rito.note.po.NoteType;
import com.rito.note.po.User;
import com.rito.note.service.NoteService;
import com.rito.note.service.NoteTypeService;
import com.rito.note.vo.NoteVo;
import com.rito.note.vo.ResultInfo;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/note")
public class NoteServlet extends HttpServlet {
    NoteService noteService = new NoteService();
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //设置首页导航栏高亮效果
        request.setAttribute("menu_page","note");

        String actionName = request.getParameter("actionName");
        if("view".equals(actionName)){
            noteView(request,response);
        }else if("addOrUpdate".equals(actionName)){
            addOrUpdate(request,response);
        }else if("detail".equals(actionName)){
            noteDetail(request,response);
        }else if("delete".equals(actionName)){
            noteDelete(request,response);
        }
    }

    /**
     * 删除云记
     *      1. 接收参数 （noteId）
     *      2. 调用Service层删除方法，返回状态码 （1=成功，0=失败）
     *      3. 通过流将结果响应给ajax的回调函数 （输出字符串）
     * @param request
     * @param response
     */
    private void noteDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        //1. 接收参数 （noteId）
        String noteId = request.getParameter("noteId");
        //2. 调用Service层删除方法，返回状态码
        Integer code = noteService.deleteNote(noteId);
        //3. 通过流将结果响应给ajax的回调函数
        response.getWriter().write(code+"");
        response.getWriter().close();
    }

    /**
     * 查询云记详情
     *      1. 接收参数 （noteId）
     *      2. 调用Service层的查询方法，返回Note对象
     *      3. 将Note对象设置到request请求域中
     *      4. 设置首页动态包含的页面值
     *      5. 请求转发跳转到index.jsp
     */
    private void noteDetail(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 接收参数 （noteId）
        String noteId = request.getParameter("noteId");
        // 2. 调用Service层的查询方法，返回Note对象
        Note note = noteService.findNoteById(noteId);
        // 3. 将Note对象设置到request请求域中
        request.setAttribute("note",note);
        // 4. 设置首页动态包含的页面值
        request.setAttribute("changePage","note/detail.jsp");
        // 5. 请求转发跳转到index.jsp
        request.getRequestDispatcher("index.jsp").forward(request,response);
    }

    /**
     * 添加或修改云记
     *      1. 接收参数 （类型ID、标题、内容）
     *      2. 调用Service层方法，返回resultInfo对象
     *      3. 判断resultInfo的code值
     *          如果code=1，表示成功
     *              重定向跳转到首页 index
     *          如果code=0，表示失败
     *              将resultInfo对象设置到request作用域
     *              请求转发跳转到note?actionName=view
     * @param request
     * @param response
     */
    private void addOrUpdate(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        // 1. 接收参数
        String typeId = request.getParameter("typeId");
        String title = request.getParameter("title");
        String content = request.getParameter("content");

        //获取经纬度
        String lon = request.getParameter("lon");
        String lat = request.getParameter("lat");

        //如果是修改操作，需要接收noteId
        String noteId = request.getParameter("noteId");

        // 2. 调用Service层方法，返回resultInfo对象
        ResultInfo<Note> resultInfo = noteService.addOrUpdate(typeId,title,content,noteId,lon,lat);
        // 3. 判断resultInfo的code值
        if(resultInfo.getCode() == 1){
            // 4. 重定向跳转到首页 index
            response.sendRedirect("index");
        }else{
            // 5. 将resultInfo对象设置到request作用域中
            request.setAttribute("resultInfo",resultInfo);

            String url = "note?actionName=view";
            if(StrUtil.isBlank(noteId)){
                url += "&noteId="+noteId;
            }
            // 6. 请求转发跳转到note?actionName=view
            request.getRequestDispatcher(url).forward(request,response);
        }
    }

    /**
     * 进入发布云记页面
     *      1. 从Session对象中获取用户对象
     *      2. 通过用户ID查询对应的类型列表
     *      3. 将类型列表设置到request请求域中
     *      4. 设置首页动态包含的页面值
     *      5. 请求转发跳转到index.jsp
     * @param request
     * @param response
     * @throws ServletException
     * @throws IOException
     */
    private void noteView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        /* 修改操作 */
        //得到要修改的云记ID
        String noteId = request.getParameter("noteId");
        //通过云记ID查询云记对象
        Note note = noteService.findNoteById(noteId);
        //设置request作用域
        request.setAttribute("noteInfo",note);
        /* 修改操作 */



        // 1.从Session作用域中获取user对象
        User user = (User) request.getSession().getAttribute("user");
        // 2.通过用户ID对应的类型列表
        List<NoteType> typeList = new NoteTypeService().findTypeList(user.getUserid());
        // 3.将类型列表设置到request请求域中
        request.setAttribute("typeList",typeList);

        // 4.设置首页动态包含的页面值
        request.setAttribute("changePage","note/view.jsp");
        // 5.请求转发跳转到index.jsp
        request.getRequestDispatcher("index.jsp").forward(request,response);
    }
}
