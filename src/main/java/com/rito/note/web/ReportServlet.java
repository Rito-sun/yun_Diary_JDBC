package com.rito.note.web;

import com.rito.note.po.Note;
import com.rito.note.po.User;
import com.rito.note.service.NoteService;
import com.rito.note.util.JsonUtil;
import com.rito.note.vo.ResultInfo;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/report")
public class ReportServlet extends HttpServlet {
    private NoteService noteService = new NoteService();
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //设置首页导航栏高亮
        request.setAttribute("menu_page", "report");

        //得到用户行为
        String actionName = request.getParameter("actionName");

        //判断用户行为
        if("info".equals(actionName)){
            reportInfo(request, response);
        }else if("month".equals(actionName)){
            queryNoteCountByMonth(request, response);
        }else if("location".equals(actionName)){
            queryNoteLonAndLat(request, response);
        }
    }

    /**
     * 查询用户发布云记时的经纬度
     * @param request
     * @param response
     */
    private void queryNoteLonAndLat(HttpServletRequest request, HttpServletResponse response) {
        //从Session作用域中获取user对象
        User user = (User) request.getSession().getAttribute("user");
        //调用service层方法，返回ResultInfo对象
        ResultInfo<List<Note>> resultInfo = noteService.queryNoteLonAndLat(user.getUserid());
        //将ResultInfo对象转换成json格式的字符串，响应给ajax的回调函数
        JsonUtil.toJson(response, resultInfo);
    }

    /**
     * 通过月份查询云记数量
     * @param request
     * @param response
     */
    private void queryNoteCountByMonth(HttpServletRequest request, HttpServletResponse response) {
        //从Session作用域中获取user对象
        User user = (User) request.getSession().getAttribute("user");
        //调用service层方法，返回ResultInfo对象
        ResultInfo<Map<String,Object>> resultInfo = noteService.queryNoteCountByMonth(user.getUserid());
        //将结果返回给ajax的回调函数
        JsonUtil.toJson(response, resultInfo);
    }

    /**
     * 跳转到报表页面
     * @param request
     * @param response
     * @throws ServletException
     * @throws IOException
     */
    private void reportInfo(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //设置首页动态包含的页面值
        request.setAttribute("changePage", "report/info.jsp");
        //转发到index.jsp
        request.getRequestDispatcher("index.jsp").forward(request, response);

    }
}
