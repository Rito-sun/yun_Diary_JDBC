package com.rito.note.web;

import com.rito.note.po.User;
import com.rito.note.service.UserService;
import com.rito.note.vo.ResultInfo;
import org.apache.commons.io.FileUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;

@WebServlet("/user")
@MultipartConfig
public class UserServlet extends HttpServlet {
    UserService userService = new UserService();
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //设置首页导航高亮
        request.setAttribute("menu_page","user");

        String actionName = request.getParameter("actionName");
        if("login".equals(actionName)){
            userLogin(request,response);
        }else if("logout".equals(actionName)){
            userLogout(request,response);
        }else if("userCenter".equals(actionName)){
            userCenter(request,response);
        }else if("userHead".equals(actionName)){
            userHead(request,response);
        }else if("checkNick".equals(actionName)){
            checkNick(request,response);
        }else if("updateUser".equals(actionName)){
            updateUser(request,response);
        }


    }

    /**
     * 修改用户信息
     *      注：文件上传必须在Servlet类上添加注解！！！ @MultipartConfig
     *      1. 调用Service层的方法，传递request对象作为参数，返回resultInfo对象
     *      2. 将resultInfo对象存到request作用域中
     *      3. 请求转发跳转到个人中心页面 （user?actionName=userCenter）
     **/
    private void updateUser(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 调用Service层的方法，传递request对象作为参数，返回resultInfo对象
        ResultInfo<User> resultInfo = userService.updateUser(request);
        // 2. 将resultInfo对象存到request作用域中
        request.setAttribute("resultInfo",resultInfo);
        // 3. 请求转发跳转到个人中心页面 （user?actionName=userCenter）
        //request.getRequestDispatcher("user?actionName=userCenter").forward(request,response);
        response.sendRedirect("user?actionName=userCenter");
    }

    /**
     * 验证昵称唯一性
     *      1. 获取参数（昵称）
     *      2. 从session作用域获取用户对象，得到用户ID
     *      3. 调用Service层的方法，得到返回的结果
     *      4. 通过字符输出流将结果响应给前台的ajax的回调函数
     *      5. 关闭资源
     * @param request
     * @param response
     * @throws IOException
     */
    private void checkNick(HttpServletRequest request, HttpServletResponse response) throws IOException {
        //1. 获取参数（昵称）
        String nick = request.getParameter("nick");
        //2. 从session作用域获取用户对象，得到用户ID
        User user = (User) request.getSession().getAttribute("user");
        //3. 调用Service层的方法，得到返回的结果
        Integer code = userService.checkNick(nick,user.getUserid());
        //4. 通过字符输出流将结果响应给前台的ajax的回调函数
        response.getWriter().write(code+"");
        //5. 关闭资源
        response.getWriter().close();
    }

    /**
     * 五、加载头像
     *     前台：
     *         设置img标签的src属性，请求后台加载头像
     *             src="user?actionName=userHead&imageName=图片名称" （通过el表达式从session中获取）
     *
     *     后台：
     *         1. 获取参数 （图片名称）
     *         2. 得到图片的存放路径 （request.getServletContext().getRealPath("/")）
     *         3. 通过图片的完整路径，得到file对象
     *         4. 通过截取，得到图片的后缀
     *         5. 通过不同的图片后缀，设置不同的响应的类型
     *         6. 利用FileUtils的copyFile()方法，将图片拷贝给浏览器
     * @param request
     * @param response
     */
    private void userHead(HttpServletRequest request, HttpServletResponse response) throws IOException {
        //1.获取参数(图片名称)
        String head = request.getParameter("imageName");
        //2.得到图片的存放路径(得到项目的真实路径: request.getServletContext().getRealPath("/") )
        String realPath = request.getServletContext().getRealPath("/WEB-INF/upload/");
        //3.通过图片的完整路径，得到file对象
        File file = new File(realPath+"/"+head);
        //4.通过截取，得到图片的后缀
        String pic = head.substring(head.lastIndexOf(".")+1);
        //5.通过不同的图片后缀，设置不同的响应的类型
        if("PNG".equalsIgnoreCase(pic)){
            response.setContentType("image/png");
        }else if("JPG".equalsIgnoreCase(pic)){
            response.setContentType("image/jpeg");
        }else if("GIF".equalsIgnoreCase(pic)){
            response.setContentType("image/gif");
        }
        //6.利用FileUtils的copyFile()方法，将图片拷贝给浏览器
        FileUtils.copyFile(file,response.getOutputStream());

    }

    /**进入个人中心
     *  1.设置首页动态包含的页面值
     *  2.请求转发跳转到index.jsp
     * @param request
     * @param response
     * @throws ServletException
     * @throws IOException
     */
    private void userCenter(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //设置首页动态包含的页面值
        request.setAttribute("changePage","user/info.jsp");
        //请求转发跳转到index.jsp
        request.getRequestDispatcher("index.jsp").forward(request,response);
    }

    /**
     * 三、用户退出
     *      前端:
     *          设置超链接的请求地址  user?actionName=logout
     *      后台:
     *          1.销毁Session对象
     *          2.删除Cookie对象
     *          3.重定向跳转到登录页面
     */
    private void userLogout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 销毁session对象
        request.getSession().invalidate();
        // 删除Cookie对象
        Cookie cookie = new Cookie("user",null);
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        // 重定向跳转到登录页面
        response.sendRedirect("login.jsp");

    }

    private void userLogin(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userName = request.getParameter("userName");
        String password = request.getParameter("password");

        ResultInfo<User> resultInfo = UserService.userLogin(userName,password);
        if(resultInfo.getCode() == 1){
            request.getSession().setAttribute("user",resultInfo.getResult());
            if("1".equals(request.getParameter("rem"))){
                Cookie cookie = new Cookie("user",userName+"-"+password);
                cookie.setMaxAge(3*24*60*60);
                response.addCookie(cookie);
            }else{
                Cookie cookie = new Cookie("user",null);
                cookie.setMaxAge(0);
                response.addCookie(cookie);
            }
            response.sendRedirect("index");
        }else{
            request.setAttribute("resultInfo",resultInfo);
            request.getRequestDispatcher("login.jsp").forward(request,response);
        }

    }
}
