package com.rito.note.filter;

import cn.hutool.core.util.StrUtil;
import org.apache.log4j.spi.LoggingEvent;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class EncodingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {

    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        // 基于HTTP
        HttpServletRequest request =(HttpServletRequest) servletRequest;
        HttpServletResponse response =(HttpServletResponse) servletResponse;

        //处理POST请求(只针对POST请求有效，GET请求不受影响)
        request.setCharacterEncoding("UTF-8");

        // 得到请求类型(GET|POST)
        String method = request.getMethod();

        //如果是GET请求，则判断服务器版本
        if("GET".equalsIgnoreCase(method)) {// 忽略大小写比较// 得到服务器版本
            String serverInfo = request.getServletContext().getServerInfo(); // Apache Tomcat7.0.55
            String version = serverInfo.substring(serverInfo.indexOf("/")+1,serverInfo.indexOf("."));
            if(version!=null && Integer.parseInt(version) < 7){
                MyWapper myRequest = new MyWapper(request);
                filterChain.doFilter(myRequest,response);
                return;
            }
        }
        filterChain.doFilter(request,response);
    }

    @Override
    public void destroy() {

    }


    class MyWapper extends HttpServletRequestWrapper {
        private HttpServletRequest request;

        /**
         * 带参构造
         * 得到需要处理的request对象
         * @param request
         */
        public MyWapper(HttpServletRequest request) {
            super(request);
            this.request = request;
        }

        @Override
        public String getParameter(String name) {
            String value = request.getParameter(name);
            if(StrUtil.isBlank(value)) {
                return value;
            }
            try {
                value = new String(value.getBytes("ISO-8859-1"),"UTF-8");
            } catch (Exception e) {
                e.printStackTrace();
            }
            return value;
        }
    }
}
