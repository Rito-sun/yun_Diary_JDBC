package com.rito.note.web;

import com.rito.note.po.Note;
import com.rito.note.po.User;
import com.rito.note.service.NoteService;
import com.rito.note.util.Page;
import com.rito.note.vo.NoteVo;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/index")
public class IndexServlet extends HttpServlet {
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //设置请求体的字符编码
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        //设置首页导航高亮
        request.setAttribute("menu_page","index");

        //得到用户行为（判断是什么条件查询：标题查询、日期查询、类型查询）
        String actionName = request.getParameter("actionName");
        //将用户行为设置到request作用域中
        request.setAttribute("action",actionName);

        //判断用户行为
        if("searchTitle".equals(actionName)){//
            //得到查询条件：标题
            String title = new String(request.getParameter("title").getBytes("ISO-8859-1"),"UTF-8");
            //将查询条件设置到request作用域中(查询条件的回显)
            request.setAttribute("title",title);
            //标题搜索
            noteList(request,response,title,null, null);
        }else if("searchDate".equals(actionName)){
            String date = new String(request.getParameter("date").getBytes("ISO-8859-1"),"UTF-8");
            noteList(request,response,null,date,null);
            //将查询条件设置到request作用域中(查询条件的回显)
            request.setAttribute("date",date);
        }else if("searchType".equals(actionName)){
            String typeId = new String(request.getParameter("typeId").getBytes("ISO-8859-1"),"UTF-8");
            noteList(request,response,null,null,typeId);
            //将查询条件设置到request作用域中(查询条件的回显)
            request.setAttribute("typeId",typeId);
        } else{
            //分页查询云记列表
            noteList(request,response,null,null,null);
        }

        request.setAttribute("changePage","note/list.jsp");
        request.getRequestDispatcher("index.jsp").forward(request,response);
    }

    /**
     * 分页查询云记列表
     *      1. 接收参数 （当前页、每页显示的数量）
     *      2. 获取Session作用域中的user对象
     *      3. 调用Service层查询方法，返回Page对象
     *      4. 将page对象设置到request作用域中
     * @param request
     * @param response
     * @param title 标题
     */
    private void noteList(HttpServletRequest request, HttpServletResponse response, String title, String date, String typeId) {
        //1. 接收参数 （当前页、每页显示的数量）
        String pageNum = request.getParameter("pageNum");
        String pageSize = request.getParameter("pageSize");
        //2. 获取Session作用域中的user对象
        User user = (User) request.getSession().getAttribute("user");
        //3. 调用Service层查询方法，返回Page对象
        Page<Note> page = new NoteService().findNoteListByPage(pageNum,pageSize,user.getUserid(),title,date,typeId);
        //4. 将page对象设置到request作用域中
        request.setAttribute("page",page);

        //通过日期分组查询当前登录用户下的云记数量
        List<NoteVo> dateInfo = new NoteService().findNoteCountByDate(user.getUserid());
        //设置集合存放在Session作用域中
        request.getSession().setAttribute("dateInfo",dateInfo);

        //通过云记类别查询当前登录用户下的云记数量
        List<NoteVo> typeInfo = new NoteService().findNoteCountByType(user.getUserid());
        //设置集合存放在Session作用域中
        request.getSession().setAttribute("typeInfo",typeInfo);
    }
}
